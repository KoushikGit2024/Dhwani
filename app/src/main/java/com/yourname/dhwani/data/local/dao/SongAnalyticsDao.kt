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
    suspend fun insertSession(entity: SongAnalyticsEntity)

    @Query(
        """
        SELECT SUM(durationListenedMs)
        FROM song_analytics
        WHERE startTimestamp BETWEEN :start AND :end
        """
    )
    fun totalListeningTimeBetween(start: Long, end: Long): Flow<Long?>

    @Query(
        """
        SELECT songId, title, artist, SUM(durationListenedMs) AS totalDuration
        FROM song_analytics
        GROUP BY songId
        ORDER BY totalDuration DESC
        LIMIT :limit
        """
    )
    fun mostPlayedSongs(limit: Int): Flow<List<MostPlayedProjection>>

    @Query(
        """
        SELECT DATE(startTimestamp/1000,'unixepoch','localtime') AS day,
               SUM(durationListenedMs) AS totalDuration
        FROM song_analytics
        WHERE startTimestamp BETWEEN :start AND :end
        GROUP BY day
        ORDER BY day
        """
    )
    fun dailyTotalsBetween(start: Long, end: Long): Flow<List<DailyTotalProjection>>

    data class MostPlayedProjection(
        val songId: Long,
        val title: String,
        val artist: String,
        val totalDuration: Long
    )

    data class DailyTotalProjection(
        val day: String,
        val totalDuration: Long
    )
}

