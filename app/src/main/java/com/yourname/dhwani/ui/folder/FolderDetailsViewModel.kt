package com.yourname.dhwani.ui.folder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.playback.PlaybackRepository
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.domain.repository.SongRepository

import dagger.hilt.android.lifecycle.HiltViewModel

import javax.inject.Inject

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class FolderDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val songRepository: SongRepository,
    private val queueRepository: QueueRepository,
    private val playbackRepository: PlaybackRepository
) : ViewModel() {

    val folderPath: String = java.net.URLDecoder.decode(savedStateHandle.get<String>("folderPath") ?: "", java.nio.charset.StandardCharsets.UTF_8.name())

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs = _songs.asStateFlow()

    init {
        viewModelScope.launch {
            if (folderPath.isNotBlank()) {
                songRepository.getSongsByFolder(folderPath).collect { fetchedSongs ->
                    _songs.value = fetchedSongs
                }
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
        val currentSongs = _songs.value
        val startIndex = currentSongs.indexOf(song).takeIf { it >= 0 } ?: 0
        if (currentSongs.isNotEmpty()) {
            viewModelScope.launch {
                queueRepository.setQueue(currentSongs, startIndex, "folder_${folderPath}")
            }
        }
    }

    fun shuffleFolder() {
        val currentSongs = _songs.value
        if (currentSongs.isNotEmpty()) {
            viewModelScope.launch {
                val shuffled = currentSongs.shuffled()
                queueRepository.setQueue(shuffled, 0, "folder_${folderPath}")
            }
        }
    }
}
