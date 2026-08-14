package com.yourname.dhwani.ui.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.data.repository.LocalSongRepository
import com.yourname.dhwani.domain.model.Song
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val localSongRepository: LocalSongRepository
) : ViewModel() {

    private val _unlistedSongs = MutableStateFlow<List<Song>>(emptyList())
    val unlistedSongs = _unlistedSongs.asStateFlow()

    private val _selectedSongIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedSongIds = _selectedSongIds.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    private val _isAdding = MutableStateFlow(false)
    val isAdding = _isAdding.asStateFlow()

    private var currentOffset = 0
    private val pageSize = 50
    private var hasMore = true

    init {
        localSongRepository.invalidateDeviceSongsCache()
        loadMoreUnlistedSongs()
    }

    fun rescan() {
        if (_isScanning.value) return
        localSongRepository.invalidateDeviceSongsCache()
        _unlistedSongs.value = emptyList()
        _selectedSongIds.value = emptySet()
        currentOffset = 0
        hasMore = true
        loadMoreUnlistedSongs()
    }

    fun loadMoreUnlistedSongs() {
        if (_isScanning.value || !hasMore) return

        _isScanning.value = true
        viewModelScope.launch {
            try {
                val newSongs = localSongRepository.getUnlistedSongs(pageSize, currentOffset)
                if (newSongs.isEmpty()) {
                    hasMore = false
                } else {
                    _unlistedSongs.value = _unlistedSongs.value + newSongs
                    currentOffset += newSongs.size
                }
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun toggleSelection(songId: String) {
        val current = _selectedSongIds.value.toMutableSet()
        if (current.contains(songId)) {
            current.remove(songId)
        } else {
            current.add(songId)
        }
        _selectedSongIds.value = current
    }

    fun selectAll() {
        _selectedSongIds.value = _unlistedSongs.value.map { it.id }.toSet()
    }

    fun clearSelection() {
        _selectedSongIds.value = emptySet()
    }

    fun addSelectedSongs(onComplete: () -> Unit) {
        if (_selectedSongIds.value.isEmpty()) return

        _isAdding.value = true
        viewModelScope.launch {
            val songsToAdd = _unlistedSongs.value.filter { it.id in _selectedSongIds.value }
            localSongRepository.addSongs(songsToAdd)
            
            // Remove from local list
            _unlistedSongs.value = _unlistedSongs.value.filter { it.id !in _selectedSongIds.value }
            _selectedSongIds.value = emptySet()
            _isAdding.value = false
            onComplete()
        }
    }

    fun blacklistSelectedSongs(onComplete: () -> Unit) {
        if (_selectedSongIds.value.isEmpty()) return

        _isAdding.value = true
        viewModelScope.launch {
            val songsToBlacklist = _unlistedSongs.value.filter { it.id in _selectedSongIds.value }
            for (song in songsToBlacklist) {
                localSongRepository.blacklistSong(song.id)
            }
            
            // Remove from local list
            _unlistedSongs.value = _unlistedSongs.value.filter { it.id !in _selectedSongIds.value }
            _selectedSongIds.value = emptySet()
            _isAdding.value = false
            onComplete()
        }
    }
}
