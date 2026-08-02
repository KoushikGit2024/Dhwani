package com.yourname.dhwani.data.repository

import android.content.ContentResolver
import android.content.ContentUris
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.yourname.dhwani.data.source.MediaStoreDataSource
import com.yourname.dhwani.data.source.MediaStorePagingSource
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.SongRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class LocalSongRepository @Inject constructor(
    private val dataSource: MediaStoreDataSource,
    private val contentResolver: ContentResolver
) : SongRepository {

    override fun getPagedSongs(): Flow<PagingData<Song>> {
        return Pager(
            config = PagingConfig(
                pageSize = 50,
                enablePlaceholders = false,
                initialLoadSize = 150
            ),
            pagingSourceFactory = { MediaStorePagingSource(contentResolver) }
        ).flow
    }

    override fun getRecentlyAddedSongs(limit: Int): Flow<List<Song>> = flow {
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
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        try {
            val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val queryArgs = Bundle().apply {
                    putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                    putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, sortOrder)
                    putInt(ContentResolver.QUERY_ARG_LIMIT, limit)
                }
                contentResolver.query(uri, projection, queryArgs, null)
            } else {
                contentResolver.query(uri, projection, selection, null, sortOrder)
            }

            cursor?.use { c ->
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

                var count = 0
                while (c.moveToNext() && count < limit) {
                    val duration = c.getLong(durationColumn)
                    if (duration > 0) {
                        val id = c.getLong(idColumn)
                        val title = c.getString(titleColumn) ?: "Unknown Title"
                        val artist = c.getString(artistColumn) ?: "Unknown Artist"
                        val album = c.getString(albumColumn) ?: "Unknown Album"
                        val albumId = c.getLong(albumIdColumn)
                        val trackData = c.getInt(trackColumn)
                        val year = c.getInt(yearColumn)
                        val dateAdded = c.getLong(dateAddedColumn)
                        val dateModified = c.getLong(dateModifiedColumn)
                        val size = c.getLong(sizeColumn)
                        val mimeType = c.getString(mimeTypeColumn) ?: "audio/mpeg"

                        val contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                        val artworkUri = Uri.parse("content://media/external/audio/albumart")
                        val albumArtUri = ContentUris.withAppendedId(artworkUri, albumId)

                        songs.add(
                            Song(
                                id = id.toString(),
                                title = title,
                                artist = if (artist == "<unknown>") "Unknown Artist" else artist,
                                album = if (album == "<unknown>") "Unknown Album" else album,
                                albumId = albumId.toString(),
                                duration = duration,
                                trackNumber = trackData % 1000,
                                discNumber = trackData / 1000,
                                year = year,
                                dateAdded = dateAdded,
                                dateModified = dateModified,
                                size = size,
                                mimeType = mimeType,
                                uri = contentUri.toString(),
                                artworkUri = albumArtUri.toString()
                            )
                        )
                        count++
                    }
                }
            }
        } catch (e: Exception) {
            // Log or ignore
        }
        emit(songs)
    }.flowOn(Dispatchers.IO)

    override suspend fun getSongById(id: String): Song? {
        return dataSource.getSongById(id)
    }

    override suspend fun refreshSongs() {
        // Handled directly by PagingSource invalidation
    }
}
