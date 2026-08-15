package com.yourname.dhwani.ui.nowplaying

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material3.rememberModalBottomSheetState
import com.yourname.dhwani.ui.queue.QueueBottomSheetContent
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.FlowPreview
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.playback.PlaybackState
import com.yourname.dhwani.ui.components.ArtworkImage
import com.yourname.dhwani.ui.navigation.MainViewModel
import java.util.Locale

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.NowPlayingScreen(
    onBackClick: () -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: MainViewModel = hiltViewModel()
) {
    val currentSongIndex by viewModel.currentSongIndex.collectAsStateWithLifecycle()
    val currentQueue by viewModel.currentQueue.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val currentPositionFlow = viewModel.currentPosition
    val duration by viewModel.duration.collectAsStateWithLifecycle()
    val shuffleModeEnabled by viewModel.shuffleModeEnabled.collectAsStateWithLifecycle()
    val repeatMode by viewModel.repeatMode.collectAsStateWithLifecycle()
    val fftData by viewModel.audioVisualizerManager.fftData.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.audioVisualizerManager.retry()
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
        }
    }

    val currentSong = remember(currentSongIndex, currentQueue) {
        if (currentSongIndex in currentQueue.indices) currentQueue[currentSongIndex] else null
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    @OptIn(ExperimentalMaterial3Api::class)
    var showQueueSheet by rememberSaveable { mutableStateOf(false) }
    @OptIn(ExperimentalMaterial3Api::class)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    @OptIn(ExperimentalMaterial3Api::class)
    var showSleepTimerSheet by rememberSaveable { mutableStateOf(false) }
    @OptIn(ExperimentalMaterial3Api::class)
    val sleepTimerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    
    val timeLeftMillis by viewModel.sleepTimerManager.timeLeftMillis.collectAsStateWithLifecycle()

    val view = androidx.compose.ui.platform.LocalView.current
    val hapticClick = { view.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK) }

    val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
    var dynamicColorScheme by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<androidx.compose.material3.ColorScheme?>(null) }
    
    LaunchedEffect(currentSong?.artworkUri, isSystemDark) {
        kotlinx.coroutines.delay(150)
        dynamicColorScheme = com.yourname.dhwani.ui.theme.extractDynamicColorScheme(
            context = context,
            imageUri = currentSong?.artworkUri,
            isDarkTheme = isSystemDark
        )
    }

    MaterialTheme(
        colorScheme = dynamicColorScheme ?: MaterialTheme.colorScheme
    ) {
        Box(
            modifier = Modifier.fillMaxSize().systemBarsPadding()
        ) {
            com.yourname.dhwani.ui.components.AmbientBackground(
                artworkUri = currentSong?.artworkUri
            )
        if (showQueueSheet) {
            @OptIn(ExperimentalMaterial3Api::class)
            com.yourname.dhwani.ui.components.NeonBottomSheet(
                onDismissRequest = { showQueueSheet = false },
                sheetState = sheetState
            ) {
                QueueBottomSheetContent(
                    onSongClick = { showQueueSheet = false }
                )
            }
        }

            if (showSleepTimerSheet) {
                @OptIn(ExperimentalMaterial3Api::class)
                com.yourname.dhwani.ui.components.SleepTimerBottomSheet(
                    onDismissRequest = { showSleepTimerSheet = false },
                    sheetState = sleepTimerSheetState,
                    onSetTimer = { mins -> viewModel.sleepTimerManager.startTimer(mins) }
                )
            }

        if (isLandscape) {
            NowPlayingLandscapeLayout(
                currentSong = currentSong,
                playbackState = playbackState,
                currentPositionFlow = currentPositionFlow,
                duration = duration,
                onBackClick = onBackClick,
                onPlayPauseClick = { hapticClick(); viewModel.playPause() },
                onNextClick = { hapticClick(); viewModel.next() },
                onPreviousClick = { hapticClick(); viewModel.previous() },
                onSeek = { viewModel.seekTo(it) },
                onShuffleClick = { hapticClick(); viewModel.toggleShuffle() },
                onRepeatClick = { hapticClick(); viewModel.toggleRepeat() },
                shuffleModeEnabled = shuffleModeEnabled,
                repeatMode = repeatMode,
                onQueueClick = { hapticClick(); showQueueSheet = true },
                onSleepTimerClick = { hapticClick(); showSleepTimerSheet = true },
                timeLeftMillis = timeLeftMillis,
                animatedVisibilityScope = animatedVisibilityScope,
                fftData = fftData
            )
        } else {
            NowPlayingPortraitLayout(
                currentSong = currentSong,
                playbackState = playbackState,
                currentPositionFlow = currentPositionFlow,
                duration = duration,
                onBackClick = onBackClick,
                onPlayPauseClick = { hapticClick(); viewModel.playPause() },
                onNextClick = { hapticClick(); viewModel.next() },
                onPreviousClick = { hapticClick(); viewModel.previous() },
                onSeek = { viewModel.seekTo(it) },
                onShuffleClick = { hapticClick(); viewModel.toggleShuffle() },
                onRepeatClick = { hapticClick(); viewModel.toggleRepeat() },
                shuffleModeEnabled = shuffleModeEnabled,
                repeatMode = repeatMode,
                onQueueClick = { hapticClick(); showQueueSheet = true },
                onSleepTimerClick = { hapticClick(); showSleepTimerSheet = true },
                timeLeftMillis = timeLeftMillis,
                animatedVisibilityScope = animatedVisibilityScope,
                fftData = fftData
            )
        }
    }
}
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.NowPlayingPortraitLayout(
    currentSong: Song?,
    playbackState: PlaybackState,
    currentPositionFlow: kotlinx.coroutines.flow.StateFlow<Long>,
    duration: Long,
    onBackClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    shuffleModeEnabled: Boolean,
    repeatMode: Int,
    onQueueClick: () -> Unit,
    onSleepTimerClick: () -> Unit,
    timeLeftMillis: Long?,
    animatedVisibilityScope: AnimatedVisibilityScope,
    fftData: FloatArray
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    ) {
        TopAppBar(
            title = {},
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
            },
            actions = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSleepTimerClick() }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Timer, contentDescription = "Sleep Timer", tint = MaterialTheme.colorScheme.onBackground)
                    if (timeLeftMillis != null) {
                        Spacer(modifier = Modifier.width(4.dp))
                        val minutes = (timeLeftMillis / 1000) / 60
                        val seconds = (timeLeftMillis / 1000) % 60
                        Text(
                            text = String.format("%02d:%02d", minutes, seconds),
                            color = MaterialTheme.colorScheme.onBackground,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(onClick = onQueueClick) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Queue", tint = MaterialTheme.colorScheme.onBackground)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Center: Large Artwork (60-65% width)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val configuration = LocalConfiguration.current
            val artworkSize = (configuration.screenWidthDp * 0.65).dp
            
            androidx.compose.animation.Crossfade(targetState = currentSong, label = "artwork_crossfade") { song ->
                ArtworkImage(
                    data = song?.artworkUri,
                    modifier = Modifier.size(artworkSize).sharedElement(
                        state = rememberSharedContentState(key = "album_art_${song?.id}"),
                        animatedVisibilityScope = animatedVisibilityScope
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (fftData.isNotEmpty()) {
            com.yourname.dhwani.ui.components.NeonAudioVisualizer(
                fftData = fftData,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                barColor = MaterialTheme.colorScheme.primary
            )
        } else {
            Spacer(modifier = Modifier.height(100.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Middle: Metadata
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            androidx.compose.animation.Crossfade(targetState = currentSong, label = "metadata_crossfade") { song ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = song?.title ?: "Unknown Title",
                        style = MaterialTheme.typography.headlineLarge, // Dominant but not theatrical
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = song?.artist ?: "Unknown Artist",
                        style = MaterialTheme.typography.titleMedium, // Secondary
                        fontFamily = com.yourname.dhwani.ui.theme.RozhaOneFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Album if available
                    val album = song?.album
                    if (!album.isNullOrBlank() && album != song?.title) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = album,
                            style = MaterialTheme.typography.bodyMedium, // Tertiary
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Bottom: Seek Bar and Controls
        PlaybackControlsSection(
            playbackState = playbackState,
            currentPositionFlow = currentPositionFlow,
            duration = duration,
            onPlayPauseClick = onPlayPauseClick,
            onNextClick = onNextClick,
            onPreviousClick = onPreviousClick,
            onSeek = onSeek,
            onShuffleClick = onShuffleClick,
            onRepeatClick = onRepeatClick,
            shuffleModeEnabled = shuffleModeEnabled,
            repeatMode = repeatMode,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.NowPlayingLandscapeLayout(
    currentSong: Song?,
    playbackState: PlaybackState,
    currentPositionFlow: kotlinx.coroutines.flow.StateFlow<Long>,
    duration: Long,
    onBackClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    shuffleModeEnabled: Boolean,
    repeatMode: Int,
    onQueueClick: () -> Unit,
    onSleepTimerClick: () -> Unit,
    timeLeftMillis: Long?,
    animatedVisibilityScope: AnimatedVisibilityScope,
    fftData: FloatArray
) {
    Row(modifier = Modifier.fillMaxSize()) {
        // Left: Artwork and Visualizer
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.padding(16.dp).align(Alignment.TopStart)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val configuration = LocalConfiguration.current
                val artworkSize = (configuration.screenHeightDp * 0.55).dp
                
                ArtworkImage(
                    data = currentSong?.artworkUri,
                    modifier = Modifier.size(artworkSize).sharedElement(
                        state = rememberSharedContentState(key = "album_art_${currentSong?.id}"),
                        animatedVisibilityScope = animatedVisibilityScope
                    ),
                    shape = RoundedCornerShape(24.dp)
                )

                if (fftData.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    com.yourname.dhwani.ui.components.NeonAudioVisualizer(
                        fftData = fftData,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = 32.dp),
                        barColor = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        
        // Right: Metadata and Controls
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(vertical = 16.dp, horizontal = 24.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Row {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onSleepTimerClick() }
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = "Sleep Timer", tint = MaterialTheme.colorScheme.onBackground)
                        if (timeLeftMillis != null) {
                            Spacer(modifier = Modifier.width(4.dp))
                            val minutes = (timeLeftMillis / 1000) / 60
                            val seconds = (timeLeftMillis / 1000) % 60
                            Text(
                                text = String.format("%02d:%02d", minutes, seconds),
                                color = MaterialTheme.colorScheme.onBackground,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(onClick = onQueueClick) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Queue", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = currentSong?.title ?: "Unknown Title",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentSong?.artist ?: "Unknown Artist",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = com.yourname.dhwani.ui.theme.RozhaOneFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val album = currentSong?.album
                if (!album.isNullOrBlank() && album != currentSong?.title) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = album,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            PlaybackControlsSection(
                playbackState = playbackState,
                currentPositionFlow = currentPositionFlow,
                duration = duration,
                onPlayPauseClick = onPlayPauseClick,
                onNextClick = onNextClick,
                onPreviousClick = onPreviousClick,
                onSeek = onSeek,
                onShuffleClick = onShuffleClick,
                onRepeatClick = onRepeatClick,
                shuffleModeEnabled = shuffleModeEnabled,
                repeatMode = repeatMode,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PlaybackControlsSection(
    playbackState: PlaybackState,
    currentPositionFlow: kotlinx.coroutines.flow.StateFlow<Long>,
    duration: Long,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    shuffleModeEnabled: Boolean,
    repeatMode: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Collect current position here so only this section recomposes!
        val currentPosition by currentPositionFlow.collectAsStateWithLifecycle()

        // Seek Bar logic
        var isDragging by rememberSaveable { mutableStateOf(false) }
        var dragProgress by rememberSaveable { mutableFloatStateOf(0f) }

        val safeDuration = if (duration > 0) duration.toFloat() else 1f
        val currentProgress = (currentPosition.toFloat() / safeDuration).coerceIn(0f, 1f)
        
        // Use derived state for display progress to prevent jitter
        val displayProgress = if (isDragging) dragProgress else currentProgress

        Box(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            contentAlignment = Alignment.Center
        ) {
            val isPlaying = playbackState == PlaybackState.PLAYING || playbackState == PlaybackState.BUFFERING
            com.yourname.dhwani.ui.components.NeonProgressBar(
                progress = displayProgress,
                isActive = isPlaying,
                height = 4.dp
            )
            Slider(
                value = displayProgress,
                onValueChange = { 
                    isDragging = true
                    dragProgress = it 
                },
                onValueChangeFinished = {
                    isDragging = false
                    val newPosition = (dragProgress * safeDuration).toLong()
                    onSeek(newPosition)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary, // Keep the thumb visible
                    activeTrackColor = Color.Transparent,           // Hide the standard track
                    inactiveTrackColor = Color.Transparent
                )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val displayTimeMs = if (isDragging) (dragProgress * safeDuration).toLong() else currentPosition
            val remainingTimeMs = duration - displayTimeMs
            val safeRemainingTimeMs = if (remainingTimeMs < 0) 0L else remainingTimeMs
            
            Text(
                text = formatDuration(displayTimeMs),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = com.yourname.dhwani.ui.theme.ShareTechMonoFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatDuration(safeRemainingTimeMs),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = com.yourname.dhwani.ui.theme.ShareTechMonoFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onShuffleClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Shuffle",
                    modifier = Modifier.size(28.dp),
                    tint = if (shuffleModeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }

            IconButton(
                onClick = onPreviousClick,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Previous",
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            
            val isPlaying = playbackState == PlaybackState.PLAYING || playbackState == PlaybackState.BUFFERING
            IconButton(
                onClick = onPlayPauseClick,
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(40.dp))
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            IconButton(
                onClick = onNextClick,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next",
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            val repeatIcon = when (repeatMode) {
                androidx.media3.common.Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
                else -> Icons.Default.Repeat
            }
            val repeatTint = if (repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            
            IconButton(
                onClick = onRepeatClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = repeatIcon,
                    contentDescription = "Repeat",
                    modifier = Modifier.size(28.dp),
                    tint = repeatTint
                )
            }
        }
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}
