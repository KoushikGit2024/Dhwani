package com.yourname.dhwani.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Shape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.runtime.remember
import com.yourname.dhwani.R

@Composable
fun ArtworkImage(
    data: Any?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    shape: Shape = MaterialTheme.shapes.medium
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (data != null) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val request = remember(data) {
                ImageRequest.Builder(context)
                    .data(data)
                    .size(800) // Constrain memory usage for huge embedded covers
                    .crossfade(false) // Disabled to prevent lag during fast scrolling
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                placeholder = painterResource(id = R.drawable.default_artwork),
                error = painterResource(id = R.drawable.default_artwork),
                fallback = painterResource(id = R.drawable.default_artwork)
            )
        } else {
            // Placeholder icon (Custom Dhwani Logo)
            Image(
                painter = painterResource(id = R.drawable.default_artwork), // App logo
                contentDescription = "No Artwork",
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun PlaylistArtworkImage(
    artworks: List<String>,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (artworks.size >= 4) {
            // 2x2 Grid of Artworks
            Column {
                Row(modifier = Modifier.weight(1f)) {
                    ArtworkImage(data = artworks[0], modifier = Modifier.weight(1f).fillMaxHeight(), shape = androidx.compose.ui.graphics.RectangleShape)
                    ArtworkImage(data = artworks[1], modifier = Modifier.weight(1f).fillMaxHeight(), shape = androidx.compose.ui.graphics.RectangleShape)
                }
                Row(modifier = Modifier.weight(1f)) {
                    ArtworkImage(data = artworks[2], modifier = Modifier.weight(1f).fillMaxHeight(), shape = androidx.compose.ui.graphics.RectangleShape)
                    ArtworkImage(data = artworks[3], modifier = Modifier.weight(1f).fillMaxHeight(), shape = androidx.compose.ui.graphics.RectangleShape)
                }
            }
        } else if (artworks.isNotEmpty()) {
            // Single Artwork
            ArtworkImage(data = artworks[0], modifier = Modifier.fillMaxSize(), shape = shape)
        } else {
            // Empty / Fallback
            ArtworkImage(data = null, modifier = Modifier.fillMaxSize(), shape = shape)
        }
    }
}
