package com.yourname.dhwani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "song_analytics")
data class SongAnalyticsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: Long,
    val title: String,
    val artist: String,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val durationListenedMs: Long,
    val skipCount: Int,
    val replayCount: Int
)

