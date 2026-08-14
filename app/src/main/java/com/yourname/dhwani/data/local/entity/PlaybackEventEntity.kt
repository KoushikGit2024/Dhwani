package com.yourname.dhwani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

import androidx.room.Index

@Entity(
    tableName = "playback_events",
    indices = [Index(value = ["timestamp"])]
)
data class PlaybackEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: String,
    val timestamp: Long,          // When the playback ended/started
    val durationPlayedMs: Long    // How much of the song was actually heard in this session
)
