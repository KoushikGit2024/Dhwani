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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.ui.components.ArtworkImage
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
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (currentQueue.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Queue is empty", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            val listState = rememberLazyListState()
            var draggedDistance by remember { mutableStateOf(0f) }
            var draggingItemIndex by remember { mutableStateOf<Int?>(null) }
            
            // Local state for smooth dragging
            var localQueue by remember(currentQueue) { mutableStateOf(currentQueue) }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentQueue) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { offset ->
                                val item = listState.layoutInfo.visibleItemsInfo.firstOrNull {
                                    offset.y.toInt() in it.offset..(it.offset + it.size)
                                }
                                draggingItemIndex = item?.index
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                draggedDistance += dragAmount.y
                                val currentDraggingIndex = draggingItemIndex ?: return@detectDragGesturesAfterLongPress
                                
                                val startOffset = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == currentDraggingIndex }?.offset ?: 0
                                val targetOffset = startOffset + draggedDistance
                                
                                val targetItem = listState.layoutInfo.visibleItemsInfo.firstOrNull {
                                    targetOffset.toInt() in it.offset..(it.offset + it.size)
                                }
                                
                                if (targetItem != null && targetItem.index != currentDraggingIndex) {
                                    // Move locally
                                    val currentList = localQueue.toMutableList()
                                    val item = currentList.removeAt(currentDraggingIndex)
                                    currentList.add(targetItem.index, item)
                                    localQueue = currentList
                                    
                                    draggingItemIndex = targetItem.index
                                    draggedDistance = 0f
                                }
                            },
                            onDragEnd = {
                                // Commit to ViewModel
                                val from = draggingItemIndex
                                if (from != null) {
                                    // We'd ideally need the original index to call moveItem, but since we updated localQueue iteratively, 
                                    // it's easier to just pass the whole list back, or rely on moveItem called one-by-one.
                                    // Actually, calling viewModel.moveItem continuously is fine if we use the right keys.
                                    viewModel.setQueue(localQueue)
                                }
                                draggingItemIndex = null
                                draggedDistance = 0f
                            },
                            onDragCancel = {
                                localQueue = currentQueue // Revert
                                draggingItemIndex = null
                                draggedDistance = 0f
                            }
                        )
                    },
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(
                    items = localQueue,
                    key = { _, song -> song.id }
                ) { index, song ->
                    val isPlaying = song.id == (if (currentSongIndex in currentQueue.indices) currentQueue[currentSongIndex].id else null)
                    
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { dismissValue ->
                            if (dismissValue == SwipeToDismissBoxValue.EndToStart || dismissValue == SwipeToDismissBoxValue.StartToEnd) {
                                viewModel.removeItem(index)
                                true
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
                                    mainViewModel.playSongFromQueue(index)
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
    onClick: () -> Unit
) {
    val backgroundColor = if (isPlaying) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val contentColor = if (isPlaying) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(12.dp)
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
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Drag to reorder",
                    tint = contentColor.copy(alpha = 0.5f),
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
    }
}
