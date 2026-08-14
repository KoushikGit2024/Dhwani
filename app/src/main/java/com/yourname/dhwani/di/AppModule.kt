package com.yourname.dhwani.di

import android.app.Application
import android.content.Context
import android.content.ContentResolver
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import androidx.room.Room
import com.yourname.dhwani.data.local.AppDatabase
import com.yourname.dhwani.data.repository.LocalAnalyticsRepository
import com.yourname.dhwani.data.repository.LocalPlaylistRepository
import com.yourname.dhwani.data.repository.LocalSongRepository
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import com.yourname.dhwani.domain.repository.PlaylistRepository
import com.yourname.dhwani.domain.repository.SongRepository
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.data.repository.LocalQueueRepository
import com.yourname.dhwani.domain.repository.SettingsRepository
import com.yourname.dhwani.prefs.UserPreferences
import com.yourname.dhwani.prefs.UserPreferencesSerializer
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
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
            .addMigrations(
                AppDatabase.MIGRATION_5_6, 
                AppDatabase.MIGRATION_6_7, 
                AppDatabase.MIGRATION_7_8, 
                AppDatabase.MIGRATION_8_9,
                AppDatabase.MIGRATION_9_10
            )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideContentResolver(app: Application): ContentResolver = app.contentResolver

    @Provides
    @Singleton
    fun provideUserPreferencesDataStore(app: Application): DataStore<UserPreferences> =
        app.userPreferencesDataStore

    @Provides
    @Singleton
    fun providePlaylistDao(appDatabase: AppDatabase) = appDatabase.playlistDao()

    @Provides
    @Singleton
    fun provideSongAnalyticsDao(appDatabase: AppDatabase) = appDatabase.songAnalyticsDao()

    @Provides
    @Singleton
    fun providePlaybackEventDao(appDatabase: AppDatabase) = appDatabase.playbackEventDao()

    @Provides
    @Singleton
    fun provideSongDao(appDatabase: AppDatabase) = appDatabase.songDao()

    @Provides
    @Singleton
    fun provideSearchHistoryDao(appDatabase: AppDatabase) = appDatabase.searchHistoryDao()

    @Provides
    @Singleton
    fun provideFolderConfigDao(appDatabase: AppDatabase) = appDatabase.folderConfigDao()

    @Provides
    @Singleton
    fun provideBlacklistedSongDao(appDatabase: AppDatabase) = appDatabase.blacklistedSongDao()

    @Provides
    @Singleton
    fun provideSettingsRepository(@ApplicationContext context: Context): SettingsRepository {
        return com.yourname.dhwani.data.repository.LocalSettingsRepository(context)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSongRepository(
        impl: LocalSongRepository
    ): SongRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(
        impl: LocalPlaylistRepository
    ): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindAnalyticsRepository(
        impl: LocalAnalyticsRepository
    ): AnalyticsRepository

    @Binds
    @Singleton
    abstract fun bindQueueRepository(
        impl: LocalQueueRepository
    ): QueueRepository

    @Binds
    @Singleton
    abstract fun bindSearchRepository(
        impl: com.yourname.dhwani.data.repository.LocalSearchRepository
    ): com.yourname.dhwani.domain.repository.SearchRepository
}

