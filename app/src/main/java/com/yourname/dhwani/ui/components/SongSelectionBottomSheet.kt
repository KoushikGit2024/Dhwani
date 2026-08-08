package com.yourname.dhwani.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.domain.model.Song

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongSelectionBottomSheet(
    onDismissRequest: () -> Unit,
    onSongsSelected: (List<Song>) -> Unit,
    excludeSongIds: List<String> = emptyList(),
    viewModel: SongSelectionViewModel = hiltViewModel()
) {
    val allSongs by viewModel.allSongs.collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedSongs = remember { mutableStateListOf<Song>() }
    var searchQuery by remember { mutableStateOf("") }
    
    val filteredSongs = remember(allSongs, searchQuery, excludeSongIds) {
        val nonExcluded = allSongs.filter { it.id !in excludeSongIds }
        if (searchQuery.isBlank()) {
            nonExcluded
        } else {
            nonExcluded.filter {
                it.title.contains(searchQuery, ignoreCase = true) || 
                it.artist.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f) // take up most of the screen
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (selectedSongs.isEmpty()) "Select Songs" else "${selectedSongs.size} Selected",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    TextButton(onClick = onDismissRequest) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            onSongsSelected(selectedSongs.toList())
                        },
                        enabled = selectedSongs.isNotEmpty()
                    ) {
                        Text("Add")
                    }
                }
            }
            
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search songs...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(
                    count = filteredSongs.size,
                    key = { index -> filteredSongs[index].id }
                ) { index ->
                    val song = filteredSongs[index]
                    val isSelected = selectedSongs.contains(song)
                    ListItem(
                        headlineContent = { Text(song.title) },
                        supportingContent = { Text("${song.artist} • ${song.album}") },
                        leadingContent = {
                            ArtworkImage(
                                data = song.artworkUri,
                                modifier = Modifier.size(48.dp)
                            )
                        },
                        trailingContent = {
                            if (isSelected) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        modifier = Modifier.clickable {
                            if (isSelected) {
                                selectedSongs.remove(song)
                            } else {
                                selectedSongs.add(song)
                            }
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        }
    }
}
