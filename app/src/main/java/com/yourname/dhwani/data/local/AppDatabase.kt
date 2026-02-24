package com.yourname.dhwani.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yourname.dhwani.data.local.dao.PlaylistDao
import com.yourname.dhwani.data.local.dao.SongAnalyticsDao
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.data.local.entity.PlaylistSongCrossRef
import com.yourname.dhwani.data.local.entity.SongAnalyticsEntity

@Database(
    entities = [
        SongAnalyticsEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun songAnalyticsDao(): SongAnalyticsDao
    abstract fun playlistDao(): PlaylistDao
}

