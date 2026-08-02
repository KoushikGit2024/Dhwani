package com.yourname.dhwani.domain.playback

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.core.content.ContextCompat
import com.google.common.util.concurrent.ListenableFuture
import com.yourname.dhwani.core.utils.Logger
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.service.PlaybackService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PlaybackRepository(private val context: Context) : Player.Listener {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    private val _playbackState = MutableStateFlow(PlaybackState.IDLE)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _playbackError = MutableStateFlow<String?>(null)
    val playbackError: StateFlow<String?> = _playbackError.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _currentSongIndex = MutableStateFlow<Int>(-1)
    val currentSongIndex: StateFlow<Int> = _currentSongIndex.asStateFlow()
    
    private val _currentQueue = MutableStateFlow<List<Song>>(emptyList())
    val currentQueue: StateFlow<List<Song>> = _currentQueue.asStateFlow()

    init {
        initializeController()
    }

    private fun initializeController() {
        Logger.d(Logger.Subsystem.PLAYBACK, "Initializing MediaController")
        try {
            val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
            controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
            controllerFuture?.addListener({
                try {
                    controller = controllerFuture?.get()
                    controller?.addListener(this)
                    _isConnected.value = true
                    Logger.d(Logger.Subsystem.PLAYBACK, "MediaController Connected successfully")
                } catch (e: Exception) {
                    Logger.e(Logger.Subsystem.PLAYBACK, "Failed to connect MediaController", e)
                }
            }, ContextCompat.getMainExecutor(context))
        } catch (e: Exception) {
            Logger.e(Logger.Subsystem.PLAYBACK, "Error building MediaController", e)
        }
    }

    fun playQueue(queue: List<Song>, startIndex: Int) {
        val mediaController = controller
        if (mediaController == null) {
            Logger.e(Logger.Subsystem.PLAYBACK, "playQueue called but MediaController is null!")
            return
        }
        
        Logger.d(Logger.Subsystem.PLAYBACK, "Playing queue of size ${queue.size} starting at $startIndex")
        _currentQueue.value = queue
        _currentSongIndex.value = startIndex

        val mediaItems = queue.map { song ->
            MediaItem.Builder()
                .setMediaId(song.id)
                .setUri(song.uri)
                .build()
        }

        mediaController.setMediaItems(mediaItems, startIndex, 0L)
        mediaController.prepare()
        mediaController.play()
    }

    fun playPause() {
        val mediaController = controller ?: return
        if (mediaController.isPlaying) {
            mediaController.pause()
        } else {
            mediaController.play()
        }
    }

    fun skipToNext() {
        controller?.seekToNext()
    }

    fun skipToPrevious() {
        controller?.seekToPrevious()
    }
    
    override fun onPlaybackStateChanged(playbackState: Int) {
        val state = when (playbackState) {
            Player.STATE_IDLE -> PlaybackState.IDLE
            Player.STATE_BUFFERING -> PlaybackState.BUFFERING
            Player.STATE_READY -> if (controller?.isPlaying == true) PlaybackState.PLAYING else PlaybackState.PAUSED
            Player.STATE_ENDED -> PlaybackState.COMPLETED
            else -> PlaybackState.ERROR
        }
        _playbackState.value = state
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        _playbackState.value = if (isPlaying) PlaybackState.PLAYING else PlaybackState.PAUSED
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        super.onMediaItemTransition(mediaItem, reason)
        controller?.currentMediaItemIndex?.let {
            _currentSongIndex.value = it
        }
    }

    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
        super.onPlayerError(error)
        Logger.e(Logger.Subsystem.PLAYBACK, "Player error: ${error.message}", error)
        _playbackState.value = PlaybackState.ERROR
        _playbackError.value = error.message
    }

    // Optional: a coroutine or handler to poll current position if needed, but for now we just get it when asked,
    // or we can update it on events.
    override fun onEvents(player: Player, events: Player.Events) {
        super.onEvents(player, events)
        _currentPosition.value = player.currentPosition
    }

    fun release() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }
}

enum class PlaybackState {
    IDLE, PREPARING, BUFFERING, PLAYING, PAUSED, COMPLETED, ERROR
}
