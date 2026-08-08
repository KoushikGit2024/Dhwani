package com.yourname.dhwani.prefs

data class UserPreferences(
    val darkMode: Boolean = true,
    val lastSongId: Long? = null,
    val lastPositionMs: Long = 0L,
    val queueIds: List<String> = emptyList(),
    val queueIndex: Int = -1,
    val queueTitle: String? = null,
    val username: String = "User",
    val avatarUri: String? = null,
    val bio: String = "I love listening to music on Dhwani!",
    val joinedDate: Long = System.currentTimeMillis()
)

