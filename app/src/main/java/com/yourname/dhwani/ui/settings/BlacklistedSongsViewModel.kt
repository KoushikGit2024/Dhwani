package com.yourname.dhwani.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BlacklistedSongsViewModel @Inject constructor(
    private val songRepository: SongRepository
) : ViewModel() {

    private val _blacklistedSongs = MutableStateFlow<List<Song>>(emptyList())
    val blacklistedSongs: StateFlow<List<Song>> = _blacklistedSongs.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        fetchBlacklistedSongs()
    }

    fun fetchBlacklistedSongs() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val songs = songRepository.getBlacklistedSongsDetails()
                _blacklistedSongs.value = songs
            } catch (e: Exception) {
                // Ignore
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun unblacklistSong(songId: String) {
        viewModelScope.launch {
            try {
                songRepository.unblacklistSong(songId)
                // Remove from local list to update UI immediately
                _blacklistedSongs.value = _blacklistedSongs.value.filter { it.id != songId }
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
