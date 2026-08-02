package com.yourname.dhwani.data.repository

import com.yourname.dhwani.data.local.dao.PlaylistDao
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.data.local.entity.PlaylistSongCrossRef
import com.yourname.dhwani.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LocalPlaylistRepository @Inject constructor(
    private val playlistDao: PlaylistDao
) : PlaylistRepository {

    override fun getAllPlaylists(): Flow<List<PlaylistEntity>> {
        return playlistDao.getAllPlaylists()
    }

    override suspend fun getPlaylistById(playlistId: Long): PlaylistEntity? {
        return playlistDao.getPlaylist(playlistId)
    }

    override suspend fun createPlaylist(name: String, description: String): Long {
        val entity = PlaylistEntity(
            name = name,
            description = description,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        return playlistDao.insertPlaylist(entity)
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        val playlist = playlistDao.getPlaylist(playlistId)
        if (playlist != null) {
            playlistDao.deletePlaylist(playlist)
        }
    }

    override suspend fun addSongToPlaylist(playlistId: Long, mediaStoreId: String) {
        // Need to know position, usually append to end. 
        // For simplicity right now we'll put position 0, or we can fetch max position.
        val crossRef = PlaylistSongCrossRef(
            playlistId = playlistId,
            mediaStoreId = mediaStoreId,
            position = System.currentTimeMillis().toInt(), // Temporary simplistic positioning
            addedAt = System.currentTimeMillis()
        )
        playlistDao.insertPlaylistSong(crossRef)
    }

    override suspend fun removeSongFromPlaylist(playlistId: Long, mediaStoreId: String) {
        val crossRef = playlistDao.getPlaylistSongCrossRef(playlistId, mediaStoreId)
        if (crossRef != null) {
            playlistDao.deletePlaylistSong(crossRef)
        }
    }
}
