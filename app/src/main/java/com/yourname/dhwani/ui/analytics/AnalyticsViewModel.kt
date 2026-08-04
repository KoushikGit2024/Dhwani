package com.yourname.dhwani.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import com.yourname.dhwani.domain.repository.SongRepository
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.data.local.entity.SongAnalyticsEntity
import com.yourname.dhwani.data.local.entity.PlaybackEventEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

enum class TimeRange {
    DAILY, WEEKLY, MONTHLY, YEARLY
}

data class AnalyticsUiState(
    val selectedTimeRange: TimeRange = TimeRange.WEEKLY,
    val chartData: List<Pair<String, Long>> = emptyList(), // Label to DurationMs
    val topTracks: List<Pair<Song, Int>> = emptyList(), // Song to PlayCount
    val totalTimeListenedMs: Long = 0L,
    val totalSongsPlayed: Int = 0
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
    private val songRepository: SongRepository
) : ViewModel() {

    private val _timeRange = MutableStateFlow(TimeRange.WEEKLY)

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _timeRange.collect { range ->
                loadDataForRange(range)
            }
        }
    }

    fun setTimeRange(range: TimeRange) {
        _timeRange.value = range
    }

    private suspend fun loadDataForRange(range: TimeRange) {
        val calendar = Calendar.getInstance()
        when (range) {
            TimeRange.DAILY -> calendar.add(Calendar.DAY_OF_YEAR, -1)
            TimeRange.WEEKLY -> calendar.add(Calendar.DAY_OF_YEAR, -7)
            TimeRange.MONTHLY -> calendar.add(Calendar.MONTH, -1)
            TimeRange.YEARLY -> calendar.add(Calendar.YEAR, -1)
        }
        val sinceMs = calendar.timeInMillis
        
        val events = analyticsRepository.getEventsSince(sinceMs).first()
        val topTrackEntities = analyticsRepository.getTopTracks(10).first()
        
        val localSongs = songRepository.getAllSongs()
        val topTracks = topTrackEntities.mapNotNull { entity ->
            val song = localSongs.find { it.id == entity.mediaStoreId }
            if (song != null) song to entity.playCount else null
        }
        
        val chartData = buildChartData(events, range)
        val totalTime = events.sumOf { it.durationPlayedMs }
        val totalSongs = events.distinctBy { it.songId }.size
        
        _uiState.value = AnalyticsUiState(
            selectedTimeRange = range,
            chartData = chartData,
            topTracks = topTracks,
            totalTimeListenedMs = totalTime,
            totalSongsPlayed = totalSongs
        )
    }

    private fun buildChartData(events: List<PlaybackEventEntity>, range: TimeRange): List<Pair<String, Long>> {
        // Grouping events based on the time range to create chart points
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
        
        // Ensure consistent order based on standard ranges
        val orderedKeys = when (range) {
            TimeRange.WEEKLY -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            TimeRange.YEARLY -> listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            else -> grouped.keys.sorted() // Simple alphabetical or numerical sort for daily/monthly
        }
        
        return orderedKeys.map { it to grouped.getOrDefault(it, 0L) }.filter { it.second > 0 || range == TimeRange.WEEKLY || range == TimeRange.YEARLY }
    }
}
