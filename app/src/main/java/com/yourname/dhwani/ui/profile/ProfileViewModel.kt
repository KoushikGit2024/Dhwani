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
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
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
    
    private val _timeRange = MutableStateFlow("Last 7 Days")
    val timeRange: StateFlow<String> = _timeRange.asStateFlow()
    
    fun setTimeRange(range: String) {
        _timeRange.value = range
    }

    private fun getDynamicLabels(range: String): List<Pair<String, Float>> {
        val calendar = Calendar.getInstance()
        return when(range) {
            "Last 7 Days" -> {
                val format = SimpleDateFormat("EEE", Locale.getDefault())
                val data = mutableListOf<Pair<String, Float>>()
                val mockValues = listOf(45f, 80f, 30f, 120f, 95f, 150f, 60f)
                calendar.add(Calendar.DAY_OF_YEAR, -6)
                for (i in 0..6) {
                    val label = if (i == 6) "Today" else format.format(calendar.time)
                    data.add(label to mockValues[i])
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
                data
            }
            "Last 4 Weeks" -> {
                val data = mutableListOf<Pair<String, Float>>()
                val mockValues = listOf(300f, 450f, 200f, 600f)
                for (i in 3 downTo 0) {
                    val label = if (i == 0) "This Wk" else "${i}w ago"
                    data.add(label to mockValues[3 - i])
                }
                data
            }
            "Last 6 Months" -> {
                val format = SimpleDateFormat("MMM", Locale.getDefault())
                val data = mutableListOf<Pair<String, Float>>()
                val mockValues = listOf(1200f, 1500f, 900f, 2100f, 1800f, 2400f)
                calendar.add(Calendar.MONTH, -5)
                for (i in 0..5) {
                    data.add(format.format(calendar.time) to mockValues[i])
                    calendar.add(Calendar.MONTH, 1)
                }
                data
            }
            else -> {
                val format = SimpleDateFormat("yyyy", Locale.getDefault())
                val data = mutableListOf<Pair<String, Float>>()
                val mockValues = listOf(5000f, 8000f, 7500f, 12000f)
                calendar.add(Calendar.YEAR, -3)
                for (i in 0..3) {
                    data.add(format.format(calendar.time) to mockValues[i])
                    calendar.add(Calendar.YEAR, 1)
                }
                data
            }
        }
    }

    val weeklyListeningData: StateFlow<List<Pair<String, Float>>> = _timeRange.map { range ->
        getDynamicLabels(range)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Represents [Completed Plays, Skipped Tracks]
    val playSkipRatio: StateFlow<List<Float>> = _timeRange.map { range ->
        when(range) {
            "Last 7 Days" -> listOf(75f, 25f)
            "Last 4 Weeks" -> listOf(80f, 20f)
            "Last 6 Months" -> listOf(65f, 35f)
            else -> listOf(90f, 10f)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Mock Data for Radar Chart
    val listeningProfile: StateFlow<List<Pair<String, Float>>> = _timeRange.map { range ->
        when(range) {
            "Last 7 Days" -> listOf("Acoustic" to 60f, "Energy" to 85f, "Danceability" to 70f, "Vocal" to 90f, "Chill" to 40f)
            "Last 4 Weeks" -> listOf("Acoustic" to 70f, "Energy" to 60f, "Danceability" to 80f, "Vocal" to 50f, "Chill" to 90f)
            "Last 6 Months" -> listOf("Acoustic" to 40f, "Energy" to 95f, "Danceability" to 90f, "Vocal" to 60f, "Chill" to 30f)
            else -> listOf("Acoustic" to 80f, "Energy" to 75f, "Danceability" to 65f, "Vocal" to 85f, "Chill" to 55f)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Mock Data for Line Chart (Playback history over time)
    val monthlyPlaybackHistory: StateFlow<List<Float>> = _timeRange.map { range ->
        when(range) {
            "Last 7 Days" -> listOf(10f, 25f, 15f, 40f, 35f, 60f, 50f)
            "Last 4 Weeks" -> listOf(10f, 25f, 15f, 40f, 35f, 60f, 50f, 80f, 75f, 100f)
            "Last 6 Months" -> listOf(50f, 40f, 60f, 80f, 120f, 90f)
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
