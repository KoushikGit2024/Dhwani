package com.yourname.dhwani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

import androidx.room.Index

@Entity(
    tableName = "song_analytics",
    indices = [
        Index(value = ["playCount"]),
        Index(value = ["lastPlayed"])
    ]
)
data class SongAnalyticsEntity(
    @PrimaryKey val mediaStoreId: String,
    val playCount: Int = 0,
    val skipCount: Int = 0,
    val completionCount: Int = 0,
    val totalListeningTime: Long = 0L,
    val lastPlayed: Long = 0L,
    val firstPlayed: Long = 0L,
    val isFavorite: Boolean = false,
    val favoriteScore: Float = 0f,
    val averageCompletion: Float = 0f,
    val longestSession: Long = 0L,
    val shortestSession: Long = 0L,
    val weeklyCount: Int = 0,
    val monthlyCount: Int = 0,
    val yearlyCount: Int = 0
)
