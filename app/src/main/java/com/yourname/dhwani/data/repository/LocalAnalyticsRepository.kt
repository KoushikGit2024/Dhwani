package com.yourname.dhwani.data.repository

import com.yourname.dhwani.data.local.dao.SongAnalyticsDao
import com.yourname.dhwani.data.local.entity.SongAnalyticsEntity
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

import com.yourname.dhwani.data.local.dao.PlaybackEventDao
import com.yourname.dhwani.data.local.entity.PlaybackEventEntity

class LocalAnalyticsRepository @Inject constructor(
    private val analyticsDao: SongAnalyticsDao,
    private val playbackEventDao: PlaybackEventDao
) : AnalyticsRepository {

    override fun getAnalyticsForSong(mediaStoreId: String): Flow<SongAnalyticsEntity?> {
        return analyticsDao.getAnalyticsForSong(mediaStoreId)
    }

    override suspend fun incrementPlayCount(mediaStoreId: String) {
        val current = getOrCreate(mediaStoreId)
        analyticsDao.insertOrUpdate(current.copy(playCount = current.playCount + 1, lastPlayed = System.currentTimeMillis()))
    }

    override suspend fun incrementSkipCount(mediaStoreId: String) {
        val current = getOrCreate(mediaStoreId)
        analyticsDao.insertOrUpdate(current.copy(skipCount = current.skipCount + 1))
    }

    override suspend fun incrementCompletionCount(mediaStoreId: String) {
        val current = getOrCreate(mediaStoreId)
        analyticsDao.insertOrUpdate(current.copy(completionCount = current.completionCount + 1))
    }

    override suspend fun updateListeningTime(mediaStoreId: String, durationMs: Long) {
        val current = getOrCreate(mediaStoreId)
        analyticsDao.insertOrUpdate(current.copy(totalListeningTime = current.totalListeningTime + durationMs))
    }

    override suspend fun recordPlaybackEvent(songId: String, durationPlayedMs: Long) {
        val event = PlaybackEventEntity(
            songId = songId,
            timestamp = System.currentTimeMillis(),
            durationPlayedMs = durationPlayedMs
        )
        playbackEventDao.insertEvent(event)
        
        // Also update aggregates
        updateListeningTime(songId, durationPlayedMs)
    }

    private suspend fun getOrCreate(mediaStoreId: String): SongAnalyticsEntity {
        return analyticsDao.getAnalyticsForSongSync(mediaStoreId) ?: SongAnalyticsEntity(mediaStoreId = mediaStoreId)
    }

    override fun getTopTracks(limit: Int): Flow<List<SongAnalyticsEntity>> {
        return analyticsDao.getTopTracks(limit)
    }

    override fun getEventsSince(sinceTimestamp: Long): Flow<List<PlaybackEventEntity>> {
        return playbackEventDao.getEventsSince(sinceTimestamp)
    }
}
