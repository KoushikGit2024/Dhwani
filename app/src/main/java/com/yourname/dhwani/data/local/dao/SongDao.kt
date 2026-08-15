package com.yourname.dhwani.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yourname.dhwani.data.local.entity.SongEntity
import com.yourname.dhwani.data.local.entity.SongFtsEntity
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSongsInternal(songs: List<SongEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSongsFts(songs: List<SongFtsEntity>)

    @Transaction
    suspend fun insertSongs(songs: List<SongEntity>) {
        insertSongsInternal(songs)
        insertSongsFts(songs.map { SongFtsEntity(it.id, it.title, it.artist, it.album) })
    }

    @Query("DELETE FROM songs WHERE id IN (:songIds)")
    suspend fun removeSongsInternal(songIds: List<String>)

    @Query("DELETE FROM songs_fts WHERE songId IN (:songIds)")
    suspend fun removeSongsFts(songIds: List<String>)

    @Transaction
    suspend fun removeSongs(songIds: List<String>) {
        removeSongsInternal(songIds)
        removeSongsFts(songIds)
    }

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
        SELECT songs.* FROM songs 
        JOIN songs_fts ON songs.id = songs_fts.songId
        WHERE songs_fts MATCH :query
        ORDER BY songs.title ASC
    """)
    fun searchSongs(query: String): Flow<List<SongEntity>>
    
    @Query("""
        SELECT songs.* FROM songs 
        JOIN songs_fts ON songs.id = songs_fts.songId
        WHERE songs_fts MATCH :query
        ORDER BY songs.title ASC
    """)
    suspend fun searchSongsSync(query: String): List<SongEntity>

    @Query("SELECT * FROM songs WHERE id = :id LIMIT 1")
    suspend fun getSongById(id: String): SongEntity?

    @Query("SELECT * FROM songs ORDER BY title ASC")
    suspend fun getAllSongs(): List<SongEntity>

    @Query("SELECT * FROM songs ORDER BY title ASC")
    suspend fun getAllSongsByTitleAsc(): List<SongEntity>

    @Query("SELECT * FROM songs ORDER BY title DESC")
    suspend fun getAllSongsByTitleDesc(): List<SongEntity>

    @Query("SELECT * FROM songs ORDER BY artist ASC, title ASC")
    suspend fun getAllSongsByArtist(): List<SongEntity>

    @Query("SELECT * FROM songs ORDER BY album ASC, trackNumber ASC")
    suspend fun getAllSongsByAlbum(): List<SongEntity>

    @Query("SELECT * FROM songs ORDER BY dateAdded DESC")
    suspend fun getAllSongsByDateAdded(): List<SongEntity>

    @Query("SELECT * FROM songs ORDER BY RANDOM() LIMIT :limit")
    suspend fun getAllShuffled(limit: Int = 500): List<SongEntity>
    
    @Query("SELECT id FROM songs")
    suspend fun getAllSongIds(): List<String>

    @Query("DELETE FROM songs")
    suspend fun deleteAllSongsInternal()
    
    @Query("DELETE FROM songs_fts")
    suspend fun deleteAllSongsFts()
    
    @Transaction
    suspend fun deleteAllSongs() {
        deleteAllSongsInternal()
        deleteAllSongsFts()
    }

    @Query("SELECT * FROM songs WHERE id IN (:ids)")
    suspend fun getSongsByIds(ids: List<String>): List<SongEntity>

    @Query("SELECT * FROM songs WHERE id != :excludeId ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomSongs(excludeId: String, limit: Int): List<SongEntity>
}
