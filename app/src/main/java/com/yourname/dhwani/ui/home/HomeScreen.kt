package com.yourname.dhwani.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.ui.components.ArtworkImage
import com.yourname.dhwani.ui.components.shimmerEffect
import com.yourname.dhwani.domain.model.Song
import java.util.Calendar
import com.yourname.dhwani.ui.components.tour.TourStep
import com.yourname.dhwani.ui.components.tour.tourTarget
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.yourname.dhwani.R
import com.yourname.dhwani.ui.components.NeonQuickAccessSkeleton
import com.yourname.dhwani.ui.components.NeonSquareMediaSkeleton
import com.yourname.dhwani.ui.components.NeonEmptyState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    avatarUri: String?,
    onOpenAccountMenu: () -> Unit,
    onNavigateToPlaylist: (Long) -> Unit = {},
    onNavigateToCategory: (String) -> Unit
) {
    val recentlyAdded by viewModel.recentlyAdded.collectAsStateWithLifecycle()
    val topTracks by viewModel.topTracks.collectAsStateWithLifecycle()
    val customPlaylists by viewModel.customPlaylists.collectAsStateWithLifecycle()
    val quickAccessItems by viewModel.quickAccessItems.collectAsStateWithLifecycle()
    val mixedRecommendations by viewModel.mixedRecommendations.collectAsStateWithLifecycle()
    
    val currentQueue by viewModel.currentQueue.collectAsStateWithLifecycle()
    val currentSongIndex by viewModel.currentSongIndex.collectAsStateWithLifecycle()
    val currentPlayingSongId = if (currentSongIndex in currentQueue.indices) currentQueue[currentSongIndex].id else null
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    val greeting = when (hour) {
                        in 0..4 -> "Good Night"
                        in 5..11 -> "Good Morning"
                        in 12..16 -> "Good Afternoon"
                        in 17..20 -> "Good Evening"
                        else -> "Good Night"
                    }
                    Column {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily(Font(R.font.samarkan)),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = com.yourname.dhwani.ui.theme.PoppinsFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenAccountMenu,
                        modifier = Modifier.tourTarget(TourStep.SETTINGS_ICON)
                    ) {
                        if (avatarUri != null) {
                                com.yourname.dhwani.ui.components.ArtworkImage(
                                    data = avatarUri,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                )
                        } else {
                                Icon(
                                    Icons.Filled.AccountCircle,
                                    contentDescription = "Profile and Account",
                                    modifier = Modifier.size(48.dp)
                                )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        val isEmpty = quickAccessItems.isEmpty() && mixedRecommendations.isEmpty() && topTracks.isEmpty() && recentlyAdded.isEmpty() && viewModel.smartPlaylists.isEmpty() && customPlaylists.isEmpty()
        
        val uiState = when {
            isLoading -> 0
            isEmpty -> 1
            else -> 2
        }

        androidx.compose.animation.Crossfade(
            targetState = uiState, 
            label = "home_crossfade",
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) { state ->
            when (state) {
                0 -> {
                    com.yourname.dhwani.ui.components.HomeScreenSkeleton()
                }
                1 -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        com.yourname.dhwani.ui.components.NeonEmptyState(
                            message = "No music found on your device"
                        )
                    }
                }
                2 -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        // 1. Filter Chips
                        item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    val chips = listOf("All", "Albums", "Artists", "Folders")
                    items(chips, key = { it }) { chip ->
                        FilterChip(
                            selected = chip == "All",
                            onClick = { 
                                if (chip != "All") {
                                    onNavigateToCategory(chip)
                                }
                            },
                            label = { Text(chip) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }

            // 2. Quick Access Grid
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    val quickItems = quickAccessItems.take(6)
                    val rowCount = (quickItems.size + 1) / 2
                    
                    for (i in 0 until rowCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val firstItem = quickItems.getOrNull(i * 2)
                            val secondItem = quickItems.getOrNull(i * 2 + 1)
                            
                            if (firstItem != null) {
                                HomeMediaItemTile(
                                    item = firstItem,
                                    modifier = Modifier.weight(1f),
                                    viewModel = viewModel,
                                    onNavigateToPlaylist = onNavigateToPlaylist
                                )
                            }
                            if (secondItem != null) {
                                HomeMediaItemTile(
                                    item = secondItem,
                                    modifier = Modifier.weight(1f),
                                    viewModel = viewModel,
                                    onNavigateToPlaylist = onNavigateToPlaylist
                                )
                            } else if (firstItem != null) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 3. Recommended For You Carousel (Mixed Content)
            if (mixedRecommendations.isNotEmpty()) {
                item {
                    SectionHeader(title = "Made for you")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(mixedRecommendations) { item ->
                            HomeMediaItemCard(
                                item = item,
                                currentPlayingSongId = currentPlayingSongId,
                                viewModel = viewModel,
                                onNavigateToPlaylist = onNavigateToPlaylist
                            )
                        }
                    }
                }
            }

            // 4. Jump Back In Carousel (Top Tracks)
            if (topTracks.isNotEmpty()) {
                item {
                    SectionHeader(title = "Jump back in")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(topTracks, key = { it.id }) { song ->
                            SquareMediaCard(
                                title = song.title,
                                subtitle = song.artist,
                                artworkUris = listOfNotNull(song.artworkUri),
                                isPlaying = song.id == currentPlayingSongId,
                                onClick = { viewModel.playSong(song) }
                            )
                        }
                    }
                }
            }

            // 4. Recents Carousel (Recently Added)
            if (recentlyAdded.isNotEmpty()) {
                item {
                    SectionHeader(title = "Recents")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(recentlyAdded, key = { it.id }) { song ->
                            SquareMediaCard(
                                title = song.title,
                                subtitle = song.artist,
                                artworkUris = listOfNotNull(song.artworkUri),
                                isPlaying = song.id == currentPlayingSongId,
                                onClick = { viewModel.playSong(song) }
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Smart Playlists")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(viewModel.smartPlaylists, key = { it.id }) { playlist ->
                        com.yourname.dhwani.ui.playlists.SmartPlaylistCard(
                            playlist = playlist,
                            onClick = { onNavigateToPlaylist(playlist.id) }
                        )
                    }
                }
            }

            // 5. Your Top Mixes Carousel (Custom Playlists)
            if (customPlaylists.isNotEmpty()) {
                item {
                    SectionHeader(title = "Your top mixes")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(customPlaylists, key = { it.playlist.id }) { uiModel ->
                            SquareMediaCard(
                                title = uiModel.playlist.name,
                                subtitle = "Playlist",
                                artworkUris = uiModel.artworkUris, 
                                onClick = { onNavigateToPlaylist(uiModel.playlist.id.toLongOrNull() ?: -1L) }
                            )
                        }
                    }
                }
            }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeMediaItemTile(
    item: HomeMediaItem,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    onNavigateToPlaylist: (Long) -> Unit
) {
    when (item) {
        is HomeMediaItem.SongItem -> {
            QuickAccessTile(
                title = item.song.title,
                artworkUris = listOfNotNull(item.song.artworkUri),
                modifier = modifier,
                onClick = { viewModel.playSong(item.song) }
            )
        }
        is HomeMediaItem.SmartPlaylistItem -> {
            val icon = when (item.playlist.icon) {
                "star" -> androidx.compose.material.icons.Icons.Filled.Star
                "local_fire_department" -> androidx.compose.material.icons.Icons.Filled.LocalFireDepartment
                "diamond" -> androidx.compose.material.icons.Icons.Filled.Diamond
                "history" -> androidx.compose.material.icons.Icons.Filled.History
                else -> androidx.compose.material.icons.Icons.Filled.AccountCircle
            }
            // Radiant Gradients for Smart Playlists
            val brush = when (item.playlist.icon) {
                "star" -> androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(Color(0xFFF59E0B), Color(0xFFE11D48)) // Sunset (Gold to Rose)
                )
                "local_fire_department" -> androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(Color(0xFFF97316), Color(0xFF991B1B)) // Heat (Orange to Dark Red)
                )
                "history" -> androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(Color(0xFF06B6D4), Color(0xFF1D4ED8)) // Aurora (Cyan to Blue)
                )
                "diamond" -> androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(Color(0xFF8B5CF6), Color(0xFF4338CA)) // Mystic (Purple to Indigo)
                )
                else -> {
                    val colorInt = try { android.graphics.Color.parseColor(item.playlist.color) } catch (e: Exception) { android.graphics.Color.DKGRAY }
                    val baseColor = Color(colorInt)
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(baseColor, baseColor.copy(alpha = 0.5f))
                    )
                }
            }
            QuickAccessTile(
                title = item.playlist.name,
                artworkUris = emptyList(),
                icon = icon,
                iconTint = Color.White,
                iconBackground = brush,
                modifier = modifier,
                onClick = { onNavigateToPlaylist(item.playlist.id) }
            )
        }
        is HomeMediaItem.CustomPlaylistItem -> {
            QuickAccessTile(
                title = item.uiModel.playlist.name,
                artworkUris = item.uiModel.artworkUris,
                modifier = modifier,
                onClick = { onNavigateToPlaylist(item.uiModel.playlist.id.toLongOrNull() ?: -1L) }
            )
        }
    }
}

