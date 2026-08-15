package com.yourname.dhwani.ui.artist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.yourname.dhwani.domain.playback.PlaybackRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ArtistDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val songRepository: SongRepository,
    private val queueRepository: QueueRepository,
    private val playbackRepository: PlaybackRepository
) : ViewModel() {

    val artistName: String = java.net.URLDecoder.decode(savedStateHandle.get<String>("artistName") ?: "", java.nio.charset.StandardCharsets.UTF_8.name()).takeIf { it.isNotBlank() } ?: "Unknown Artist"

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs = _songs.asStateFlow()

    private val _dominantColor = MutableStateFlow<androidx.compose.ui.graphics.Color?>(null)
    val dominantColor = _dominantColor.asStateFlow()

    init {
        viewModelScope.launch {
            songRepository.getSongsByArtist(artistName).collect { songsList ->
                _songs.value = songsList
            }
        }
    }

    val isPlaying = playbackRepository.isPlaying
    val currentQueueTitle = queueRepository.currentQueueTitle
    val currentPlayingSongId = kotlinx.coroutines.flow.combine(queueRepository.currentQueue, queueRepository.currentSongIndex) { queue, index ->
        if (index in queue.indices) queue[index].id else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun togglePlayPause() {
        playbackRepository.playPause()
    }

    fun playSong(song: Song) {
        val currentQueue = _songs.value
        val startIndex = currentQueue.indexOf(song).takeIf { it >= 0 } ?: 0
        viewModelScope.launch {
            queueRepository.setQueue(currentQueue, startIndex, "artist_${artistName}")
        }
    }

    fun playAll() {
        val currentQueue = _songs.value
        if (currentQueue.isNotEmpty()) {
            viewModelScope.launch {
                queueRepository.setQueue(currentQueue, 0, "artist_${artistName}")
            }
        }
    }

    fun shuffleArtist() {
        val currentQueue = _songs.value
        if (currentQueue.isNotEmpty()) {
            viewModelScope.launch {
                val shuffled = currentQueue.shuffled()
                queueRepository.setQueue(shuffled, 0, "artist_${artistName}")
            }
        }
    }

    fun setDominantColor(color: androidx.compose.ui.graphics.Color) {
        _dominantColor.value = color
    }

    fun addArtistToQueue() {
        val currentQueue = _songs.value
        if (currentQueue.isNotEmpty()) {
            queueRepository.addSongsToQueue(currentQueue)
        }
    }
}
