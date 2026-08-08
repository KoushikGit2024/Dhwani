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
import androidx.datastore.core.DataStore
import com.yourname.dhwani.prefs.UserPreferences

import com.yourname.dhwani.domain.repository.AnalyticsRepository
import com.yourname.dhwani.domain.repository.PlaylistRepository
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.yourname.dhwani.domain.provider.SmartPlaylistProvider
import com.yourname.dhwani.ui.playlists.PlaylistUiModel
import com.yourname.dhwani.domain.model.Playlist
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

sealed class HomeMediaItem {
    data class SongItem(val song: Song) : HomeMediaItem()
    data class SmartPlaylistItem(val playlist: PlaylistEntity) : HomeMediaItem()
    data class CustomPlaylistItem(val uiModel: PlaylistUiModel) : HomeMediaItem()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val songRepository: SongRepository,
    private val playbackRepository: PlaybackRepository,
    private val queueRepository: QueueRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val playlistRepository: PlaylistRepository,
    private val dataStore: DataStore<UserPreferences>,
    private val smartPlaylistProvider: SmartPlaylistProvider
) : ViewModel() {

    val avatarUri: StateFlow<String?> = dataStore.data
        .map { it.avatarUri }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = null
        )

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

    val recentlyPlayed: StateFlow<List<Song>> = analyticsRepository.getRecentlyPlayed(10)
        .map { entities ->
            entities.mapNotNull { songRepository.getSongById(it.mediaStoreId) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    val smartPlaylists: List<PlaylistEntity> = smartPlaylistProvider.getSmartPlaylists()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val customPlaylists: StateFlow<List<PlaylistUiModel>> = playlistRepository.getAllPlaylists()
        .map { entities ->
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                entities.map { entity ->
                    val mediaStoreIds = playlistRepository.getPlaylistSongsSync(entity.id)
                    val uris = mediaStoreIds.take(4).mapNotNull { id ->
                        songRepository.getSongById(id)?.artworkUri
                    }
                    val playlist = Playlist(
                        id = entity.id.toString(),
                        name = entity.name,
                        songCount = mediaStoreIds.size,
                        isPinned = entity.isPinned
                    )
                    PlaylistUiModel(playlist, uris)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    val quickAccessItems: StateFlow<List<HomeMediaItem>> = combine(recentlyPlayed, customPlaylists) { recentSongs, customLists ->
        val items = mutableListOf<HomeMediaItem>()
        // Take up to 2 recently played songs
        recentSongs.take(2).forEach { items.add(HomeMediaItem.SongItem(it)) }
        // Take 2 smart playlists
        val smartPlaylistsList = smartPlaylistProvider.getSmartPlaylists()
        val favorites = smartPlaylistsList.find { it.id == SmartPlaylistProvider.ID_FAVORITES }
        val recentlyPlayedPlaylist = smartPlaylistsList.find { it.id == SmartPlaylistProvider.ID_RECENTLY_PLAYED }
        favorites?.let { items.add(HomeMediaItem.SmartPlaylistItem(it)) }
        recentlyPlayedPlaylist?.let { items.add(HomeMediaItem.SmartPlaylistItem(it)) }
        // Take up to 2 custom playlists
        customLists.take(2).forEach { items.add(HomeMediaItem.CustomPlaylistItem(it)) }
        // Shuffle the rest of the items to keep the grid dynamic, but always pin Favorites to index 0
        val shuffledItems = items.shuffled().toMutableList()
        favorites?.let { 
            shuffledItems.remove(HomeMediaItem.SmartPlaylistItem(it))
            shuffledItems.add(0, HomeMediaItem.SmartPlaylistItem(it))
        }
        shuffledItems
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val mixedRecommendations: StateFlow<List<HomeMediaItem>> = combine(topTracks, recentlyAdded, customPlaylists) { top, recent, custom ->
        val items = mutableListOf<HomeMediaItem>()
        top.take(3).forEach { items.add(HomeMediaItem.SongItem(it)) }
        custom.take(3).forEach { items.add(HomeMediaItem.CustomPlaylistItem(it)) }
        recent.take(3).forEach { items.add(HomeMediaItem.SongItem(it)) }
        items.shuffled()
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val currentQueue = queueRepository.currentQueue
    val currentSongIndex = queueRepository.currentSongIndex

    val isLoading = combine(recentlyAdded, topTracks, customPlaylists) { _, _, _ ->
        false
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = true
    )

    fun playSong(song: Song) {
        viewModelScope.launch {
            try {
                // If it's played from Home, we treat it as a single song and auto-generate a queue
                val allSongs = songRepository.getAllSongs()
                val suggestions = allSongs.shuffled().take(10).toMutableList()
                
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
