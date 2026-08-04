package com.yourname.dhwani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blacklisted_songs")
data class BlacklistedSongEntity(
    @PrimaryKey val songId: String
)
