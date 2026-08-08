package com.yourname.dhwani.data.repository

import com.yourname.dhwani.data.local.dao.SongDao
import com.yourname.dhwani.data.local.entity.SongEntity
import com.yourname.dhwani.domain.model.*
import com.yourname.dhwani.domain.repository.SearchRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class LocalSearchRepository @Inject constructor(
    private val songDao: SongDao
) : SearchRepository {

    override suspend fun search(query: String): SearchResult = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext SearchResult()

        val q = "*$query*"
        
        val matchingSongs = songDao.searchSongsSync(q)

        val songs = matchingSongs.take(15).map { it.toSong() }
        
        val albums = matchingSongs
            .distinctBy { it.album }
            .take(10)
            .map {
                Album(
                    id = it.albumId,
                    title = it.album,
                    artist = it.artist,
                    songCount = matchingSongs.count { song -> song.album == it.album },
                    artworkUri = it.artworkUri
                )
            }
            
        val artists = matchingSongs
            .distinctBy { it.artist }
            .take(10)
            .map {
                Artist(
                    id = it.artist.hashCode().toString(),
                    name = it.artist,
                    albumCount = matchingSongs.filter { song -> song.artist == it.artist }.distinctBy { song -> song.album }.size,
                    songCount = matchingSongs.count { song -> song.artist == it.artist }
                )
            }

        SearchResult(songs = songs, albums = albums, artists = artists)
    }

    private fun SongEntity.toSong() = Song(
        id = id,
        title = title,
        artist = artist,
        album = album,
        albumId = albumId,
        duration = duration,
        trackNumber = trackNumber,
        discNumber = discNumber,
        year = year,
        dateAdded = dateAdded,
        dateModified = dateModified,
        size = size,
        mimeType = mimeType,
        uri = uri,
        artworkUri = artworkUri,
        folderPath = folderPath
    )
}
