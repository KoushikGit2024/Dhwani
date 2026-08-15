package com.yourname.dhwani.ui.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.QueueRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class QueueViewModel @Inject constructor(
    private val queueRepository: QueueRepository
) : ViewModel() {

    val currentQueue: StateFlow<List<Song>> = queueRepository.currentQueue
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentSongIndex: StateFlow<Int> = queueRepository.currentSongIndex
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = -1
        )

    fun moveItem(fromIndex: Int, toIndex: Int) {
        queueRepository.moveItem(fromIndex, toIndex)
    }

    fun removeItem(index: Int) {
        queueRepository.removeFromQueue(index)
    }

    fun setQueue(newQueue: List<Song>) {
        queueRepository.setQueue(newQueue, currentSongIndex.value)
    }
}
