package com.yourname.dhwani.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import com.yourname.dhwani.ui.library.LibraryScreen
import com.yourname.dhwani.ui.permission.PermissionScreen
import com.yourname.dhwani.ui.splash.SplashScreen
import com.yourname.dhwani.ui.theme.DhwaniTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DhwaniTheme {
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
                    navController.navigate("library") {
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
                    navController.navigate("library") {
                        popUpTo("permission") { inclusive = true }
                    }
                }
            )
        }
        composable("library") {
            LibraryScreen()
        }
    }
}
