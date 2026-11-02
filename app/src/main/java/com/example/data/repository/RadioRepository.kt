package com.example.data.repository

import com.example.data.local.CustomStationEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.RadioDao
import com.example.data.local.RecentEntity
import com.example.data.local.RecordingEntity
import com.example.data.model.DefaultStations
import com.example.data.model.Recording
import com.example.data.model.Station
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class RadioRepository(private val dao: RadioDao) {

    // Emits full list of stations (defaults + custom), with accurate isFavorite flags
    val allStations: Flow<List<Station>> = combine(
        dao.getAllFavorites(),
        dao.getAllCustomStations()
    ) { favorites, customList ->
        val favoriteIds = favorites.map { it.stationId }.toSet()
        val customStations = customList.map { entity ->
            Station(
                id = entity.id,
                name = entity.name,
                streamUrl = entity.streamUrl,
                language = entity.language,
                category = entity.category,
                frequency = entity.frequency,
                description = entity.description,
                isFavorite = favoriteIds.contains(entity.id),
                isCustom = true
            )
        }
        val defaultMapped = DefaultStations.STATIONS.map { station ->
            station.copy(isFavorite = favoriteIds.contains(station.id))
        }
        customStations + defaultMapped
    }

    // Emits favorited stations
    val favoriteStations: Flow<List<Station>> = combine(allStations, dao.getAllFavorites()) { stations, favorites ->
        val favoriteIds = favorites.map { it.stationId }.toSet()
        stations.filter { favoriteIds.contains(it.id) }
    }

    // Emits recently played stations
    val recentStations: Flow<List<Station>> = combine(allStations, dao.getRecentStations()) { stations, recents ->
        val stationMap = stations.associateBy { it.id }
        recents.mapNotNull { recent -> stationMap[recent.stationId] }
            .distinctBy { it.id }
    }

    suspend fun toggleFavorite(stationId: String, currentFavorite: Boolean) {
        if (currentFavorite) {
            dao.deleteFavorite(stationId)
        } else {
            dao.insertFavorite(FavoriteEntity(stationId = stationId))
        }
    }

    suspend fun recordRecent(stationId: String) {
        dao.insertRecent(RecentEntity(stationId = stationId))
    }

    suspend fun clearRecents() {
        dao.clearRecents()
    }

    suspend fun addCustomStation(
        name: String,
        streamUrl: String,
        language: String,
        category: String,
        frequency: String,
        description: String
    ): String {
        val id = "custom_" + UUID.randomUUID().toString().take(8)
        val entity = CustomStationEntity(
            id = id,
            name = name.trim(),
            streamUrl = streamUrl.trim(),
            language = language.ifBlank { "Hindi" },
            category = category.ifBlank { "Custom" },
            frequency = frequency.ifBlank { "Custom Stream" },
            description = description.ifBlank { "Custom user added live radio stream" }
        )
        dao.insertCustomStation(entity)
        return id
    }

    suspend fun saveStationToLibrary(station: Station): String {
        val entity = CustomStationEntity(
            id = if (station.id.startsWith("rb_") || station.id.startsWith("custom_")) station.id else "custom_" + UUID.randomUUID().toString().take(8),
            name = station.name.trim(),
            streamUrl = station.streamUrl.trim(),
            language = station.language.ifBlank { "Hindi" },
            category = station.category.ifBlank { "Online Stream" },
            frequency = station.frequency.ifBlank { "Webcast" },
            description = station.description.ifBlank { "Saved from online directory" }
        )
        dao.insertCustomStation(entity)
        return entity.id
    }

    suspend fun deleteCustomStation(stationId: String) {
        dao.deleteCustomStation(stationId)
        dao.deleteFavorite(stationId)
    }

    val allRecordings: Flow<List<Recording>> = dao.getAllRecordings().map { list ->
        list.map { entity ->
            Recording(
                id = entity.id,
                stationId = entity.stationId,
                stationName = entity.stationName,
                filePath = entity.filePath,
                durationSeconds = entity.durationSeconds,
                fileSizeBytes = entity.fileSizeBytes,
                recordedAt = entity.recordedAt
            )
        }
    }

    suspend fun saveRecording(recording: Recording) {
        dao.insertRecording(
            RecordingEntity(
                id = recording.id,
                stationId = recording.stationId,
                stationName = recording.stationName,
                filePath = recording.filePath,
                durationSeconds = recording.durationSeconds,
                fileSizeBytes = recording.fileSizeBytes,
                recordedAt = recording.recordedAt
            )
        )
    }

    suspend fun deleteRecording(id: String) {
        dao.deleteRecording(id)
    }
}
