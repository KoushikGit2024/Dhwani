package com.yourname.dhwani.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yourname.dhwani.ui.components.MiniPlayer
import com.yourname.dhwani.ui.library.LibraryScreen

import androidx.compose.material.icons.automirrored.filled.PlaylistPlay

import androidx.compose.material.icons.filled.AddCircle

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Filled.Home)
    object Playlists : Screen("playlists", "Playlists", Icons.AutoMirrored.Filled.PlaylistPlay)
    object Add : Screen("add", "Add", Icons.Filled.AddCircle)
    object Search : Screen("search", "Search", Icons.Filled.Search)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings)
    object Library : Screen("library", "Library", Icons.Outlined.LibraryMusic) // Hidden from bottom nav, accessible via other means
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Playlists,
    Screen.Add,
    Screen.Search,
    Screen.Settings
)

@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val currentSongIndex by viewModel.currentSongIndex.collectAsStateWithLifecycle()
    val currentQueue by viewModel.currentQueue.collectAsStateWithLifecycle()
    val currentPosition by viewModel.currentPosition.collectAsStateWithLifecycle()

    val currentSong = if (currentSongIndex in currentQueue.indices) currentQueue[currentSongIndex] else null

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            
            if (currentRoute != "now_playing") {
                Column {
                    MiniPlayer(
                        currentSong = currentSong,
                        playbackState = playbackState,
                        currentPosition = currentPosition,
                        onPlayPauseClick = { viewModel.playPause() },
                        onClick = { navController.navigate("now_playing") }
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        val currentDestination = navBackStackEntry?.destination
                        
                        bottomNavItems.forEach { screen ->
                            val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                            NavigationBarItem(
                                icon = { Icon(screen.icon, contentDescription = screen.title) },
                                label = { Text(screen.title) },
                                selected = selected,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background
                        ),
                        radius = 1200f
                    )
                )
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Screen.Home.route) {
                    com.yourname.dhwani.ui.home.HomeScreen(
                        onNavigateToAnalytics = { navController.navigate("analytics") },
                        onNavigateToProfile = { navController.navigate("profile") },
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                    )
                }
                composable("analytics") {
                    com.yourname.dhwani.ui.analytics.AnalyticsScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                composable("profile") {
                    com.yourname.dhwani.ui.profile.ProfileScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                composable(Screen.Search.route) {
                    com.yourname.dhwani.ui.search.SearchScreen(
                        onNavigateToPlaylist = { playlistId ->
                            // TODO: Navigate to Playlist details
                        }
                    )
                }
                composable(Screen.Library.route) {
                    LibraryScreen()
                }
                composable(Screen.Playlists.route) {
                    com.yourname.dhwani.ui.playlists.PlaylistsScreen(
                        onNavigateToPlaylist = { playlistId ->
                            navController.navigate("playlist_details/$playlistId")
                        }
                    )
                }
                composable(
                    route = "playlist_details/{playlistId}",
                    arguments = listOf(androidx.navigation.navArgument("playlistId") { type = androidx.navigation.NavType.LongType })
                ) {
                    val playlistId = it.arguments?.getLong("playlistId") ?: -1L
                    com.yourname.dhwani.ui.playlists.PlaylistDetailsScreen(
                        playlistId = playlistId,
                        onBackClick = { navController.navigateUp() }
                    )
                }
                composable(Screen.Add.route) {
                    com.yourname.dhwani.ui.scan.ScanScreen()
                }
                composable(Screen.Settings.route) {
                    com.yourname.dhwani.ui.settings.SettingsScreen(
                        onNavigateToFolders = { navController.navigate("settings_folders") }
                    )
                }
                composable("settings_folders") {
                    com.yourname.dhwani.ui.settings.FolderFilterScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                composable("now_playing") {
                    com.yourname.dhwani.ui.nowplaying.NowPlayingScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
            }
        }
    }
}
