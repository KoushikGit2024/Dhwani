package com.yourname.dhwani.service

import android.content.Intent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.media3.common.MediaItem
import com.yourname.dhwani.core.utils.Logger

@AndroidEntryPoint
class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private lateinit var player: ExoPlayer
    
    @Inject
    lateinit var analyticsRepository: AnalyticsRepository

    private val serviceScope = CoroutineScope(Dispatchers.Main)
    
    // Analytics state
    private var currentSongId: String? = null
    private var songStartTime: Long = 0L
    private var totalDurationPlayed: Long = 0L

    override fun onCreate() {
        super.onCreate()
        Logger.d(Logger.Subsystem.PLAYBACK, "PlaybackService onCreate")

        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        player.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                flushAnalytics()
                currentSongId = mediaItem?.mediaId
                songStartTime = System.currentTimeMillis()
                totalDurationPlayed = 0L
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    songStartTime = System.currentTimeMillis()
                } else {
                    if (songStartTime > 0) {
                        totalDurationPlayed += (System.currentTimeMillis() - songStartTime)
                        songStartTime = 0L
                    }
                }
            }
            
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    flushAnalytics()
                }
            }
        })

        mediaSession = MediaSession.Builder(this, player).build()
    }

    private fun flushAnalytics() {
        val songId = currentSongId ?: return
        
        // If currently playing, add the latest chunk
        if (player.isPlaying && songStartTime > 0) {
            totalDurationPlayed += (System.currentTimeMillis() - songStartTime)
            songStartTime = System.currentTimeMillis()
        }

        val durationPlayed = totalDurationPlayed
        if (durationPlayed > 0) {
            serviceScope.launch {
                // If played more than 30s or a significant chunk
                if (durationPlayed >= 30_000L) {
                    analyticsRepository.recordPlaybackEvent(songId, durationPlayed)
                    analyticsRepository.incrementPlayCount(songId)
                } else {
                    // Update listening time without counting it as a new distinct play event
                    analyticsRepository.updateListeningTime(songId, durationPlayed)
                }
            }
        }
        totalDurationPlayed = 0L
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val p = mediaSession?.player
        if (p == null || !p.playWhenReady || p.mediaItemCount == 0 || p.playbackState == Player.STATE_ENDED) {
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        Logger.d(Logger.Subsystem.PLAYBACK, "PlaybackService onDestroy")
        flushAnalytics()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
