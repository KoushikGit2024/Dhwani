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
    fun getPagedSongsByTitleAsc(): PagingSource<Int, SongEntity>

    @Query("SELECT * FROM songs ORDER BY title DESC")
    fun getPagedSongsByTitleDesc(): PagingSource<Int, SongEntity>

    @Query("SELECT * FROM songs ORDER BY artist ASC")
    fun getPagedSongsByArtist(): PagingSource<Int, SongEntity>

    @Query("SELECT * FROM songs ORDER BY album ASC")
    fun getPagedSongsByAlbum(): PagingSource<Int, SongEntity>

    @Query("SELECT * FROM songs ORDER BY dateAdded DESC")
    fun getPagedSongsByDateAdded(): PagingSource<Int, SongEntity>

    @Query("SELECT * FROM songs ORDER BY duration DESC")
    fun getPagedSongsByDuration(): PagingSource<Int, SongEntity>

    @Query("SELECT * FROM songs ORDER BY size DESC")
    fun getPagedSongsByFileSize(): PagingSource<Int, SongEntity>

    @Query("SELECT * FROM songs ORDER BY dateAdded DESC LIMIT :limit")
    fun getRecentlyAddedSongs(limit: Int): Flow<List<SongEntity>>

    @Query("SELECT DISTINCT album FROM songs WHERE album IS NOT NULL AND album != 'Unknown' ORDER BY album ASC")
    fun getAllAlbums(): Flow<List<String>>

    @Query("SELECT DISTINCT artist FROM songs WHERE artist IS NOT NULL AND artist != 'Unknown' ORDER BY artist ASC")
    fun getAllArtists(): Flow<List<String>>

    @Query("SELECT DISTINCT folderPath FROM songs WHERE folderPath IS NOT NULL AND folderPath != '' ORDER BY folderPath ASC")
    fun getAllFolders(): Flow<List<String>>

    @Query("SELECT * FROM songs WHERE album = :album ORDER BY trackNumber ASC, title ASC")
    fun getSongsByAlbum(album: String): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE artist = :artist ORDER BY album ASC, trackNumber ASC, title ASC")
    fun getSongsByArtist(artist: String): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE folderPath = :folderPath ORDER BY title ASC")
    fun getSongsByFolder(folderPath: String): Flow<List<SongEntity>>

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
