package com.yourname.dhwani.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yourname.dhwani.ui.navigation.MainScreen
import com.yourname.dhwani.ui.permission.PermissionScreen
import com.yourname.dhwani.ui.splash.SplashScreen
import com.yourname.dhwani.ui.theme.DhwaniTheme
import dagger.hilt.android.AndroidEntryPoint

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import com.yourname.dhwani.domain.repository.SettingsRepository
import com.yourname.dhwani.domain.repository.AppDarkMode
import com.yourname.dhwani.domain.repository.AppPalette
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val currentPalette by settingsRepository.appPalette.collectAsStateWithLifecycle(initialValue = AppPalette.INDIGO_INK)
            val currentDarkMode by settingsRepository.appDarkMode.collectAsStateWithLifecycle(initialValue = AppDarkMode.SYSTEM)
            
            DhwaniTheme(palette = currentPalette, darkMode = currentDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DhwaniApp()
                }
            }
        }
    }
}

@Composable
fun DhwaniApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController, 
        startDestination = "splash",
        enterTransition = { fadeIn(animationSpec = tween(300)) },
        exitTransition = { fadeOut(animationSpec = tween(300)) }
    ) {
        composable("splash") {
            SplashScreen(
                onNavigateToLibrary = {
                    navController.navigate("main") {
                        popUpTo("splash") { inclusive = true }
                    }
                },
                onNavigateToPermission = {
                    navController.navigate("permission") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }
        composable("permission") {
            PermissionScreen(
                onPermissionGranted = {
                    navController.navigate("main") {
                        popUpTo("permission") { inclusive = true }
                    }
                }
            )
        }
        composable("main") {
            MainScreen()
        }
    }
}

