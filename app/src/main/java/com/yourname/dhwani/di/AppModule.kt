package com.yourname.dhwani.di

import android.app.Application
import android.content.ContentResolver
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import androidx.room.Room
import com.yourname.dhwani.data.local.AppDatabase
import com.yourname.dhwani.data.repository.AnalyticsRepositoryImpl
import com.yourname.dhwani.data.repository.PlaylistRepositoryImpl
import com.yourname.dhwani.data.repository.SongRepositoryImpl
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import com.yourname.dhwani.domain.repository.PlaylistRepository
import com.yourname.dhwani.domain.repository.SongRepository
import com.yourname.dhwani.prefs.UserPreferences
import com.yourname.dhwani.prefs.UserPreferencesSerializer
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Application.userPreferencesDataStore: DataStore<UserPreferences> by dataStore(
    fileName = "user_prefs.json",
    serializer = UserPreferencesSerializer
)

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(app: Application): AppDatabase =
        Room.databaseBuilder(app, AppDatabase::class.java, "dhwani.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideContentResolver(app: Application): ContentResolver = app.contentResolver

    @Provides
    @Singleton
    fun provideUserPreferencesDataStore(app: Application): DataStore<UserPreferences> =
        app.userPreferencesDataStore
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSongRepository(
        impl: SongRepositoryImpl
    ): SongRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(
        impl: PlaylistRepositoryImpl
    ): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindAnalyticsRepository(
        impl: AnalyticsRepositoryImpl
    ): AnalyticsRepository
}

