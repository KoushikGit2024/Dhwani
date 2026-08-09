package com.yourname.dhwani.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.domain.model.Song

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongOptionsBottomSheet(
    song: Song,
    onDismissRequest: () -> Unit,
    currentPlaylistId: Long? = null,
    onNavigateToAlbum: (String) -> Unit,
    onNavigateToArtist: (String) -> Unit,
    onShowPlaylistPicker: (Song) -> Unit,
    viewModel: SongActionViewModel = hiltViewModel()
) {
    val isFavorite by viewModel.checkIsFavorite(song.id).collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    com.yourname.dhwani.ui.components.NeonBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArtworkImage(
                    data = song.artworkUri,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Actions
            LazyColumn {
                item {
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Play Next") },
                        leadingContent = { Icon(Icons.Default.PlaylistPlay, contentDescription = null) },
                        modifier = Modifier.clickable {
                            viewModel.playNext(song)
                            onDismissRequest()
                            android.widget.Toast.makeText(context.applicationContext, "Added to play next", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                
                item {
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Add to Queue") },
                        leadingContent = { Icon(Icons.Default.QueueMusic, contentDescription = null) },
                        modifier = Modifier.clickable {
                            viewModel.addToQueue(song)
                            onDismissRequest()
                            android.widget.Toast.makeText(context.applicationContext, "Added to queue", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                item {
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Add to Playlist") },
                        leadingContent = { Icon(Icons.Default.PlaylistAdd, contentDescription = null) },
                        modifier = Modifier.clickable {
                            onDismissRequest()
                            onShowPlaylistPicker(song)
                        }
                    )
                }
                
                if (currentPlaylistId != null && currentPlaylistId > 0) {
                    item {
                        com.yourname.dhwani.ui.components.NeonActionListItem(
                            headlineContent = { Text("Remove from this Playlist") },
                            leadingContent = { Icon(Icons.Default.RemoveCircleOutline, contentDescription = null) },
                            modifier = Modifier.clickable {
                                viewModel.removeFromPlaylist(currentPlaylistId, song.id)
                                onDismissRequest()
                                android.widget.Toast.makeText(context.applicationContext, "Removed from playlist", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                item {
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Unregister from App") },
                        supportingContent = { Text("Remove from database (will be re-scanned later)") },
                        leadingContent = { Icon(Icons.Default.Delete, contentDescription = null) },
                        modifier = Modifier.clickable {
                            viewModel.unregisterSong(song.id)
                            onDismissRequest()
                            android.widget.Toast.makeText(context.applicationContext, "Song unregistered from app", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                item {
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Blacklist Song") },
                        supportingContent = { Text("Hide this song from the app entirely") },
                        leadingContent = { Icon(Icons.Default.Block, contentDescription = null) },
                        modifier = Modifier.clickable {
                            viewModel.blacklistSong(song.id)
                            onDismissRequest()
                            android.widget.Toast.makeText(context.applicationContext, "Song blacklisted", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                item {
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { 
                            Text(if (isFavorite) "Remove from Favorites" else "Add to Favorites") 
                        },
                        leadingContent = { 
                            Icon(
                                if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, 
                                contentDescription = null,
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            ) 
                        },
                        modifier = Modifier.clickable {
                            viewModel.toggleFavorite(song.id)
                            val msg = if (isFavorite) "Removed from Favorites" else "Added to Favorites"
                            android.widget.Toast.makeText(context.applicationContext, msg, android.widget.Toast.LENGTH_SHORT).show()
                            onDismissRequest() // or leave open for feedback?
                        }
                    )
                }

                item {
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Go to Album") },
                        leadingContent = { Icon(Icons.Default.Album, contentDescription = null) },
                        modifier = Modifier.clickable {
                            onDismissRequest()
                            onNavigateToAlbum(song.album)
                        }
                    )
                }

                item {
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Go to Artist") },
                        leadingContent = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier.clickable {
                            onDismissRequest()
                            onNavigateToArtist(song.artist)
                        }
                    )
                }
            }
        }
    }
}
