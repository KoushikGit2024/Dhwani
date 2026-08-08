package com.yourname.dhwani.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yourname.dhwani.data.local.entity.SongAnalyticsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SongAnalyticsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entity: SongAnalyticsEntity)

    @Query("SELECT * FROM song_analytics WHERE mediaStoreId = :mediaStoreId LIMIT 1")
    fun getAnalyticsForSong(mediaStoreId: String): Flow<SongAnalyticsEntity?>

    @Query("SELECT * FROM song_analytics WHERE mediaStoreId = :mediaStoreId LIMIT 1")
    suspend fun getAnalyticsForSongSync(mediaStoreId: String): SongAnalyticsEntity?

    @Query("SELECT * FROM song_analytics ORDER BY playCount DESC LIMIT :limit")
    fun getTopTracks(limit: Int): Flow<List<SongAnalyticsEntity>>

    @Query("SELECT * FROM song_analytics ORDER BY skipCount DESC LIMIT :limit")
    fun getMostSkippedTracks(limit: Int): Flow<List<SongAnalyticsEntity>>

    @Query("SELECT * FROM song_analytics")
    fun getAllSongAnalytics(): Flow<List<SongAnalyticsEntity>>

    @Query("SELECT SUM(playCount) FROM song_analytics")
    fun getTotalPlays(): Flow<Int?>

    @Query("SELECT * FROM song_analytics WHERE isFavorite = 1 ORDER BY lastPlayed DESC LIMIT :limit")
    fun getFavorites(limit: Int): Flow<List<SongAnalyticsEntity>>

    @Query("SELECT * FROM song_analytics WHERE playCount > 0 ORDER BY averageCompletion DESC, playCount ASC LIMIT :limit")
    fun getHiddenGems(limit: Int): Flow<List<SongAnalyticsEntity>>

    @Query("SELECT * FROM song_analytics ORDER BY lastPlayed DESC LIMIT :limit")
    fun getRecentlyPlayed(limit: Int): Flow<List<SongAnalyticsEntity>>
}