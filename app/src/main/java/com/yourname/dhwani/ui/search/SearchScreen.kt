package com.yourname.dhwani.ui.search

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.model.Album
import com.yourname.dhwani.domain.model.Artist
import com.yourname.dhwani.ui.library.LibraryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel = hiltViewModel(),
    libraryViewModel: LibraryViewModel = hiltViewModel(),
    onNavigateToPlaylist: (Long) -> Unit,
    onNavigateToAlbum: (String) -> Unit,
    onNavigateToArtist: (String) -> Unit,
    avatarUri: String?,
    onOpenAccountMenu: () -> Unit
) {
    val query by searchViewModel.searchQuery.collectAsStateWithLifecycle()
    val filter by searchViewModel.searchFilter.collectAsStateWithLifecycle()
    val recentSearches by searchViewModel.recentSearches.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { searchViewModel.onSearchQueryChanged(it) },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester),
                        placeholder = { Text("What do you want to listen to?") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { searchViewModel.onSearchQueryChanged("") }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onOpenAccountMenu) {
                        if (avatarUri != null) {
                            com.yourname.dhwani.ui.components.ArtworkImage(
                                data = avatarUri,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = "Profile and Account",
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    item {
                        FilterChip(
                            selected = filter == SearchFilter.ALL,
                            onClick = { searchViewModel.onFilterChanged(SearchFilter.ALL) },
                            label = { Text("All") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filter == SearchFilter.SONGS,
                            onClick = { searchViewModel.onFilterChanged(SearchFilter.SONGS) },
                            label = { Text("Songs") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filter == SearchFilter.ALBUMS,
                            onClick = { searchViewModel.onFilterChanged(SearchFilter.ALBUMS) },
                            label = { Text("Albums") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filter == SearchFilter.ARTISTS,
                            onClick = { searchViewModel.onFilterChanged(SearchFilter.ARTISTS) },
                            label = { Text("Artists") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filter == SearchFilter.PLAYLISTS,
                            onClick = { searchViewModel.onFilterChanged(SearchFilter.PLAYLISTS) },
                            label = { Text("Playlists") }
                        )
                    }
                }
            }
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        val uiState by searchViewModel.searchUiState.collectAsStateWithLifecycle()
        var songForOptions by remember { mutableStateOf<Song?>(null) }
        var showPlaylistPicker by remember { mutableStateOf(false) }
        var songsToAddToPlaylist by remember { mutableStateOf<List<Song>>(emptyList()) }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 88.dp) // Spacing for MiniPlayer
        ) {
            if (query.isBlank()) {
                // Empty State: Show Recent Searches
                if (recentSearches.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Recent Searches", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { searchViewModel.clearSearchHistory() }) {
                                Text("Clear")
                            }
                        }
                    }

                    items(recentSearches) { history ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    searchViewModel.onSearchQueryChanged(history.query)
                                    focusManager.clearFocus()
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = history.query,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { searchViewModel.deleteRecentSearch(history.query) }) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove")
                            }
                        }
                    }
                }
            } else {
                when (val state = uiState) {
                    is SearchUiState.Idle -> { }
                    is SearchUiState.Loading -> {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is SearchUiState.Error -> {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text(state.message, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    is SearchUiState.NoResults -> {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("No results found for \"$query\"", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    is SearchUiState.Success -> {
                        val showSongs = filter == SearchFilter.ALL || filter == SearchFilter.SONGS
                        val showAlbums = filter == SearchFilter.ALL || filter == SearchFilter.ALBUMS
                        val showArtists = filter == SearchFilter.ALL || filter == SearchFilter.ARTISTS
                        val showPlaylists = filter == SearchFilter.ALL || filter == SearchFilter.PLAYLISTS

                        if (showSongs && state.result.songs.isNotEmpty()) {
                            item { SectionHeader("Songs") }
                            items(state.result.songs, key = { "song_${it.id}" }) { song ->
                                AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                                    SongResultItem(
                                        song = song,
                                        onClick = {
                                            searchViewModel.saveSearchQuery(query)
                                            focusManager.clearFocus()
                                            libraryViewModel.playSong(song)
                                        },
                                        onMoreClick = { songForOptions = song }
                                    )
                                }
                            }
                        }

                        if (showAlbums && state.result.albums.isNotEmpty()) {
                            item { SectionHeader("Albums") }
                            items(state.result.albums, key = { "album_${it.id}" }) { album ->
                                AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                                    AlbumResultItem(
                                        album = album,
                                        onClick = {
                                            searchViewModel.saveSearchQuery(query)
                                            focusManager.clearFocus()
                                            val encoded = URLEncoder.encode(album.title, StandardCharsets.UTF_8.name())
                                            onNavigateToAlbum("album_details/$encoded")
                                        }
                                    )
                                }
                            }
                        }

                        if (showArtists && state.result.artists.isNotEmpty()) {
                            item { SectionHeader("Artists") }
                            items(state.result.artists, key = { "artist_${it.id}" }) { artist ->
                                AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                                    ArtistResultItem(
                                        artist = artist,
                                        onClick = {
                                            searchViewModel.saveSearchQuery(query)
                                            focusManager.clearFocus()
                                            val encoded = URLEncoder.encode(artist.name, StandardCharsets.UTF_8.name())
                                            onNavigateToArtist("artist_details/$encoded")
                                        }
                                    )
                                }
                            }
                        }

                        if (showPlaylists && state.playlists.isNotEmpty()) {
                            item { SectionHeader("Playlists") }
                            items(state.playlists, key = { "playlist_${it.id}" }) { playlist ->
                                AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                                    PlaylistResultItem(
                                        playlist = playlist,
                                        onClick = {
                                            searchViewModel.saveSearchQuery(query)
                                            focusManager.clearFocus()
                                            onNavigateToPlaylist(playlist.id)
                                        }
                                    )
                                }
                            }
                        }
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
                onPlaylistSelected = { playlist ->
                    libraryViewModel.addSongsToPlaylist(playlist.id, songsToAddToPlaylist)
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

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
fun SongResultItem(song: Song, onClick: () -> Unit, onMoreClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(48.dp)
        ) {
            AsyncImage(
                model = song.artworkUri,
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${song.artist} • ${song.album}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onMoreClick) {
            Icon(Icons.Filled.MoreVert, contentDescription = "Options")
        }
    }
}

@Composable
fun PlaylistResultItem(playlist: PlaylistEntity, onClick: () -> Unit, libraryViewModel: LibraryViewModel = hiltViewModel()) {
    var expanded by remember { mutableStateOf(false) }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (playlist.description.isNotBlank()) {
                Text(
                    text = playlist.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Box {
            IconButton(onClick = { expanded = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Options")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Play All") },
                    onClick = { 
                        libraryViewModel.playPlaylist(playlist.id)
                        expanded = false
                    },
                    leadingIcon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) }
                )
            }
        }
    }
}

@Composable
fun AlbumResultItem(album: Album, onClick: () -> Unit, libraryViewModel: LibraryViewModel = hiltViewModel()) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(48.dp)
        ) {
            AsyncImage(
                model = album.artworkUri,
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = album.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Album • ${album.artist}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box {
            IconButton(onClick = { expanded = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Options")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Play All") },
                    onClick = { 
                        libraryViewModel.playAlbum(album.title)
                        expanded = false
                    },
                    leadingIcon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) }
                )
            }
        }
    }
}

@Composable
fun ArtistResultItem(artist: Artist, onClick: () -> Unit, libraryViewModel: LibraryViewModel = hiltViewModel()) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Artists often lack direct artwork in MediaStore, so use an initial or icon
        Surface(
            shape = CircleShape, // Circle shape for artists
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (artist.name.isNotBlank() && artist.name.first().isLetterOrDigit()) {
                    Text(
                        text = artist.name.first().toString().uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = artist.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Artist",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box {
            IconButton(onClick = { expanded = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Options")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Play All") },
                    onClick = { 
                        libraryViewModel.playArtist(artist.name)
                        expanded = false
                    },
                    leadingIcon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) }
                )
            }
        }
    }
}
