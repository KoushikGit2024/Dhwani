package com.yourname.dhwani.core.utils

import android.util.Log
import com.yourname.dhwani.BuildConfig

object Logger {
    private const val GLOBAL_TAG = "DhwaniApp"

    enum class Subsystem(val tag: String) {
        MEDIA_STORE("MediaStore"),
        PLAYBACK("Playback"),
        MEDIA_SESSION("MediaSession"),
        QUEUE("Queue"),
        NOTIFICATION("Notification"),
        ARTWORK("Artwork"),
        PAGING("Paging"),
        DATABASE("Database"),
        PERMISSION("Permission"),
        DEBUG("Debug")
    }

    fun d(subsystem: Subsystem, message: String) {
        if (BuildConfig.DEBUG) {
            Log.d("${GLOBAL_TAG}-${subsystem.tag}", message)
        }
    }

    fun e(subsystem: Subsystem, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.e("${GLOBAL_TAG}-${subsystem.tag}", message, throwable)
        } else {
            Log.e("${GLOBAL_TAG}-${subsystem.tag}", message)
        }
    }

    fun i(subsystem: Subsystem, message: String) {
        Log.i("${GLOBAL_TAG}-${subsystem.tag}", message)
    }
}
