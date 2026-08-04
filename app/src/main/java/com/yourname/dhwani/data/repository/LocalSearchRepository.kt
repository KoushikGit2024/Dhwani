package com.yourname.dhwani.data.repository

import android.content.ContentResolver
import android.content.ContentUris
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import com.yourname.dhwani.domain.model.*
import com.yourname.dhwani.domain.repository.SearchRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import javax.inject.Inject

class LocalSearchRepository @Inject constructor(
    private val contentResolver: ContentResolver
) : SearchRepository {

    override suspend fun search(query: String): SearchResult = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext SearchResult()

        val q = "%$query%"

        coroutineScope {
            val songsDef = async { fetchSongs(q) }
            val albumsDef = async { fetchAlbums(q) }
            val artistsDef = async { fetchArtists(q) }
            val foldersDef = async { fetchFolders(q) }

            SearchResult(
                songs = songsDef.await(),
                albums = albumsDef.await(),
                artists = artistsDef.await(),
                folders = foldersDef.await(),
                playlists = emptyList() // Deferred to Playlist milestone
            )
        }
    }

    private fun buildQueryArgs(limit: Int): Bundle? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Bundle().apply {
                putInt(ContentResolver.QUERY_ARG_LIMIT, limit)
            }
        } else {
            null
        }
    }

    private fun buildSortOrder(limit: Int, defaultSort: String): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            defaultSort
        } else {
            "$defaultSort LIMIT $limit"
        }
    }

    private suspend fun fetchSongs(query: String): List<Song> {
        val songs = mutableListOf<Song>()
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATE_MODIFIED,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.MIME_TYPE,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Audio.Media.RELATIVE_PATH else MediaStore.Audio.Media.DATA
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND (" +
                "${MediaStore.Audio.Media.TITLE} LIKE ? OR " +
                "${MediaStore.Audio.Media.ARTIST} LIKE ? OR " +
                "${MediaStore.Audio.Media.ALBUM} LIKE ?)"
        val selectionArgs = arrayOf(query, query, query)
        val sortOrder = buildSortOrder(15, "${MediaStore.Audio.Media.TITLE} ASC")

        val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            contentResolver.query(
                uri, projection, buildQueryArgs(15)?.apply {
                    putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                    putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, selectionArgs)
                    putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, "${MediaStore.Audio.Media.TITLE} ASC")
                }, null
            )
        } else {
            contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)
        }

        cursor?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val trackCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val yearCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
            val dateAddedCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val dateModifiedCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
            val sizeCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val mimeTypeCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val pathCol = c.getColumnIndexOrThrow(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Audio.Media.RELATIVE_PATH else MediaStore.Audio.Media.DATA)

            while (c.moveToNext()) {
                kotlinx.coroutines.yield()
                val id = c.getLong(idCol)
                val duration = c.getLong(durationCol)
                if (duration <= 0) continue

                val title = c.getString(titleCol)?.takeIf { it.isNotBlank() } ?: "Unknown Title"
                val artist = c.getString(artistCol)?.takeIf { it.isNotBlank() } ?: "Unknown Artist"
                val album = c.getString(albumCol)?.takeIf { it.isNotBlank() } ?: "Unknown Album"
                val albumId = c.getLong(albumIdCol)
                
                val trackData = c.getInt(trackCol)
                val trackNumber = trackData % 1000
                val discNumber = trackData / 1000
                
                val rawPath = c.getString(pathCol) ?: ""
                val folderPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) rawPath else rawPath.substringBeforeLast("/", "")

                val contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                val artworkUri = ContentUris.withAppendedId(android.net.Uri.parse("content://media/external/audio/albumart"), albumId)

                songs.add(
                    Song(
                        id = id.toString(),
                        title = title,
                        artist = artist,
                        album = album,
                        albumId = albumId.toString(),
                        duration = duration,
                        trackNumber = trackNumber,
                        discNumber = discNumber,
                        year = c.getInt(yearCol),
                        dateAdded = c.getLong(dateAddedCol),
                        dateModified = c.getLong(dateModifiedCol),
                        size = c.getLong(sizeCol),
                        mimeType = c.getString(mimeTypeCol) ?: "audio/mpeg",
                        uri = contentUri.toString(),
                        artworkUri = artworkUri.toString(),
                        folderPath = folderPath
                    )
                )
            }
        }
        return songs
    }

    private suspend fun fetchAlbums(query: String): List<Album> {
        val albums = mutableListOf<Album>()
        val uri = MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Albums._ID,
            MediaStore.Audio.Albums.ALBUM,
            MediaStore.Audio.Albums.ARTIST,
            MediaStore.Audio.Albums.NUMBER_OF_SONGS
        )
        val selection = "${MediaStore.Audio.Albums.ALBUM} LIKE ? OR ${MediaStore.Audio.Albums.ARTIST} LIKE ?"
        val selectionArgs = arrayOf(query, query)
        val sortOrder = buildSortOrder(10, "${MediaStore.Audio.Albums.ALBUM} ASC")

        val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            contentResolver.query(
                uri, projection, buildQueryArgs(10)?.apply {
                    putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                    putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, selectionArgs)
                    putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, "${MediaStore.Audio.Albums.ALBUM} ASC")
                }, null
            )
        } else {
            contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)
        }

        cursor?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Albums._ID)
            val albumCol = c.getColumnIndexOrThrow(MediaStore.Audio.Albums.ALBUM)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Albums.ARTIST)
            val countCol = c.getColumnIndexOrThrow(MediaStore.Audio.Albums.NUMBER_OF_SONGS)

            while (c.moveToNext()) {
                kotlinx.coroutines.yield()
                val id = c.getLong(idCol)
                val artworkUri = ContentUris.withAppendedId(android.net.Uri.parse("content://media/external/audio/albumart"), id)
                albums.add(
                    Album(
                        id = id.toString(),
                        title = c.getString(albumCol) ?: "Unknown Album",
                        artist = c.getString(artistCol) ?: "Unknown Artist",
                        songCount = c.getInt(countCol),
                        artworkUri = artworkUri.toString()
                    )
                )
            }
        }
        return albums
    }

    private suspend fun fetchArtists(query: String): List<Artist> {
        val artists = mutableListOf<Artist>()
        val uri = MediaStore.Audio.Artists.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Artists._ID,
            MediaStore.Audio.Artists.ARTIST,
            MediaStore.Audio.Artists.NUMBER_OF_ALBUMS,
            MediaStore.Audio.Artists.NUMBER_OF_TRACKS
        )
        val selection = "${MediaStore.Audio.Artists.ARTIST} LIKE ?"
        val selectionArgs = arrayOf(query)
        val sortOrder = buildSortOrder(10, "${MediaStore.Audio.Artists.ARTIST} ASC")

        val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            contentResolver.query(
                uri, projection, buildQueryArgs(10)?.apply {
                    putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                    putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, selectionArgs)
                    putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, "${MediaStore.Audio.Artists.ARTIST} ASC")
                }, null
            )
        } else {
            contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)
        }

        cursor?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Artists._ID)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Artists.ARTIST)
            val albumsCol = c.getColumnIndexOrThrow(MediaStore.Audio.Artists.NUMBER_OF_ALBUMS)
            val tracksCol = c.getColumnIndexOrThrow(MediaStore.Audio.Artists.NUMBER_OF_TRACKS)

            while (c.moveToNext()) {
                kotlinx.coroutines.yield()
                artists.add(
                    Artist(
                        id = c.getLong(idCol).toString(),
                        name = c.getString(artistCol) ?: "Unknown Artist",
                        albumCount = c.getInt(albumsCol),
                        songCount = c.getInt(tracksCol)
                    )
                )
            }
        }
        return artists
    }

    private suspend fun fetchFolders(query: String): List<Folder> {
        val folders = mutableMapOf<String, Folder>()
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val pathColumn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Audio.Media.RELATIVE_PATH else MediaStore.Audio.Media.DATA
        val projection = arrayOf(pathColumn)
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND $pathColumn LIKE ?"
        val selectionArgs = arrayOf(query)
        val sortOrder = buildSortOrder(50, "${MediaStore.Audio.Media.TITLE} ASC")

        val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            contentResolver.query(
                uri, projection, buildQueryArgs(50)?.apply {
                    putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                    putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, selectionArgs)
                    putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, "${MediaStore.Audio.Media.TITLE} ASC")
                }, null
            )
        } else {
            contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)
        }

        cursor?.use { c ->
            val pCol = c.getColumnIndexOrThrow(pathColumn)
            while (c.moveToNext() && folders.size < 10) {
                kotlinx.coroutines.yield()
                val rawPath = c.getString(pCol) ?: continue
                val normalizedPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) rawPath else rawPath.substringBeforeLast("/", "")
                if (normalizedPath.isNotBlank()) {
                    val folderName = normalizedPath.trimEnd('/').substringAfterLast('/')
                    val existing = folders[normalizedPath]
                    if (existing != null) {
                        folders[normalizedPath] = existing.copy(songCount = existing.songCount + 1)
                    } else {
                        folders[normalizedPath] = Folder(
                            path = normalizedPath,
                            name = folderName.ifBlank { normalizedPath },
                            songCount = 1
                        )
                    }
                }
            }
        }
        return folders.values.toList()
    }
}
