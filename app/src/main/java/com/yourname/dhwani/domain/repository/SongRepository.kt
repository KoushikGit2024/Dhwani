package com.yourname.dhwani.domain.repository

import androidx.paging.PagingData
import com.yourname.dhwani.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface SongRepository {
    fun getPagedSongs(): Flow<PagingData<Song>>
    fun getRecentlyAddedSongs(limit: Int): Flow<List<Song>>
    suspend fun getSongById(id: String): Song?
    suspend fun refreshSongs()
}
