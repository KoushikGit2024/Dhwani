package com.yourname.dhwani.prefs

data class UserPreferences(
    val darkMode: Boolean = true,
    val lastSongId: Long? = null,
    val lastPositionMs: Long = 0L
)

