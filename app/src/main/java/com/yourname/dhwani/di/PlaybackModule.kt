package com.yourname.dhwani.di

import android.content.Context
import com.yourname.dhwani.domain.playback.PlaybackRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.yourname.dhwani.domain.repository.QueueRepository

@Module
@InstallIn(SingletonComponent::class)
object PlaybackModule {

    @Provides
    @Singleton
    fun providePlaybackRepository(
        @ApplicationContext context: Context,
        queueRepository: QueueRepository
    ): PlaybackRepository {
        return PlaybackRepository(context, queueRepository)
    }
}
