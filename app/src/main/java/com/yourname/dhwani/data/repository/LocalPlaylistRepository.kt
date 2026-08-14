package com.yourname.dhwani.data.repository

import com.yourname.dhwani.data.local.dao.PlaylistDao
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.data.local.entity.PlaylistSongCrossRef
import com.yourname.dhwani.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

import com.yourname.dhwani.data.local.dao.PlaylistWithArtworkRow

class LocalPlaylistRepository @Inject constructor(
    private val playlistDao: PlaylistDao
) : PlaylistRepository {

    override fun getAllPlaylistsWithArtwork(): Flow<List<PlaylistWithArtworkRow>> {
        return playlistDao.getAllPlaylistsWithArtwork()
    }

    override fun getAllPlaylists(): Flow<List<PlaylistEntity>> {
        return playlistDao.getAllPlaylists()
    }

    override fun searchPlaylists(query: String): Flow<List<PlaylistEntity>> {
        return playlistDao.searchPlaylists(query)
    }

    override suspend fun getPlaylistById(playlistId: Long): PlaylistEntity? {
        return playlistDao.getPlaylist(playlistId)
    }

    override suspend fun createPlaylist(name: String, description: String, mediaStoreIds: List<String>): Long {
        val entity = PlaylistEntity(
            name = name,
            description = description,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val id = playlistDao.insertPlaylist(entity)
        if (mediaStoreIds.isNotEmpty()) {
            addSongsToPlaylist(id, mediaStoreIds)
        }
        return id
    }

    override suspend fun updatePlaylist(playlistId: Long, name: String, description: String) {
        val playlist = playlistDao.getPlaylist(playlistId)
        if (playlist != null) {
            playlistDao.updatePlaylist(playlist.copy(
                name = name, 
                description = description, 
                updatedAt = System.currentTimeMillis()
            ))
        }
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        val playlist = playlistDao.getPlaylist(playlistId)
        if (playlist != null) {
            playlistDao.deletePlaylist(playlist)
        }
    }

    override suspend fun addSongToPlaylist(playlistId: Long, mediaStoreId: String) {
        val maxPos = playlistDao.getMaxPosition(playlistId) ?: -1
        val crossRef = PlaylistSongCrossRef(
            playlistId = playlistId,
            mediaStoreId = mediaStoreId,
            position = maxPos + 1,
            addedAt = System.currentTimeMillis()
        )
        playlistDao.insertPlaylistSong(crossRef)
        touchPlaylist(playlistId)
    }

    override suspend fun addSongsToPlaylist(playlistId: Long, mediaStoreIds: List<String>) {
        if (mediaStoreIds.isEmpty()) return
        var maxPos = playlistDao.getMaxPosition(playlistId) ?: -1
        val time = System.currentTimeMillis()
        val crossRefs = mediaStoreIds.map { mediaStoreId ->
            maxPos++
            PlaylistSongCrossRef(
                playlistId = playlistId,
                mediaStoreId = mediaStoreId,
                position = maxPos,
                addedAt = time
            )
        }
        playlistDao.insertPlaylistSongs(crossRefs)
        touchPlaylist(playlistId)
    }

    override suspend fun removeSongFromPlaylist(playlistId: Long, mediaStoreId: String) {
        val crossRef = playlistDao.getPlaylistSongCrossRef(playlistId, mediaStoreId)
        if (crossRef != null) {
            playlistDao.deletePlaylistSong(crossRef)
            touchPlaylist(playlistId)
        }
    }
    
    private suspend fun touchPlaylist(playlistId: Long) {
        val playlist = playlistDao.getPlaylist(playlistId)
        if (playlist != null) {
            playlistDao.updatePlaylist(playlist.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    override fun getPlaylistSongs(playlistId: Long): Flow<List<String>> {
        return playlistDao.getPlaylistSongs(playlistId).map { list -> list.map { it.mediaStoreId } }
    }

    override suspend fun getPlaylistSongsSync(playlistId: Long): List<String> {
        return playlistDao.getPlaylistSongsSync(playlistId).map { it.mediaStoreId }
    }
}
