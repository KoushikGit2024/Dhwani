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
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "User"
        )

    val avatarUri: StateFlow<String?> = dataStore.data
        .map { it.avatarUri }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val bio: StateFlow<String> = dataStore.data
        .map { it.bio }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "I love listening to music on Dhwani!"
        )

    val joinedDate: StateFlow<Long> = dataStore.data
        .map { it.joinedDate }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = System.currentTimeMillis()
        )

    val isLoading: StateFlow<Boolean> = flow {
        emit(true)
        kotlinx.coroutines.delay(250) // Artificial delay to prevent flash
        emit(false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val totalListeningTime: StateFlow<Long> = analyticsRepository.getTotalListeningTime()
        .map { it ?: 0L }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )

    val totalPlays: StateFlow<Int> = analyticsRepository.getTotalPlays()
        .map { it ?: 0 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val topTracks: StateFlow<List<Song>> = analyticsRepository.getTopTracks(5)
        .map { topEntities ->
            val ids = topEntities.map { it.mediaStoreId }
            val songMap = songRepository.getSongsByIds(ids).associateBy { it.id }
            topEntities.mapNotNull { songMap[it.mediaStoreId] }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Mock Data for Charts ---
    // In a production environment, this would query the local database for playback events.
    
    private val _timeRange = MutableStateFlow("Current")
    val timeRange: StateFlow<String> = _timeRange.asStateFlow()
    
    fun setTimeRange(range: String) {
        _timeRange.value = range
    }

    val weeklyListeningData: StateFlow<List<Pair<String, Float>>> = _timeRange.map { range ->
        when(range) {
            "Current" -> listOf("6 days ago" to 45f, "5 days ago" to 80f, "4 days ago" to 30f, "3 days ago" to 120f, "2 days ago" to 95f, "1 day ago" to 150f, "Today" to 60f)
            "Weekly" -> listOf("3 weeks ago" to 300f, "2 weeks ago" to 450f, "1 week ago" to 200f, "This week" to 600f)
            "Monthly" -> listOf("5 months ago" to 1200f, "4 months ago" to 1500f, "3 months ago" to 900f, "2 months ago" to 2100f, "1 month ago" to 1800f, "This month" to 2400f)
            else -> listOf("3 years ago" to 5000f, "2 years ago" to 8000f, "1 year ago" to 7500f, "This year" to 12000f)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Represents [Completed Plays, Skipped Tracks]
    val playSkipRatio: StateFlow<List<Float>> = _timeRange.map { range ->
        when(range) {
            "Current" -> listOf(75f, 25f)
            "Weekly" -> listOf(80f, 20f)
            "Monthly" -> listOf(65f, 35f)
            else -> listOf(90f, 10f)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Mock Data for Radar Chart
    val listeningProfile: StateFlow<List<Pair<String, Float>>> = _timeRange.map { range ->
        when(range) {
            "Current" -> listOf("Acoustic" to 60f, "Energy" to 85f, "Danceability" to 70f, "Vocal" to 90f, "Chill" to 40f)
            "Weekly" -> listOf("Acoustic" to 70f, "Energy" to 60f, "Danceability" to 80f, "Vocal" to 50f, "Chill" to 90f)
            "Monthly" -> listOf("Acoustic" to 40f, "Energy" to 95f, "Danceability" to 90f, "Vocal" to 60f, "Chill" to 30f)
            else -> listOf("Acoustic" to 80f, "Energy" to 75f, "Danceability" to 65f, "Vocal" to 85f, "Chill" to 55f)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Mock Data for Line Chart (Playback history over time)
    val monthlyPlaybackHistory: StateFlow<List<Float>> = _timeRange.map { range ->
        when(range) {
            "Current" -> listOf(10f, 25f, 15f, 40f, 35f, 60f, 50f)
            "Weekly" -> listOf(10f, 25f, 15f, 40f, 35f, 60f, 50f, 80f, 75f, 100f)
            "Monthly" -> listOf(50f, 40f, 60f, 80f, 120f, 90f)
            else -> listOf(100f, 300f, 200f, 400f, 600f, 500f, 800f, 700f)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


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
