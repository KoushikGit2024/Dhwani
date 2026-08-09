package com.yourname.dhwani.ui.queue

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.ui.components.ArtworkImage
import com.yourname.dhwani.ui.components.DelayedVisibility
import com.yourname.dhwani.ui.navigation.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueBottomSheetContent(
    viewModel: QueueViewModel = hiltViewModel(),
    mainViewModel: MainViewModel = hiltViewModel(),
    onSongClick: (Int) -> Unit
) {
    val currentQueue by viewModel.currentQueue.collectAsStateWithLifecycle()
    val currentSongIndex by viewModel.currentSongIndex.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Playing Next",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
        )

        if (currentQueue.isEmpty()) {
            DelayedVisibility(visible = true) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    com.yourname.dhwani.ui.components.NeonEmptyState(message = "Queue is empty")
                }
            }
        } else {
            val listState = rememberLazyListState()
            var draggedDistance by remember { mutableStateOf(0f) }
            var draggingItemIndex by remember { mutableStateOf<Int?>(null) }
            
            // Only show current and upcoming songs in the queue UI (pop past songs)
            val displayQueue = currentQueue.drop(currentSongIndex.coerceAtLeast(0))
            var localQueue by remember(displayQueue) { mutableStateOf(displayQueue) }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(
                    items = localQueue,
                    key = { _, song -> song.id }
                ) { index, song ->
                    val isPlaying = song.id == (if (currentSongIndex in currentQueue.indices) currentQueue[currentSongIndex].id else null)
                    
                    val actualIndex = index + currentSongIndex.coerceAtLeast(0)
                    
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { dismissValue ->
                            if (dismissValue == SwipeToDismissBoxValue.EndToStart || dismissValue == SwipeToDismissBoxValue.StartToEnd) {
                                if (index > 0) { // Don't allow swipe dismissing the currently playing song
                                    viewModel.removeItem(actualIndex)
                                    true
                                } else {
                                    false
                                }
                            } else {
                                false
                            }
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        modifier = Modifier.animateItem(),
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .graphicsLayer {
                                        val offset = try { dismissState.requireOffset() } catch (e: Exception) { 0f }
                                        alpha = if (kotlin.math.abs(offset) > 1f) 1f else 0f
                                    }
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        },
                        content = {
                            QueueItem(
                                song = song,
                                isPlaying = isPlaying,
                                onClick = {
                                    mainViewModel.playSongFromQueue(actualIndex)
                                },
                                onMoveUp = {
                                    if (index > 1) { // Prevents moving an upcoming song above the currently playing song
                                        viewModel.moveItem(actualIndex, actualIndex - 1)
                                    }
                                },
                                onMoveDown = {
                                    if (index > 0 && actualIndex < currentQueue.size - 1) {
                                        viewModel.moveItem(actualIndex, actualIndex + 1)
                                    }
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun QueueItem(
    song: Song,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    val contentColor = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    com.yourname.dhwani.ui.components.NeonGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        isActive = isPlaying,
        cornerRadius = 16.dp,
        padding = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArtworkImage(
                data = song.artworkUri,
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(8.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isPlaying) {
                com.yourname.dhwani.ui.components.PlayingIndicator(
                    modifier = Modifier.padding(end = 12.dp)
                )
            } else {
                Row(modifier = Modifier.padding(end = 4.dp)) {
                    IconButton(
                        onClick = onMoveUp,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowUp,
                            contentDescription = "Move Up",
                            tint = contentColor.copy(alpha = 0.7f)
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Move Down",
                            tint = contentColor.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}
