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
import androidx.paging.map
import com.yourname.dhwani.data.local.dao.SongDao
import com.yourname.dhwani.data.local.entity.SongEntity
import com.yourname.dhwani.data.source.MediaStoreDataSource
import com.yourname.dhwani.domain.model.Song
import com.yourname.dhwani.domain.repository.SongRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Provider

import com.yourname.dhwani.data.local.dao.FolderConfigDao
import com.yourname.dhwani.data.local.dao.BlacklistedSongDao
import com.yourname.dhwani.data.local.dao.PlaylistDao
import com.yourname.dhwani.domain.repository.QueueRepository
import com.yourname.dhwani.data.local.entity.FolderStatus

class LocalSongRepository @Inject constructor(
    private val dataSource: MediaStoreDataSource,
    private val contentResolver: ContentResolver,
    private val songDao: SongDao,
    private val folderConfigDao: FolderConfigDao,
    private val blacklistedSongDao: BlacklistedSongDao,
    private val playlistDao: PlaylistDao,
    private val queueRepositoryProvider: Provider<QueueRepository>
) : SongRepository {

    // Cached MediaStore snapshot for the current scan session.
    // Invalidated via invalidateDeviceSongsCache() (called from ScanViewModel.init / rescan).
    @Volatile private var cachedDeviceSongs: List<Song>? = null

    fun invalidateDeviceSongsCache() { cachedDeviceSongs = null }

    override fun getPagedSongs(sortOrder: com.yourname.dhwani.domain.model.SortOrder): Flow<PagingData<Song>> {
        return Pager(
            config = PagingConfig(
                pageSize = 50,
                enablePlaceholders = false,
                initialLoadSize = 150
            ),
            pagingSourceFactory = { 
                when (sortOrder) {
                    com.yourname.dhwani.domain.model.SortOrder.TITLE_ASC -> songDao.getPagedSongsByTitleAsc()
                    com.yourname.dhwani.domain.model.SortOrder.TITLE_DESC -> songDao.getPagedSongsByTitleDesc()
                    com.yourname.dhwani.domain.model.SortOrder.ARTIST -> songDao.getPagedSongsByArtist()
                    com.yourname.dhwani.domain.model.SortOrder.ALBUM -> songDao.getPagedSongsByAlbum()
                    com.yourname.dhwani.domain.model.SortOrder.DATE_ADDED -> songDao.getPagedSongsByDateAdded()
                    com.yourname.dhwani.domain.model.SortOrder.DURATION -> songDao.getPagedSongsByDuration()
                    com.yourname.dhwani.domain.model.SortOrder.FILE_SIZE -> songDao.getPagedSongsByFileSize()
                }
            }
        ).flow.map { pagingData ->
            pagingData.map { it.toSong() }
        }.flowOn(Dispatchers.IO)
    }

    override fun getRecentlyAddedSongs(limit: Int): Flow<List<Song>> {
        return songDao.getRecentlyAddedSongs(limit).map { entities ->
            entities.map { it.toSong() }
        }.flowOn(Dispatchers.IO)
    }

    override fun getSongsByAlbum(album: String): Flow<List<Song>> {
        return songDao.getSongsByAlbum(album).map { entities ->
            entities.map { it.toSong() }
        }.flowOn(Dispatchers.IO)
    }

    override fun getSongsByArtist(artist: String): Flow<List<Song>> {
        return songDao.getSongsByArtist(artist).map { entities ->
            entities.map { it.toSong() }
        }.flowOn(Dispatchers.IO)
    }

    override fun getAllAlbums(): Flow<List<String>> {
        return songDao.getAllAlbums()
    }

    override fun getAllArtists(): Flow<List<String>> {
        return songDao.getAllArtists()
    }

    override fun getAllFolders(): Flow<List<String>> {
        return songDao.getAllFolders()
    }

    override fun getSongsByFolder(folderPath: String): Flow<List<Song>> {
        return songDao.getSongsByFolder(folderPath).map { entities ->
            entities.map { it.toSong() }
        }.flowOn(Dispatchers.IO)
    }

    override fun searchSongs(query: String): Flow<List<Song>> {
        return songDao.searchSongs(query).map { entities ->
            entities.map { it.toSong() }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun getSongById(id: String): Song? {
        return songDao.getSongById(id)?.toSong()
    }

    override suspend fun getSongsByIds(ids: List<String>): List<Song> {
        return songDao.getSongsByIds(ids).map { it.toSong() }
    }

    override suspend fun getRandomSongs(excludeId: String, limit: Int): List<Song> {
        return songDao.getRandomSongs(excludeId, limit).map { it.toSong() }
    }

    override suspend fun getAllSongs(): List<Song> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        songDao.getAllSongs().map { it.toSong() }
    }

    override suspend fun getAllSongsSorted(sortOrder: com.yourname.dhwani.domain.model.SortOrder): List<Song> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val entities = when (sortOrder) {
            com.yourname.dhwani.domain.model.SortOrder.TITLE_ASC -> songDao.getAllSongsByTitleAsc()
            com.yourname.dhwani.domain.model.SortOrder.TITLE_DESC -> songDao.getAllSongsByTitleDesc()
            com.yourname.dhwani.domain.model.SortOrder.ARTIST -> songDao.getAllSongsByArtist()
            com.yourname.dhwani.domain.model.SortOrder.ALBUM -> songDao.getAllSongsByAlbum()
            com.yourname.dhwani.domain.model.SortOrder.DATE_ADDED -> songDao.getAllSongsByDateAdded()
            else -> songDao.getAllSongs()
        }
        return@withContext entities.map { it.toSong() }
    }

    override suspend fun getAllShuffled(limit: Int): List<Song> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        songDao.getAllShuffled(limit).map { it.toSong() }
    }

    suspend fun exportDatabaseAsJson(): String {
        val allSongs = songDao.getAllSongs()
        val gson = com.google.gson.GsonBuilder().setPrettyPrinting().create()
        return gson.toJson(allSongs)
    }

    override suspend fun refreshSongs() {
        // Now handled by Room invalidation
    }
    
    override suspend fun clearAllSongs() {
        songDao.deleteAllSongs()
    }

    override suspend fun removeSongs(songIds: List<String>) {
        songDao.removeSongs(songIds)
        playlistDao.removeSongsFromAllPlaylists(songIds)
        queueRepositoryProvider.get().removeSongsByIds(songIds)
    }

    suspend fun addSongs(songs: List<Song>) {
        songs.chunked(500).forEach { chunk ->
            songDao.insertSongs(chunk.map { it.toEntity() })
        }
    }
    
    suspend fun getUnlistedSongs(limit: Int, offset: Int): List<Song> {
        val listedIds = songDao.getAllSongIds().toSet()
        val blacklistedIds = blacklistedSongDao.getBlacklistedSongIdsSync().toSet()
        val folderConfigs = folderConfigDao.getFolderConfigsSync()
        
        val whitelistedFolders = folderConfigs.filter { it.status == FolderStatus.WHITELIST }.map { it.path }
        val blacklistedFolders = folderConfigs.filter { it.status == FolderStatus.BLACKLIST }.map { it.path }

        // Only fetch if necessary or if cache is invalidated
        if (cachedDeviceSongs == null) {
            cachedDeviceSongs = dataSource.getSongs()
        }
        val allDeviceSongs = cachedDeviceSongs ?: emptyList()
        
        // Optimize filtering order: fast ID checks first, then folder checks
        return allDeviceSongs
            .asSequence()
            .filter { it.id !in listedIds && it.id !in blacklistedIds }
            .filter { song ->
                if (blacklistedFolders.any { song.folderPath.startsWith(it) }) return@filter false
                if (whitelistedFolders.isNotEmpty() && !whitelistedFolders.any { song.folderPath.startsWith(it) }) return@filter false
                true
            }
            .drop(offset)
            .take(limit)
            .toList()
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

    private fun Song.toEntity() = SongEntity(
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

    override suspend fun blacklistSong(songId: String) {
        val wasRegistered = songDao.getSongById(songId) != null
        blacklistedSongDao.blacklistSong(com.yourname.dhwani.data.local.entity.BlacklistedSongEntity(songId, wasRegistered))
        songDao.removeSongs(listOf(songId))
    }

    override suspend fun unblacklistSong(songId: String) {
        val entity = blacklistedSongDao.getBlacklistedSongSync(songId)
        blacklistedSongDao.unblacklistSong(songId)
        
        if (entity?.wasRegistered == true) {
            val allMediaStoreSongs = dataSource.getSongs()
            val songToRecover = allMediaStoreSongs.find { it.id == songId }
            if (songToRecover != null) {
                songDao.insertSongs(listOf(songToRecover.toEntity()))
            }
        }
    }

    override suspend fun getBlacklistedSongsDetails(): List<Song> {
        val blacklistedIds = blacklistedSongDao.getBlacklistedSongIdsSync().toSet()
        if (blacklistedIds.isEmpty()) return emptyList()
        val allMediaStoreSongs = dataSource.getSongs()
        return allMediaStoreSongs.filter { it.id in blacklistedIds }
    }

    override suspend fun updateFolderConfig(path: String, status: FolderStatus) {
        if (status == FolderStatus.DEFAULT) {
            folderConfigDao.deleteFolderConfig(path)
        } else {
            folderConfigDao.insertFolderConfig(com.yourname.dhwani.data.local.entity.FolderConfigEntity(path, status))
            if (status == FolderStatus.BLACKLIST) {
                // Remove all songs in this folder from the library
                val allSongs = songDao.getAllSongs()
                val songsToRemove = allSongs.filter { it.folderPath.startsWith(path) }.map { it.id }
                if (songsToRemove.isNotEmpty()) {
                    songDao.removeSongs(songsToRemove)
                }
            } else if (status == FolderStatus.WHITELIST) {
                // If it's a whitelist, maybe we need to purge songs NOT in whitelisted folders?
                val folderConfigs = folderConfigDao.getFolderConfigsSync()
                val whitelistedFolders = folderConfigs.filter { it.status == FolderStatus.WHITELIST }.map { it.path }
                if (whitelistedFolders.isNotEmpty()) {
                    val allSongs = songDao.getAllSongs()
                    val songsToRemove = allSongs.filter { song -> !whitelistedFolders.any { song.folderPath.startsWith(it) } }.map { it.id }
                    if (songsToRemove.isNotEmpty()) {
                        songDao.removeSongs(songsToRemove)
                    }
                }
            }
        }
    }
}
