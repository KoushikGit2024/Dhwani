package com.yourname.dhwani.domain.model

data class Playlist(
    val id: String,
    val name: String,
    val songCount: Int,
    val isPinned: Boolean = false
)
