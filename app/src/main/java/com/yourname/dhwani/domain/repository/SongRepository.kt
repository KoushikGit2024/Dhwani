package com.yourname.dhwani.domain.repository

import androidx.paging.PagingData
import com.yourname.dhwani.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface SongRepository {
    fun getPagedSongs(sortOrder: com.yourname.dhwani.domain.model.SortOrder = com.yourname.dhwani.domain.model.SortOrder.TITLE_ASC): Flow<PagingData<Song>>
    fun getRecentlyAddedSongs(limit: Int): Flow<List<Song>>
    fun getSongsByAlbum(album: String): Flow<List<Song>>
    fun getSongsByArtist(artist: String): Flow<List<Song>>
    fun getAllAlbums(): Flow<List<String>>
    fun getAllArtists(): Flow<List<String>>
    fun getAllFolders(): Flow<List<String>>
    fun getSongsByFolder(folderPath: String): Flow<List<Song>>
    fun searchSongs(query: String): Flow<List<Song>>
    suspend fun getSongById(id: String): Song?
    suspend fun getSongsByIds(ids: List<String>): List<Song>
    suspend fun getRandomSongs(excludeId: String, limit: Int): List<Song>
    suspend fun getAllSongs(): List<Song>
    suspend fun getAllSongsSorted(sortOrder: com.yourname.dhwani.domain.model.SortOrder): List<Song>
    suspend fun getAllShuffled(limit: Int = 500): List<Song>
    suspend fun refreshSongs()
    suspend fun clearAllSongs()
    suspend fun removeSongs(songIds: List<String>)
    suspend fun blacklistSong(songId: String)
    suspend fun unblacklistSong(songId: String)
    suspend fun getBlacklistedSongsDetails(): List<Song>
    suspend fun updateFolderConfig(path: String, status: com.yourname.dhwani.data.local.entity.FolderStatus)
}
