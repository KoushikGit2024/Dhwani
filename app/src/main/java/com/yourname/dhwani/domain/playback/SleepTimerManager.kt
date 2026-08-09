package com.yourname.dhwani.domain.playback

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SleepTimerManager @Inject constructor() {

    private var timerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    private val _timeLeftMillis = MutableStateFlow<Long?>(null)
    val timeLeftMillis: StateFlow<Long?> = _timeLeftMillis.asStateFlow()

    private var onTimerFinished: (() -> Unit)? = null

    fun setTimerFinishedCallback(callback: () -> Unit) {
        onTimerFinished = callback
    }

    fun startTimer(minutes: Int) {
        timerJob?.cancel()
        timerJob = scope.launch {
            val totalMillis = minutes * 60 * 1000L
            val endTime = System.currentTimeMillis() + totalMillis

            while (System.currentTimeMillis() < endTime) {
                _timeLeftMillis.value = endTime - System.currentTimeMillis()
                delay(1000)
            }
            _timeLeftMillis.value = null
            onTimerFinished?.invoke()
        }
    }

    fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
        _timeLeftMillis.value = null
    }
}
