package com.yourname.dhwani.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.data.local.dao.SearchHistoryDao
import com.yourname.dhwani.data.local.entity.SearchHistoryEntity
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.domain.model.Playlist
import com.yourname.dhwani.domain.model.SearchResult
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.PlaylistRepository
import com.yourname.dhwani.domain.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

enum class SearchFilter {
    ALL, SONGS, PLAYLISTS, ALBUMS, ARTISTS
}

sealed interface SearchUiState {
    object Idle : SearchUiState
    object Loading : SearchUiState
    object NoResults : SearchUiState
    data class Success(
        val result: SearchResult = SearchResult(),
        val playlists: List<PlaylistEntity> = emptyList()
    ) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository,
    private val playlistRepository: PlaylistRepository,
    private val searchHistoryDao: SearchHistoryDao
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchFilter = MutableStateFlow(SearchFilter.ALL)
    val searchFilter = _searchFilter.asStateFlow()

    val recentSearches = searchHistoryDao.getRecentSearches(10)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchUiState: StateFlow<SearchUiState> = combine(_searchQuery, _searchFilter) { query, filter ->
        query to filter
    }
        .debounce(300L)
        .distinctUntilChanged()
        .flatMapLatest { (query, filter) ->
            if (query.isBlank()) {
                flowOf<SearchUiState>(SearchUiState.Idle)
            } else {
                flow<SearchUiState> {
                    emit(SearchUiState.Loading)
                    try {
                        coroutineScope {
                            val searchResultDeferred = async {
                                if (filter != SearchFilter.PLAYLISTS) {
                                    searchRepository.search(query)
                                } else SearchResult()
                            }

                            val playlistsDeferred = async {
                                if (filter == SearchFilter.ALL || filter == SearchFilter.PLAYLISTS) {
                                    playlistRepository.searchPlaylists(query).first()
                                } else emptyList()
                            }

                            val searchResult = searchResultDeferred.await()
                            val playlists = playlistsDeferred.await()
                            
                            // Apply filters to SearchResult if not ALL
                            val filteredResult = when (filter) {
                                SearchFilter.SONGS -> SearchResult(songs = searchResult.songs)
                                SearchFilter.ALBUMS -> SearchResult(albums = searchResult.albums)
                                SearchFilter.ARTISTS -> SearchResult(artists = searchResult.artists)
                                SearchFilter.PLAYLISTS -> SearchResult() // Playlists are separate
                                else -> searchResult
                            }

                            if (filteredResult.songs.isEmpty() && filteredResult.albums.isEmpty() && 
                                filteredResult.artists.isEmpty() && playlists.isEmpty()) {
                                emit(SearchUiState.NoResults)
                            } else {
                                emit(SearchUiState.Success(result = filteredResult, playlists = playlists))
                            }
                        }
                    } catch (e: Exception) {
                        emit(SearchUiState.Error(e.message ?: "An error occurred during search"))
                    }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchUiState.Idle)

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChanged(filter: SearchFilter) {
        _searchFilter.value = filter
    }

    fun saveSearchQuery(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            searchHistoryDao.insertSearch(
                SearchHistoryEntity(
                    query = query.trim(),
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteRecentSearch(query: String) {
        viewModelScope.launch {
            searchHistoryDao.deleteSearch(query)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            searchHistoryDao.clearHistory()
        }
    }
}
