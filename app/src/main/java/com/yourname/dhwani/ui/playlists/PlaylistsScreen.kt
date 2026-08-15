package com.yourname.dhwani.ui.playlists

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.ui.components.ArtworkImage
import com.yourname.dhwani.ui.components.PlaylistArtworkImage
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.History
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Favorite

import com.yourname.dhwani.ui.library.LibraryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsScreen(
    onNavigateToPlaylist: (Long) -> Unit = {},
    viewModel: PlaylistsViewModel = hiltViewModel(),
    libraryViewModel: LibraryViewModel = hiltViewModel(),
    avatarUri: String?,
    onOpenAccountMenu: () -> Unit,
    onNavigateToCategory: (String) -> Unit
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val smartPlaylists = viewModel.smartPlaylists
    val context = androidx.compose.ui.platform.LocalContext.current

    var showCreateDialog by remember { mutableStateOf(false) }

    if (showCreateDialog) {
            CreatePlaylistDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { name, desc, songIds ->
                    viewModel.createPlaylist(name, desc, songIds)
                    showCreateDialog = false
                    android.widget.Toast.makeText(context.applicationContext, "Playlist '$name' created", android.widget.Toast.LENGTH_SHORT).show()
                }
            )
    }

    var showEditDialogFor by remember { mutableStateOf<PlaylistEntity?>(null) }
    
    showEditDialogFor?.let { playlist ->
        com.yourname.dhwani.ui.playlists.EditPlaylistDetailsDialog(
            initialName = playlist.name,
            initialDescription = playlist.description,
            onDismiss = { showEditDialogFor = null },
            onConfirm = { name, desc ->
                viewModel.updatePlaylist(playlist.id, name, desc)
                showEditDialogFor = null
                android.widget.Toast.makeText(context.applicationContext, "Playlist updated", android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }

    var playlistToDelete by remember { mutableStateOf<Long?>(null) }
    if (playlistToDelete != null) {
        AlertDialog(
            onDismissRequest = { playlistToDelete = null },
            title = { Text("Delete Playlist") },
            text = { Text("Are you sure you want to delete this playlist? This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { 
                    viewModel.deletePlaylist(playlistToDelete!!)
                    playlistToDelete = null
                    android.widget.Toast.makeText(context.applicationContext, "Playlist deleted", android.widget.Toast.LENGTH_SHORT).show()
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { playlistToDelete = null }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "Your Playlists",
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = com.yourname.dhwani.ui.theme.HeaderFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    FilledTonalButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.padding(end = 8.dp),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Create", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create")
                    }
                    IconButton(onClick = onOpenAccountMenu) {
                        if (avatarUri != null) {
                            com.yourname.dhwani.ui.components.ArtworkImage(
                                data = avatarUri,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                            )
                        } else {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = "Profile and Account"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("Playlists", "Albums", "Artists")
                filters.forEachIndexed { index, label ->
                    FilterChip(
                        selected = index == 0,
                        onClick = { 
                            if (index == 1) onNavigateToCategory("Albums")
                            else if (index == 2) onNavigateToCategory("Artists")
                        },
                        label = { Text(label) },
                        shape = RoundedCornerShape(50)
                    )
                }
            }

            // Search Bar
            com.yourname.dhwani.ui.components.NeonTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = "Search playlists...",
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

            val uiState = when {
                isLoading -> 0
                playlists.isEmpty() && smartPlaylists.isEmpty() -> 1
                else -> 2
            }

            androidx.compose.animation.Crossfade(targetState = uiState, label = "playlists_crossfade") { state ->
                when (state) {
                    0 -> {
                        com.yourname.dhwani.ui.components.PlaylistsScreenSkeleton()
                    }
                    1 -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            com.yourname.dhwani.ui.components.NeonEmptyState(message = "No playlists found")
                        }
                    }
                    2 -> {
                        // Playlists List
                        LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp) // Space for MiniPlayer
            ) {
                item {
                    if (searchQuery.isBlank()) {
                        Text(
                            text = "Smart Mixes",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(smartPlaylists, key = { it.id }) { smartPlaylist ->
                                SmartPlaylistCard(
                                    playlist = smartPlaylist,
                                    onClick = { onNavigateToPlaylist(smartPlaylist.id) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Your Library",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
                
                item {
                    val favoritesPlaylist = smartPlaylists.find { it.id == -1L }
                    if (favoritesPlaylist != null) {
                        FavoritePlaylistListItem(
                            playlist = favoritesPlaylist,
                            onClick = { onNavigateToPlaylist(favoritesPlaylist.id) }
                        )
                    }
                }
                
                items(playlists, key = { it.playlist.id }) { uiModel ->
                    val playlistId = uiModel.playlist.id.toLongOrNull() ?: -1L
                    PlaylistListItem(
                        modifier = Modifier.animateItem(),
                        uiModel = uiModel, 
                        onClick = { onNavigateToPlaylist(playlistId) },
                        onPlayAll = { libraryViewModel.playPlaylist(playlistId) },
                        onDelete = { 
                            playlistToDelete = playlistId
                        },
                        onEdit = { 
                            showEditDialogFor = PlaylistEntity(
                                id = playlistId,
                                name = uiModel.playlist.name,
                                description = "", 
                                createdAt = System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis(),
                                isPinned = uiModel.playlist.isPinned
                            )
                        }
                    )
                }
            }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaylistListItem(
    uiModel: PlaylistUiModel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onPlayAll: () -> Unit = {},
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    com.yourname.dhwani.ui.components.NeonGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        isActive = false,
        cornerRadius = 16.dp,
        padding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
        // Artwork logic
        PlaylistArtworkImage(
            artworks = uiModel.artworkUris,
            modifier = Modifier.size(64.dp),
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = uiModel.playlist.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Playlist • ${uiModel.playlist.songCount} songs",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))
        
        Box {
            IconButton(onClick = { expanded = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More options",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Play All") },
                    onClick = { 
                        onPlayAll()
                        expanded = false
                    },
                    leadingIcon = { Icon(androidx.compose.material.icons.Icons.Filled.PlayArrow, contentDescription = null) }
                )
                DropdownMenuItem(
                    text = { Text("Edit") },
                    onClick = { 
                        onEdit()
                        expanded = false
                    },
                    leadingIcon = { Icon(androidx.compose.material.icons.Icons.Filled.Edit, contentDescription = null) }
                )
                DropdownMenuItem(
                    text = { Text("Delete") },
                    onClick = { 
                        onDelete()
                        expanded = false
                    },
                    leadingIcon = { Icon(androidx.compose.material.icons.Icons.Filled.Delete, contentDescription = null) }
                )
            }
            }
        }
    }
}

@Composable
fun FavoritePlaylistListItem(
    playlist: PlaylistEntity,
    onClick: () -> Unit = {}
) {
    com.yourname.dhwani.ui.components.NeonGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        isActive = false, // Turned off to reduce lag
        cornerRadius = 16.dp,
        padding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
        val colorInt = try { android.graphics.Color.parseColor(playlist.color) } catch (e: Exception) { android.graphics.Color.DKGRAY }
        
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(colorInt).copy(alpha=0.8f), Color(colorInt).copy(alpha=0.4f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "The tracks you loved",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        }
    }
}

@Composable
fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String, songIds: List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedSongs by remember { mutableStateOf<List<com.yourname.dhwani.domain.model.Song>>(emptyList()) }
    var showSongSelection by remember { mutableStateOf(false) }

    com.yourname.dhwani.ui.components.NeonDialog(
        onDismissRequest = onDismiss,
        title = "Create New Playlist"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            com.yourname.dhwani.ui.components.NeonTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = "Playlist Name",
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            com.yourname.dhwani.ui.components.NeonTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = "Description (Optional)",
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = { showSongSelection = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (selectedSongs.isEmpty()) "Add Songs" else "Add Songs (${selectedSongs.size} selected)")
            }
        }
        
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
                onClick = { onCreate(name.trim(), description.trim(), selectedSongs.map { it.id }) },
                enabled = name.isNotBlank()
            ) {
                Text("Create")
            }
        }
    }

    if (showSongSelection) {
        com.yourname.dhwani.ui.components.SongSelectionBottomSheet(
            onDismissRequest = { showSongSelection = false },
            onSongsSelected = { songs ->
                selectedSongs = songs
                showSongSelection = false
            }
        )
    }
}

@Composable
fun SmartPlaylistCard(
    playlist: PlaylistEntity,
    onClick: () -> Unit
) {
    val colorInt = try {
        android.graphics.Color.parseColor(playlist.color)
    } catch (e: Exception) {
        android.graphics.Color.DKGRAY
    }
    val baseColor = Color(colorInt)
    val gradient = Brush.linearGradient(
        colors = listOf(
            baseColor.copy(alpha = 0.8f),
            baseColor.copy(alpha = 0.4f)
        )
    )

    val iconVector = when (playlist.icon) {
        "star" -> Icons.Filled.Star
        "local_fire_department" -> Icons.Filled.LocalFireDepartment
        "diamond" -> Icons.Filled.Diamond
        "history" -> Icons.Filled.History
        else -> Icons.Filled.AccountCircle
    }

    com.yourname.dhwani.ui.components.NeonGlassCard(
        modifier = Modifier
            .width(140.dp)
            .heightIn(min = 140.dp)
            .wrapContentHeight()
            .clickable { onClick() },
        isActive = false, // Not actively playing, but has the glass look
        cornerRadius = 16.dp,
        padding = 16.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = baseColor, // Use the smart playlist color for the icon instead of white
                modifier = Modifier.size(36.dp)
            )
            
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
