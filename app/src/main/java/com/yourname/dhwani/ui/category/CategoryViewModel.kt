package com.yourname.dhwani.ui.category

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryItemUiModel(
    val title: String,
    val subtitle: String,
    val artworkUri: Any?,
    val originalId: String // For navigation (e.g. folder path)
)

@HiltViewModel
class CategoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val songRepository: SongRepository
) : ViewModel() {

    val categoryName: String = savedStateHandle.get<String>("categoryName") ?: "Albums"

    private val _items = MutableStateFlow<List<CategoryItemUiModel>>(emptyList())
    val items = _items.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            _isLoading.value = true
            val allSongs = songRepository.getAllSongs()
            
            when (categoryName) {
                "Albums" -> {
                    val grouped = allSongs.groupBy { it.album }
                    _items.value = grouped.map { (albumName, songs) ->
                        CategoryItemUiModel(
                            title = albumName,
                            subtitle = songs.firstOrNull()?.artist ?: "Unknown Artist",
                            artworkUri = songs.firstOrNull()?.artworkUri,
                            originalId = albumName
                        )
                    }.sortedBy { it.title }
                }
                "Artists" -> {
                    val grouped = allSongs.groupBy { it.artist }
                    _items.value = grouped.map { (artistName, songs) ->
                        CategoryItemUiModel(
                            title = artistName,
                            subtitle = "${songs.size} songs",
                            artworkUri = songs.firstOrNull()?.artworkUri,
                            originalId = artistName
                        )
                    }.sortedBy { it.title }
                }
                "Folders" -> {
                    val grouped = allSongs.groupBy { it.folderPath }.filter { it.key.isNotBlank() }
                    _items.value = grouped.map { (folderPath, songs) ->
                        CategoryItemUiModel(
                            title = folderPath.substringAfterLast('/'),
                            subtitle = "${songs.size} songs",
                            artworkUri = null,
                            originalId = folderPath
                        )
                    }.sortedBy { it.title }
                }
            }
            _isLoading.value = false
        }
    }
}
