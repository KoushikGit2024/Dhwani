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
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import com.yourname.dhwani.domain.playback.PlaybackRepository

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val playbackRepository: PlaybackRepository
) : ViewModel() {

    val pagedSongs: Flow<PagingData<Song>> = songRepository.getPagedSongs().cachedIn(viewModelScope)
    
    val recentlyAdded: StateFlow<List<Song>> = songRepository.getRecentlyAddedSongs(10)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
        
    val playbackState = playbackRepository.playbackState
    val isControllerConnected = playbackRepository.isConnected
    val currentQueue = playbackRepository.currentQueue
    val currentSongIndex = playbackRepository.currentSongIndex
    val playbackError = playbackRepository.playbackError
    val currentPosition = playbackRepository.currentPosition
        
    fun playSong(song: Song) {
        // Create a queue with just this song for now
        playbackRepository.playQueue(listOf(song), 0)
    }
}
