package com.yourname.dhwani.data.repository

import com.yourname.dhwani.data.local.dao.SongAnalyticsDao
import com.yourname.dhwani.data.local.entity.SongAnalyticsEntity
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LocalAnalyticsRepository @Inject constructor(
    private val analyticsDao: SongAnalyticsDao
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

    private suspend fun getOrCreate(mediaStoreId: String): SongAnalyticsEntity {
        return analyticsDao.getAnalyticsForSongSync(mediaStoreId) ?: SongAnalyticsEntity(mediaStoreId = mediaStoreId)
    }
}
