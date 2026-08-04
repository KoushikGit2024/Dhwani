package com.yourname.dhwani.ui.navigation

import androidx.lifecycle.ViewModel
import com.yourname.dhwani.domain.playback.PlaybackRepository
import com.yourname.dhwani.domain.repository.QueueRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val playbackRepository: PlaybackRepository,
    private val queueRepository: QueueRepository
) : ViewModel() {
    val playbackState = playbackRepository.playbackState
    val currentSongIndex = queueRepository.currentSongIndex
    val currentQueue = queueRepository.currentQueue
    val currentPosition = playbackRepository.currentPosition
    val duration = playbackRepository.duration
    val bufferedPosition = playbackRepository.bufferedPosition
    val isPlaying = playbackRepository.isPlaying
    val playbackSpeed = playbackRepository.playbackSpeed

    fun playPause() {
        playbackRepository.playPause()
    }

    fun seekTo(position: Long) {
        playbackRepository.seekTo(position)
    }

    fun next() {
        playbackRepository.skipToNext()
    }

    fun previous() {
        playbackRepository.skipToPrevious()
    }

    fun playSongFromQueue(index: Int) {
        playbackRepository.skipTo(index)
    }

    val shuffleModeEnabled = queueRepository.shuffleModeEnabled
    val repeatMode = queueRepository.repeatMode

    fun toggleShuffle() {
        val newMode = !shuffleModeEnabled.value
        queueRepository.setShuffleModeEnabled(newMode)
        playbackRepository.setShuffleModeEnabled(newMode)
    }

    fun toggleRepeat() {
        val newMode = when (repeatMode.value) {
            androidx.media3.common.Player.REPEAT_MODE_OFF -> androidx.media3.common.Player.REPEAT_MODE_ALL
            androidx.media3.common.Player.REPEAT_MODE_ALL -> androidx.media3.common.Player.REPEAT_MODE_ONE
            else -> androidx.media3.common.Player.REPEAT_MODE_OFF
        }
        queueRepository.setRepeatMode(newMode)
        playbackRepository.setRepeatMode(newMode)
    }
}
