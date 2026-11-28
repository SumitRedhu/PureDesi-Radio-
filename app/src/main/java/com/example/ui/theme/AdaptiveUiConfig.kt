package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowWidthClass {
    COMPACT,   // < 600dp (phones, portrait foldables)
    MEDIUM,    // 600dp..839dp (large foldables, landscape phones, small tablets)
    EXPANDED   // >= 840dp (tablets, desktops)
}

@Immutable
data class AdaptiveUiConfig(
    val widthClass: WindowWidthClass = WindowWidthClass.COMPACT,
    val maxWidthDp: Dp = 411.dp,
    val maxHeightDp: Dp = 891.dp,
    val fontScale: Float = 1.0f,
    val isSeniorMode: Boolean = false
) {
    val isWideScreen: Boolean
        get() = widthClass != WindowWidthClass.COMPACT

    val isCompactHeight: Boolean
        get() = maxHeightDp < 540.dp

    val isNarrowWidth: Boolean
        get() = maxWidthDp < 360.dp

    val isLargeText: Boolean
        get() = fontScale >= 1.35f || isSeniorMode

    val minTouchTarget: Dp
        get() = if (isSeniorMode) 54.dp else 48.dp

    val cardHorizontalPadding: Dp
        get() = if (isNarrowWidth) 10.dp else 14.dp

    val listHorizontalPadding: Dp
        get() = if (isNarrowWidth) 10.dp else 14.dp

    val gridMinColumnWidth: Dp
        get() = when {
            isSeniorMode || fontScale >= 1.5f -> 360.dp
            else -> 310.dp
        }

    val widthClassLabel: String
        get() = when (widthClass) {
            WindowWidthClass.COMPACT -> "Compact Phone"
            WindowWidthClass.MEDIUM -> "Medium / Landscape"
            WindowWidthClass.EXPANDED -> "Expanded Tablet"
        }
}

val LocalAdaptiveUiConfig = compositionLocalOf { AdaptiveUiConfig() }

fun computeAdaptiveUiConfig(
    maxWidth: Dp,
    maxHeight: Dp,
    fontScale: Float,
    isSeniorMode: Boolean
): AdaptiveUiConfig {
    val widthClass = when {
        maxWidth >= 840.dp -> WindowWidthClass.EXPANDED
        maxWidth >= 600.dp -> WindowWidthClass.MEDIUM
        else -> WindowWidthClass.COMPACT
    }
    return AdaptiveUiConfig(
        widthClass = widthClass,
        maxWidthDp = maxWidth,
        maxHeightDp = maxHeight,
        fontScale = fontScale,
        isSeniorMode = isSeniorMode
    )
}
