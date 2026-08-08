package com.yourname.dhwani.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yourname.dhwani.data.local.entity.PlaybackEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaybackEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: PlaybackEventEntity)

    @Query("SELECT * FROM playback_events WHERE songId = :songId ORDER BY timestamp DESC")
    fun getEventsForSong(songId: String): Flow<List<PlaybackEventEntity>>

    @Query("SELECT * FROM playback_events ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentEvents(limit: Int): Flow<List<PlaybackEventEntity>>

    @Query("SELECT SUM(durationPlayedMs) FROM playback_events")
    fun getTotalListeningTime(): Flow<Long?>

    @Query("SELECT * FROM playback_events WHERE timestamp >= :sinceTimestamp")
    fun getEventsSince(sinceTimestamp: Long): Flow<List<PlaybackEventEntity>>

    @Query("SELECT * FROM playback_events WHERE timestamp >= :startTimestamp AND timestamp < :endTimestamp")
    fun getEventsBetween(startTimestamp: Long, endTimestamp: Long): Flow<List<PlaybackEventEntity>>
}
