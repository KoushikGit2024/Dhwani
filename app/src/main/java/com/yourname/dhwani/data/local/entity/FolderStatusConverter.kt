package com.yourname.dhwani.data.local.entity

import androidx.room.TypeConverter

class FolderStatusConverter {
    @TypeConverter
    fun fromFolderStatus(status: FolderStatus): String {
        return status.name
    }

    @TypeConverter
    fun toFolderStatus(name: String): FolderStatus {
        return try {
            FolderStatus.valueOf(name)
        } catch (e: Exception) {
            FolderStatus.DEFAULT
        }
    }
}
