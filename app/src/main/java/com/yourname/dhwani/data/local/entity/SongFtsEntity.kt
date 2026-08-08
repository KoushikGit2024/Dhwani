package com.yourname.dhwani.data.local.entity

import androidx.room.Entity
import androidx.room.Fts4

@Fts4
@Entity(tableName = "songs_fts")
data class SongFtsEntity(
    val songId: String,
    val title: String,
    val artist: String,
    val album: String
)
