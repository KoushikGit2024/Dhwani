package com.yourname.dhwani.ui.album
import androidx.core.graphics.drawable.toBitmap

import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.yourname.dhwani.ui.components.ArtworkImage
import com.yourname.dhwani.ui.components.SongListTile
import com.yourname.dhwani.ui.components.SongOptionsBottomSheet
import com.yourname.dhwani.ui.components.PlaylistPickerBottomSheet
import com.yourname.dhwani.domain.model.Song

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumDetailsScreen(
    albumName: String,
    onBackClick: () -> Unit,
    onNavigateToArtist: (String) -> Unit,
    viewModel: AlbumDetailsViewModel = hiltViewModel(),
    libraryViewModel: com.yourname.dhwani.ui.library.LibraryViewModel = hiltViewModel()
) {
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val currentQueueTitle by viewModel.currentQueueTitle.collectAsStateWithLifecycle()
    val currentPlayingSongId by viewModel.currentPlayingSongId.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showOptionsMenu by remember { mutableStateOf(false) }
    val surfaceColor = MaterialTheme.colorScheme.background

    val isContextMatch = currentQueueTitle == "album_${albumName}"
    val showPause = isPlaying && isContextMatch

    var dominantColor by remember(songs) { mutableStateOf<Color?>(null) }
    var selectedSongForOptions by remember { mutableStateOf<Song?>(null) }
    var showPlaylistPickerForSong by remember { mutableStateOf<Song?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    
    // Artwork from first song
    val artworkUri = songs.firstOrNull()?.artworkUri

    LaunchedEffect(artworkUri) {
        if (artworkUri != null && dominantColor == null) {
            val request = ImageRequest.Builder(context)
                .data(artworkUri)
                .allowHardware(false)
                .size(100, 100)
                .build()
            
            val result = context.imageLoader.execute(request)
            if (result is SuccessResult) {
                val drawable = result.drawable
                    val bitmap = if (drawable is android.graphics.drawable.BitmapDrawable) {
                        drawable.bitmap
                    } else {
                        drawable.toBitmap()
                    }
                if (bitmap != null) {
                    Palette.from(bitmap).generate { palette ->
                        palette?.dominantSwatch?.rgb?.let { colorInt ->
                            val color = Color(colorInt)
                            dominantColor = color
                            viewModel.setDominantColor(color)
                        }
                    }
                }
            }
        }
    }

    val gradientBrush = remember(dominantColor, surfaceColor) {
        val color = dominantColor
        if (color != null) {
            Brush.verticalGradient(
                colors = listOf(
                    color.copy(alpha = 0.8f),
                    color.copy(alpha = 0.4f),
                    surfaceColor
                ),
                startY = 0f,
                endY = 1000f
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    surfaceColor,
                    surfaceColor
                )
            )
        }
    }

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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 24.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ArtworkImage(
                                data = artworkUri,
                                modifier = Modifier
                                    .size(140.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = albumName,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 2,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${songs.size} songs",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FloatingActionButton(
                                onClick = {
                                    if (isContextMatch) {
                                        viewModel.togglePlayPause()
                                    } else {
                                        viewModel.playAll()
                                    }
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = CircleShape
                            ) {
                                Icon(
                                    imageVector = if (showPause) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (showPause) "Pause" else "Play",
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            IconButton(onClick = { viewModel.shuffleAlbum() }) {
                                Icon(Icons.Filled.Shuffle, contentDescription = "Shuffle")
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Box {
                                IconButton(onClick = { showOptionsMenu = true }) {
                                    Icon(Icons.Filled.MoreVert, contentDescription = "Options")
                                }
                                DropdownMenu(
                                    expanded = showOptionsMenu,
                                    onDismissRequest = { showOptionsMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Add to Queue") },
                                        onClick = { 
                                            viewModel.addAlbumToQueue()
                                            showOptionsMenu = false
                                        },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Save as Playlist") },
                                        onClick = { 
                                            showCreatePlaylistDialog = true
                                            showOptionsMenu = false
                                        },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null) }
                                    )
                                }
                            }
                        }
                    }
                }
                
                items(
                    items = songs,
                    key = { it.id }
                ) { song ->
                    SongListTile(
                        title = song.title,
                        artist = song.artist,
                        artworkUri = song.artworkUri,
                        isPlaying = isContextMatch && song.id == currentPlayingSongId,
                        onClick = { viewModel.playSong(song) },
                        onLongClick = { selectedSongForOptions = song },
                        onMoreClick = { selectedSongForOptions = song },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
    
    selectedSongForOptions?.let { song ->
        SongOptionsBottomSheet(
            song = song,
            onDismissRequest = { selectedSongForOptions = null },
            onNavigateToAlbum = { /* Already here */ },
            onNavigateToArtist = { onNavigateToArtist(it) },
            onShowPlaylistPicker = {
                selectedSongForOptions = null
                showPlaylistPickerForSong = it
            }
        )
    }

    showPlaylistPickerForSong?.let { song ->
        PlaylistPickerBottomSheet(
            onDismissRequest = { showPlaylistPickerForSong = null },
            onPlaylistSelected = { playlist ->
                libraryViewModel.addSongsToPlaylist(playlist.id, listOf(song))
                showPlaylistPickerForSong = null
                android.widget.Toast.makeText(context.applicationContext, "Added to playlist", android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showCreatePlaylistDialog) {
        com.yourname.dhwani.ui.playlists.CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
            onCreate = { name, description, _ ->
                libraryViewModel.createPlaylist(
                    name = name,
                    description = description,
                    mediaStoreIds = songs.map { it.id }
                )
                showCreatePlaylistDialog = false
                android.widget.Toast.makeText(context.applicationContext, "Playlist created", android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }
}
