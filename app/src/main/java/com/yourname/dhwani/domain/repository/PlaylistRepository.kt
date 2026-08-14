package com.yourname.dhwani.domain.repository

import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.data.local.dao.PlaylistWithArtworkRow
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getAllPlaylistsWithArtwork(): Flow<List<PlaylistWithArtworkRow>>
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>
    fun searchPlaylists(query: String): Flow<List<PlaylistEntity>>
    suspend fun getPlaylistById(playlistId: Long): PlaylistEntity?
    suspend fun createPlaylist(name: String, description: String = "", mediaStoreIds: List<String> = emptyList()): Long
    suspend fun updatePlaylist(playlistId: Long, name: String, description: String)
    suspend fun deletePlaylist(playlistId: Long)
    suspend fun addSongToPlaylist(playlistId: Long, mediaStoreId: String)
    suspend fun addSongsToPlaylist(playlistId: Long, mediaStoreIds: List<String>)
    suspend fun removeSongFromPlaylist(playlistId: Long, mediaStoreId: String)
    fun getPlaylistSongs(playlistId: Long): Flow<List<String>> // Returns List of mediaStoreIds
    suspend fun getPlaylistSongsSync(playlistId: Long): List<String>
}
