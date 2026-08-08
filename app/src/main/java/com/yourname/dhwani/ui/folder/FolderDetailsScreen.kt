package com.yourname.dhwani.ui.folder

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.ui.components.SongListTile
import com.yourname.dhwani.ui.components.SongOptionsBottomSheet
import com.yourname.dhwani.ui.components.PlaylistPickerBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderDetailsScreen(
    folderPath: String,
    onBackClick: () -> Unit,
    onNavigateToAlbum: (String) -> Unit,
    onNavigateToArtist: (String) -> Unit,
    viewModel: FolderDetailsViewModel = hiltViewModel(),
    libraryViewModel: com.yourname.dhwani.ui.library.LibraryViewModel = hiltViewModel()
) {
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val currentQueueTitle by viewModel.currentQueueTitle.collectAsStateWithLifecycle()
    val currentPlayingSongId by viewModel.currentPlayingSongId.collectAsStateWithLifecycle()
    val folderName = folderPath.substringAfterLast('/')

    var selectedSongForOptions by remember { mutableStateOf<Song?>(null) }
    var showPlaylistPickerForSong by remember { mutableStateOf<Song?>(null) }

    val isContextMatch = currentQueueTitle == "folder_${folderPath}"
    val showPause = isPlaying && isContextMatch

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(folderName, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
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
                        } else if (songs.isNotEmpty()) {
                            viewModel.playSong(songs.first())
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
            }
            
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(songs) { index, song ->
                    SongListTile(
                        title = song.title,
                        artist = song.artist,
                        artworkUri = song.artworkUri,
                        isPlaying = isContextMatch && song.id == currentPlayingSongId,
                        onClick = { viewModel.playSong(song) },
                        onLongClick = { selectedSongForOptions = song },
                        onMoreClick = { selectedSongForOptions = song }
                    )
                }
            }
        }
    }

    selectedSongForOptions?.let { song ->
        SongOptionsBottomSheet(
            song = song,
            onDismissRequest = { selectedSongForOptions = null },
            onNavigateToAlbum = { onNavigateToAlbum(it) },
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
            }
        )
    }
}
