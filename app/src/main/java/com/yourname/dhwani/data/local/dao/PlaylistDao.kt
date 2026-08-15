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

data class PlaylistWithArtworkRow(
    val playlistId: Long,
    val name: String,
    val description: String?,
    val isPinned: Boolean,
    val createdAt: Long,
    val artworkUri: String?,
    val position: Int?,
    val totalSongs: Int
)

@Dao
interface PlaylistDao {

    @Insert
    suspend fun insertPlaylist(entity: PlaylistEntity): Long

    @Update
    suspend fun updatePlaylist(entity: PlaylistEntity)

    @Delete
    suspend fun deletePlaylist(entity: PlaylistEntity)

    @Query("SELECT * FROM playlists WHERE id = :playlistId LIMIT 1")
    suspend fun getPlaylist(playlistId: Long): PlaylistEntity?

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchPlaylists(query: String): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistSong(crossRef: PlaylistSongCrossRef)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistSongs(crossRefs: List<PlaylistSongCrossRef>)

    @Query("SELECT MAX(position) FROM playlist_songs WHERE playlistId = :playlistId")
    suspend fun getMaxPosition(playlistId: Long): Int?

    @Query("SELECT * FROM playlist_songs WHERE playlistId = :playlistId AND mediaStoreId = :mediaStoreId LIMIT 1")
    suspend fun getPlaylistSongCrossRef(playlistId: Long, mediaStoreId: String): PlaylistSongCrossRef?

    @Delete
    suspend fun deletePlaylistSong(crossRef: PlaylistSongCrossRef)

    @Query(
        """
        SELECT * FROM playlist_songs
        WHERE playlistId = :playlistId
        ORDER BY position ASC
        """
    )
    fun getPlaylistSongs(playlistId: Long): Flow<List<PlaylistSongCrossRef>>

    @Query(
        """
        SELECT * FROM playlist_songs
        WHERE playlistId = :playlistId
        ORDER BY position ASC
        """
    )
    suspend fun getPlaylistSongsSync(playlistId: Long): List<PlaylistSongCrossRef>

    @Query(
        """
        UPDATE playlist_songs
        SET position = :newIndex
        WHERE playlistId = :playlistId AND mediaStoreId = :mediaStoreId
        """
    )
    suspend fun updateSongPosition(playlistId: Long, mediaStoreId: String, newIndex: Int)

    @Query("""
        SELECT p.id AS playlistId, p.name, p.description, p.isPinned, p.createdAt,
               s.artworkUri, ps.position,
               (SELECT COUNT(*) FROM playlist_songs WHERE playlistId = p.id) as totalSongs
        FROM playlists p
        LEFT JOIN playlist_songs ps ON ps.playlistId = p.id AND ps.position < 4
        LEFT JOIN songs s ON s.id = ps.mediaStoreId
        ORDER BY p.createdAt DESC, ps.position ASC
    """)
    fun getAllPlaylistsWithArtwork(): Flow<List<PlaylistWithArtworkRow>>

    @Query("DELETE FROM playlist_songs WHERE mediaStoreId IN (:songIds)")
    suspend fun removeSongsFromAllPlaylists(songIds: List<String>)
}
