package com.yourname.dhwani.ui.playlists

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.domain.playback.PlaybackRepository
import com.yourname.dhwani.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SmartPlaylistType {
    TOP_TRACKS,
    RECENTLY_PLAYED,
    FAVORITES,
    HIDDEN_GEMS,
    RECENTLY_ADDED
}

@HiltViewModel
class SmartPlaylistViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val songRepository: SongRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val queueRepository: QueueRepository,
    private val playbackRepository: PlaybackRepository
) : ViewModel() {

    private val typeString: String = checkNotNull(savedStateHandle["type"])
    val type: SmartPlaylistType = try {
        SmartPlaylistType.valueOf(typeString.uppercase())
    } catch (e: Exception) {
        SmartPlaylistType.TOP_TRACKS
    }

    val title: String = when (type) {
        SmartPlaylistType.TOP_TRACKS -> "Most Played"
        SmartPlaylistType.RECENTLY_PLAYED -> "Recently Played"
        SmartPlaylistType.FAVORITES -> "Favorites"
        SmartPlaylistType.HIDDEN_GEMS -> "Hidden Gems"
        SmartPlaylistType.RECENTLY_ADDED -> "Recently Added"
    }

    val description: String = when (type) {
        SmartPlaylistType.TOP_TRACKS -> "Your all-time most played tracks."
        SmartPlaylistType.RECENTLY_PLAYED -> "Tracks you've listened to recently."
        SmartPlaylistType.FAVORITES -> "Your highest rated tracks."
        SmartPlaylistType.HIDDEN_GEMS -> "Tracks you always finish but rarely play."
        SmartPlaylistType.RECENTLY_ADDED -> "The newest additions to your library."
    }

    private val allSongsFlow = flow {
        emit(songRepository.getAllSongs())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val songs: StateFlow<List<Song>> = allSongsFlow.flatMapLatest { allSongs ->
        if (allSongs.isEmpty()) return@flatMapLatest flowOf(emptyList())

        when (type) {
            SmartPlaylistType.RECENTLY_ADDED -> songRepository.getRecentlyAddedSongs(50)
            SmartPlaylistType.TOP_TRACKS -> analyticsRepository.getTopTracks(50).map { entities ->
                entities.mapNotNull { e -> allSongs.find { it.id == e.mediaStoreId } }
            }
            SmartPlaylistType.RECENTLY_PLAYED -> analyticsRepository.getRecentlyPlayed(50).map { entities ->
                entities.mapNotNull { e -> allSongs.find { it.id == e.mediaStoreId } }
            }
            SmartPlaylistType.FAVORITES -> analyticsRepository.getFavorites(50).map { entities ->
                entities.mapNotNull { e -> allSongs.find { it.id == e.mediaStoreId } }
            }
            SmartPlaylistType.HIDDEN_GEMS -> analyticsRepository.getHiddenGems(50).map { entities ->
                entities.mapNotNull { e -> allSongs.find { it.id == e.mediaStoreId } }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val isPlaying = playbackRepository.isPlaying
    val currentQueueTitle = queueRepository.currentQueueTitle
    val currentPlayingSongId = kotlinx.coroutines.flow.combine(queueRepository.currentQueue, queueRepository.currentSongIndex) { queue, index ->
        if (index in queue.indices) queue[index].id else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun togglePlayPause() {
        playbackRepository.playPause()
    }

    fun playPlaylist() {
        val currentSongs = songs.value
        if (currentSongs.isNotEmpty()) {
            viewModelScope.launch {
                queueRepository.setQueue(currentSongs, 0, "smart_playlist_${type.name}")
            }
        }
    }

    fun shuffleAll() {
        val currentSongs = songs.value
        if (currentSongs.isNotEmpty()) {
            viewModelScope.launch {
                val shuffled = currentSongs.shuffled()
                queueRepository.setQueue(shuffled, 0, "smart_playlist_${type.name}")
            }
        }
    }

    fun playSong(song: Song) {
        val currentSongs = songs.value
        if (currentSongs.isNotEmpty()) {
            val index = currentSongs.indexOfFirst { it.id == song.id }.takeIf { it >= 0 } ?: 0
            viewModelScope.launch {
                queueRepository.setQueue(currentSongs, index, "smart_playlist_${type.name}")
            }
        }
    }
}
