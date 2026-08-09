package com.yourname.dhwani.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.ui.components.ArtworkImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlacklistedSongsScreen(
    viewModel: BlacklistedSongsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val blacklistedSongs by viewModel.blacklistedSongs.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recover Blacklisted Songs", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                com.yourname.dhwani.ui.components.NeonLoadingSpinner()
            }
        } else if (blacklistedSongs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No blacklisted songs.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                items(
                    items = blacklistedSongs,
                    key = { it.id }
                ) { song ->
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text(song.title, maxLines = 1) },
                        supportingContent = { Text("${song.artist} • ${song.album}", maxLines = 1) },
                        leadingContent = {
                            ArtworkImage(
                                data = song.artworkUri,
                                modifier = Modifier.size(48.dp)
                            )
                        },
                        trailingContent = {
                            IconButton(onClick = { 
                                viewModel.unblacklistSong(song.id) 
                                android.widget.Toast.makeText(context.applicationContext, "Song recovered", android.widget.Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Restore,
                                    contentDescription = "Recover Song",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
