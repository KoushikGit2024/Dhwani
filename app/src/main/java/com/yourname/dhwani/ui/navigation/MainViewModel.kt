package com.yourname.dhwani.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.playback.PlaybackRepository
import com.yourname.dhwani.domain.playback.AudioVisualizerManager
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.prefs.UserPreferences
import androidx.datastore.core.DataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val playbackRepository: PlaybackRepository,
    private val queueRepository: QueueRepository,
    private val dataStore: DataStore<UserPreferences>,
    private val settingsRepository: com.yourname.dhwani.domain.repository.SettingsRepository,
    val audioVisualizerManager: AudioVisualizerManager,
    val sleepTimerManager: com.yourname.dhwani.domain.playback.SleepTimerManager
) : ViewModel() {
    companion object {
        const val CURRENT_TOUR_VERSION = 2
    }

    val shouldShowTour: StateFlow<Boolean> = settingsRepository.lastTourVersionCode
        .map { it < CURRENT_TOUR_VERSION }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun completeTour() {
        viewModelScope.launch {
            settingsRepository.setLastTourVersionCode(CURRENT_TOUR_VERSION)
        }
    }

    val avatarUri: StateFlow<String?> = dataStore.data
        .map { it.avatarUri }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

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

    fun stopPlayback() {
        queueRepository.clearQueue()
    }
}
