package com.yourname.dhwani.ui.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import com.yourname.dhwani.domain.repository.PlaylistRepository
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SongActionViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
    private val playlistRepository: PlaylistRepository,
    private val queueRepository: QueueRepository,
    private val songRepository: SongRepository
) : ViewModel() {

    fun blacklistSong(songId: String) {
        viewModelScope.launch {
            songRepository.blacklistSong(songId)
        }
    }

    fun unregisterSong(songId: String) {
        viewModelScope.launch {
            songRepository.removeSongs(listOf(songId))
        }
    }

    fun toggleFavorite(songId: String) {
        viewModelScope.launch {
            analyticsRepository.toggleFavorite(songId)
        }
    }

    fun playNext(song: Song) {
        viewModelScope.launch {
            queueRepository.playNext(song)
        }
    }

    fun addToQueue(song: Song) {
        viewModelScope.launch {
            queueRepository.addToQueue(song)
        }
    }

    fun addToPlaylist(playlistId: Long, songId: String) {
        viewModelScope.launch {
            playlistRepository.addSongToPlaylist(playlistId, songId)
        }
    }
    
    fun addSongsToPlaylist(playlistId: Long, songs: List<Song>) {
        viewModelScope.launch {
            songs.forEach { song ->
                playlistRepository.addSongToPlaylist(playlistId, song.id)
            }
        }
    }
    
    fun removeFromPlaylist(playlistId: Long, songId: String) {
        viewModelScope.launch {
            playlistRepository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    private val favoriteFlowCache = mutableMapOf<String, StateFlow<Boolean>>()

    fun checkIsFavorite(songId: String): StateFlow<Boolean> =
        favoriteFlowCache.getOrPut(songId) {
            analyticsRepository.getAnalyticsForSong(songId)
                .map { it?.isFavorite ?: false }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
        }
}
