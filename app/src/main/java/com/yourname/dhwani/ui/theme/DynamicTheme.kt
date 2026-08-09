package com.yourname.dhwani.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Extracts a dynamic Material 3 ColorScheme from an image URI.
 */
suspend fun extractDynamicColorScheme(
    context: Context,
    imageUri: String?,
    isDarkTheme: Boolean
): ColorScheme? = withContext(Dispatchers.IO) {
    if (imageUri == null) return@withContext null

    try {
        val loader = ImageLoader(context)
        val request = ImageRequest.Builder(context)
            .data(imageUri)
            .allowHardware(false) // Must be false to extract pixels
            .size(100) // Small size for faster processing
            .build()

        val result = loader.execute(request)
        if (result is SuccessResult) {
            val drawable = result.drawable
            val bitmap = if (drawable is BitmapDrawable) {
                drawable.bitmap
            } else {
                drawable.toBitmap()
            }

            val palette = Palette.from(bitmap).generate()

            // Map palette colors to Material 3 scheme
            val vibrant = palette.vibrantSwatch?.rgb?.let { Color(it) }
            val dominant = palette.dominantSwatch?.rgb?.let { Color(it) }
            val muted = palette.mutedSwatch?.rgb?.let { Color(it) }
            val darkVibrant = palette.darkVibrantSwatch?.rgb?.let { Color(it) }
            val lightVibrant = palette.lightVibrantSwatch?.rgb?.let { Color(it) }

            val primary = vibrant ?: dominant ?: (if (isDarkTheme) Color(0xFFBB86FC) else Color(0xFF6200EE))
            val secondary = muted ?: darkVibrant ?: (if (isDarkTheme) Color(0xFF03DAC6) else Color(0xFF03DAC6))
            val tertiary = lightVibrant ?: primary

            // Construct a basic scheme around these colors
            if (isDarkTheme) {
                return@withContext darkColorScheme(
                    primary = primary,
                    secondary = secondary,
                    tertiary = tertiary,
                    background = Color(0xFF121212),
                    surface = Color(0xFF1E1E1E),
                    surfaceVariant = Color(0xFF2C2C2C),
                    onPrimary = Color.White,
                    onSecondary = Color.Black,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            } else {
                return@withContext lightColorScheme(
                    primary = primary,
                    secondary = secondary,
                    tertiary = tertiary,
                    background = Color(0xFFF6F6F6),
                    surface = Color.White,
                    surfaceVariant = Color(0xFFE0E0E0),
                    onPrimary = Color.White,
                    onSecondary = Color.Black,
                    onBackground = Color.Black,
                    onSurface = Color.Black
                )
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    null
}
