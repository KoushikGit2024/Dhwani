package com.yourname.dhwani.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yourname.dhwani.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSongs(songs: List<SongEntity>)

    @Query("DELETE FROM songs WHERE id IN (:songIds)")
    suspend fun removeSongs(songIds: List<String>)

    @Query("SELECT * FROM songs ORDER BY title ASC")
    fun getPagedSongs(): PagingSource<Int, SongEntity>

    @Query("SELECT * FROM songs ORDER BY dateAdded DESC LIMIT :limit")
    fun getRecentlyAddedSongs(limit: Int): Flow<List<SongEntity>>

    @Query("""
        SELECT * FROM songs 
        WHERE (title LIKE '%' || :query || '%' AND title NOT LIKE 'Unknown%')
           OR (artist LIKE '%' || :query || '%' AND artist NOT LIKE 'Unknown%')
           OR (album LIKE '%' || :query || '%' AND album NOT LIKE 'Unknown%')
        ORDER BY title ASC
    """)
    fun searchSongs(query: String): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE id = :id LIMIT 1")
    suspend fun getSongById(id: String): SongEntity?

    @Query("SELECT * FROM songs ORDER BY title ASC")
    suspend fun getAllSongs(): List<SongEntity>
    
    @Query("SELECT id FROM songs")
    suspend fun getAllSongIds(): List<String>

    @Query("DELETE FROM songs")
    suspend fun deleteAllSongs()
}
