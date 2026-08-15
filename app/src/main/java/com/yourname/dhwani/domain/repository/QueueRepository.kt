package com.yourname.dhwani.domain.repository

import com.yourname.dhwani.domain.model.Song
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharedFlow

sealed class QueueUpdate {
    class NewQueue(val queue: List<Song>, val startIndex: Int, val autoPlay: Boolean = true) : QueueUpdate()
    class ItemAdded(val song: Song, val index: Int) : QueueUpdate()
    class ItemsAdded(val songs: List<Song>, val startIndex: Int) : QueueUpdate()
    class ItemRemoved(val index: Int) : QueueUpdate()
    class ItemMoved(val from: Int, val to: Int) : QueueUpdate()
    class UpdateUpcoming(val items: List<Song>, val startIndex: Int) : QueueUpdate()
    object Clear : QueueUpdate()
}

interface QueueRepository {
    val currentQueueTitle: StateFlow<String?>
    val currentQueue: StateFlow<List<Song>>
    val currentSongIndex: StateFlow<Int>
    val shuffleModeEnabled: StateFlow<Boolean>
    val repeatMode: StateFlow<Int> // e.g. Player.REPEAT_MODE_OFF

    val queueUpdates: SharedFlow<QueueUpdate>

    fun setQueue(queue: List<Song>, startIndex: Int, title: String? = null)
    fun playNext(song: Song)
    fun addToQueue(song: Song)
    fun addSongsToQueue(songs: List<Song>)
    fun removeFromQueue(index: Int)
    fun moveItem(fromIndex: Int, toIndex: Int)
    fun setShuffleModeEnabled(enabled: Boolean)
    fun setRepeatMode(repeatMode: Int)
    fun clearQueue()
    
    // Internal sync from Media3
    fun syncCurrentIndex(index: Int)
    
    // Cleanup sync
    fun removeSongsByIds(songIds: List<String>)
}
