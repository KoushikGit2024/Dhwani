package com.yourname.dhwani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val color: String = "",
    val icon: String = "",
    val isPinned: Boolean = false,
    val isSmartPlaylist: Boolean = false
)

