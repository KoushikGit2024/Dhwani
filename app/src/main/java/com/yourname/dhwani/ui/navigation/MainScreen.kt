package com.yourname.dhwani.ui.navigation

import androidx.compose.foundation.layout.Box
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.unit.dp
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
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.yourname.dhwani.ui.album.AlbumDetailsScreen
import com.yourname.dhwani.ui.artist.ArtistDetailsScreen
import com.yourname.dhwani.ui.category.CategoryListScreen
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.foundation.clickable
import com.yourname.dhwani.ui.playlists.SmartPlaylistDetailsScreen
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.CompositionLocalProvider
import com.yourname.dhwani.ui.components.tour.AppTourOverlay
import com.yourname.dhwani.ui.components.tour.LocalTourState
import com.yourname.dhwani.ui.components.tour.TourState
import com.yourname.dhwani.ui.components.tour.TourStep
import com.yourname.dhwani.ui.components.tour.tourTarget
import androidx.compose.material3.ListItem
import androidx.compose.runtime.setValue
import com.yourname.dhwani.ui.nowplaying.NowPlayingScreen
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.LaunchedEffect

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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val currentSongIndex by viewModel.currentSongIndex.collectAsStateWithLifecycle()
    val currentQueue by viewModel.currentQueue.collectAsStateWithLifecycle()
    val currentPositionFlow = viewModel.currentPosition
    val avatarUri by viewModel.avatarUri.collectAsStateWithLifecycle()

    var showAccountMenu by remember { mutableStateOf(false) }

    val currentSong = if (currentSongIndex in currentQueue.indices) currentQueue[currentSongIndex] else null

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var currentTab by rememberSaveable { mutableStateOf(Screen.Home.route) }
    
    val tourState = remember { TourState() }
    val shouldShowTour by viewModel.shouldShowTour.collectAsStateWithLifecycle()
    
    LaunchedEffect(shouldShowTour) {
        if (shouldShowTour) {
            tourState.startTour()
        }
    }

    LaunchedEffect(currentRoute) {
        if (currentRoute != null && bottomNavItems.any { it.route == currentRoute }) {
            currentTab = currentRoute
        }
    }

    CompositionLocalProvider(LocalTourState provides tourState) {
        SharedTransitionLayout {
            Box(modifier = Modifier.fillMaxSize()) {
            com.yourname.dhwani.ui.components.AmbientBackground(
                artworkUri = currentSong?.artworkUri
            )
            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Column {
                    AnimatedVisibility(
                        visible = currentRoute != "now_playing" && currentSong != null,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                    ) {
                        MiniPlayer(
                            currentSong = currentSong,
                            playbackState = playbackState,
                            currentPositionFlow = currentPositionFlow,
                            onPlayPauseClick = { viewModel.playPause() },
                            onNextClick = { viewModel.next() },
                            onPreviousClick = { viewModel.previous() },
                            onClick = { navController.navigate("now_playing") },
                            animatedVisibilityScope = this
                        )
                    }
                    if (currentRoute != "now_playing") {
                        NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        val currentDestination = navBackStackEntry?.destination
                        
                        bottomNavItems.forEach { screen ->
                            val selected = currentTab == screen.route
                            
                            val tourModifier = when (screen.route) {
                                Screen.Add.route -> Modifier.tourTarget(TourStep.LIBRARY_TAB)
                                Screen.Playlists.route -> Modifier.tourTarget(TourStep.PLAYLISTS_TAB)
                                else -> Modifier
                            }
                            
                            NavigationBarItem(
                                modifier = tourModifier,
                                icon = { Icon(screen.icon, contentDescription = screen.title) },
                                label = { Text(screen.title) },
                                selected = selected,
                                onClick = {
                                    if (currentTab == screen.route) {
                                        navController.popBackStack(screen.route, inclusive = false)
                                    } else {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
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
        ) {
            
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Screen.Home.route) {
                    com.yourname.dhwani.ui.home.HomeScreen(
                        avatarUri = avatarUri,
                        onOpenAccountMenu = { showAccountMenu = true },
                        onNavigateToPlaylist = { playlistId ->
                            navController.navigate("playlist_details/$playlistId")
                        },
                        onNavigateToCategory = { category ->
                            navController.navigate("category/$category")
                        }
                    )
                }
                composable("analytics") {
                    com.yourname.dhwani.ui.analytics.AnalyticsScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                composable("profile") {
                    com.yourname.dhwani.ui.profile.ProfileScreen(
                        onBackClick = { navController.navigateUp() },
                        onEditClick = { navController.navigate("edit_profile") },
                        onNavigateToAlbum = { id -> navController.navigate("album_details/$id") },
                        onNavigateToArtist = { name -> navController.navigate("artist_details/${Uri.encode(name)}") }
                    )
                }
                composable("edit_profile") {
                    com.yourname.dhwani.ui.profile.EditProfileScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                composable(Screen.Search.route) {
                    com.yourname.dhwani.ui.search.SearchScreen(
                        onNavigateToPlaylist = { id -> navController.navigate("playlist_details/$id") },
                        onNavigateToAlbum = { route -> navController.navigate(route) },
                        onNavigateToArtist = { route -> navController.navigate(route) },
                        avatarUri = avatarUri,
                        onOpenAccountMenu = { showAccountMenu = true }
                    )
                }
                composable(Screen.Library.route) {
                    LibraryScreen(
                        avatarUri = avatarUri,
                        onOpenAccountMenu = { showAccountMenu = true },
                        onNavigateToAlbum = { route -> navController.navigate(route) },
                        onNavigateToArtist = { route -> navController.navigate(route) }
                    )
                }
                composable(Screen.Playlists.route) {
                    com.yourname.dhwani.ui.playlists.PlaylistsScreen(
                        onNavigateToPlaylist = { playlistId ->
                            navController.navigate("playlist_details/$playlistId")
                        },
                        avatarUri = avatarUri,
                        onOpenAccountMenu = { showAccountMenu = true },
                        onNavigateToCategory = { category ->
                            navController.navigate("category/$category")
                        }
                    )
                }
                composable("blacklisted_songs") {
                    com.yourname.dhwani.ui.settings.BlacklistedSongsScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                composable(
                    route = "playlist_details/{playlistId}",
                    arguments = listOf(androidx.navigation.navArgument("playlistId") { type = androidx.navigation.NavType.LongType })
                ) {
                    val playlistId = it.arguments?.getLong("playlistId") ?: -1L
                    com.yourname.dhwani.ui.playlists.PlaylistDetailsScreen(
                        playlistId = playlistId,
                        onBackClick = { navController.navigateUp() },
                        onNavigateToAlbum = { route -> navController.navigate(route) },
                        onNavigateToArtist = { route -> navController.navigate(route) }
                    )
                }
                composable(
                    route = "album_details/{albumName}",
                    arguments = listOf(navArgument("albumName") { type = NavType.StringType })
                ) { backStackEntry ->
                    val albumNameRaw = backStackEntry.arguments?.getString("albumName") ?: ""
                    val albumName = URLDecoder.decode(albumNameRaw, StandardCharsets.UTF_8.name())
                    AlbumDetailsScreen(
                        albumName = albumName,
                        onBackClick = { navController.popBackStack() },
                        onNavigateToArtist = { artistNameStr -> 
                            val encoded = java.net.URLEncoder.encode(artistNameStr, StandardCharsets.UTF_8.name())
                            navController.navigate("artist_details/$encoded")
                        }
                    )
                }
                composable(
                    route = "artist_details/{artistName}",
                    arguments = listOf(navArgument("artistName") { type = NavType.StringType })
                ) { backStackEntry ->
                    val artistNameRaw = backStackEntry.arguments?.getString("artistName") ?: ""
                    val artistName = URLDecoder.decode(artistNameRaw, StandardCharsets.UTF_8.name())
                    ArtistDetailsScreen(
                        artistName = artistName,
                        onBackClick = { navController.popBackStack() },
                        onNavigateToAlbum = { albumNameStr -> 
                            val encoded = java.net.URLEncoder.encode(albumNameStr, StandardCharsets.UTF_8.name())
                            navController.navigate("album_details/$encoded")
                        }
                    )
                }
                composable(Screen.Add.route) {
                    com.yourname.dhwani.ui.scan.ScanScreen(
                        onNavigateToBlacklisted = { navController.navigate("blacklisted_songs") }
                    )
                }
                composable(Screen.Settings.route) {
                    com.yourname.dhwani.ui.settings.SettingsScreen(
                        onNavigateToFolders = { navController.navigate("settings_folders") },
                        onNavigateToDatabaseViewer = { navController.navigate("database_viewer") }
                    )
                }
                composable("settings_folders") {
                    com.yourname.dhwani.ui.settings.FolderFilterScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                composable("now_playing") {
                    NowPlayingScreen(
                        onBackClick = { navController.navigateUp() },
                        animatedVisibilityScope = this
                    )
                }
                
                composable("database_viewer") {
                    com.yourname.dhwani.ui.settings.DatabaseViewerScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                
                composable(
                    route = "smart_playlist/{type}",
                    arguments = listOf(navArgument("type") { type = NavType.StringType })
                ) { backStackEntry ->
                    val type = backStackEntry.arguments?.getString("type") ?: ""
                    com.yourname.dhwani.ui.playlists.SmartPlaylistDetailsScreen(
                        type = type,
                        onBackClick = { navController.popBackStack() },
                        onNavigateToAlbum = { route -> navController.navigate(route) },
                        onNavigateToArtist = { route -> navController.navigate(route) }
                    )
                }
                
                composable(
                    route = "album_details/{albumName}",
                    arguments = listOf(navArgument("albumName") { type = NavType.StringType })
                ) { backStackEntry ->
                    val albumNameRaw = backStackEntry.arguments?.getString("albumName") ?: ""
                    val albumName = URLDecoder.decode(albumNameRaw, StandardCharsets.UTF_8.name())
                    AlbumDetailsScreen(
                        albumName = albumName,
                        onBackClick = { navController.popBackStack() },
                        onNavigateToArtist = { artistNameStr -> 
                            val encoded = java.net.URLEncoder.encode(artistNameStr, StandardCharsets.UTF_8.name())
                            navController.navigate("artist_details/$encoded")
                        }
                    )
                }
                
                composable(
                    route = "artist_details/{artistName}",
                    arguments = listOf(navArgument("artistName") { type = NavType.StringType })
                ) { backStackEntry ->
                    val artistNameRaw = backStackEntry.arguments?.getString("artistName") ?: ""
                    val artistName = URLDecoder.decode(artistNameRaw, StandardCharsets.UTF_8.name())
                    ArtistDetailsScreen(
                        artistName = artistName,
                        onBackClick = { navController.popBackStack() },
                        onNavigateToAlbum = { albumNameStr -> 
                            val encoded = java.net.URLEncoder.encode(albumNameStr, StandardCharsets.UTF_8.name())
                            navController.navigate("album_details/$encoded")
                        }
                    )
                }
                
                composable(
                    route = "category/{categoryName}",
                    arguments = listOf(navArgument("categoryName") { type = NavType.StringType })
                ) { backStackEntry ->
                    val categoryName = backStackEntry.arguments?.getString("categoryName") ?: "Albums"
                    CategoryListScreen(
                        categoryName = categoryName,
                        onBackClick = { navController.popBackStack() },
                        onItemClick = { item ->
                            val encoded = java.net.URLEncoder.encode(item, StandardCharsets.UTF_8.name())
                            if (categoryName == "Albums") {
                                navController.navigate("album_details/$encoded")
                            } else if (categoryName == "Artists") {
                                navController.navigate("artist_details/$encoded")
                            } else if (categoryName == "Folders") {
                                navController.navigate("folder_details/$encoded")
                            }
                        }
                    )
                }
                
                composable(
                    route = "folder_details/{folderPath}",
                    arguments = listOf(navArgument("folderPath") { type = NavType.StringType })
                ) { backStackEntry ->
                    val encoded = backStackEntry.arguments?.getString("folderPath") ?: ""
                    val folderPath = java.net.URLDecoder.decode(encoded, StandardCharsets.UTF_8.name())
                    com.yourname.dhwani.ui.folder.FolderDetailsScreen(
                        folderPath = folderPath,
                        onBackClick = { navController.popBackStack() },
                        onNavigateToAlbum = { albumNameStr -> 
                            val enc = java.net.URLEncoder.encode(albumNameStr, StandardCharsets.UTF_8.name())
                            navController.navigate("album_details/$enc")
                        },
                        onNavigateToArtist = { artistNameStr -> 
                            val enc = java.net.URLEncoder.encode(artistNameStr, StandardCharsets.UTF_8.name())
                            navController.navigate("artist_details/$enc")
                        }
                    )
                }
                }
                
                AppTourOverlay(
                    tourState = tourState,
                    onTourFinished = { viewModel.completeTour() }
                )
            }
        }
        if (showAccountMenu) {
            com.yourname.dhwani.ui.components.NeonBottomSheet(onDismissRequest = { showAccountMenu = false }) {
                Column(modifier = Modifier.padding(bottom = 32.dp)) {
                    Text("Account & Settings", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Profile") },
                        leadingContent = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showAccountMenu = false
                            navController.navigate("profile")
                        }
                    )
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Analytics Dashboard") },
                        leadingContent = { Icon(Icons.Default.BarChart, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showAccountMenu = false
                            navController.navigate("analytics")
                        }
                    )
                    com.yourname.dhwani.ui.components.NeonActionListItem(
                        headlineContent = { Text("Settings") },
                        leadingContent = { Icon(Icons.Default.Settings, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showAccountMenu = false
                            navController.navigate(Screen.Settings.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
        }
    }
    
    }
}
}
}
