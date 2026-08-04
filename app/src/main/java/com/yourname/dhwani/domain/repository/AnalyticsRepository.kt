package com.yourname.dhwani.domain.repository

import com.yourname.dhwani.data.local.entity.SongAnalyticsEntity
import kotlinx.coroutines.flow.Flow

interface AnalyticsRepository {
    fun getAnalyticsForSong(mediaStoreId: String): Flow<SongAnalyticsEntity?>
    suspend fun incrementPlayCount(mediaStoreId: String)
    suspend fun incrementSkipCount(mediaStoreId: String)
    suspend fun incrementCompletionCount(mediaStoreId: String)
    suspend fun updateListeningTime(mediaStoreId: String, durationMs: Long)
    suspend fun recordPlaybackEvent(songId: String, durationPlayedMs: Long)
    fun getTopTracks(limit: Int): Flow<List<SongAnalyticsEntity>>
    fun getEventsSince(sinceTimestamp: Long): Flow<List<com.yourname.dhwani.data.local.entity.PlaybackEventEntity>>
}
