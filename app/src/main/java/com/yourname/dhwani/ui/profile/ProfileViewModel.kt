package com.yourname.dhwani.ui.profile

import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.prefs.UserPreferences
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import com.yourname.dhwani.domain.repository.SongRepository
import com.yourname.dhwani.domain.model.Song
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import com.yourname.dhwani.domain.repository.QueueRepository

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val dataStore: DataStore<UserPreferences>,
    private val analyticsRepository: AnalyticsRepository,
    private val songRepository: SongRepository,
    private val queueRepository: QueueRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val username: StateFlow<String> = dataStore.data
        .map { it.username }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = "User"
        )

    val avatarUri: StateFlow<String?> = dataStore.data
        .map { it.avatarUri }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = null
        )

    val bio: StateFlow<String> = dataStore.data
        .map { it.bio }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = "I love listening to music on Dhwani!"
        )

    val joinedDate: StateFlow<Long> = dataStore.data
        .map { it.joinedDate }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = System.currentTimeMillis()
        )

    val totalListeningTime: StateFlow<Long> = analyticsRepository.getTotalListeningTime()
        .map { it ?: 0L }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = 0L
        )

    val totalPlays: StateFlow<Int> = analyticsRepository.getTotalPlays()
        .map { it ?: 0 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = 0
        )

    val topTracks: StateFlow<List<Song>> = analyticsRepository.getTopTracks(5)
        .map { topEntities ->
            // In a real robust app, we should fetch songs by ID from SongRepository or MediaStore directly
            // For now, since SongRepository holds a flow of all songs, we'll just grab the snapshot
            val allSongs = songRepository.getAllSongs()
            topEntities.mapNotNull { entity ->
                allSongs.find { it.id == entity.mediaStoreId }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    fun setUsername(name: String) {
        viewModelScope.launch {
            dataStore.updateData { prefs ->
                prefs.copy(username = name)
            }
        }
    }

    fun setAvatarUri(uri: String?) {
        viewModelScope.launch {
            var finalUri = uri
            if (uri != null && uri.startsWith("content://")) {
                // Copy the file to internal storage so it persists
                finalUri = withContext(Dispatchers.IO) {
                    try {
                        val inputStream = context.contentResolver.openInputStream(Uri.parse(uri))
                        val file = File(context.filesDir, "profile_avatar.jpg")
                        val outputStream = FileOutputStream(file)
                        inputStream?.copyTo(outputStream)
                        inputStream?.close()
                        outputStream.close()
                        Uri.fromFile(file).toString()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        uri // fallback to original
                    }
                }
            }
            dataStore.updateData { prefs ->
                prefs.copy(avatarUri = finalUri)
            }
        }
    }

    fun setBio(newBio: String) {
        viewModelScope.launch {
            dataStore.updateData { prefs ->
                prefs.copy(bio = newBio)
            }
        }
    }

    fun playSong(song: Song) {
        viewModelScope.launch {
            queueRepository.setQueue(listOf(song), 0)
        }
    }
}
