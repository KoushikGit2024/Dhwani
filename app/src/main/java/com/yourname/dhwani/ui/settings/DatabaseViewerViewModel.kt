package com.yourname.dhwani.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.data.local.AppDatabase
import com.yourname.dhwani.data.repository.LocalSongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import javax.inject.Inject

@HiltViewModel
class DatabaseViewerViewModel @Inject constructor(
    private val appDatabase: AppDatabase,
    private val localSongRepository: LocalSongRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _tables = MutableStateFlow<List<String>>(emptyList())
    val tables = _tables.asStateFlow()

    private val _selectedTableRows = MutableStateFlow<List<Map<String, String>>>(emptyList())
    val selectedTableRows = _selectedTableRows.asStateFlow()
    
    private val _selectedTableColumns = MutableStateFlow<List<String>>(emptyList())
    val selectedTableColumns = _selectedTableColumns.asStateFlow()

    private val _uiMessage = MutableSharedFlow<String>()
    val uiMessage = _uiMessage.asSharedFlow()

    init {
        fetchTables()
    }

    private fun fetchTables() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val db = appDatabase.openHelper.readableDatabase
                val cursor = db.query("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'android_metadata' AND name NOT LIKE 'room_master_table'")
                val tableNames = mutableListOf<String>()
                while (cursor.moveToNext()) {
                    tableNames.add(cursor.getString(0))
                }
                cursor.close()
                val sortedNames = tableNames.sorted().toMutableList()
                if (sortedNames.remove("songs")) {
                    sortedNames.add(0, "songs")
                }
                _tables.value = sortedNames
                if (sortedNames.isNotEmpty()) {
                    loadTable(sortedNames.first())
                }
            } catch (e: Exception) {
                _uiMessage.emit("Error fetching tables: ${e.message}")
            }
        }
    }

    fun loadTable(tableName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val db = appDatabase.openHelper.readableDatabase
                val cursor = db.query("SELECT * FROM $tableName")
                val columns = cursor.columnNames.toList()
                val rows = mutableListOf<Map<String, String>>()
                
                while (cursor.moveToNext()) {
                    val row = mutableMapOf<String, String>()
                    for (i in columns.indices) {
                        val value = try {
                            if (cursor.isNull(i)) {
                                "null"
                            } else {
                                cursor.getString(i) ?: "null"
                            }
                        } catch (e: Exception) {
                            "[BLOB]"
                        }
                        row[columns[i]] = value
                    }
                    rows.add(row)
                }
                cursor.close()
                
                _selectedTableColumns.value = columns
                _selectedTableRows.value = rows
            } catch (e: Exception) {
                _uiMessage.emit("Error loading table: ${e.message}")
            }
        }
    }

    fun exportDatabaseSqlite(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Force checkpoint to ensure wal is written to main db
                appDatabase.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").close()
                
                val dbFile = context.getDatabasePath("dhwani.db")
                if (dbFile.exists()) {
                    FileInputStream(dbFile).use { input ->
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            input.copyTo(output)
                        }
                    }
                    _uiMessage.emit("Database backup saved successfully!")
                } else {
                    _uiMessage.emit("Database file not found at ${dbFile.absolutePath}")
                }
            } catch (e: Exception) {
                _uiMessage.emit("Backup failed: ${e.message}")
            }
        }
    }

    fun exportDatabaseJson(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val json = localSongRepository.exportDatabaseAsJson()
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(json.toByteArray())
                }
                _uiMessage.emit("JSON export saved successfully!")
            } catch (e: Exception) {
                _uiMessage.emit("JSON export failed: ${e.message}")
            }
        }
    }
}
