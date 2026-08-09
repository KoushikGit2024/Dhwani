package com.yourname.dhwani.ui.scan

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    viewModel: ScanViewModel = hiltViewModel(),
    onNavigateToBlacklisted: () -> Unit = {}
) {
    val unlistedSongs by viewModel.unlistedSongs.collectAsStateWithLifecycle()
    val selectedSongIds by viewModel.selectedSongIds.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val isAdding by viewModel.isAdding.collectAsStateWithLifecycle()

    var showConfirmDialog by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Discover Music", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToBlacklisted) {
                        Icon(Icons.Default.Restore, contentDescription = "Recover Blacklisted Songs")
                    }
                    if (selectedSongIds.isNotEmpty()) {
                        TextButton(onClick = { viewModel.selectAll() }) {
                            Text("Select All")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        floatingActionButton = {
            if (selectedSongIds.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showConfirmDialog = true },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Add ${selectedSongIds.size} Songs") }
                )
            }
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PullToRefreshBox(
                isRefreshing = isScanning,
                onRefresh = { viewModel.rescan() },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp) // Spacing for MiniPlayer & FAB
                ) {
                    item {
                        // Radar Animation / Scanning State
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isScanning && unlistedSongs.isEmpty()) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    com.yourname.dhwani.ui.components.NeonLoadingSpinner()
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("Scanning device for new music...", style = MaterialTheme.typography.bodyMedium)
                                }
                            } else if (!isScanning && unlistedSongs.isEmpty()) {
                                Text("No new music found on device.", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    itemsIndexed(unlistedSongs) { index, song ->
                            // Trigger load more when reaching the end
                            if (index >= unlistedSongs.size - 1 && !isScanning) {
                                LaunchedEffect(unlistedSongs.size) {
                                    viewModel.loadMoreUnlistedSongs()
                                }
                            }

                            val isSelected = selectedSongIds.contains(song.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleSelection(song.id) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                com.yourname.dhwani.ui.components.NeonCheckbox(
                                    checked = isSelected,
                                    onCheckedChange = { viewModel.toggleSelection(song.id) }
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val context = androidx.compose.ui.platform.LocalContext.current
                                    val formattedSize = android.text.format.Formatter.formatShortFileSize(context, song.size)
                                    Text(
                                        text = "${song.artist} • ${song.album} • $formattedSize",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        
                        if (isScanning && unlistedSongs.isNotEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    com.yourname.dhwani.ui.components.NeonLoadingSpinner()
                                }
                            }
                        }
                    }
            }
        }
    }

    if (showConfirmDialog) {
        com.yourname.dhwani.ui.components.NeonDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = "Add Selected Songs"
        ) {
            Text("Are you sure you want to add ${selectedSongIds.size} songs to your Dhwani library?")
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        val count = selectedSongIds.size
                        viewModel.blacklistSelectedSongs {
                            showConfirmDialog = false
                            android.widget.Toast.makeText(context.applicationContext, "Blacklisted $count songs", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !isAdding
                ) {
                    Text("Blacklist", color = MaterialTheme.colorScheme.error)
                }
                TextButton(
                    onClick = { showConfirmDialog = false },
                    enabled = !isAdding
                ) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val count = selectedSongIds.size
                        viewModel.addSelectedSongs {
                            showConfirmDialog = false
                            android.widget.Toast.makeText(context.applicationContext, "Added $count songs to library", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !isAdding
                ) {
                    if (isAdding) {
                        com.yourname.dhwani.ui.components.NeonLoadingSpinner(modifier = Modifier.size(24.dp))
                    } else {
                        Text("Add to Library")
                    }
                }
            }
        }
    }
}

