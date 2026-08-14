package com.yourname.dhwani.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yourname.dhwani.data.local.dao.PlaylistDao
import com.yourname.dhwani.data.local.dao.SongAnalyticsDao
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.data.local.entity.PlaylistSongCrossRef
import com.yourname.dhwani.data.local.entity.SongAnalyticsEntity

import com.yourname.dhwani.data.local.entity.SongEntity
import com.yourname.dhwani.data.local.dao.SongDao
import com.yourname.dhwani.data.local.entity.SearchHistoryEntity
import com.yourname.dhwani.data.local.dao.SearchHistoryDao

import com.yourname.dhwani.data.local.entity.FolderConfigEntity
import com.yourname.dhwani.data.local.entity.BlacklistedSongEntity
import com.yourname.dhwani.data.local.dao.FolderConfigDao
import com.yourname.dhwani.data.local.dao.BlacklistedSongDao

import androidx.room.TypeConverters
import com.yourname.dhwani.data.local.entity.FolderStatusConverter
import com.yourname.dhwani.data.local.entity.SongFtsEntity

@Database(
    entities = [
        SongEntity::class,
        SongAnalyticsEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        SearchHistoryEntity::class,
        com.yourname.dhwani.data.local.entity.PlaybackEventEntity::class,
        FolderConfigEntity::class,
        BlacklistedSongEntity::class,
        SongFtsEntity::class
    ],
    version = 10,
    exportSchema = true
)
@TypeConverters(FolderStatusConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun songAnalyticsDao(): SongAnalyticsDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun playbackEventDao(): com.yourname.dhwani.data.local.dao.PlaybackEventDao
    abstract fun folderConfigDao(): FolderConfigDao
    abstract fun blacklistedSongDao(): BlacklistedSongDao

    companion object {
        val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE song_analytics ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS `songs_fts` USING FTS4(`songId`, `title`, `artist`, `album`)")
                db.execSQL("INSERT INTO songs_fts(songId, title, artist, album) SELECT id, title, artist, album FROM songs")
            }
        }

        val MIGRATION_7_8 = object : androidx.room.migration.Migration(7, 8) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE blacklisted_songs ADD COLUMN wasRegistered INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_8_9 = object : androidx.room.migration.Migration(8, 9) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_album` ON `songs` (`album`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_artist` ON `songs` (`artist`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_folderPath` ON `songs` (`folderPath`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_songs_albumId` ON `songs` (`albumId`)")
            }
        }

        val MIGRATION_9_10 = object : androidx.room.migration.Migration(9, 10) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_song_analytics_playCount` ON `song_analytics` (`playCount`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_song_analytics_lastPlayed` ON `song_analytics` (`lastPlayed`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_playback_events_timestamp` ON `playback_events` (`timestamp`)")
            }
        }
    }
}

