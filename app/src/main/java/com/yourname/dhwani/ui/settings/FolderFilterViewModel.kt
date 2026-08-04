package com.yourname.dhwani.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.data.local.dao.FolderConfigDao
import com.yourname.dhwani.data.local.entity.FolderConfigEntity
import com.yourname.dhwani.data.local.entity.FolderStatus
import com.yourname.dhwani.data.source.MediaStoreDataSource
import com.yourname.dhwani.domain.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FolderItem(
    val path: String,
    val name: String,
    val status: FolderStatus
)

@HiltViewModel
class FolderFilterViewModel @Inject constructor(
    private val folderConfigDao: FolderConfigDao,
    private val songRepository: SongRepository,
    private val mediaStoreDataSource: MediaStoreDataSource
) : ViewModel() {

    private val _folders = MutableStateFlow<List<FolderItem>>(emptyList())
    val folders: StateFlow<List<FolderItem>> = _folders.asStateFlow()

    init {
        loadFolders()
    }

    private fun loadFolders() {
        viewModelScope.launch {
            val allSongs = mediaStoreDataSource.getSongs()
            val allPaths = allSongs.map { it.folderPath }.filter { it.isNotBlank() }.distinct()
            
            folderConfigDao.getAllFolderConfigs().collect { configs ->
                val configMap = configs.associateBy { it.path }
                
                val items = allPaths.map { path ->
                    val name = path.substringAfterLast("/")
                    val status = configMap[path]?.status ?: FolderStatus.DEFAULT
                    FolderItem(path, name, status)
                }.sortedBy { it.name }
                
                _folders.value = items
            }
        }
    }

    fun updateFolderStatus(path: String, status: FolderStatus) {
        viewModelScope.launch {
            songRepository.updateFolderConfig(path, status)
        }
    }
}
