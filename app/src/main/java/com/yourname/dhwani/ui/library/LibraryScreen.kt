package com.yourname.dhwani.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.yourname.dhwani.ui.components.SongListTile
import com.yourname.dhwani.ui.components.DelayedVisibility
import com.yourname.dhwani.domain.model.SortOrder
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.clickable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Close

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel = hiltViewModel(),
    avatarUri: String?,
    onOpenAccountMenu: () -> Unit,
    onNavigateToAlbum: (String) -> Unit,
    onNavigateToArtist: (String) -> Unit
) {
    
    val pagedSongs = viewModel.pagedSongs.collectAsLazyPagingItems()
    val duration by viewModel.duration.collectAsStateWithLifecycle()
    val bufferedPosition by viewModel.bufferedPosition.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val currentQueueTitle by viewModel.currentQueueTitle.collectAsStateWithLifecycle()
    val currentPlayingSongId by viewModel.currentPlayingSongId.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()

    var showSortSheet by remember { mutableStateOf(false) }
    var showPlaylistPicker by remember { mutableStateOf(false) }
    var songForOptions by remember { mutableStateOf<com.yourname.dhwani.domain.model.Song?>(null) }
    val selectedSongs = remember { androidx.compose.runtime.mutableStateListOf<com.yourname.dhwani.domain.model.Song>() }
    val inSelectionMode = selectedSongs.isNotEmpty()
    var songsToAddToPlaylist by remember { mutableStateOf<List<com.yourname.dhwani.domain.model.Song>>(emptyList()) }

    if (showSortSheet) {
        SortBottomSheet(
            currentSort = sortOrder,
            onSortSelected = { order ->
                viewModel.setSortOrder(order)
                showSortSheet = false
            },
            onDismiss = { showSortSheet = false }
        )
    }

    Scaffold(
        topBar = {
            if (inSelectionMode) {
                TopAppBar(
                    title = { Text("${selectedSongs.size} Selected") },
                    navigationIcon = {
                        IconButton(onClick = { selectedSongs.clear() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close Selection")
                        }
                    },
                    actions = {
                        IconButton(onClick = { 
                            songsToAddToPlaylist = selectedSongs.toList()
                            showPlaylistPicker = true 
                        }) {
                            Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = "Add to Playlist")
                        }
                        IconButton(onClick = { 
                            selectedSongs.forEach { viewModel.playNext(it) }
                            selectedSongs.clear()
                        }) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "Play Next")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            } else {
                TopAppBar(
                    title = { 
                        Column {
                            Text(
                                text = "Library",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    actions = {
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
                    }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val refreshState = pagedSongs.loadState.refresh
            
            val uiState = when {
                refreshState is LoadState.Loading -> 0
                refreshState is LoadState.Error -> 1
                refreshState is LoadState.NotLoading && pagedSongs.itemCount == 0 -> 2
                else -> 3
            }

            androidx.compose.animation.Crossfade(targetState = uiState, label = "library_crossfade") { state ->
                when (state) {
                    0 -> {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Spacer(Modifier.height(56.dp))
                            com.yourname.dhwani.ui.components.NeonListSkeleton(count = 8)
                        }
                    }
                    1 -> {
                        LibraryErrorState(onRetry = { pagedSongs.retry() })
                    }
                    2 -> {
                        DelayedVisibility(visible = true) {
                            LibraryEmptyState()
                        }
                    }
                    3 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 120.dp) // Space for taller mini player
                    ) {
                        stickyHeader {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f))
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${pagedSongs.itemCount} Songs",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = { viewModel.shuffleAll() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                                    ) {
                                        Icon(Icons.Default.Shuffle, contentDescription = "Shuffle", modifier = Modifier.padding(end = 8.dp))
                                        Text("Shuffle All", style = MaterialTheme.typography.titleMedium)
                                    }
                                    
                                    TextButton(
                                        onClick = { showSortSheet = true }
                                    ) {
                                        Icon(imageVector = Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 8.dp))
                                        Text("Sort", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                        }

                        items(
                            count = pagedSongs.itemCount,
                            key = pagedSongs.itemKey { it.id }
                        ) { index ->
                            val song = pagedSongs[index]
                            if (song != null) {
                                val isContextMatch = currentQueueTitle == "library"
                                val isCurrentlyPlaying = isContextMatch && song.id == currentPlayingSongId
                                val isSelected = selectedSongs.any { it.id == song.id }
                                SongListTile(
                                    title = song.title,
                                    artist = song.artist,
                                    artworkUri = song.artworkUri,
                                    isPlaying = isCurrentlyPlaying,
                                    onClick = { 
                                        if (inSelectionMode) {
                                            if (selectedSongs.any { it.id == song.id }) selectedSongs.removeIf { it.id == song.id } else selectedSongs.add(song)
                                        } else {
                                            viewModel.playSong(song)
                                        }
                                    },
                                    onLongClick = { 
                                        if (!inSelectionMode) {
                                            selectedSongs.add(song)
                                        }
                                    },
                                    onMoreClick = { 
                                        songForOptions = song
                                    },
                                    modifier = Modifier
                                        .animateItem()
                                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else Color.Transparent)
                                )
                            }
                        }
                        }
                    }
                }
            }
        }
        
        val contextMenuSong by viewModel.contextMenuSong.collectAsStateWithLifecycle()
        if (contextMenuSong != null) {
            com.yourname.dhwani.ui.components.NeonBottomSheet(
                onDismissRequest = { viewModel.closeContextMenu() },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(modifier = Modifier.padding(bottom = 32.dp)) {
                    Text(
                        text = contextMenuSong?.title ?: "",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    HorizontalDivider()
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Play Next") },
                        leadingContent = { Icon(Icons.Default.SkipNext, contentDescription = null) },
                        modifier = Modifier.clickable {
                            contextMenuSong?.let { viewModel.playNext(it) }
                            viewModel.closeContextMenu()
                        }
                    )
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Add to Queue") },
                        leadingContent = { Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null) },
                        modifier = Modifier.clickable {
                            contextMenuSong?.let { viewModel.addToQueue(it) }
                            viewModel.closeContextMenu()
                        }
                    )
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Add to Playlist") },
                        leadingContent = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null) },
                        modifier = Modifier.clickable {
                            contextMenuSong?.let { 
                                songsToAddToPlaylist = listOf(it)
                                showPlaylistPicker = true 
                            }
                            viewModel.closeContextMenu()
                        }
                    )
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Blacklist Song") },
                        leadingContent = { Icon(Icons.Default.Block, contentDescription = null) },
                        modifier = Modifier.clickable {
                            contextMenuSong?.let { viewModel.blacklistSong(it) }
                            viewModel.closeContextMenu()
                        }
                    )
                }
            }
        }

        if (showPlaylistPicker) {
            com.yourname.dhwani.ui.components.PlaylistPickerBottomSheet(
                onDismissRequest = { 
                    showPlaylistPicker = false
                    songsToAddToPlaylist = emptyList()
                },
                onPlaylistSelected = { playlist ->
                    viewModel.addSongsToPlaylist(playlist.id, songsToAddToPlaylist)
                    showPlaylistPicker = false
                    selectedSongs.clear()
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

@Composable
fun LibraryLoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        com.yourname.dhwani.ui.components.NeonLoadingSpinner()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortBottomSheet(
    currentSort: SortOrder,
    onSortSelected: (SortOrder) -> Unit,
    onDismiss: () -> Unit
) {
    com.yourname.dhwani.ui.components.NeonBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Sort by",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            val options = listOf(
                SortOrder.TITLE_ASC to "Title (A-Z)",
                SortOrder.TITLE_DESC to "Title (Z-A)",
                SortOrder.DATE_ADDED to "Date Added",
                SortOrder.ARTIST to "Artist",
                SortOrder.ALBUM to "Album",
                SortOrder.DURATION to "Duration",
                SortOrder.FILE_SIZE to "File Size"
            )
            options.forEach { (order, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSortSelected(order) }
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                        color = if (currentSort == order) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    if (currentSort == order) {
                        Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryErrorState(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Couldn't load library", color = MaterialTheme.colorScheme.error)
        androidx.compose.material3.TextButton(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
fun LibraryEmptyState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "Your library is empty",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
