package com.yourname.dhwani.data.source

import android.content.ContentResolver
import android.content.ContentUris
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.yourname.dhwani.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaStorePagingSource(
    private val contentResolver: ContentResolver
) : PagingSource<Int, Song>() {

    override fun getRefreshKey(state: PagingState<Int, Song>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Song> {
        val position = params.key ?: 0
        val limit = params.loadSize
        
        return withContext(Dispatchers.IO) {
            try {
                val songs = mutableListOf<Song>()
                val uri: Uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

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
                    MediaStore.Audio.Media.MIME_TYPE
                )

                val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
                val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"
                
                val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val queryArgs = Bundle().apply {
                        putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                        putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, sortOrder)
                        putInt(ContentResolver.QUERY_ARG_OFFSET, position)
                        putInt(ContentResolver.QUERY_ARG_LIMIT, limit)
                    }
                    contentResolver.query(uri, projection, queryArgs, null)
                } else {
                    contentResolver.query(uri, projection, selection, null, sortOrder)
                }

                cursor?.use { c ->
                    var hasMore = false
                    
                    val idColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                    val titleColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                    val artistColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                    val albumColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                    val albumIdColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                    val durationColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                    val trackColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
                    val yearColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
                    val dateAddedColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                    val dateModifiedColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
                    val sizeColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                    val mimeTypeColumn = c.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)

                    fun extractSong(cursor: android.database.Cursor): Song {
                        val id = cursor.getLong(idColumn)
                        val duration = cursor.getLong(durationColumn)
                        
                        val title = cursor.getString(titleColumn) ?: "Unknown Title"
                        val artist = cursor.getString(artistColumn) ?: "Unknown Artist"
                        val album = cursor.getString(albumColumn) ?: "Unknown Album"
                        val albumId = cursor.getLong(albumIdColumn)
                        
                        val trackData = cursor.getInt(trackColumn)
                        val trackNumber = trackData % 1000
                        val discNumber = trackData / 1000
                        
                        val year = cursor.getInt(yearColumn)
                        val dateAdded = cursor.getLong(dateAddedColumn)
                        val dateModified = cursor.getLong(dateModifiedColumn)
                        val size = cursor.getLong(sizeColumn)
                        val mimeType = cursor.getString(mimeTypeColumn) ?: "audio/mpeg"

                        val contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                        val artworkUri = Uri.parse("content://media/external/audio/albumart")
                        val albumArtUri = ContentUris.withAppendedId(artworkUri, albumId)

                        return Song(
                            id = id.toString(),
                            title = title,
                            artist = if (artist == "<unknown>") "Unknown Artist" else artist,
                            album = if (album == "<unknown>") "Unknown Album" else album,
                            albumId = albumId.toString(),
                            duration = duration,
                            trackNumber = trackNumber,
                            discNumber = discNumber,
                            year = year,
                            dateAdded = dateAdded,
                            dateModified = dateModified,
                            size = size,
                            mimeType = mimeType,
                            uri = contentUri.toString(),
                            artworkUri = albumArtUri.toString()
                        )
                    }

                    if (c.count > limit) {
                        if (c.moveToPosition(position)) {
                            var count = 0
                            do {
                                val duration = c.getLong(durationColumn)
                                if (duration > 0) {
                                    songs.add(extractSong(c))
                                }
                                count++
                            } while (c.moveToNext() && count < limit)
                            hasMore = (position + count) < c.count
                        }
                    } else {
                        while (c.moveToNext()) {
                            val duration = c.getLong(durationColumn)
                            if (duration > 0) {
                                songs.add(extractSong(c))
                            }
                        }
                        hasMore = songs.size == limit
                    }
                    
                    val nextKey = if (hasMore) position + limit else null
                    val prevKey = if (position == 0) null else maxOf(0, position - limit)
                    
                    LoadResult.Page(
                        data = songs,
                        prevKey = prevKey,
                        nextKey = nextKey
                    )
                } ?: LoadResult.Error(Exception("Cursor is null"))
                
            } catch (e: Exception) {
                LoadResult.Error(e)
            }
        }
    }
}
