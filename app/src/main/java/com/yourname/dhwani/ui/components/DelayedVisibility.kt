package com.yourname.dhwani.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

@Composable
fun DelayedVisibility(
    visible: Boolean,
    delayMillis: Long = 300L,
    content: @Composable () -> Unit
) {
    var showContent by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            delay(delayMillis)
            showContent = true
        } else {
            showContent = false
        }
    }

    AnimatedVisibility(
        visible = showContent,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        content()
    }
}
