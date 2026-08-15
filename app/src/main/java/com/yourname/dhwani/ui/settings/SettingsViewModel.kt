package com.yourname.dhwani.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.data.repository.LocalSongRepository
import com.yourname.dhwani.domain.repository.AppDarkMode
import com.yourname.dhwani.domain.repository.AppPalette
import com.yourname.dhwani.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val localSongRepository: LocalSongRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val appPalette = settingsRepository.appPalette.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppPalette.INDIGO_INK
    )

    val appDarkMode = settingsRepository.appDarkMode.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppDarkMode.SYSTEM
    )

    private val _missingSongs = MutableStateFlow<List<com.yourname.dhwani.domain.model.Song>>(emptyList())
    val missingSongs = _missingSongs.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    private val _exportStatus = MutableStateFlow<String?>(null)
    val exportStatus = _exportStatus.asStateFlow()

    private val _uiMessage = MutableSharedFlow<String>()
    val uiMessage = _uiMessage.asSharedFlow()

    fun setAppPalette(palette: AppPalette) {
        viewModelScope.launch {
            settingsRepository.setAppPalette(palette)
        }
    }

    fun setAppDarkMode(mode: AppDarkMode) {
        viewModelScope.launch {
            settingsRepository.setAppDarkMode(mode)
        }
    }

    fun scanForMissingFiles() {
        if (_isScanning.value) return
        _isScanning.value = true
        _missingSongs.value = emptyList()

        viewModelScope.launch(Dispatchers.IO) {
            _uiMessage.emit("Scanning library for dead links...")
            val allDbSongs = localSongRepository.getAllSongs()
            val missing = allDbSongs.chunked(50).flatMap { chunk ->
                chunk.map { song ->
                    async {
                        val exists = try {
                            context.contentResolver.openInputStream(Uri.parse(song.uri))?.close()
                            true
                        } catch (e: Exception) {
                            false
                        }
                        if (!exists) song else null
                    }
                }.awaitAll()
            }.filterNotNull()
            
            _missingSongs.value = missing
            _isScanning.value = false
            
            if (missing.isNotEmpty()) {
                _uiMessage.emit("Scan complete. Found ${missing.size} dead links.")
            } else {
                _uiMessage.emit("Scan complete. Library is perfectly healthy!")
            }
        }
    }

    fun removeMissingFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiMessage.emit("Removing dead links...")
            val missingIds = _missingSongs.value.map { it.id }
            localSongRepository.removeSongs(missingIds)
            _missingSongs.value = emptyList()
            _uiMessage.emit("Successfully removed ${missingIds.size} dead links.")
        }
    }
    
    fun clearMissingFilesList() {
        _missingSongs.value = emptyList()
    }

    fun exportDatabaseToUri(uri: android.net.Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val json = localSongRepository.exportDatabaseAsJson()
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(json.toByteArray())
                }
                _exportStatus.value = "Export successful"
            } catch (e: Exception) {
                _exportStatus.value = "Export Failed: ${e.message}"
            }
        }
    }

    fun clearExportStatus() {
        _exportStatus.value = null
    }

    fun setExportStatus(message: String) {
        _exportStatus.value = message
    }

    fun flushLibrary() {
        viewModelScope.launch(Dispatchers.IO) {
            localSongRepository.clearAllSongs()
        }
    }
}
