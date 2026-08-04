package com.yourname.dhwani.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yourname.dhwani.data.local.entity.FolderConfigEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderConfigDao {
    @Query("SELECT * FROM folder_config")
    fun getAllFolderConfigs(): Flow<List<FolderConfigEntity>>

    @Query("SELECT * FROM folder_config")
    suspend fun getFolderConfigsSync(): List<FolderConfigEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolderConfig(config: FolderConfigEntity)

    @Query("DELETE FROM folder_config WHERE path = :path")
    suspend fun deleteFolderConfig(path: String)
}
