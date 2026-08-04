package com.yourname.dhwani.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.yourname.dhwani.domain.playback.PlaybackRepository
import com.yourname.dhwani.domain.repository.QueueRepository

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val playbackRepository: PlaybackRepository,
    private val queueRepository: QueueRepository
) : ViewModel() {
    private val _isRefreshing = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val pagedSongs: Flow<PagingData<Song>> = songRepository.getPagedSongs().cachedIn(viewModelScope)
    
    val recentlyAdded: StateFlow<List<Song>> = songRepository.getRecentlyAddedSongs(10)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
        
    val playbackState = playbackRepository.playbackState
    val isControllerConnected = playbackRepository.isConnected
    val currentQueue = queueRepository.currentQueue
    val currentSongIndex = queueRepository.currentSongIndex
    val playbackError = playbackRepository.playbackError
    val currentPosition = playbackRepository.currentPosition
    val duration = playbackRepository.duration
    val bufferedPosition = playbackRepository.bufferedPosition
    val isPlaying = playbackRepository.isPlaying
    val playbackSpeed = playbackRepository.playbackSpeed
        
    fun playSong(song: Song) {
        viewModelScope.launch {
            try {
                // For a proper contextual queue, we fetch the surrounding context.
                // In LibraryScreen, the context is the entire library.
                val contextQueue = songRepository.getAllSongs()
                val startIndex = contextQueue.indexOfFirst { it.id == song.id }.takeIf { it >= 0 } ?: 0
                queueRepository.setQueue(contextQueue, startIndex)
            } catch (e: Exception) {
                // Fallback to single song if context fails to load
                queueRepository.setQueue(listOf(song), 0)
            }
        }
    }

    fun scanDeviceForAudio() {
        viewModelScope.launch {
            songRepository.refreshSongs()
        }
    }



    fun blacklistSong(song: Song) {
        viewModelScope.launch {
            songRepository.blacklistSong(song.id)
            refreshLibrary()
        }
    }

    fun refreshLibrary() {
        viewModelScope.launch {
            _isRefreshing.value = true
            songRepository.refreshSongs()
            _isRefreshing.value = false
        }
    }
    
    fun clearLibrary() {
        viewModelScope.launch {
            songRepository.clearAllSongs()
        }
    }

    private val _contextMenuSong = kotlinx.coroutines.flow.MutableStateFlow<Song?>(null)
    val contextMenuSong: StateFlow<Song?> = _contextMenuSong.asStateFlow()

    fun openContextMenu(song: Song) {
        _contextMenuSong.value = song
    }

    fun closeContextMenu() {
        _contextMenuSong.value = null
    }

    fun playNext(song: Song) {
        queueRepository.playNext(song)
    }

    fun addToQueue(song: Song) {
        queueRepository.addToQueue(song)
    }
}
