package com.yourname.dhwani.ui.playlists

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.PlaylistRepository
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val playlistRepository: PlaylistRepository,
    private val songRepository: SongRepository,
    private val queueRepository: QueueRepository
) : ViewModel() {

    private val playlistId: Long = savedStateHandle.get<Long>("playlistId") ?: -1L

    private val _playlist = MutableStateFlow<PlaylistEntity?>(null)
    val playlist = _playlist.asStateFlow()

    private val _playlistSongs = MutableStateFlow<List<Song>>(emptyList())
    val playlistSongs = _playlistSongs.asStateFlow()

    init {
        if (playlistId != -1L) {
            viewModelScope.launch {
                val entity = playlistRepository.getPlaylistById(playlistId)
                _playlist.value = entity
            }

            viewModelScope.launch {
                playlistRepository.getPlaylistSongs(playlistId).collect { mediaStoreIds ->
                    val songs = mediaStoreIds.mapNotNull { songRepository.getSongById(it) }
                    _playlistSongs.value = songs
                }
            }
        }
    }

    fun playSong(song: Song) {
        val currentQueue = _playlistSongs.value
        val startIndex = currentQueue.indexOf(song).takeIf { it >= 0 } ?: 0
        queueRepository.setQueue(currentQueue, startIndex)
    }
}
