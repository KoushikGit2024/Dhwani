package com.yourname.dhwani.ui.components

import androidx.lifecycle.ViewModel
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.domain.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class PlaylistPickerViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository
) : ViewModel() {
    val allPlaylists: Flow<List<PlaylistEntity>> = playlistRepository.getAllPlaylists()
}
