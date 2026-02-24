package com.yourname.dhwani.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.data.local.entity.PlaylistSongCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    @Insert
    suspend fun insertPlaylist(entity: PlaylistEntity): Long

    @Update
    suspend fun updatePlaylist(entity: PlaylistEntity)

    @Delete
    suspend fun deletePlaylist(entity: PlaylistEntity)

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun getPlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistSong(crossRef: PlaylistSongCrossRef)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun deletePlaylistSong(playlistId: Long, songId: Long)

    @Query(
        """
        SELECT * FROM playlist_songs
        WHERE playlistId = :playlistId
        ORDER BY positionIndex ASC
        """
    )
    fun getPlaylistSongs(playlistId: Long): Flow<List<PlaylistSongCrossRef>>

    @Query(
        """
        UPDATE playlist_songs
        SET positionIndex = :newIndex
        WHERE playlistId = :playlistId AND songId = :songId
        """
    )
    suspend fun updateSongPosition(playlistId: Long, songId: Long, newIndex: Int)
}

