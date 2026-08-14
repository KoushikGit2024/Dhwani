package com.yourname.dhwani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "songs",
    indices = [
        Index("album"),
        Index("artist"),
        Index("folderPath"),
        Index("albumId")
    ]
)
data class SongEntity(
    @PrimaryKey val id: String, // Maps to MediaStore _ID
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
    val uri: String, // The location reference
    val artworkUri: String,
    val folderPath: String = ""
)
