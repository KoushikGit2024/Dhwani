package com.yourname.dhwani.ui.playlists
import androidx.core.graphics.drawable.toBitmap

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.ui.components.SongListTile
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import android.graphics.drawable.BitmapDrawable
import com.yourname.dhwani.ui.components.ArtworkImage
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.ui.playlists.SortOrder
import androidx.compose.ui.res.painterResource
import com.yourname.dhwani.R
import androidx.compose.foundation.Image
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailsScreen(
    playlistId: Long,
    onBackClick: () -> Unit,
    onNavigateToAlbum: (String) -> Unit,
    onNavigateToArtist: (String) -> Unit,
    viewModel: PlaylistDetailsViewModel = hiltViewModel(),
    songActionViewModel: com.yourname.dhwani.ui.components.SongActionViewModel = hiltViewModel()
) {
    val songs by viewModel.playlistSongs.collectAsStateWithLifecycle()
    val playlist by viewModel.playlist.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val currentQueueTitle by viewModel.currentQueueTitle.collectAsStateWithLifecycle()
    val currentPlayingSongId by viewModel.currentPlayingSongId.collectAsStateWithLifecycle()

    val isContextMatch = currentQueueTitle == "playlist_${playlistId}"
    val showPause = isPlaying && isContextMatch

    val context = LocalContext.current
    var showOptionsMenu by remember { mutableStateOf(false) }
    var showPlaylistPicker by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showSongSelectionPicker by remember { mutableStateOf(false) }
    var showEditDetailsDialog by remember { mutableStateOf(false) }
    var showDeleteDialog1 by remember { mutableStateOf(false) }
    var showDeleteDialog2 by remember { mutableStateOf(false) }
    var songForOptions by remember { mutableStateOf<Song?>(null) }
    var songsToAddToPlaylist by remember { mutableStateOf<List<Song>>(emptyList()) }
    val surfaceColor = MaterialTheme.colorScheme.background

    var dominantColor by remember(playlist?.id) {
        mutableStateOf(
            if (playlist?.isSmartPlaylist == true) {
                try { Color(android.graphics.Color.parseColor(playlist?.color)) } catch (e: Exception) { Color.DarkGray }
            } else {
                Color.DarkGray
            }
        )
    }

    LaunchedEffect(songs.firstOrNull()?.artworkUri, playlist?.id) {
        if (playlist?.isSmartPlaylist == false) {
            val uri = songs.firstOrNull()?.artworkUri
            if (uri != null) {
                val request = ImageRequest.Builder(context)
                    .data(uri)
                    .allowHardware(false)
                    .size(200)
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
                            val colorInt = palette?.mutedSwatch?.rgb 
                                ?: palette?.dominantSwatch?.rgb 
                                ?: palette?.vibrantSwatch?.rgb
                            if (colorInt != null) {
                                dominantColor = Color(colorInt)
                            }
                        }
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(surfaceColor)) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { }, // Transparent top bar
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 8.dp)
            ) {
                item {
                    val currentPlaylist = playlist
                    if (currentPlaylist != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(dominantColor.copy(alpha = 0.7f), surfaceColor)
                                    )
                                )
                                .padding(top = innerPadding.calculateTopPadding() + 16.dp)
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 24.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                // Artwork Grid or Image
                                Box(
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    if (songs.size >= 4) {
                                        Column {
                                            Row(modifier = Modifier.weight(1f)) {
                                                ArtworkImage(data = songs[0].artworkUri, modifier = Modifier.weight(1f).fillMaxHeight(), shape = androidx.compose.ui.graphics.RectangleShape)
                                                ArtworkImage(data = songs[1].artworkUri, modifier = Modifier.weight(1f).fillMaxHeight(), shape = androidx.compose.ui.graphics.RectangleShape)
                                            }
                                            Row(modifier = Modifier.weight(1f)) {
                                                ArtworkImage(data = songs[2].artworkUri, modifier = Modifier.weight(1f).fillMaxHeight(), shape = androidx.compose.ui.graphics.RectangleShape)
                                                ArtworkImage(data = songs[3].artworkUri, modifier = Modifier.weight(1f).fillMaxHeight(), shape = androidx.compose.ui.graphics.RectangleShape)
                                            }
                                        }
                                    } else if (songs.isNotEmpty()) {
                                        ArtworkImage(data = songs[0].artworkUri, modifier = Modifier.fillMaxSize())
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.mipmap.ic_launcher),
                                            contentDescription = null,
                                            modifier = Modifier.align(Alignment.Center).size(140.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(max = 140.dp)
                                        .verticalScroll(androidx.compose.foundation.rememberScrollState())
                                ) {
                                    Text(
                                        text = if (currentPlaylist.isSmartPlaylist) "Smart Mix" else "User Playlist",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = currentPlaylist.name,
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 2
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "${songs.size} songs",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                    )
                                    if (currentPlaylist.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        androidx.compose.foundation.text.selection.SelectionContainer {
                                            Text(
                                                text = currentPlaylist.description,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                                                lineHeight = 20.sp
                                            )
                                        }
                                    }
                                }
                            }



                            // Action Buttons
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
                                val currentQueueTitle by viewModel.currentQueueTitle.collectAsStateWithLifecycle()
                                val currentPlayingSongId by viewModel.currentPlayingSongId.collectAsStateWithLifecycle()
                                val isContextMatch = currentQueueTitle == "playlist_${playlistId}"
                                val showPause = isPlaying && isContextMatch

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
                                Box {
                                    IconButton(onClick = { showSortMenu = true }) {
                                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort")
                                    }
                                    DropdownMenu(
                                        expanded = showSortMenu,
                                        onDismissRequest = { showSortMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Default") },
                                            onClick = { 
                                                viewModel.setSortOrder(SortOrder.DEFAULT)
                                                showSortMenu = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Title (A-Z)") },
                                            onClick = { 
                                                viewModel.setSortOrder(SortOrder.NAME)
                                                showSortMenu = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Artist (A-Z)") },
                                            onClick = { 
                                                viewModel.setSortOrder(SortOrder.ARTIST)
                                                showSortMenu = false
                                            }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { showSongSelectionPicker = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Add Songs")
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
                                                viewModel.addToQueue()
                                                showOptionsMenu = false
                                            },
                                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null) }
                                        )
                                        if (playlistId >= 0) {
                                            DropdownMenuItem(
                                                text = { Text("Edit Details") },
                                                onClick = { 
                                                    showEditDetailsDialog = true
                                                    showOptionsMenu = false
                                                },
                                                leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Delete Playlist") },
                                                onClick = { 
                                                    showDeleteDialog1 = true
                                                    showOptionsMenu = false
                                                },
                                                leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                

                
                if (songs.isEmpty() && playlistId >= 0) {
                    item {
                        com.yourname.dhwani.ui.components.NeonEmptyState(
                            message = "This playlist is empty\n\nAdd some songs to get started",
                            action = {
                                Button(onClick = { showSongSelectionPicker = true }) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Add Songs")
                                }
                            }
                        )
                    }
                } else {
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
                            onLongClick = { },
                            onMoreClick = { songForOptions = song },
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }
        }
        
        if (showEditDetailsDialog && playlist != null) {
            EditPlaylistDetailsDialog(
                initialName = playlist?.name ?: "",
                initialDescription = playlist?.description ?: "",
                onDismiss = { showEditDetailsDialog = false },
                onConfirm = { name, desc ->
                    viewModel.updatePlaylistDetails(name, desc)
                    showEditDetailsDialog = false
                }
            )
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
                    android.widget.Toast.makeText(context.applicationContext, "Added to playlist", android.widget.Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
        if (showSongSelectionPicker) {
            com.yourname.dhwani.ui.components.SongSelectionBottomSheet(
                onDismissRequest = { showSongSelectionPicker = false },
                excludeSongIds = songs.map { it.id },
                onSongsSelected = { selectedSongs ->
                    songActionViewModel.addSongsToPlaylist(playlistId, selectedSongs)
                    showSongSelectionPicker = false
                    android.widget.Toast.makeText(context.applicationContext, "Added ${selectedSongs.size} songs to playlist", android.widget.Toast.LENGTH_SHORT).show()
                }
            )
        }

        songForOptions?.let { song ->
            com.yourname.dhwani.ui.components.SongOptionsBottomSheet(
                song = song,
                currentPlaylistId = playlistId,
                onDismissRequest = { songForOptions = null },
                onNavigateToAlbum = onNavigateToAlbum,
                onNavigateToArtist = onNavigateToArtist,
                onShowPlaylistPicker = {
                    songsToAddToPlaylist = listOf(it)
                    showPlaylistPicker = true
                }
            )
        }

        if (showDeleteDialog1) {
            com.yourname.dhwani.ui.components.NeonDialog(
                onDismissRequest = { showDeleteDialog1 = false },
                title = "Delete Playlist?"
            ) {
                Text("Are you sure you want to delete this playlist? This cannot be undone.")
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { showDeleteDialog1 = false }) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            showDeleteDialog1 = false
                            showDeleteDialog2 = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) { Text("Delete") }
                }
            }
        }
        
        if (showDeleteDialog2) {
            com.yourname.dhwani.ui.components.NeonDialog(
                onDismissRequest = { showDeleteDialog2 = false },
                title = "Final Confirmation"
            ) {
                Text("Just to be absolutely certain... proceed with deletion?", color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { showDeleteDialog2 = false }) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            showDeleteDialog2 = false
                            viewModel.deletePlaylist(onComplete = onBackClick)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) { Text("Yes, Delete Forever") }
                }
            }
        }
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPlaylistDetailsDialog(
    initialName: String,
    initialDescription: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var description by remember { mutableStateOf(initialDescription) }

    com.yourname.dhwani.ui.components.NeonDialog(
        onDismissRequest = onDismiss,
        title = "Edit Details"
    ) {
        com.yourname.dhwani.ui.components.NeonTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = "Name",
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        com.yourname.dhwani.ui.components.NeonTextField(
            value = description,
            onValueChange = { description = it },
            placeholder = "Description",
            singleLine = false,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { onConfirm(name, description) },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        }
        }
    }
