package com.yourname.dhwani.service

import android.app.PendingIntent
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
import kotlinx.coroutines.cancel
import androidx.media3.common.MediaItem
import com.yourname.dhwani.core.utils.Logger

@AndroidEntryPoint
class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private lateinit var player: ExoPlayer
    
    @Inject
    lateinit var analyticsRepository: AnalyticsRepository

    @Inject
    lateinit var audioVisualizerManager: com.yourname.dhwani.domain.playback.AudioVisualizerManager

    @Inject
    lateinit var sleepTimerManager: com.yourname.dhwani.domain.playback.SleepTimerManager

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    
    // Analytics state
    private var currentSongId: String? = null
    private var songStartTime: Long = 0L
    private var totalDurationPlayed: Long = 0L

    override fun onCreate() {
        super.onCreate()
        
        sleepTimerManager.setTimerFinishedCallback {
            if (::player.isInitialized) {
                player.pause()
            }
        }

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
                flushAnalytics(reason)
                currentSongId = mediaItem?.mediaId
                songStartTime = android.os.SystemClock.elapsedRealtime()
                totalDurationPlayed = 0L
                
                // Attach visualizer to new audio session if needed
                audioVisualizerManager.attach(player.audioSessionId)
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                audioVisualizerManager.attach(audioSessionId)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    songStartTime = android.os.SystemClock.elapsedRealtime()
                } else {
                    if (songStartTime > 0) {
                        totalDurationPlayed += (android.os.SystemClock.elapsedRealtime() - songStartTime)
                        songStartTime = 0L
                    }
                }
            }
            
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    flushAnalytics(Player.MEDIA_ITEM_TRANSITION_REASON_AUTO)
                }
            }
        })

        val intent = Intent(this, com.yourname.dhwani.ui.MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(pendingIntent)
            .build()
    }

    private fun flushAnalytics(transitionReason: Int? = null) {
        val songId = currentSongId ?: return
        
        // If currently playing, add the latest chunk
        if (player.isPlaying && songStartTime > 0) {
            totalDurationPlayed += (android.os.SystemClock.elapsedRealtime() - songStartTime)
            songStartTime = android.os.SystemClock.elapsedRealtime()
        }

        val durationPlayed = totalDurationPlayed
        val songDuration = player.duration.coerceAtLeast(1L) // Avoid div by zero

        if (durationPlayed > 0) {
            serviceScope.launch {
                // Always update listening time
                analyticsRepository.updateListeningTime(songId, durationPlayed)
                analyticsRepository.recordPlaybackEvent(songId, durationPlayed)

                // Skip Logic: Next/Prev clicked AND played < 20%
                if (transitionReason == Player.MEDIA_ITEM_TRANSITION_REASON_SEEK || 
                    transitionReason == Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED) {
                    
                    val percentPlayed = durationPlayed.toFloat() / songDuration
                    if (percentPlayed < 0.2f && durationPlayed < 15_000L) {
                        analyticsRepository.incrementSkipCount(songId)
                    }
                }
                
                // Play Logic: Played > 30s or > 20%
                if (durationPlayed >= 30_000L || (durationPlayed.toFloat() / songDuration) >= 0.2f) {
                    analyticsRepository.incrementPlayCount(songId)
                }

                // Completion Logic: Song ended naturally
                if (transitionReason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                    analyticsRepository.incrementCompletionCount(songId)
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
        audioVisualizerManager.release()
        flushAnalytics(null)
        sleepTimerManager.setTimerFinishedCallback {} // Clear callback to prevent IllegalStateException
        serviceScope.cancel() // Prevent memory leak
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
