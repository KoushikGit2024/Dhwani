package com.yourname.dhwani.data.repository

import androidx.datastore.core.DataStore
import androidx.media3.common.Player
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.domain.repository.SongRepository
import com.yourname.dhwani.prefs.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalQueueRepository @Inject constructor(
    private val dataStore: DataStore<UserPreferences>,
    private val songRepository: SongRepository
) : QueueRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _queueUpdates = MutableSharedFlow<com.yourname.dhwani.domain.repository.QueueUpdate>(extraBufferCapacity = 10)
    override val queueUpdates: SharedFlow<com.yourname.dhwani.domain.repository.QueueUpdate> = _queueUpdates.asSharedFlow()

    private val _currentQueue = MutableStateFlow<List<Song>>(emptyList())
    override val currentQueue: StateFlow<List<Song>> = _currentQueue.asStateFlow()

    private val _currentSongIndex = MutableStateFlow(-1)
    override val currentSongIndex: StateFlow<Int> = _currentSongIndex.asStateFlow()

    private val _shuffleModeEnabled = MutableStateFlow(false)
    override val shuffleModeEnabled: StateFlow<Boolean> = _shuffleModeEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    override val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    init {
        restoreQueue()
    }

    private fun restoreQueue() {
        scope.launch {
            try {
                val prefs = dataStore.data.first()
                if (prefs.queueIds.isNotEmpty()) {
                    val allSongs = songRepository.getAllSongs()
                    val songMap = allSongs.associateBy { it.id }
                    
                    val restoredQueue = prefs.queueIds.mapNotNull { songMap[it] }
                    
                    if (restoredQueue.isNotEmpty()) {
                        _currentQueue.value = restoredQueue
                        _currentSongIndex.value = if (prefs.queueIndex in restoredQueue.indices) prefs.queueIndex else 0
                        // Broadcast initial queue to playback repository
                        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.NewQueue(restoredQueue, _currentSongIndex.value))
                    }
                }
            } catch (e: Exception) {
                // Ignore failure to restore
            }
        }
    }

    private fun persistQueue() {
        scope.launch(Dispatchers.IO) {
            val ids = _currentQueue.value.map { it.id }
            val index = _currentSongIndex.value
            dataStore.updateData { prefs ->
                prefs.copy(
                    queueIds = ids,
                    queueIndex = index
                )
            }
        }
    }

    private var userQueueCount = 0

    override fun setQueue(queue: List<Song>, startIndex: Int) {
        _currentQueue.value = queue
        _currentSongIndex.value = startIndex
        userQueueCount = 0 // Reset user queue when a new context is played
        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.NewQueue(queue, startIndex))
        persistQueue()
    }

    override fun playNext(song: Song) {
        val currentQueueList = _currentQueue.value.toMutableList()
        val index = if (_currentSongIndex.value != -1) _currentSongIndex.value + 1 else 0
        currentQueueList.add(index, song)
        _currentQueue.value = currentQueueList
        userQueueCount++ // It's part of the user queue now, and added at the very front
        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.ItemAdded(song, index))
        persistQueue()
    }

    override fun addToQueue(song: Song) {
        val currentQueueList = _currentQueue.value.toMutableList()
        val index = if (_currentSongIndex.value != -1) {
            _currentSongIndex.value + 1 + userQueueCount
        } else {
            currentQueueList.size
        }
        currentQueueList.add(index, song)
        _currentQueue.value = currentQueueList
        userQueueCount++
        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.ItemAdded(song, index))
        persistQueue()
    }

    override fun removeFromQueue(index: Int) {
        val currentQueueList = _currentQueue.value.toMutableList()
        if (index in currentQueueList.indices) {
            currentQueueList.removeAt(index)
            _currentQueue.value = currentQueueList
            if (index < _currentSongIndex.value) {
                _currentSongIndex.value -= 1
            } else if (index == _currentSongIndex.value && currentQueueList.isEmpty()) {
                _currentSongIndex.value = -1
            }
            _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.ItemRemoved(index))
            persistQueue()
        }
    }

    override fun moveItem(fromIndex: Int, toIndex: Int) {
        val currentQueueList = _currentQueue.value.toMutableList()
        if (fromIndex in currentQueueList.indices && toIndex in currentQueueList.indices) {
            val item = currentQueueList.removeAt(fromIndex)
            currentQueueList.add(toIndex, item)
            _currentQueue.value = currentQueueList
            // Adjust current index if needed
            if (fromIndex == _currentSongIndex.value) {
                _currentSongIndex.value = toIndex
            } else if (fromIndex < _currentSongIndex.value && toIndex >= _currentSongIndex.value) {
                _currentSongIndex.value -= 1
            } else if (fromIndex > _currentSongIndex.value && toIndex <= _currentSongIndex.value) {
                _currentSongIndex.value += 1
            }
            _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.ItemMoved(fromIndex, toIndex))
            persistQueue()
        }
    }

    override fun setShuffleModeEnabled(enabled: Boolean) {
        _shuffleModeEnabled.value = enabled
        if (enabled && _currentQueue.value.isNotEmpty()) {
            val currentIdx = _currentSongIndex.value
            if (currentIdx in _currentQueue.value.indices && currentIdx < _currentQueue.value.size - 1) {
                val pastAndCurrent = _currentQueue.value.subList(0, currentIdx + 1)
                val remaining = _currentQueue.value.subList(currentIdx + 1, _currentQueue.value.size).shuffled()
                val newQueue = pastAndCurrent + remaining
                _currentQueue.value = newQueue
                _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.NewQueue(newQueue, currentIdx))
                persistQueue()
            }
        }
    }

    override fun setRepeatMode(repeatMode: Int) {
        _repeatMode.value = repeatMode
    }

    override fun syncCurrentIndex(index: Int) {
        if (index > _currentSongIndex.value) {
            val diff = index - _currentSongIndex.value
            userQueueCount = maxOf(0, userQueueCount - diff)
        }
        _currentSongIndex.value = index
        persistQueue()

        // Auto-Suggestions (Endless Playback)
        val currentQueueList = _currentQueue.value
        if (index >= currentQueueList.size - 1) {
            scope.launch {
                try {
                    val allSongs = songRepository.getAllSongs()
                    if (allSongs.isNotEmpty()) {
                        // Pick 5 random songs that are not the current song
                        val currentSongId = currentQueueList.getOrNull(index)?.id
                        val suggestions = allSongs.filter { it.id != currentSongId }.shuffled().take(5)
                        if (suggestions.isNotEmpty()) {
                            val newQueue = currentQueueList + suggestions
                            _currentQueue.value = newQueue
                            // Tell media controller about new items by emitting a NewQueue (easiest way to sync)
                            _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.NewQueue(newQueue, index))
                            persistQueue()
                        }
                    }
                } catch (e: Exception) {
                    // Ignore auto-suggest failure
                }
            }
        }
    }
}
