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

import com.yourname.dhwani.domain.repository.QueueRepository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.yourname.dhwani.domain.repository.QueueUpdate

class PlaybackRepository(
    private val context: Context,
    private val queueRepository: QueueRepository
) : Player.Listener {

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

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _bufferedPosition = MutableStateFlow(0L)
    val bufferedPosition: StateFlow<Long> = _bufferedPosition.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Main)
    private var progressJob: kotlinx.coroutines.Job? = null

    init {
        initializeController()
        observeQueueUpdates()
    }

    private fun initializeController() {
        com.yourname.dhwani.core.utils.Logger.d(com.yourname.dhwani.core.utils.Logger.Subsystem.PLAYBACK, "Initializing MediaController")
        try {
            val sessionToken = androidx.media3.session.SessionToken(context, android.content.ComponentName(context, com.yourname.dhwani.service.PlaybackService::class.java))
            controllerFuture = androidx.media3.session.MediaController.Builder(context, sessionToken).buildAsync()
            controllerFuture?.addListener({
                try {
                    controller = controllerFuture?.get()
                    controller?.addListener(this)
                    _isConnected.value = true
                    com.yourname.dhwani.core.utils.Logger.d(com.yourname.dhwani.core.utils.Logger.Subsystem.PLAYBACK, "MediaController Connected successfully")
                } catch (e: Exception) {
                    com.yourname.dhwani.core.utils.Logger.e(com.yourname.dhwani.core.utils.Logger.Subsystem.PLAYBACK, "Failed to connect MediaController", e)
                }
            }, androidx.core.content.ContextCompat.getMainExecutor(context))
        } catch (e: Exception) {
            com.yourname.dhwani.core.utils.Logger.e(com.yourname.dhwani.core.utils.Logger.Subsystem.PLAYBACK, "Error building MediaController", e)
        }
    }

    private fun observeQueueUpdates() {
        scope.launch {
            queueRepository.queueUpdates.collect { update ->
                when (update) {
                    is QueueUpdate.NewQueue -> {
                        val mediaItems = update.queue.map { song ->
                            MediaItem.Builder()
                                .setMediaId(song.id)
                                .setUri(song.uri)
                                .build()
                        }
                        controller?.setMediaItems(mediaItems, update.startIndex, 0L)
                        controller?.prepare()
                        if (update.autoPlay) {
                            controller?.play()
                        }
                    }
                    is QueueUpdate.ItemAdded -> {
                        val mediaItem = MediaItem.Builder().setMediaId(update.song.id).setUri(update.song.uri).build()
                        controller?.addMediaItem(update.index, mediaItem)
                    }
                    is QueueUpdate.ItemsAdded -> {
                        val mediaItems = update.songs.map { song ->
                            MediaItem.Builder().setMediaId(song.id).setUri(song.uri).build()
                        }
                        controller?.addMediaItems(update.startIndex, mediaItems)
                    }
                    is QueueUpdate.ItemRemoved -> controller?.removeMediaItem(update.index)
                    is QueueUpdate.ItemMoved -> controller?.moveMediaItem(update.from, update.to)
                    is QueueUpdate.UpdateUpcoming -> {
                        controller?.let { ctrl ->
                            val count = ctrl.mediaItemCount
                            if (count > update.startIndex) {
                                ctrl.removeMediaItems(update.startIndex, count)
                            }
                            val newMediaItems = update.items.map { song ->
                                MediaItem.Builder().setMediaId(song.id).setUri(song.uri).build()
                            }
                            ctrl.addMediaItems(update.startIndex, newMediaItems)
                        }
                    }
                    is QueueUpdate.Clear -> {
                        controller?.stop()
                        controller?.clearMediaItems()
                    }
                }
            }
        }
    }

    fun playPause() {
        val mediaController = controller ?: return
        if (mediaController.isPlaying) {
            _playbackState.value = PlaybackState.PAUSED
            _isPlaying.value = false
            mediaController.pause()
        } else {
            _playbackState.value = PlaybackState.PLAYING
            _isPlaying.value = true
            mediaController.play()
        }
    }

    fun seekTo(position: Long) {
        controller?.seekTo(position)
    }

    fun skipToNext() {
        controller?.seekToNext()
    }

    fun skipToPrevious() {
        controller?.seekToPrevious()
    }
    
    fun skipTo(index: Int) {
        controller?.seekToDefaultPosition(index)
        controller?.play()
    }
    
    fun setShuffleModeEnabled(enabled: Boolean) {
        controller?.shuffleModeEnabled = enabled
    }

    fun setRepeatMode(repeatMode: Int) {
        controller?.repeatMode = repeatMode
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
        _isPlaying.value = isPlaying
        _playbackState.value = if (isPlaying) PlaybackState.PLAYING else PlaybackState.PAUSED
        if (isPlaying) {
            startProgressPolling()
        } else {
            stopProgressPolling()
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                controller?.let {
                    _currentPosition.value = it.currentPosition
                    _bufferedPosition.value = it.bufferedPosition
                }
                kotlinx.coroutines.delay(1000L)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        super.onMediaItemTransition(mediaItem, reason)
        controller?.currentMediaItemIndex?.let {
            queueRepository.syncCurrentIndex(it)
        }
    }

    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
        super.onPlayerError(error)
        Logger.e(Logger.Subsystem.PLAYBACK, "Player error: ${error.message}", error)
        _playbackState.value = PlaybackState.ERROR
        _playbackError.value = error.message
    }

    override fun onEvents(player: Player, events: Player.Events) {
        super.onEvents(player, events)
        if (events.containsAny(
                Player.EVENT_PLAYBACK_STATE_CHANGED,
                Player.EVENT_PLAY_WHEN_READY_CHANGED,
                Player.EVENT_IS_PLAYING_CHANGED,
                Player.EVENT_POSITION_DISCONTINUITY
            )
        ) {
            _currentPosition.value = player.currentPosition
            _bufferedPosition.value = player.bufferedPosition
            _duration.value = player.duration.coerceAtLeast(0L)
            _isPlaying.value = player.isPlaying
        }
        if (events.contains(Player.EVENT_PLAYBACK_PARAMETERS_CHANGED)) {
            _playbackSpeed.value = player.playbackParameters.speed
        }
    }

    fun release() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }
}

enum class PlaybackState {
    IDLE, PREPARING, BUFFERING, PLAYING, PAUSED, COMPLETED, ERROR
}
