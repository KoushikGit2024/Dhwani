package com.yourname.dhwani.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.SongRepository
import com.yourname.dhwani.domain.playback.PlaybackRepository
import com.yourname.dhwani.domain.repository.QueueRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.yourname.dhwani.domain.repository.AnalyticsRepository
import com.yourname.dhwani.domain.repository.PlaylistRepository
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val playbackRepository: PlaybackRepository,
    private val queueRepository: QueueRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    val recentlyAdded: StateFlow<List<Song>> = songRepository.getRecentlyAddedSongs(20)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    val topTracks: StateFlow<List<Song>> = analyticsRepository.getTopTracks(10)
        .map { entities -> 
            entities.mapNotNull { songRepository.getSongById(it.mediaStoreId) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    val customPlaylists: StateFlow<List<PlaylistEntity>> = playlistRepository.getAllPlaylists()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    val currentQueue = queueRepository.currentQueue
    val currentSongIndex = queueRepository.currentSongIndex

    fun playSong(song: Song) {
        viewModelScope.launch {
            try {
                // If it's played from Home, we treat it as a single song and auto-generate a queue
                val allSongs = songRepository.getAllSongs()
                val suggestions = allSongs.shuffled().take(20).toMutableList()
                
                // Ensure the clicked song is the first one
                suggestions.removeAll { it.id == song.id }
                suggestions.add(0, song)
                
                queueRepository.setQueue(suggestions, 0)
            } catch (e: Exception) {
                // Fallback to single song
                queueRepository.setQueue(listOf(song), 0)
            }
        }
    }

    fun shuffleAll() {
        viewModelScope.launch {
            try {
                val allSongs = songRepository.getAllSongs()
                if (allSongs.isNotEmpty()) {
                    val shuffled = allSongs.shuffled()
                    queueRepository.setQueue(shuffled, 0)
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
