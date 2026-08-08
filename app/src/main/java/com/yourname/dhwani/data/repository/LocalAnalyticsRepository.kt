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
        val newPlayCount = current.playCount + 1
        val newScore = calculateScore(newPlayCount, current.skipCount, current.completionCount)
        analyticsDao.insertOrUpdate(current.copy(
            playCount = newPlayCount, 
            lastPlayed = System.currentTimeMillis(),
            favoriteScore = newScore
        ))
    }

    override suspend fun incrementSkipCount(mediaStoreId: String) {
        val current = getOrCreate(mediaStoreId)
        val newSkipCount = current.skipCount + 1
        val newScore = calculateScore(current.playCount, newSkipCount, current.completionCount)
        analyticsDao.insertOrUpdate(current.copy(
            skipCount = newSkipCount,
            favoriteScore = newScore
        ))
    }

    override suspend fun toggleFavorite(mediaStoreId: String) {
        val current = getOrCreate(mediaStoreId)
        analyticsDao.insertOrUpdate(current.copy(
            isFavorite = !current.isFavorite
        ))
    }

    override suspend fun incrementCompletionCount(mediaStoreId: String) {
        val current = getOrCreate(mediaStoreId)
        val newCompletionCount = current.completionCount + 1
        val newScore = calculateScore(current.playCount, current.skipCount, newCompletionCount)
        val newAverageCompletion = (current.averageCompletion * current.playCount + 1f) / (current.playCount + 1).coerceAtLeast(1)
        analyticsDao.insertOrUpdate(current.copy(
            completionCount = newCompletionCount,
            favoriteScore = newScore,
            averageCompletion = newAverageCompletion
        ))
    }

    override suspend fun updateListeningTime(mediaStoreId: String, durationMs: Long) {
        val current = getOrCreate(mediaStoreId)
        val longest = maxOf(current.longestSession, durationMs)
        val shortest = if (current.shortestSession == 0L) durationMs else minOf(current.shortestSession, durationMs)
        val firstPlayed = if (current.firstPlayed == 0L) System.currentTimeMillis() else current.firstPlayed
        
        analyticsDao.insertOrUpdate(current.copy(
            totalListeningTime = current.totalListeningTime + durationMs,
            longestSession = longest,
            shortestSession = shortest,
            firstPlayed = firstPlayed
        ))
    }

    private fun calculateScore(plays: Int, skips: Int, completions: Int): Float {
        return (plays * 1.0f) + (completions * 1.5f) - (skips * 0.5f)
    }

    override suspend fun recordPlaybackEvent(songId: String, durationPlayedMs: Long) {
        val event = PlaybackEventEntity(
            songId = songId,
            timestamp = System.currentTimeMillis(),
            durationPlayedMs = durationPlayedMs
        )
        playbackEventDao.insertEvent(event)
    }

    private suspend fun getOrCreate(mediaStoreId: String): SongAnalyticsEntity {
        return analyticsDao.getAnalyticsForSongSync(mediaStoreId) ?: SongAnalyticsEntity(mediaStoreId = mediaStoreId)
    }

    override fun getTopTracks(limit: Int): Flow<List<SongAnalyticsEntity>> {
        return analyticsDao.getTopTracks(limit)
    }

    override fun getMostSkippedTracks(limit: Int): Flow<List<SongAnalyticsEntity>> {
        return analyticsDao.getMostSkippedTracks(limit)
    }

    override fun getAllSongAnalytics(): Flow<List<SongAnalyticsEntity>> {
        return analyticsDao.getAllSongAnalytics()
    }

    override fun getEventsSince(sinceTimestamp: Long): Flow<List<PlaybackEventEntity>> {
        return playbackEventDao.getEventsSince(sinceTimestamp)
    }

    override fun getEventsBetween(startTimestamp: Long, endTimestamp: Long): Flow<List<PlaybackEventEntity>> {
        return playbackEventDao.getEventsBetween(startTimestamp, endTimestamp)
    }

    override fun getTotalListeningTime(): Flow<Long?> {
        return playbackEventDao.getTotalListeningTime()
    }

    override fun getTotalPlays(): Flow<Int?> {
        return analyticsDao.getTotalPlays()
    }

    override fun getFavorites(limit: Int): Flow<List<SongAnalyticsEntity>> {
        return analyticsDao.getFavorites(limit)
    }

    override fun getHiddenGems(limit: Int): Flow<List<SongAnalyticsEntity>> {
        return analyticsDao.getHiddenGems(limit)
    }

    override fun getRecentlyPlayed(limit: Int): Flow<List<SongAnalyticsEntity>> {
        return analyticsDao.getRecentlyPlayed(limit)
    }
}
