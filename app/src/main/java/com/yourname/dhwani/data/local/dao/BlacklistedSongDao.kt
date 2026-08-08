package com.yourname.dhwani.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yourname.dhwani.data.local.entity.BlacklistedSongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlacklistedSongDao {
    @Query("SELECT songId FROM blacklisted_songs")
    fun getAllBlacklistedSongIds(): Flow<List<String>>

    @Query("SELECT songId FROM blacklisted_songs")
    suspend fun getBlacklistedSongIdsSync(): List<String>

    @Query("SELECT * FROM blacklisted_songs WHERE songId = :songId")
    suspend fun getBlacklistedSongSync(songId: String): BlacklistedSongEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun blacklistSong(song: BlacklistedSongEntity)

    @Query("DELETE FROM blacklisted_songs WHERE songId = :songId")
    suspend fun unblacklistSong(songId: String)
}
