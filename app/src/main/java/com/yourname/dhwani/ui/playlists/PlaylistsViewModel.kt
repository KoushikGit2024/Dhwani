package com.yourname.dhwani.ui.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.model.Playlist
import com.yourname.dhwani.domain.repository.PlaylistRepository
import com.yourname.dhwani.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.yourname.dhwani.domain.provider.SmartPlaylistProvider
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.domain.playback.PlaybackRepository

data class PlaylistUiModel(
    val playlist: Playlist,
    val artworkUris: List<String> = emptyList()
)

@HiltViewModel
class PlaylistsViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val songRepository: SongRepository,
    private val smartPlaylistProvider: SmartPlaylistProvider,
    private val queueRepository: QueueRepository,
    private val playbackRepository: PlaybackRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // 0: Playlists, 1: Albums, 2: Artists
    private val _selectedFilter = MutableStateFlow(0)
    val selectedFilter = _selectedFilter.asStateFlow()

    val smartPlaylists: List<PlaylistEntity> = smartPlaylistProvider.getSmartPlaylists()

    val currentQueueTitle = queueRepository.currentQueueTitle
    val isPlaying = playbackRepository.isPlaying

    fun togglePlayPause() {
        playbackRepository.playPause()
    }

    // Generate PlaylistUiModel with artworks and song count
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val playlists: StateFlow<List<PlaylistUiModel>> = playlistRepository.getAllPlaylists()
        .combine(_searchQuery) { entities, query ->
            if (query.isBlank()) entities else entities.filter { it.name.contains(query, ignoreCase = true) }
        }
        .map { filteredEntities ->
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                filteredEntities.map { entity ->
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
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            playlists.collect {
                _isLoading.value = false
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(index: Int) {
        _selectedFilter.value = index
    }

    fun createPlaylist(name: String, description: String = "", mediaStoreIds: List<String> = emptyList()) {
        viewModelScope.launch {
            playlistRepository.createPlaylist(name, description, mediaStoreIds)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlistId)
        }
    }

    fun updatePlaylist(playlistId: Long, name: String, description: String) {
        viewModelScope.launch {
            playlistRepository.updatePlaylist(playlistId, name, description)
        }
    }
}
