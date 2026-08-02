package com.yourname.dhwani.ui.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment

@Composable
fun DebugOverlay(
    isOverlayVisible: Boolean,
    onToggle: () -> Unit,
    onRunDiagnostics: () -> Unit,
    songsLoaded: Int,
    diagnosticsResult: String?,
    playbackState: String,
    isControllerConnected: Boolean,
    queueSize: Int,
    currentSongTitle: String,
    playbackError: String?,
    currentPosition: Long
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (isOverlayVisible) {
            Card(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 100.dp, end = 16.dp)
                    .width(220.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.8f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("DEBUG", color = Color.Green, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 4.dp))
                    Text("Songs Loaded: $songsLoaded", color = Color.White, fontSize = 12.sp)
                    Text("Current Queue: $queueSize", color = Color.White, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Player: $playbackState", color = Color.White, fontSize = 12.sp)
                    Text("MediaSession: ${if (isControllerConnected) "Connected" else "Disconnected"}", color = Color.White, fontSize = 12.sp)
                    Text("Current Song: $currentSongTitle", color = Color.White, fontSize = 12.sp)
                    Text("Position: ${currentPosition / 1000}s", color = Color.White, fontSize = 12.sp)
                    if (playbackError != null) {
                        Text("Error: $playbackError", color = Color.Red, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onRunDiagnostics,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text("Dump MediaStore", fontSize = 10.sp)
                    }
                    if (diagnosticsResult != null) {
                        Text(diagnosticsResult, color = Color.Yellow, fontSize = 10.sp, maxLines = 3)
                    }
                }
            }
        }

        SmallFloatingActionButton(
            onClick = onToggle,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            containerColor = Color.DarkGray.copy(alpha = 0.5f),
            contentColor = Color.Green
        ) {
            Text("D", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }
    }
}
