package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val stationId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recents")
data class RecentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stationId: String,
    val playedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_stations")
data class CustomStationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val streamUrl: String,
    val language: String,
    val category: String,
    val frequency: String,
    val description: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey val id: String,
    val stationId: String,
    val stationName: String,
    val filePath: String,
    val durationSeconds: Long,
    val fileSizeBytes: Long,
    val recordedAt: Long = System.currentTimeMillis()
)

