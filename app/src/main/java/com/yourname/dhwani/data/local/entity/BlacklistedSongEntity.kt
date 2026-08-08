package com.yourname.dhwani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

import androidx.room.ColumnInfo

@Entity(tableName = "blacklisted_songs")
data class BlacklistedSongEntity(
    @PrimaryKey val songId: String,
    @ColumnInfo(defaultValue = "0") val wasRegistered: Boolean = false
)
