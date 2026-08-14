package com.yourname.dhwani.ui.components.tour

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned

enum class TourStep(val title: String, val description: String) {
    LIBRARY_TAB(
        title = "Scan Your Music",
        description = "Go to the Library tab to scan your device for audio files and build your collection."
    ),
    PLAYLISTS_TAB(
        title = "Smart Mixes",
        description = "Create custom playlists and listen to automatically generated Smart Mixes here."
    ),
    SETTINGS_ICON(
        title = "Personalize Dhwani",
        description = "Tap here to change the Neon theme, toggle Dark Mode, and adjust app settings."
    )
}

class TourState {
    var isActive by mutableStateOf(false)
        private set
    
    var currentStep by mutableStateOf(0)
        private set

    val steps = TourStep.values()
    
    // Maps each step to its screen bounds (Rect)
    val targets = mutableStateMapOf<TourStep, Rect>()

    fun startTour() {
        if (steps.isNotEmpty()) {
            currentStep = 0
            isActive = true
        }
    }

    fun nextStep() {
        if (currentStep < steps.size - 1) {
            currentStep++
        } else {
            endTour()
        }
    }

    fun endTour() {
        isActive = false
    }
}

val LocalTourState = compositionLocalOf<TourState> { error("No TourState provided") }

/**
 * Modifier to attach to a UI element to register its bounds for the App Tour.
 */
fun Modifier.tourTarget(step: TourStep): Modifier = composed {
    val tourState = LocalTourState.current
    onGloballyPositioned { coordinates ->
        tourState.targets[step] = coordinates.boundsInWindow()
    }
}
