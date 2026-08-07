package com.yourname.dhwani.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
    viewModel: SongSelectionViewModel = hiltViewModel()
) {
    val allSongs by viewModel.allSongs.collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedSongs = remember { mutableStateListOf<Song>() }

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

            LazyColumn {
                items(
                    count = allSongs.size,
                    key = { index -> allSongs[index].id }
                ) { index ->
                    val song = allSongs[index]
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
