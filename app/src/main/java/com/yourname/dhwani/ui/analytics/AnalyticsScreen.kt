package com.yourname.dhwani.ui.analytics

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.atan2
import com.yourname.dhwani.ui.components.StatGlassCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    onBackClick: () -> Unit,
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val surfaceColor = MaterialTheme.colorScheme.background
    val gradientBrush = remember(surfaceColor) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1E88E5).copy(alpha = 0.15f), // subtle blue tint at top
                surfaceColor,
                surfaceColor
            ),
            startY = 0f,
            endY = 1000f
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Analytics", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = gradientBrush)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(bottom = 32.dp)) {
                    TimeRangeSelector(
                        selectedRange = uiState.selectedTimeRange,
                        onRangeSelected = { viewModel.setTimeRange(it) }
                    )
                    
                    TimeOffsetNavigator(
                        timeOffset = uiState.timeOffset,
                        timeRange = uiState.selectedTimeRange,
                        onOffsetChange = { viewModel.setTimeOffset(it) }
                    )
                }

                androidx.compose.animation.Crossfade(targetState = uiState.isLoading, label = "analytics_crossfade") { loading ->
                    if (loading) {
                        Column(verticalArrangement = Arrangement.spacedBy(32.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                com.yourname.dhwani.ui.components.NeonSquareMediaSkeleton(count = 2, modifier = Modifier.weight(1f))
                            }
                            Box(modifier = Modifier.fillMaxWidth().height(250.dp), contentAlignment = Alignment.Center) {
                                com.yourname.dhwani.ui.components.NeonLoadingSpinner()
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(32.dp),
                            contentPadding = PaddingValues(bottom = 32.dp)
                        ) {
                            item {
                SummaryCards(
                    totalTimeMs = uiState.totalTimeListenedMs,
                    totalSongs = uiState.totalSongsPlayed
                )
            }

            item {
                SectionHeader("Listening Trends", "Based on your selected time range")
                StatGlassCard {
                    InteractiveListeningTrendsChart(
                        data = uiState.chartData,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    )
                }
            }

            item {
                SectionHeader("Time of Day", "When do you listen the most?")
                StatGlassCard {
                    TimeOfDayPieChart(
                        data = uiState.timeOfDayDistribution,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    )
                }
            }

            item {
                SectionHeader("Top Tracks (All Time)", "Your most played songs")
                TrackStatList(tracks = uiState.topTracks)
            }

            item {
                SectionHeader("Top Artists (All Time)", "Your favorite artists")
                StatGlassCard {
                    TopArtistsPieChart(
                        artists = uiState.topArtists,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    )
                }
            }

            item {
                SectionHeader("Top Albums (All Time)", "Your favorite collections")
                AlbumStatList(albums = uiState.topAlbums)
            }
            
            item {
                SectionHeader("Most Skipped Tracks", "Songs you tend to pass on")
                TrackStatList(tracks = uiState.mostSkippedTracks, showSkips = true)
            }

            item {
                SectionHeader("Most Skipped Albums", "Albums you tend to pass on")
                AlbumStatList(albums = uiState.mostSkippedAlbums, showSkips = true)
            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeRangeSelector(selectedRange: TimeRange, onRangeSelected: (TimeRange) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(TimeRange.values().toList()) { range ->
            FilterChip(
                selected = range == selectedRange,
                onClick = { onRangeSelected(range) },
                label = { Text(range.name.lowercase().replaceFirstChar { it.uppercase() }) },
                shape = RoundedCornerShape(50)
            )
        }
    }
}

@Composable
fun TimeOffsetNavigator(
    timeOffset: Int,
    timeRange: TimeRange,
    onOffsetChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onOffsetChange(timeOffset + 1) }) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "Previous")
        }
        
        Text(
            text = when (timeRange) {
                TimeRange.DAILY -> when {
                    timeOffset == 0 -> "Today"
                    timeOffset == 1 -> "Yesterday"
                    else -> "$timeOffset days ago"
                }
                TimeRange.WEEKLY -> when {
                    timeOffset == 0 -> "This Week"
                    timeOffset == 1 -> "Last Week"
                    else -> "$timeOffset weeks ago"
                }
                TimeRange.MONTHLY -> when {
                    timeOffset == 0 -> "This Month"
                    timeOffset == 1 -> "Last Month"
                    else -> "$timeOffset months ago"
                }
                TimeRange.YEARLY -> when {
                    timeOffset == 0 -> "This Year"
                    timeOffset == 1 -> "Last Year"
                    else -> "$timeOffset years ago"
                }
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        IconButton(
            onClick = { onOffsetChange(timeOffset - 1) },
            enabled = timeOffset > 0
        ) {
            Icon(Icons.Default.ChevronRight, contentDescription = "Next")
        }
    }
}

@Composable
fun SummaryCards(totalTimeMs: Long, totalSongs: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StatGlassCard(modifier = Modifier.weight(1f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("All-Time Listening", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Text(formatDuration(totalTimeMs), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
        }
        
        StatGlassCard(modifier = Modifier.weight(1f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Unique Songs", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Text("$totalSongs", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun InteractiveListeningTrendsChart(data: List<Pair<String, Long>>, modifier: Modifier = Modifier) {
    if (data.isEmpty()) {
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
            Text("Not enough data to display trends.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val maxDuration = data.maxOfOrNull { it.second }?.coerceAtLeast(1L) ?: 1L
    
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val textMeasurer = rememberTextMeasurer()

    val animationProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "Chart Animation"
    )

    Canvas(
        modifier = modifier.pointerInput(data) {
            detectTapGestures { offset ->
                val barWidth = size.width / (data.size * 2f)
                val spacing = barWidth
                val clickedIndex = (offset.x / (barWidth + spacing)).toInt()
                if (clickedIndex in data.indices) {
                    selectedIndex = if (selectedIndex == clickedIndex) null else clickedIndex
                }
            }
        }
    ) {
        val barWidth = size.width / (data.size * 2f)
        val spacing = barWidth

        data.forEachIndexed { index, pair ->
            val fraction = pair.second.toFloat() / maxDuration.toFloat()
            val targetHeight = fraction * (size.height - 40.dp.toPx())
            val barHeight = targetHeight * animationProgress
            val xOffset = index * (barWidth + spacing) + spacing / 2
            val isSelected = selectedIndex == index

            // Draw Background Track
            drawRoundRect(
                color = surfaceColor.copy(alpha = 0.3f),
                topLeft = Offset(xOffset, 40.dp.toPx()),
                size = Size(barWidth, size.height - 40.dp.toPx()),
                cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
            )

            // Draw Actual Bar
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = if (isSelected) listOf(primaryColor, primaryColor) 
                             else listOf(primaryColor.copy(alpha = 0.6f), primaryColor)
                ),
                topLeft = Offset(xOffset, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
            )

            // Draw Label
            val labelText = if (pair.first.startsWith("Week ")) pair.first.replace("Week ", "Wk") else pair.first
            val displayLabel = if (data.size > 7 && labelText.length > 4) labelText.take(3) else labelText
            val labelStyle = TextStyle(color = onSurface, fontSize = 10.sp)
            val labelSize = textMeasurer.measure(text = displayLabel, style = labelStyle).size
            
            drawText(
                textMeasurer = textMeasurer,
                text = displayLabel,
                topLeft = Offset(xOffset + barWidth/2 - labelSize.width / 2f, size.height - 20.dp.toPx()),
                style = labelStyle
            )

            // Draw Tooltip if selected
            if (isSelected) {
                val durationText = formatDuration(pair.second)
                val tooltipStyle = TextStyle(color = onSurface, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                val tooltipSize = textMeasurer.measure(text = durationText, style = tooltipStyle).size
                drawText(
                    textMeasurer = textMeasurer,
                    text = durationText,
                    topLeft = Offset(xOffset + barWidth/2 - tooltipSize.width / 2f, size.height - barHeight - 40.dp.toPx()),
                    style = tooltipStyle
                )
            }
        }
    }
}

@Composable
fun TimeOfDayPieChart(data: Map<String, Long>, modifier: Modifier = Modifier) {
    if (data.values.all { it == 0L }) {
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
            Text("No listening data for this period.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val totalDuration = data.values.sum().coerceAtLeast(1L)
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    
    val colors = listOf(
        Color(0xFFFFB74D), // Morning - Orange
        Color(0xFF64B5F6), // Afternoon - Blue
        Color(0xFF9575CD), // Evening - Purple
        Color(0xFF455A64)  // Night - Dark Gray
    )
    val textMeasurer = rememberTextMeasurer()
    val onSurface = MaterialTheme.colorScheme.onSurface

    val animationProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "Pie Chart Animation"
    )

    Canvas(
        modifier = modifier.pointerInput(data) {
            detectTapGestures { offset ->
                val center = Offset(size.width / 2f, size.height / 2f)
                val dx = offset.x - center.x
                val dy = offset.y - center.y
                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                if (angle < 0) angle += 360f // Normalize to 0-360
                
                // Adjust for -90 degree starting point
                angle = (angle + 90f) % 360f

                var currentAngle = 0f
                for ((index, entry) in data.entries.withIndex()) {
                    val sweepAngle = (entry.value.toFloat() / totalDuration) * 360f
                    if (angle in currentAngle..(currentAngle + sweepAngle)) {
                        selectedCategory = if (selectedCategory == entry.key) null else entry.key
                        break
                    }
                    currentAngle += sweepAngle
                }
            }
        }
    ) {
        val chartSize = size.minDimension * 0.8f
        val topLeft = Offset((size.width - chartSize) / 2, (size.height - chartSize) / 2)
        var startAngle = -90f // Start at top

        data.entries.forEachIndexed { index, entry ->
            val sweepAngle = (entry.value.toFloat() / totalDuration) * 360f * animationProgress
            val isSelected = selectedCategory == entry.key
            val sweepModifier = if (isSelected) 1.1f else 1f // Slight pop-out effect scaling

            drawArc(
                color = colors[index % colors.size].copy(alpha = if (selectedCategory == null || isSelected) 1f else 0.4f),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false, // Donut chart
                topLeft = Offset(topLeft.x - (if(isSelected) 10f else 0f), topLeft.y - (if(isSelected) 10f else 0f)),
                size = Size(chartSize * sweepModifier, chartSize * sweepModifier),
                style = Stroke(width = chartSize / 3) // Thickness of donut
            )
            startAngle += sweepAngle
        }

        // Center Text
        val centerText = selectedCategory?.let { category ->
            "$category\n${formatDuration(data[category] ?: 0L)}"
        } ?: "Tap a slice"

        drawText(
            textMeasurer = textMeasurer,
            text = centerText,
            topLeft = Offset(
                size.width / 2 - textMeasurer.measure(centerText).size.width / 2, 
                size.height / 2 - textMeasurer.measure(centerText).size.height / 2
            ),
            style = TextStyle(color = onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        )
    }
}

@Composable
fun TopArtistsPieChart(artists: List<com.yourname.dhwani.ui.analytics.ArtistStat>, modifier: Modifier = Modifier) {
    if (artists.isEmpty() || artists.all { it.listeningTimeMs == 0L }) {
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
            Text("No artist data available.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val totalDuration = artists.sumOf { it.listeningTimeMs }.coerceAtLeast(1L)
    var selectedArtist by remember { mutableStateOf<String?>(null) }
    
    val colors = listOf(
        Color(0xFFEF5350), // Red
        Color(0xFF42A5F5), // Blue
        Color(0xFF66BB6A), // Green
        Color(0xFFFFA726), // Orange
        Color(0xFFAB47BC)  // Purple
    )
    val textMeasurer = rememberTextMeasurer()
    val onSurface = MaterialTheme.colorScheme.onSurface

    val animationProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "Top Artists Pie Chart Animation"
    )

    Canvas(
        modifier = modifier.pointerInput(artists) {
            detectTapGestures { offset ->
                val center = Offset(size.width / 2f, size.height / 2f)
                val dx = offset.x - center.x
                val dy = offset.y - center.y
                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                if (angle < 0) angle += 360f // Normalize to 0-360
                
                // Adjust for -90 degree starting point
                angle = (angle + 90f) % 360f

                var currentAngle = 0f
                for ((index, entry) in artists.withIndex()) {
                    val sweepAngle = (entry.listeningTimeMs.toFloat() / totalDuration) * 360f
                    if (angle in currentAngle..(currentAngle + sweepAngle)) {
                        selectedArtist = if (selectedArtist == entry.artistName) null else entry.artistName
                        break
                    }
                    currentAngle += sweepAngle
                }
            }
        }
    ) {
        val chartSize = size.minDimension * 0.8f
        val topLeft = Offset((size.width - chartSize) / 2f, (size.height - chartSize) / 2f)
        var startAngle = -90f // Start at top

        artists.forEachIndexed { index, entry ->
            val sweepAngle = (entry.listeningTimeMs.toFloat() / totalDuration) * 360f * animationProgress
            val isSelected = selectedArtist == entry.artistName
            val sweepModifier = if (isSelected) 1.1f else 1f // Slight pop-out effect scaling

            drawArc(
                color = colors[index % colors.size].copy(alpha = if (selectedArtist == null || isSelected) 1f else 0.4f),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false, // Donut chart
                topLeft = Offset(topLeft.x - (if(isSelected) 10f else 0f), topLeft.y - (if(isSelected) 10f else 0f)),
                size = Size(chartSize * sweepModifier, chartSize * sweepModifier),
                style = Stroke(width = chartSize / 3f) // Thickness of donut
            )
            startAngle += sweepAngle
        }

        // Center Text
        val centerText = selectedArtist?.let { artist ->
            val artistStat = artists.find { it.artistName == artist }
            val duration = artistStat?.listeningTimeMs ?: 0L
            "$artist\n${formatDuration(duration)}"
        } ?: "Tap a slice"

        drawText(
            textMeasurer = textMeasurer,
            text = centerText,
            topLeft = Offset(
                size.width / 2f - textMeasurer.measure(centerText).size.width / 2f, 
                size.height / 2f - textMeasurer.measure(centerText).size.height / 2f
            ),
            style = TextStyle(color = onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        )
    }
}

@Composable
fun TrackStatList(tracks: List<TrackStat>, showSkips: Boolean = false) {
    if (tracks.isEmpty()) {
        Text("No tracks available.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tracks.forEachIndexed { index, stat ->
            StatGlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Text(
                    text = "#${index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stat.song.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                    val subText = if (showSkips) {
                        "${stat.song.artist} • ${stat.skipCount} skips"
                    } else {
                        "${stat.song.artist} • ${stat.playCount} plays • ${formatDuration(stat.listeningTimeMs)}"
                    }
                    Text(text = subText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            }
        }
    }
}

@Composable
fun AlbumStatList(albums: List<AlbumStat>, showSkips: Boolean = false) {
    if (albums.isEmpty()) {
        Text("No albums available.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        albums.forEachIndexed { index, stat ->
            StatGlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Text(
                    text = "#${index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stat.albumName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                    val subText = if (showSkips) {
                        "${stat.artist} • ${stat.skipCount} skips"
                    } else {
                        "${stat.artist} • ${stat.playCount} plays • ${formatDuration(stat.listeningTimeMs)}"
                    }
                    Text(text = subText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            }
        }
    }
}

// Utility to nicely format milliseconds into hours and minutes
private fun formatDuration(ms: Long): String {
    val totalMinutes = ms / (1000 * 60)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}