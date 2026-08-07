package com.yourname.dhwani.ui.playlists

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.ui.components.SongListTile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartPlaylistDetailsScreen(
    type: String,
    onBackClick: () -> Unit,
    onNavigateToAlbum: (String) -> Unit,
    onNavigateToArtist: (String) -> Unit,
    viewModel: SmartPlaylistViewModel = hiltViewModel(),
    songActionViewModel: com.yourname.dhwani.ui.components.SongActionViewModel = hiltViewModel()
) {
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val currentQueueTitle by viewModel.currentQueueTitle.collectAsStateWithLifecycle()
    val currentPlayingSongId by viewModel.currentPlayingSongId.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var songForOptions by remember { mutableStateOf<com.yourname.dhwani.domain.model.Song?>(null) }
    var showPlaylistPicker by remember { mutableStateOf(false) }
    var songsToAddToPlaylist by remember { mutableStateOf<List<com.yourname.dhwani.domain.model.Song>>(emptyList()) }
    val title = viewModel.title
    val description = viewModel.description
    
    val isContextMatch = currentQueueTitle == "smart_playlist_$type"
    val showPause = isPlaying && isContextMatch

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FloatingActionButton(
                    onClick = { 
                        if (isContextMatch) {
                            viewModel.togglePlayPause()
                        } else {
                            viewModel.playPlaylist() 
                        }
                    },
                    containerColor = Color(0xFF1DB954), // Spotify Green
                    contentColor = Color.Black,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (showPause) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (showPause) "Pause" else "Play",
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (showPause) "Pause" else "Play")
                    }
                }
                FilledTonalButton(
                    onClick = { viewModel.shuffleAll() },
                    modifier = Modifier.weight(1f),
                    enabled = songs.isNotEmpty()
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Shuffle")
                }
            }

            // Song List
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                if (songs.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Not enough data yet to build this playlist.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(songs, key = { it.id }) { song ->
                        SongListTile(
                            title = song.title,
                            artist = song.artist,
                            artworkUri = song.artworkUri,
                            isPlaying = isContextMatch && song.id == currentPlayingSongId,
                            onClick = { viewModel.playSong(song) },
                            onLongClick = { /* TODO */ },
                            onMoreClick = { songForOptions = song }
                        )
                    }
                }
            }
        }

        if (showPlaylistPicker) {
            com.yourname.dhwani.ui.components.PlaylistPickerBottomSheet(
                onDismissRequest = { 
                    showPlaylistPicker = false
                    songsToAddToPlaylist = emptyList()
                },
                onPlaylistSelected = { selectedPlaylist ->
                    songActionViewModel.addSongsToPlaylist(selectedPlaylist.id, songsToAddToPlaylist)
                    showPlaylistPicker = false
                    songsToAddToPlaylist = emptyList()
                }
            )
        }

        songForOptions?.let { song ->
            com.yourname.dhwani.ui.components.SongOptionsBottomSheet(
                song = song,
                onDismissRequest = { songForOptions = null },
                onNavigateToAlbum = onNavigateToAlbum,
                onNavigateToArtist = onNavigateToArtist,
                onShowPlaylistPicker = {
                    songsToAddToPlaylist = listOf(it)
                    showPlaylistPicker = true
                }
            )
        }
    }
}
