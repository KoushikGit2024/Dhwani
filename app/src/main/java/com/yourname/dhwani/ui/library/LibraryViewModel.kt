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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.yourname.dhwani.domain.playback.PlaybackRepository
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.domain.repository.PlaylistRepository

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val playbackRepository: PlaybackRepository,
    private val queueRepository: QueueRepository,
    private val playlistRepository: PlaylistRepository
) : ViewModel() {
    private val _isRefreshing = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _sortOrder = kotlinx.coroutines.flow.MutableStateFlow(com.yourname.dhwani.domain.model.SortOrder.TITLE_ASC)
    val sortOrder: StateFlow<com.yourname.dhwani.domain.model.SortOrder> = _sortOrder.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val pagedSongs: Flow<PagingData<Song>> = _sortOrder
        .flatMapLatest { order ->
            songRepository.getPagedSongs(order)
        }
        .cachedIn(viewModelScope)
    
    val recentlyAdded: StateFlow<List<Song>> = songRepository.getRecentlyAddedSongs(10)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
        
    val allPlaylists = playlistRepository.getAllPlaylists()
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
    val currentQueueTitle = queueRepository.currentQueueTitle
    val currentPlayingSongId = kotlinx.coroutines.flow.combine(queueRepository.currentQueue, queueRepository.currentSongIndex) { queue, index ->
        if (index in queue.indices) queue[index].id else null
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)
        
    fun playSong(song: Song) {
        viewModelScope.launch {
            try {
                // For a proper contextual queue, we fetch the surrounding context.
                // In LibraryScreen, the context is the entire library.
                val contextQueue = songRepository.getAllSongs()
                val startIndex = contextQueue.indexOfFirst { it.id == song.id }.takeIf { it >= 0 } ?: 0
                queueRepository.setQueue(contextQueue, startIndex, "library")
            } catch (e: Exception) {
                // Fallback to single song if context fails to load
                queueRepository.setQueue(listOf(song), 0, "library")
            }
        }
    }

    fun shuffleAll() {
        viewModelScope.launch {
            try {
                val contextQueue = songRepository.getAllSongs().shuffled()
                if (contextQueue.isNotEmpty()) {
                    queueRepository.setQueue(contextQueue, 0, "library")
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun setSortOrder(order: com.yourname.dhwani.domain.model.SortOrder) {
        _sortOrder.value = order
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

    fun addSongsToPlaylist(playlistId: Long, songs: List<Song>) {
        viewModelScope.launch {
            songs.forEach { song ->
                playlistRepository.addSongToPlaylist(playlistId, song.id)
            }
        }
    }

    fun createPlaylist(name: String, description: String = "", mediaStoreIds: List<String> = emptyList()) {
        viewModelScope.launch {
            playlistRepository.createPlaylist(name, description, mediaStoreIds)
        }
    }

    fun playPlaylist(playlistId: Long) {
        viewModelScope.launch {
            try {
                val mediaStoreIds = playlistRepository.getPlaylistSongs(playlistId).first()
                if (mediaStoreIds.isNotEmpty()) {
                    val songMap = songRepository.getSongsByIds(mediaStoreIds).associateBy { it.id }
                    val songs = mediaStoreIds.mapNotNull { songMap[it] }
                    if (songs.isNotEmpty()) {
                        queueRepository.setQueue(songs, 0, "library_playlist_${playlistId}")
                    }
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun playAlbum(albumName: String) {
        viewModelScope.launch {
            try {
                val songs = songRepository.getSongsByAlbum(albumName).first()
                if (songs.isNotEmpty()) {
                    queueRepository.setQueue(songs, 0, "library_album_${albumName}")
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun playArtist(artistName: String) {
        viewModelScope.launch {
            try {
                val songs = songRepository.getSongsByArtist(artistName).first()
                if (songs.isNotEmpty()) {
                    queueRepository.setQueue(songs, 0, "library_artist_${artistName}")
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
