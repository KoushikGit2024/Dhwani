package com.yourname.dhwani.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NeonListSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 5
) {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "shimmer_transition")
    val translation = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                durationMillis = 1000,
                easing = androidx.compose.animation.core.FastOutSlowInEasing
            ),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "shimmer_translation"
    ).value


    Column(modifier = modifier) {
        repeat(count) {
            NeonGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                isActive = false,
                cornerRadius = 20.dp,
                padding = 12.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Artwork Placeholder
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .shimmerEffect(translation = translation, shape = RoundedCornerShape(16.dp))
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    // Text Placeholders
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(16.dp)
                                .shimmerEffect(translation = translation, shape = RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.4f)
                                .height(12.dp)
                                .shimmerEffect(translation = translation, shape = RoundedCornerShape(4.dp))
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // More icon placeholder
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .shimmerEffect(translation = translation, shape = RoundedCornerShape(12.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun NeonQuickAccessSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 6 // Standard is 6 tiles (3 rows of 2)
) {

    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "shimmer_transition")
    val translation = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                durationMillis = 1000,
                easing = androidx.compose.animation.core.FastOutSlowInEasing
            ),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "shimmer_translation"
    ).value

    val rowCount = (count + 1) / 2
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        for (i in 0 until rowCount) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Item 1
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .shimmerEffect(translation = translation, shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(14.dp)
                                .padding(end = 16.dp)
                                .shimmerEffect(translation = translation, shape = RoundedCornerShape(4.dp))
                        )
                    }
                }
                
                // Item 2
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .shimmerEffect(translation = translation, shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(14.dp)
                                .padding(end = 16.dp)
                                .shimmerEffect(translation = translation, shape = RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NeonSquareMediaSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 5,
    size: androidx.compose.ui.unit.Dp = 120.dp
) {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "shimmer_transition")
    val translation = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                durationMillis = 1000,
                easing = androidx.compose.animation.core.FastOutSlowInEasing
            ),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "shimmer_translation"
    ).value
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(count) {
            Column(
                modifier = Modifier.width(size),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(size)
                        .shimmerEffect(translation = translation, shape = RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(14.dp)
                        .shimmerEffect(translation = translation, shape = RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(10.dp)
                        .shimmerEffect(translation = translation, shape = RoundedCornerShape(4.dp))
                )
            }
        }
    }
}

@Composable
fun HomeScreenSkeleton() {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(16.dp))
        // Quick access
        NeonQuickAccessSkeleton(count = 3)
        Spacer(modifier = Modifier.height(32.dp))
        // Carousel 1
        Surface(modifier = Modifier.height(24.dp).width(140.dp).padding(bottom = 8.dp), color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.3f), shape = RoundedCornerShape(4.dp)) {}
        NeonSquareMediaSkeleton(count = 3, size = 140.dp)
        Spacer(modifier = Modifier.height(32.dp))
        // Carousel 2
        Surface(modifier = Modifier.height(24.dp).width(160.dp).padding(bottom = 8.dp), color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.3f), shape = RoundedCornerShape(4.dp)) {}
        NeonSquareMediaSkeleton(count = 3, size = 140.dp)
    }
}

@Composable
fun PlaylistsScreenSkeleton() {
    Column(modifier = Modifier.fillMaxSize()) {
        androidx.compose.material3.Text("Smart Mixes", style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
             modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        NeonSquareMediaSkeleton(
            modifier = Modifier.padding(horizontal = 16.dp),
            count = 3,
            size = 140.dp
        )
        Spacer(Modifier.height(24.dp))
        NeonListSkeleton(count = 5)
    }
}
