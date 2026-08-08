package com.yourname.dhwani.domain.repository

import com.yourname.dhwani.data.local.entity.SongAnalyticsEntity
import kotlinx.coroutines.flow.Flow

interface AnalyticsRepository {
    fun getAnalyticsForSong(mediaStoreId: String): Flow<SongAnalyticsEntity?>
    suspend fun incrementPlayCount(mediaStoreId: String)
    suspend fun incrementSkipCount(mediaStoreId: String)
    suspend fun incrementCompletionCount(mediaStoreId: String)
    suspend fun toggleFavorite(mediaStoreId: String)
    suspend fun updateListeningTime(mediaStoreId: String, durationMs: Long)
    suspend fun recordPlaybackEvent(songId: String, durationPlayedMs: Long)
    
    // Updated Analytics Queries
    fun getTopTracks(limit: Int): Flow<List<SongAnalyticsEntity>>
    fun getMostSkippedTracks(limit: Int): Flow<List<SongAnalyticsEntity>>
    fun getAllSongAnalytics(): Flow<List<SongAnalyticsEntity>>
    
    fun getEventsSince(sinceTimestamp: Long): Flow<List<com.yourname.dhwani.data.local.entity.PlaybackEventEntity>>
    fun getEventsBetween(startTimestamp: Long, endTimestamp: Long): Flow<List<com.yourname.dhwani.data.local.entity.PlaybackEventEntity>>
    fun getTotalListeningTime(): Flow<Long?>
    fun getTotalPlays(): Flow<Int?>
    fun getFavorites(limit: Int): Flow<List<SongAnalyticsEntity>>
    fun getHiddenGems(limit: Int): Flow<List<SongAnalyticsEntity>>
    fun getRecentlyPlayed(limit: Int): Flow<List<SongAnalyticsEntity>>
}