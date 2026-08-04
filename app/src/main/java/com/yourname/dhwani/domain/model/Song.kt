package com.yourname.dhwani.domain.model

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: String,
    val duration: Long,
    val trackNumber: Int,
    val discNumber: Int,
    val year: Int,
    val dateAdded: Long,
    val dateModified: Long,
    val size: Long,
    val mimeType: String,
    val uri: String,
    val artworkUri: String,
    val folderPath: String = "",
    val isFavorite: Boolean = false
)
