package com.yourname.dhwani.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A beautiful, animated gradient background that extracts colors from the 
 * currently playing song's artwork to create a premium ambient glow.
 */
@Composable
fun AmbientBackground(
    artworkUri: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fallbackColor = MaterialTheme.colorScheme.background
    val fallbackAccent = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)

    var targetTopColor by remember { mutableStateOf(fallbackColor) }
    var targetBottomColor by remember { mutableStateOf(fallbackColor) }

    LaunchedEffect(artworkUri, fallbackColor, fallbackAccent) {
        if (artworkUri.isNullOrEmpty()) {
            targetTopColor = fallbackColor
            targetBottomColor = fallbackColor
            return@LaunchedEffect
        }

        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(artworkUri)
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream.close()
                    
                    if (bitmap != null) {
                        // Create a scaled down bitmap for faster palette extraction
                        val scaledBitmap = Bitmap.createScaledBitmap(
                            bitmap, 
                            (bitmap.width * 0.1f).toInt().coerceAtLeast(10), 
                            (bitmap.height * 0.1f).toInt().coerceAtLeast(10), 
                            false
                        )
                        
                        val palette = Palette.from(scaledBitmap).generate()
                        
                        // Extract rich colors
                        val dominant = palette.dominantSwatch?.rgb
                        val muted = palette.darkMutedSwatch?.rgb ?: palette.mutedSwatch?.rgb
                        val vibrant = palette.darkVibrantSwatch?.rgb ?: palette.vibrantSwatch?.rgb
                        
                        // Select colors prioritizing a dark, ambient look
                        val top = vibrant ?: dominant ?: fallbackAccent.toArgb()
                        val bottom = muted ?: dominant ?: fallbackColor.toArgb()

                        // Make colors highly visible and vibrant for a true premium look
                        val rawTopColor = Color(top)
                        val rawBottomColor = Color(bottom)
                        
                        targetTopColor = rawTopColor.copy(alpha = 0.85f)
                        targetBottomColor = rawBottomColor.copy(alpha = 0.5f)
                    }
                }
            } catch (e: Exception) {
                targetTopColor = fallbackColor
                targetBottomColor = fallbackColor
            }
        }
    }

    // Smoothly animate between colors when song changes (1.5 seconds crossfade)
    val animatedTopColor by animateColorAsState(
        targetValue = targetTopColor,
        animationSpec = tween(durationMillis = 1500),
        label = "AmbientTopColor"
    )
    
    val animatedBottomColor by animateColorAsState(
        targetValue = targetBottomColor,
        animationSpec = tween(durationMillis = 1500),
        label = "AmbientBottomColor"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background) // Base layer
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        animatedTopColor,
                        animatedBottomColor,
                        Color.Transparent // Fade out entirely at the bottom
                    )
                )
            )
    )
}
