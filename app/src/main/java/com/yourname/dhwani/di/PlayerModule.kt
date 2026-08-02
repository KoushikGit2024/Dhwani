package com.yourname.dhwani.di

import android.app.Application
import androidx.media3.common.AudioAttributes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
// import com.yourname.dhwani.player.ExoPlayerManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@UnstableApi
@Module
@InstallIn(SingletonComponent::class)
object PlayerModule {

    @Provides
    @Singleton
    fun provideExoPlayer(app: Application): ExoPlayer =
        ExoPlayer.Builder(app)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(androidx.media3.common.C.USAGE_MEDIA)
                    .setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()

    @Provides
    @Singleton
    fun provideMediaSession(app: Application, player: ExoPlayer): MediaSession =
        MediaSession.Builder(app, player).build()

// ponytail: Commented out ExoPlayerManager because the target class was deleted.
// Ceiling: Hilt cannot inject ExoPlayerManager. Upgrade Path: Restore this binding in Milestone 3 when ExoPlayerManager is rebuilt.
/*
    @Provides
    @Singleton
    fun provideExoPlayerManager(
        app: Application,
        player: ExoPlayer,
        mediaSession: MediaSession
    ): ExoPlayerManager = ExoPlayerManager(app, player, mediaSession)
*/
}

