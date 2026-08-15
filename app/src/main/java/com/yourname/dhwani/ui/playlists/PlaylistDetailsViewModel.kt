package com.yourname.dhwani.ui.playlists

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.PlaylistRepository
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.domain.repository.SongRepository
import com.yourname.dhwani.domain.provider.SmartPlaylistProvider
import com.yourname.dhwani.domain.playback.PlaybackRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortOrder { DEFAULT, NAME, ARTIST }

@HiltViewModel
class PlaylistDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val playlistRepository: PlaylistRepository,
    private val songRepository: SongRepository,
    private val queueRepository: QueueRepository,
    private val playbackRepository: PlaybackRepository,
    private val smartPlaylistProvider: SmartPlaylistProvider
) : ViewModel() {

    private val playlistId: Long = savedStateHandle.get<Long>("playlistId") ?: -1000L

    private val _playlist = MutableStateFlow<PlaylistEntity?>(null)
    val playlist = _playlist.asStateFlow()

    private val _originalSongs = MutableStateFlow<List<Song>>(emptyList())

    private val _sortOrder = MutableStateFlow(SortOrder.DEFAULT)
    val sortOrder = _sortOrder.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val playlistSongs: StateFlow<List<Song>> = combine(_originalSongs, _sortOrder) { songs, order ->
        when (order) {
            SortOrder.DEFAULT -> songs
            SortOrder.NAME -> songs.sortedBy { it.title.lowercase() }
            SortOrder.ARTIST -> songs.sortedBy { it.artist.lowercase() }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isPlaying = playbackRepository.isPlaying
    val currentQueueTitle = queueRepository.currentQueueTitle
    val currentPlayingSongId = kotlinx.coroutines.flow.combine(queueRepository.currentQueue, queueRepository.currentSongIndex) { queue, index ->
        if (index in queue.indices) queue[index].id else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun togglePlayPause() {
        playbackRepository.playPause()
    }

    init {
        if (playlistId < 0L && playlistId > -1000L) {
            // Smart Playlist
            viewModelScope.launch {
                _playlist.value = smartPlaylistProvider.getSmartPlaylist(playlistId)
                smartPlaylistProvider.getSmartPlaylistSongs(playlistId).collect { songs ->
                    _originalSongs.value = songs
                }
            }
        } else if (playlistId != -1000L) {
            viewModelScope.launch {
                val entity = playlistRepository.getPlaylistById(playlistId)
                _playlist.value = entity
            }

            viewModelScope.launch {
                playlistRepository.getPlaylistSongs(playlistId).collect { mediaStoreIds ->
                    val songs = mediaStoreIds.mapNotNull { songRepository.getSongById(it) }
                    _originalSongs.value = songs
                }
            }
        }
    }

    fun playSong(song: Song) {
        val currentQueue = playlistSongs.value
        val startIndex = currentQueue.indexOf(song).takeIf { it >= 0 } ?: 0
        queueRepository.setQueue(currentQueue, startIndex, "playlist_${playlistId}")
    }

    fun playAll() {
        val currentQueue = playlistSongs.value
        if (currentQueue.isNotEmpty()) {
            queueRepository.setQueue(currentQueue, 0, "playlist_${playlistId}")
        }
    }

    fun addToQueue() {
        val currentQueue = playlistSongs.value
        if (currentQueue.isNotEmpty()) {
            queueRepository.addSongsToQueue(currentQueue)
        }
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun removeSong(song: Song) {
        if (playlistId == -1000L || playlistId < 0L) return
        viewModelScope.launch {
            playlistRepository.removeSongFromPlaylist(playlistId, song.id)
            // Local state will update because of the Flow collector in init
        }
    }

    fun updatePlaylistDetails(name: String, description: String) {
        if (playlistId == -1000L || playlistId < 0L) return
        viewModelScope.launch {
            playlistRepository.updatePlaylist(playlistId, name, description)
            // Local state will update because of the Flow collector (Wait, playlist flow doesn't observe Room, we need to manually update or re-fetch)
            _playlist.value = playlistRepository.getPlaylistById(playlistId)
        }
    }

    fun deletePlaylist(onComplete: () -> Unit) {
        if (playlistId == -1000L || playlistId < 0L) return
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlistId)
            onComplete()
        }
    }
}
