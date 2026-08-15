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
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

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
    
    var showFullImage by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.uiMessage.collect { message ->
            android.widget.Toast.makeText(context.applicationContext, message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    var showPaletteMenu by remember { mutableStateOf(false) }
    var showDarkModeMenu by remember { mutableStateOf(false) }
    var showFlushDialog1 by remember { mutableStateOf(false) }
    var showFlushDialog2 by remember { mutableStateOf(false) }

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
                    headlineContent = { Text("Database Viewer & Export") },
                    supportingContent = { Text("View collections and export library") },
                    leadingContent = { Icon(Icons.Filled.Save, contentDescription = null) },
                    modifier = Modifier.clickable { onNavigateToDatabaseViewer() }
                )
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

            // About Section
            item {
                SettingsHeader("About")
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                com.yourname.dhwani.ui.components.NeonGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        coil.compose.AsyncImage(
                            model = "https://ik.imagekit.io/z41edgv2n/ImgSquare.jpg",
                            contentDescription = "Developer Profile",
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .clickable { showFullImage = true }
                                .border(
                                    2.dp, 
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), 
                                    CircleShape
                                ),
                            contentScale = ContentScale.Crop,
                            fallback = rememberVectorPainter(Icons.Filled.Person),
                            error = rememberVectorPainter(Icons.Filled.Person),
                            placeholder = rememberVectorPainter(Icons.Filled.Person)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Designed and developed by",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Koushik",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = com.yourname.dhwani.ui.theme.HeaderFontFamily
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Dhwani is a beautifully handcrafted, minimalist local music player designed for elegance and focus. No ads, no streaming, just your music.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }
            item {
                val context = androidx.compose.ui.platform.LocalContext.current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.material3.FilledTonalButton(
                        onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://github.com/KoushikGit2024"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(id = com.yourname.dhwani.R.drawable.ic_github),
                            contentDescription = "GitHub",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("GitHub", style = MaterialTheme.typography.labelMedium)
                    }
                    androidx.compose.material3.FilledTonalButton(
                        onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://linkedin.com/in/koushik-kar-409489329"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(id = com.yourname.dhwani.R.drawable.ic_linkedin),
                            contentDescription = "LinkedIn",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("LinkedIn", style = MaterialTheme.typography.labelMedium)
                    }
                    androidx.compose.material3.FilledTonalButton(
                        onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://instagram.com/chidanand013"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(id = com.yourname.dhwani.R.drawable.ic_instagram),
                            contentDescription = "Instagram",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Instagram", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Danger Zone
            item {
                SettingsHeader("Danger Zone", color = MaterialTheme.colorScheme.error)
            }
            item {
                com.yourname.dhwani.ui.components.NeonActionListItem(
                    headlineContent = { Text("Flush Library", color = MaterialTheme.colorScheme.error) },
                    supportingContent = { Text("Delete all songs from Dhwani database") },
                    leadingContent = { Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    modifier = Modifier.clickable { showFlushDialog1 = true }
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

    if (showFlushDialog1) {
        com.yourname.dhwani.ui.components.NeonDialog(
            onDismissRequest = { showFlushDialog1 = false },
            title = "Flush Library?"
        ) {
            Text("This will wipe all indexed songs. Are you sure?")
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { showFlushDialog1 = false }) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        showFlushDialog1 = false
                        showFlushDialog2 = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Flush")
                }
            }
        }
    }

    if (showFlushDialog2) {
        com.yourname.dhwani.ui.components.NeonDialog(
            onDismissRequest = { showFlushDialog2 = false },
            title = "Final Confirmation"
        ) {
            Text("Just to be absolutely certain... wipe your entire library database? This action is irreversible.", color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { showFlushDialog2 = false }) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        viewModel.flushLibrary()
                        showFlushDialog2 = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Yes, Delete Everything")
                }
            }
        }
    }

    if (showFullImage) {
        Dialog(
            onDismissRequest = { showFullImage = false },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { showFullImage = false },
                contentAlignment = Alignment.Center
            ) {
                coil.compose.AsyncImage(
                    model = "https://ik.imagekit.io/z41edgv2n/ImgSquare.jpg",
                    contentDescription = "Full Developer Profile",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) { /* prevent closing when clicking on image itself */ },
                    contentScale = ContentScale.Fit,
                    fallback = rememberVectorPainter(Icons.Filled.Person),
                    error = rememberVectorPainter(Icons.Filled.Person),
                    placeholder = rememberVectorPainter(Icons.Filled.Person)
                )
                IconButton(
                    onClick = { showFullImage = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .systemBarsPadding()
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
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
