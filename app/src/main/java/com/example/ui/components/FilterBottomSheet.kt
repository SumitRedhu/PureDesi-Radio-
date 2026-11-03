package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DefaultStations
import com.example.data.model.DeviceLocaleHelper
import com.example.data.model.RegionFilter
import com.example.data.model.RegionGroup
import com.example.data.model.Station
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.SlateBlack
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    sheetState: SheetState,
    allStations: List<Station>,
    selectedCategory: String,
    selectedLanguage: String,
    selectedRegion: String,
    onCategorySelected: (String) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onRegionSelected: (String) -> Unit,
    onResetFilters: () -> Unit,
    onDismissRequest: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val suggestedLocaleRegion = remember { DeviceLocaleHelper.getSuggestedRegion() }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = SlateSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(TextMuted.copy(alpha = 0.5f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 28.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Station Filter & Regions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Choose your state, diaspora country, or genre",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }

                val hasActiveFilters = selectedCategory != "All" || selectedLanguage != "All" || selectedRegion != "All"
                if (hasActiveFilters) {
                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onResetFilters()
                            onDismissRequest()
                        }
                    ) {
                        Text("Reset All", color = EmeraldAccent, fontWeight = FontWeight.Bold)
                    }
                } else {
                    IconButton(onClick = onDismissRequest) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Zero-Telemetry Privacy Policy Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateElevated)
                    .border(1.dp, SlateCardBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(EmeraldAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "100% Zero-Telemetry • You Are in Control",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Pure Desi Radio does not track GPS coordinates, WiFi scans, or IP addresses. We never follow your location. You choose your state, region, or world country anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Zero-permission device locale recommendation chip
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SlateSurface)
                            .border(1.dp, CyberCyan.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onRegionSelected(suggestedLocaleRegion.displayName)
                                onDismissRequest()
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(suggestedLocaleRegion.flag, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Device Locale: ${suggestedLocaleRegion.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Detected from system language setting (0% GPS)",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontSize = 9.sp
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "Apply",
                            color = EmeraldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ==================== SECTION 1: REGION & WORLD EXPLORER ====================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STATES & WORLD REGIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = if (selectedRegion == "All") "Showing All" else selectedRegion,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selectedRegion == "All") TextMuted else EmeraldAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // All Regions Pill
            RegionItemRow(
                region = DefaultStations.REGION_FILTERS.first { it.id == "all" },
                isSelected = selectedRegion == "All",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onRegionSelected("All")
                    onDismissRequest()
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "INDIAN STATES & CAPITALS",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            val indianStates = DefaultStations.REGION_FILTERS.filter { it.group == RegionGroup.INDIA_STATE }
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                indianStates.forEach { region ->
                    val isSelected = selectedRegion == region.displayName
                    RegionItemRow(
                        region = region,
                        isSelected = isSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRegionSelected(region.displayName)
                            onDismissRequest()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "GLOBAL DESI DIASPORA & WORLD",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            val diasporaRegions = DefaultStations.REGION_FILTERS.filter { it.group == RegionGroup.GLOBAL_DIASPORA }
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                diasporaRegions.forEach { region ->
                    val isSelected = selectedRegion == region.displayName
                    RegionItemRow(
                        region = region,
                        isSelected = isSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRegionSelected(region.displayName)
                            onDismissRequest()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ==================== SECTION 2: CATEGORIES & GENRES ====================
            Text(
                text = "GENRES & NETWORKS",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldAccent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DefaultStations.CATEGORIES.forEach { category ->
                    val isSelected = selectedCategory == category
                    val count = if (category == "All") {
                        allStations.size
                    } else {
                        allStations.count { it.category.equals(category, ignoreCase = true) }
                    }

                    CategoryItemRow(
                        category = category,
                        count = count,
                        isSelected = isSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCategorySelected(category)
                            onDismissRequest()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ==================== SECTION 3: REGIONAL LANGUAGES ====================
            Text(
                text = "REGIONAL LANGUAGES",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            val languages = DefaultStations.LANGUAGES
            val chunked = languages.chunked(2)

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                chunked.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { language ->
                            val isSelected = selectedLanguage == language
                            val count = if (language == "All") {
                                allStations.size
                            } else {
                                allStations.count { it.language.equals(language, ignoreCase = true) }
                            }

                            LanguageItemCard(
                                language = language,
                                count = count,
                                isSelected = isSelected,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onLanguageSelected(language)
                                    onDismissRequest()
                                }
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RegionItemRow(
    region: RegionFilter,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) EmeraldAccent.copy(alpha = 0.15f) else SlateElevated)
            .border(
                1.dp,
                if (isSelected) EmeraldAccent else SlateCardBorder,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("filter_region_${region.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = region.flag, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = region.displayName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isSelected) EmeraldAccent else TextPrimary
            )
            if (region.description.isNotBlank()) {
                Text(
                    text = region.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }

        if (isSelected) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = EmeraldAccent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun CategoryItemRow(
    category: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val categoryIcon = when (category) {
        "All India Radio" -> Icons.Default.Radio
        "Bollywood" -> Icons.Default.Movie
        "Retro" -> Icons.Default.History
        "Regional" -> Icons.Default.Place
        "Devotional" -> Icons.Default.SelfImprovement
        else -> Icons.Default.Apps
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) EmeraldAccent.copy(alpha = 0.15f) else SlateElevated)
            .border(
                1.dp,
                if (isSelected) EmeraldAccent else SlateCardBorder,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("filter_cat_$category"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isSelected) EmeraldAccent else SlateSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = categoryIcon,
                contentDescription = null,
                tint = if (isSelected) SlateBlack else TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isSelected) EmeraldAccent else TextPrimary
            )
            Text(
                text = "$count stations available",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontSize = 11.sp
            )
        }

        if (isSelected) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = EmeraldAccent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun LanguageItemCard(
    language: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) CyberCyan.copy(alpha = 0.15f) else SlateElevated)
            .border(
                1.dp,
                if (isSelected) CyberCyan else SlateCardBorder,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("filter_lang_$language"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = language,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) CyberCyan else TextPrimary,
                fontSize = 13.sp
            )
            Text(
                text = "$count stations",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontSize = 10.sp
            )
        }

        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = CyberCyan,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
