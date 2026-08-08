package com.yourname.dhwani.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Shape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        } else {
            // Placeholder icon (Custom Dhwani Logo)
            Icon(
                painter = painterResource(id = R.drawable.ic_dhwani_logo), // Custom Neo-Sky fallback
                contentDescription = "No Artwork",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
