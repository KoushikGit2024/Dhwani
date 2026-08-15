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

    private val _currentQueueTitle = MutableStateFlow<String?>(null)
    override val currentQueueTitle: StateFlow<String?> = _currentQueueTitle.asStateFlow()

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
                    val songs = songRepository.getSongsByIds(prefs.queueIds)
                    val songMap = songs.associateBy { it.id }
                    
                    val restoredQueue = prefs.queueIds.mapNotNull { songMap[it] }
                    
                    if (restoredQueue.isNotEmpty()) {
                        _currentQueue.value = restoredQueue
                        _currentSongIndex.value = if (prefs.queueIndex in restoredQueue.indices) prefs.queueIndex else 0
                        _currentQueueTitle.value = prefs.queueTitle
                        // Broadcast initial queue to playback repository (autoPlay = false)
                        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.NewQueue(restoredQueue, _currentSongIndex.value, autoPlay = false))
                    }
                }
            } catch (e: Exception) {
                // Ignore failure to restore
            }
        }
    }

    private var persistJob: kotlinx.coroutines.Job? = null

    private fun persistQueue() {
        persistJob?.cancel()
        persistJob = scope.launch(Dispatchers.IO) {
            kotlinx.coroutines.delay(500)
            val ids = _currentQueue.value.map { it.id }
            val index = _currentSongIndex.value
            val title = _currentQueueTitle.value
            dataStore.updateData { prefs ->
                prefs.copy(
                    queueIds = ids,
                    queueIndex = index,
                    queueTitle = title
                )
            }
        }
    }

    private var userQueueCount = 0

    override fun setQueue(queue: List<Song>, startIndex: Int, title: String?) {
        if (queue.isEmpty()) return
        
        _currentQueueTitle.value = title
        _currentQueue.value = queue
        _currentSongIndex.value = startIndex
        userQueueCount = 0 // Reset user queue when a new context is played
        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.NewQueue(queue, startIndex))
        persistQueue()
    }

    override fun playNext(song: Song) {
        val currentQueueList = _currentQueue.value.toMutableList()
        val index = if (_currentSongIndex.value != -1) _currentSongIndex.value + 1 else 0
        val safeIndex = index.coerceIn(0, currentQueueList.size)
        currentQueueList.add(safeIndex, song)
        _currentQueue.value = currentQueueList
        userQueueCount++ // It's part of the user queue now, and added at the very front
        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.ItemAdded(song, safeIndex))
        persistQueue()
    }

    override fun addToQueue(song: Song) {
        val currentQueueList = _currentQueue.value.toMutableList()
        val index = if (_currentSongIndex.value != -1) {
            _currentSongIndex.value + 1 + userQueueCount
        } else {
            currentQueueList.size
        }
        val safeIndex = index.coerceIn(0, currentQueueList.size)
        currentQueueList.add(safeIndex, song)
        _currentQueue.value = currentQueueList
        userQueueCount++
        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.ItemAdded(song, safeIndex))
        persistQueue()
    }

    override fun addSongsToQueue(songs: List<Song>) {
        if (songs.isEmpty()) return
        val currentQueueList = _currentQueue.value.toMutableList()
        val index = if (_currentSongIndex.value != -1) {
            _currentSongIndex.value + 1 + userQueueCount
        } else {
            currentQueueList.size
        }
        val safeIndex = index.coerceIn(0, currentQueueList.size)
        currentQueueList.addAll(safeIndex, songs)
        _currentQueue.value = currentQueueList
        userQueueCount += songs.size
        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.ItemsAdded(songs, safeIndex))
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
        if (fromIndex == toIndex) return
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
        val current = _currentQueue.value
        val currentIndex = _currentSongIndex.value

        if (enabled) {
            if (currentIndex >= 0 && currentIndex < current.size - 1) {
                val pastAndCurrent = current.take(currentIndex + 1)
                val upcoming = current.drop(currentIndex + 1)
                val shuffledUpcoming = upcoming.shuffled()
                _currentQueue.value = pastAndCurrent + shuffledUpcoming
                _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.UpdateUpcoming(shuffledUpcoming, currentIndex + 1))
            }
        }
        _shuffleModeEnabled.value = enabled
        persistQueue()
    }

    override fun setRepeatMode(repeatMode: Int) {
        _repeatMode.value = repeatMode
    }

    override fun syncCurrentIndex(index: Int) {
        if (_currentSongIndex.value != index) {
            _currentSongIndex.value = index
        }
        persistQueue()

        // Auto-Suggestions (Endless Playback)
        val currentQueueList = _currentQueue.value
        if (index >= currentQueueList.size - 1) {
            scope.launch {
                try {
                    val currentSongId = currentQueueList.getOrNull(index)?.id ?: ""
                    val suggestions = songRepository.getRandomSongs(currentSongId, 5)
                    if (suggestions.isNotEmpty()) {
                        val newQueue = currentQueueList + suggestions
                        _currentQueue.value = newQueue
                        // Use UpdateUpcoming instead of NewQueue to safely append without interrupting active playback
                        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.UpdateUpcoming(suggestions, currentQueueList.size))
                        persistQueue()
                    }
                } catch (e: Exception) {
                    // Ignore auto-suggest failure
                }
            }
        }
    }

    override fun clearQueue() {
        _currentQueue.value = emptyList()
        _currentSongIndex.value = -1
        userQueueCount = 0
        _queueUpdates.tryEmit(com.yourname.dhwani.domain.repository.QueueUpdate.Clear)
        persistQueue()
    }

    override fun removeSongsByIds(songIds: List<String>) {
        if (songIds.isEmpty()) return
        val currentList = _currentQueue.value
        if (currentList.isEmpty()) return

        val idsSet = songIds.toSet()
        val indicesToRemove = currentList.mapIndexedNotNull { index, song -> 
            if (song.id in idsSet) index else null 
        }.sortedDescending()

        if (indicesToRemove.isNotEmpty()) {
            val newList = currentList.toMutableList()
            indicesToRemove.forEach { idx ->
                newList.removeAt(idx)
                // We emit the ItemRemoved immediately so PlaybackService can adjust its window/player
                scope.launch { _queueUpdates.emit(com.yourname.dhwani.domain.repository.QueueUpdate.ItemRemoved(idx)) }
            }
            _currentQueue.value = newList
            persistQueue()
        }
    }
}
