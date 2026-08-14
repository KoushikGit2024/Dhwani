package com.yourname.dhwani.ui.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.domain.repository.AppDarkMode
import com.yourname.dhwani.domain.repository.AppPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigateToFolders: () -> Unit = {},
    onNavigateToDatabaseViewer: () -> Unit = {}
) {
    val appPalette by viewModel.appPalette.collectAsStateWithLifecycle()
    val appDarkMode by viewModel.appDarkMode.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val missingSongs by viewModel.missingSongs.collectAsStateWithLifecycle()
    val exportStatus by viewModel.exportStatus.collectAsStateWithLifecycle()

    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        viewModel.uiMessage.collect { message ->
            android.widget.Toast.makeText(context.applicationContext, message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    var showPaletteMenu by remember { mutableStateOf(false) }
    var showDarkModeMenu by remember { mutableStateOf(false) }
    var showFlushDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportDatabaseToUri(uri)
        }
    }
    
    // 2-Step confirmation for cleanup
    var showMissingConfirmation1 by remember { mutableStateOf(false) }
    var showMissingConfirmation2 by remember { mutableStateOf(false) }

    // If scanning finished and found missing songs, show the first confirmation dialog automatically
    LaunchedEffect(missingSongs) {
        if (missingSongs.isNotEmpty()) {
            showMissingConfirmation1 = true
        }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Settings", 
                        fontWeight = FontWeight.Bold,
                        fontFamily = com.yourname.dhwani.ui.theme.PoppinsFontFamily
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent
                )
            )
        },
        snackbarHost = {
            val status = exportStatus
            if (status != null) {
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = { viewModel.clearExportStatus() }) {
                            Text("Dismiss")
                        }
                    }
                ) {
                    Text(status)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Appearance
            item {
                SettingsHeader("Appearance")
            }
            item {
                com.yourname.dhwani.ui.components.NeonActionListItem(
                    headlineContent = { Text("Color Theme") },
                    supportingContent = { Text(appPalette.displayName()) },
                    leadingContent = { Icon(Icons.Filled.Palette, contentDescription = null) },
                    modifier = Modifier.clickable { showPaletteMenu = true }
                )
                DropdownMenu(
                    expanded = showPaletteMenu,
                    onDismissRequest = { showPaletteMenu = false }
                ) {
                    AppPalette.entries.forEach { palette ->
                        DropdownMenuItem(
                            text = { Text(palette.displayName()) },
                            onClick = {
                                viewModel.setAppPalette(palette)
                                showPaletteMenu = false
                            }
                        )
                    }
                }
            }
            item {
                com.yourname.dhwani.ui.components.NeonActionListItem(
                    headlineContent = { Text("Dark Mode") },
                    supportingContent = { Text(appDarkMode.displayName()) },
                    leadingContent = { Icon(Icons.Filled.BrightnessMedium, contentDescription = null) },
                    modifier = Modifier.clickable { showDarkModeMenu = true }
                )
                DropdownMenu(
                    expanded = showDarkModeMenu,
                    onDismissRequest = { showDarkModeMenu = false }
                ) {
                    AppDarkMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode.displayName()) },
                            onClick = {
                                viewModel.setAppDarkMode(mode)
                                showDarkModeMenu = false
                            }
                        )
                    }
                }
            }

            // Audio
            item {
                SettingsHeader("Audio")
            }
            item {
                com.yourname.dhwani.ui.components.NeonActionListItem(
                    headlineContent = { Text("System Equalizer") },
                    supportingContent = { Text("Open device audio effects panel") },
                    leadingContent = { Icon(Icons.Filled.Equalizer, contentDescription = null) },
                    modifier = Modifier.clickable {
                        val intent = Intent(android.media.audiofx.AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).apply {
                            putExtra(android.media.audiofx.AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
                            putExtra(android.media.audiofx.AudioEffect.EXTRA_CONTENT_TYPE, android.media.audiofx.AudioEffect.CONTENT_TYPE_MUSIC)
                        }
                        if (intent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(intent)
                        } else {
                            viewModel.setExportStatus("No system equalizer found on this device.")
                        }
                    }
                )
            }

            // Library
            item {
                SettingsHeader("Library")
            }
            item {
                com.yourname.dhwani.ui.components.NeonActionListItem(
                    headlineContent = { Text("Library Folders") },
                    supportingContent = { Text("Include or exclude specific folders") },
                    leadingContent = { Icon(Icons.Default.Folder, contentDescription = null) },
                    modifier = Modifier.clickable { onNavigateToFolders() }
                )
            }
            item {
                com.yourname.dhwani.ui.components.NeonActionListItem(
                    headlineContent = { Text("App Permissions") },
                    supportingContent = { Text("Manage storage and audio permissions") },
                    leadingContent = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    modifier = Modifier.clickable {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                )
            }

            // Library Maintenance
            item {
                SettingsHeader("Library Maintenance")
            }
            item {
                com.yourname.dhwani.ui.components.NeonActionListItem(
                    headlineContent = { Text("Scan for Dead Links") },
                    supportingContent = { Text("Find and remove missing files from database") },
                    leadingContent = { Icon(Icons.Filled.Search, contentDescription = null) },
                    modifier = Modifier.clickable { viewModel.scanForMissingFiles() }
                )
                if (isScanning) {
                    com.yourname.dhwani.ui.components.NeonProgressBar(
                        isIndeterminate = true,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    )
                }
            }

            // Danger Zone
            item {
                SettingsHeader("Danger Zone", color = MaterialTheme.colorScheme.error)
            }
            item {
                com.yourname.dhwani.ui.components.NeonActionListItem(
                    headlineContent = { Text("Database Viewer & Export") },
                    supportingContent = { Text("View collections and export library") },
                    leadingContent = { Icon(Icons.Filled.Save, contentDescription = null) },
                    modifier = Modifier.clickable { onNavigateToDatabaseViewer() }
                )
            }
            item {
                com.yourname.dhwani.ui.components.NeonActionListItem(
                    headlineContent = { Text("Flush Library", color = MaterialTheme.colorScheme.error) },
                    supportingContent = { Text("Delete all songs from Dhwani database") },
                    leadingContent = { Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    modifier = Modifier.clickable { showFlushDialog = true }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(88.dp))
            }
        }
    }

    // 2-Step Confirmation Dialog for Cleanup
    if (showMissingConfirmation1) {
        com.yourname.dhwani.ui.components.NeonDialog(
            onDismissRequest = { 
                showMissingConfirmation1 = false 
                viewModel.clearMissingFilesList()
            },
            title = "Missing Files Found"
        ) {
            Text("Found ${missingSongs.size} missing songs. Do you want to proceed with removal?")
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { 
                    showMissingConfirmation1 = false 
                    viewModel.clearMissingFilesList()
                }) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { 
                    showMissingConfirmation1 = false
                    showMissingConfirmation2 = true 
                }) {
                    Text("Proceed")
                }
            }
        }
    }

    if (showMissingConfirmation2) {
        com.yourname.dhwani.ui.components.NeonDialog(
            onDismissRequest = { 
                showMissingConfirmation2 = false 
                viewModel.clearMissingFilesList()
            },
            title = "Final Confirmation"
        ) {
            Text("This will permanently remove ${missingSongs.size} entries from your Dhwani library (the actual files will not be affected). Are you absolutely sure?")
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { 
                    showMissingConfirmation2 = false 
                    viewModel.clearMissingFilesList()
                }) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        viewModel.removeMissingFiles()
                        showMissingConfirmation2 = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Remove")
                }
            }
        }
    }

    if (showFlushDialog) {
        com.yourname.dhwani.ui.components.NeonDialog(
            onDismissRequest = { showFlushDialog = false },
            title = "Flush Library?"
        ) {
            Text("This will wipe all indexed songs. Are you sure?")
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { showFlushDialog = false }) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        viewModel.flushLibrary()
                        showFlushDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Flush")
                }
            }
        }
    }
}

@Composable
fun SettingsHeader(title: String, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = color,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
    )
}