@Composable
fun HomeMediaItemCard(
    item: HomeMediaItem,
    currentPlayingSongId: String?,
    viewModel: HomeViewModel,
    onNavigateToPlaylist: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    when (item) {
        is HomeMediaItem.SongItem -> {
            SquareMediaCard(
                title = item.song.title,
                subtitle = item.song.artist,
                artworkUris = listOfNotNull(item.song.artworkUri),
                isPlaying = item.song.id == currentPlayingSongId,
                onClick = { viewModel.playSong(item.song) },
                modifier = modifier
            )
        }
        is HomeMediaItem.SmartPlaylistItem -> {
            val icon = when (item.playlist.icon) {
                "star" -> androidx.compose.material.icons.Icons.Filled.Star
                "local_fire_department" -> androidx.compose.material.icons.Icons.Filled.LocalFireDepartment
                "diamond" -> androidx.compose.material.icons.Icons.Filled.Diamond
                "history" -> androidx.compose.material.icons.Icons.Filled.History
                else -> androidx.compose.material.icons.Icons.Filled.AccountCircle
            }
            // Radiant Gradients for Smart Playlists
            val brush = when (item.playlist.icon) {
                "star" -> androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(Color(0xFFF59E0B), Color(0xFFE11D48)) // Sunset
                )
                "local_fire_department" -> androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(Color(0xFFF97316), Color(0xFF991B1B)) // Heat
                )
                "history" -> androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(Color(0xFF06B6D4), Color(0xFF1D4ED8)) // Aurora
                )
                "diamond" -> androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(Color(0xFF8B5CF6), Color(0xFF4338CA)) // Mystic
                )
                else -> {
                    val colorInt = try { android.graphics.Color.parseColor(item.playlist.color) } catch (e: Exception) { android.graphics.Color.DKGRAY }
                    val baseColor = Color(colorInt)
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(baseColor, baseColor.copy(alpha = 0.5f))
                    )
                }
            }
            SquareMediaCard(
                title = item.playlist.name,
                subtitle = item.playlist.description.ifEmpty { "Smart Playlist" },
                artworkUris = emptyList(),
                icon = icon,
                iconTint = Color.White,
                iconBackground = brush,
                isPlaying = false,
                onClick = { onNavigateToPlaylist(item.playlist.id) },
                modifier = modifier
            )
        }
        is HomeMediaItem.CustomPlaylistItem -> {
            SquareMediaCard(
                title = item.uiModel.playlist.name,
                subtitle = "${item.uiModel.playlist.songCount} songs",
                artworkUris = item.uiModel.artworkUris,
                isPlaying = false,
                onClick = { onNavigateToPlaylist(item.uiModel.playlist.id.toLongOrNull() ?: -1L) },
                modifier = modifier
            )
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 32.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun QuickAccessTile(
    title: String,
    artworkUris: List<String> = emptyList(),
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconTint: Color? = null,
    iconBackground: androidx.compose.ui.graphics.Brush? = null,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.height(56.dp).clickable { onClick() },
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.3f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (artworkUris.isNotEmpty()) {
                com.yourname.dhwani.ui.components.PlaylistArtworkImage(
                    artworks = artworkUris,
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                )
            } else if (icon != null) {
                val backgroundModifier = if (iconBackground != null) {
                    Modifier.background(iconBackground)
                } else {
                    Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .then(backgroundModifier),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint ?: MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                com.yourname.dhwani.ui.components.ArtworkImage(
                    data = null,
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
fun SquareMediaCard(
    title: String,
    subtitle: String,
    artworkUris: List<String> = emptyList(),
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconTint: Color? = null,
    iconBackground: androidx.compose.ui.graphics.Brush? = null,
    isPlaying: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.width(140.dp)
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onClick() }
        ) {
            if (artworkUris.isNotEmpty()) {
                com.yourname.dhwani.ui.components.PlaylistArtworkImage(
                    artworks = artworkUris,
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(8.dp)
                )
            } else if (icon != null) {
                val backgroundModifier = if (iconBackground != null) {
                    Modifier.background(iconBackground)
                } else {
                    Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(backgroundModifier),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint ?: MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(48.dp)
                    )
                }
            } else {
                com.yourname.dhwani.ui.components.ArtworkImage(
                    data = null,
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(8.dp)
                )
            }
            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    com.yourname.dhwani.ui.components.PlayingIndicator()
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
