package com.yourname.dhwani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class FolderStatus {
    DEFAULT,
    WHITELIST,
    BLACKLIST
}

@Entity(tableName = "folder_config")
data class FolderConfigEntity(
    @PrimaryKey val path: String,
    val status: FolderStatus
)
