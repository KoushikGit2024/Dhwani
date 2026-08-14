package com.yourname.dhwani.domain.provider

import com.yourname.dhwani.data.local.entity.PlaylistEntity
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.AnalyticsRepository
import com.yourname.dhwani.domain.repository.SongRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmartPlaylistProvider @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
    private val songRepository: SongRepository
) {

    companion object {
        const val ID_FAVORITES = -1L
        const val ID_TOP_TRACKS = -2L
        const val ID_HIDDEN_GEMS = -3L
        const val ID_RECENTLY_PLAYED = -4L
        const val ID_ALL_SONGS = -5L
    }

    private val smartPlaylists = listOf(
        PlaylistEntity(
            id = ID_FAVORITES,
            name = "Favorites",
            description = "Your most loved tracks based on listening habits.",
            createdAt = 0,
            updatedAt = 0,
            color = "#FFD700", // Gold
            icon = "star",
            isSmartPlaylist = true
        ),
        PlaylistEntity(
            id = ID_TOP_TRACKS,
            name = "Top Tracks",
            description = "Your most played tracks of all time.",
            createdAt = 0,
            updatedAt = 0,
            color = "#FF4500", // OrangeRed
            icon = "local_fire_department",
            isSmartPlaylist = true
        ),
        PlaylistEntity(
            id = ID_HIDDEN_GEMS,
            name = "Hidden Gems",
            description = "Tracks you rarely skip but haven't played much.",
            createdAt = 0,
            updatedAt = 0,
            color = "#8A2BE2", // BlueViolet
            icon = "diamond",
            isSmartPlaylist = true
        ),
        PlaylistEntity(
            id = ID_RECENTLY_PLAYED,
            name = "Recently Played",
            description = "Tracks you've played recently.",
            createdAt = 0,
            updatedAt = 0,
            color = "#00CED1", // DarkTurquoise
            icon = "history",
            isSmartPlaylist = true
        ),
        PlaylistEntity(
            id = ID_ALL_SONGS,
            name = "All Songs",
            description = "",
            createdAt = 0,
            updatedAt = 0,
            color = "#32CD32", // LimeGreen
            icon = "library_music",
            isSmartPlaylist = true
        )
    )

    fun getSmartPlaylists(): List<PlaylistEntity> {
        return smartPlaylists
    }

    fun getSmartPlaylist(id: Long): PlaylistEntity? {
        return smartPlaylists.find { it.id == id }
    }

    fun getSmartPlaylistSongs(id: Long, limit: Int = 50): Flow<List<Song>> {
        val analyticsFlow = when (id) {
            ID_FAVORITES -> analyticsRepository.getFavorites(limit)
            ID_TOP_TRACKS -> analyticsRepository.getTopTracks(limit)
            ID_HIDDEN_GEMS -> analyticsRepository.getHiddenGems(limit)
            ID_RECENTLY_PLAYED -> analyticsRepository.getRecentlyPlayed(limit)
            ID_ALL_SONGS -> return kotlinx.coroutines.flow.flow { emit(songRepository.getAllSongs()) }
            else -> kotlinx.coroutines.flow.flowOf(emptyList())
        }

        return analyticsFlow.map { analyticsList ->
            val ids = analyticsList.map { it.mediaStoreId }
            val songMap = songRepository.getSongsByIds(ids).associateBy { it.id }
            analyticsList.mapNotNull { songMap[it.mediaStoreId] }
        }
    }
}
