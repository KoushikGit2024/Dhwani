package com.yourname.dhwani.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI

/**
 * A beautiful, animated gradient background that extracts colors from the 
 * currently playing song's artwork and powers a slow-moving, ambient 
 * neon wave visualizer to create a true premium glow.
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
                        val scaledBitmap = Bitmap.createScaledBitmap(
                            bitmap, 
                            (bitmap.width * 0.1f).toInt().coerceAtLeast(10), 
                            (bitmap.height * 0.1f).toInt().coerceAtLeast(10), 
                            false
                        )
                        
                        withContext(Dispatchers.Default) {
                            val palette = Palette.from(scaledBitmap).generate()
                            
                            val dominant = palette.dominantSwatch?.rgb
                            val muted = palette.darkMutedSwatch?.rgb ?: palette.mutedSwatch?.rgb
                            val vibrant = palette.darkVibrantSwatch?.rgb ?: palette.vibrantSwatch?.rgb
                            
                            val top = vibrant ?: dominant ?: fallbackAccent.toArgb()
                            val bottom = muted ?: dominant ?: fallbackColor.toArgb()

                            val rawTopColor = Color(top)
                            val rawBottomColor = Color(bottom)
                            
                            targetTopColor = rawTopColor.copy(alpha = 0.85f)
                            targetBottomColor = rawBottomColor.copy(alpha = 0.5f)
                        }
                    }
                }
            } catch (e: Exception) {
                targetTopColor = fallbackColor
                targetBottomColor = fallbackColor
            }
        }
    }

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

    // ── Perpetual ambient motion for the visualizer waves ────────
    val infinite = rememberInfiniteTransition(label = "ambient_bg")
    val clockRadians by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clock"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val waves = remember(animatedTopColor, animatedBottomColor) {
        listOf(
            WaveSpec(
                color = animatedTopColor, secondaryColor = animatedBottomColor,
                baseAmplitude = 0.25f, frequency = 0.8f, speed = 0.3f,
                phaseOffset = 0f, centerY = 0.6f, strokeWeight = 0.8f
            ),
            WaveSpec(
                color = animatedBottomColor, secondaryColor = animatedTopColor,
                baseAmplitude = 0.35f, frequency = 0.6f, speed = -0.2f,
                phaseOffset = PI.toFloat() / 2f, centerY = 0.4f, strokeWeight = 1.0f
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        animatedTopColor.copy(alpha = 0.6f),
                        animatedBottomColor.copy(alpha = 0.3f),
                        Color.Transparent
                    )
                )
            )
    ) {
        // Draw the massive, blurred, ambient neon waves in the background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val strokeUnit = (w / 100f).coerceAtLeast(1f) * 0.045f

            waves.forEach { spec ->
                val phase = clockRadians * spec.speed
                // Render the solid body for a glassy glow behind everything
                val wavePath = buildWavePath(spec, w, h, phase, breathe)
                val body = closeToBaseline(wavePath, w, h)
                drawPath(
                    path = body,
                    brush = Brush.verticalGradient(
                        0f to spec.color.copy(alpha = 0.15f),
                        1f to Color.Transparent
                    ),
                    blendMode = BlendMode.Plus
                )
                
                // Draw a very soft, out-of-focus tracing line
                drawGlowingPath(
                    path = wavePath,
                    baseColor = spec.color,
                    strokeUnit = strokeUnit * 2f * spec.strokeWeight,
                    intensity = 0.35f // Keep it subtle so it doesn't distract from album art
                )
            }
        }
    }
}
