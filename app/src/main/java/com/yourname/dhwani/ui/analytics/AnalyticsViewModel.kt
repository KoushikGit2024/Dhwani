package com.yourname.dhwani.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import com.yourname.dhwani.domain.repository.SongRepository
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.data.local.entity.PlaybackEventEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

enum class TimeRange {
    DAILY, WEEKLY, MONTHLY, YEARLY
}

data class TrackStat(
    val song: Song,
    val playCount: Int,
    val listeningTimeMs: Long,
    val skipCount: Int
)

data class AlbumStat(
    val albumName: String,
    val artist: String,
    val playCount: Int,
    val listeningTimeMs: Long,
    val skipCount: Int
)

data class ArtistStat(
    val artistName: String,
    val playCount: Int,
    val listeningTimeMs: Long,
    val skipCount: Int
)

data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val selectedTimeRange: TimeRange = TimeRange.WEEKLY,
    val timeOffset: Int = 0, // 0 is current period, 1 is previous period, etc.
    val chartData: List<Pair<String, Long>> = emptyList(), // Label to DurationMs (Time-filtered)
    val timeOfDayDistribution: Map<String, Long> = emptyMap(), // Morning/Afternoon/Evening/Night (Time-filtered)
    val topTracks: List<TrackStat> = emptyList(), // All-time
    val mostSkippedTracks: List<TrackStat> = emptyList(), // All-time
    val topAlbums: List<AlbumStat> = emptyList(), // All-time
    val topArtists: List<ArtistStat> = emptyList(), // All-time
    val mostSkippedAlbums: List<AlbumStat> = emptyList(), // All-time
    val totalTimeListenedMs: Long = 0L, // All-time
    val totalSongsPlayed: Int = 0 // All-time
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
    private val songRepository: SongRepository
) : ViewModel() {

    private val _timeRange = MutableStateFlow(TimeRange.WEEKLY)
    private val _timeOffset = MutableStateFlow(0)
    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(_timeRange, _timeOffset) { range, offset ->
                range to offset
            }.collect { (range, offset) ->
                loadDataForRange(range, offset)
            }
        }
    }

    fun setTimeRange(range: TimeRange) {
        if (_timeRange.value != range) {
            _timeOffset.value = 0 // Reset offset when range changes
            _timeRange.value = range
        }
    }

    fun setTimeOffset(offset: Int) {
        _timeOffset.value = maxOf(0, offset)
    }

    private suspend fun loadDataForRange(range: TimeRange, offset: Int) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        val calendar = Calendar.getInstance()
        
        // End timestamp calculation
        when (range) {
            TimeRange.DAILY -> calendar.add(Calendar.DAY_OF_YEAR, -offset)
            TimeRange.WEEKLY -> calendar.add(Calendar.DAY_OF_YEAR, -7 * offset)
            TimeRange.MONTHLY -> calendar.add(Calendar.MONTH, -offset)
            TimeRange.YEARLY -> calendar.add(Calendar.YEAR, -offset)
        }
        val endMs = if (offset == 0) System.currentTimeMillis() else calendar.timeInMillis
        
        // Start timestamp calculation
        when (range) {
            TimeRange.DAILY -> calendar.add(Calendar.DAY_OF_YEAR, -1)
            TimeRange.WEEKLY -> calendar.add(Calendar.DAY_OF_YEAR, -7)
            TimeRange.MONTHLY -> calendar.add(Calendar.MONTH, -1)
            TimeRange.YEARLY -> calendar.add(Calendar.YEAR, -1)
        }
        val startMs = calendar.timeInMillis
        
        // 1. Fetch Data
        val events = analyticsRepository.getEventsBetween(startMs, endMs).first()
        val allAnalytics = analyticsRepository.getAllSongAnalytics().first()
        val localSongs = songRepository.getAllSongs() // Assuming this returns List<Song>
        
        // 2. Map Songs to Analytics (All-Time Stats)
        val localSongsMap = localSongs.associateBy { it.id }
        val trackStats = allAnalytics.mapNotNull { entity ->
            val song = localSongsMap[entity.mediaStoreId]
            if (song != null) {
                TrackStat(
                    song = song,
                    playCount = entity.playCount,
                    listeningTimeMs = entity.totalListeningTime ?: 0L, // Fallback to 0 if null
                    skipCount = entity.skipCount
                )
            } else null
        }
        
        // 3. Aggregate Album Data in-memory
        val albumStatsMap = mutableMapOf<String, AlbumStat>()
        for (stat in trackStats) {
            // Assuming Song model has album property, fallback to "Unknown"
            val albumName = stat.song.album ?: "Unknown Album"
            val artistName = stat.song.artist ?: "Unknown Artist"
            val key = "$albumName-$artistName"
            
            val current = albumStatsMap.getOrDefault(key, AlbumStat(albumName, artistName, 0, 0L, 0))
            albumStatsMap[key] = current.copy(
                playCount = current.playCount + stat.playCount,
                listeningTimeMs = current.listeningTimeMs + stat.listeningTimeMs,
                skipCount = current.skipCount + stat.skipCount
            )
        }
        val allAlbumStats = albumStatsMap.values.toList()
        
        // 3.5 Aggregate Artist Data in-memory
        val artistStatsMap = mutableMapOf<String, ArtistStat>()
        for (stat in trackStats) {
            val artistName = stat.song.artist ?: "Unknown Artist"
            val current = artistStatsMap.getOrDefault(artistName, ArtistStat(artistName, 0, 0L, 0))
            artistStatsMap[artistName] = current.copy(
                playCount = current.playCount + stat.playCount,
                listeningTimeMs = current.listeningTimeMs + stat.listeningTimeMs,
                skipCount = current.skipCount + stat.skipCount
            )
        }
        val allArtistStats = artistStatsMap.values.toList()
        
        // 4. Calculate Time-Bounded Chart Data
        val chartData = buildChartData(events, range)
        val timeOfDayDist = buildTimeOfDayDistribution(events)
        
        // 5. Update UI State
        
        kotlinx.coroutines.delay(250) // Artificial delay to prevent flash

        _uiState.value = _uiState.value.copy(
                isLoading = false,
                selectedTimeRange = range,
                timeOffset = offset,
                chartData = chartData,
                timeOfDayDistribution = timeOfDayDist,
                topTracks = trackStats.sortedByDescending { it.playCount }.take(10),
                mostSkippedTracks = trackStats.filter { it.skipCount > 0 }.sortedByDescending { it.skipCount }.take(5),
                topAlbums = allAlbumStats.sortedByDescending { it.playCount }.take(10),
                topArtists = allArtistStats.sortedByDescending { it.listeningTimeMs }.take(5), // Top 5 for pie chart
                mostSkippedAlbums = allAlbumStats.filter { it.skipCount > 0 }.sortedByDescending { it.skipCount }.take(5),
                totalTimeListenedMs = trackStats.sumOf { it.listeningTimeMs },
                totalSongsPlayed = trackStats.count { it.playCount > 0 }
            )
    }

    private fun buildTimeOfDayDistribution(events: List<PlaybackEventEntity>): Map<String, Long> {
        val distribution = mutableMapOf(
            "Morning" to 0L,
            "Afternoon" to 0L,
            "Evening" to 0L,
            "Night" to 0L
        )
        val cal = Calendar.getInstance()
        
        for (event in events) {
            cal.timeInMillis = event.timestamp
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            
            val category = when (hour) {
                in 6..11 -> "Morning"
                in 12..16 -> "Afternoon"
                in 17..20 -> "Evening"
                else -> "Night"
            }
            distribution[category] = distribution.getValue(category) + event.durationPlayedMs
        }
        return distribution
    }

    private fun buildChartData(events: List<PlaybackEventEntity>, range: TimeRange): List<Pair<String, Long>> {
        val grouped = mutableMapOf<String, Long>()
        val cal = Calendar.getInstance()
        
        for (event in events) {
            cal.timeInMillis = event.timestamp
            val key = when (range) {
                TimeRange.DAILY -> "${cal.get(Calendar.HOUR_OF_DAY)}:00"
                TimeRange.WEEKLY -> {
                    val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                    days[cal.get(Calendar.DAY_OF_WEEK) - 1]
                }
                TimeRange.MONTHLY -> "Week ${cal.get(Calendar.WEEK_OF_MONTH)}"
                TimeRange.YEARLY -> {
                    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                    months[cal.get(Calendar.MONTH)]
                }
            }
            grouped[key] = grouped.getOrDefault(key, 0L) + event.durationPlayedMs
        }
        
        val orderedKeys = when (range) {
            TimeRange.WEEKLY -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            TimeRange.YEARLY -> listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            else -> grouped.keys.sorted() 
        }
        
        return orderedKeys
            .map { it to grouped.getOrDefault(it, 0L) }
            .filter { it.second > 0 || range == TimeRange.WEEKLY || range == TimeRange.YEARLY }
    }
}