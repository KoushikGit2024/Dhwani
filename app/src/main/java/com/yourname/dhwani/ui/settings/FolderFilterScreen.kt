package com.yourname.dhwani.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourname.dhwani.data.local.entity.FolderStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderFilterScreen(
    onBackClick: () -> Unit,
    viewModel: FolderFilterViewModel = hiltViewModel()
) {
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Library Folders") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (folders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                com.yourname.dhwani.ui.components.NeonLoadingSpinner()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                item {
                    Text(
                        text = "Select folders to include or exclude from your library.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                
                items(folders) { folder ->
                    var expanded by remember { mutableStateOf(false) }
                    
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text(folder.name, fontWeight = FontWeight.SemiBold) },
                        supportingContent = { 
                            Text(
                                folder.path, 
                                maxLines = 1, 
                                overflow = TextOverflow.Ellipsis 
                            ) 
                        },
                        trailingContent = {
                            Box {
                                TextButton(onClick = { expanded = true }) {
                                    Text(folder.status.name)
                                }
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Default") },
                                        onClick = { 
                                            viewModel.updateFolderStatus(folder.path, FolderStatus.DEFAULT)
                                            expanded = false
                                            android.widget.Toast.makeText(context.applicationContext, "Folder set to default", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Whitelist (Include)") },
                                        onClick = { 
                                            viewModel.updateFolderStatus(folder.path, FolderStatus.WHITELIST)
                                            expanded = false
                                            android.widget.Toast.makeText(context.applicationContext, "Folder whitelisted", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Blacklist (Exclude)") },
                                        onClick = { 
                                            viewModel.updateFolderStatus(folder.path, FolderStatus.BLACKLIST)
                                            expanded = false
                                            android.widget.Toast.makeText(context.applicationContext, "Folder blacklisted", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}
