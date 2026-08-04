package com.yourname.dhwani.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NeoSkyColorScheme = darkColorScheme(
    primary = NeoSkyPrimary,
    secondary = NeoSkySecondary,
    background = NeoSkyBackground,
    surface = NeoSkySurface,
    surfaceVariant = NeoSkySurfaceElevated,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

private val MidnightColorScheme = darkColorScheme(
    primary = MidnightPrimary,
    secondary = MidnightSecondary,
    background = MidnightBackground,
    surface = MidnightSurface,
    surfaceVariant = MidnightSurfaceElevated,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

private val NeonColorScheme = darkColorScheme(
    primary = NeonPrimary,
    secondary = NeonSecondary,
    background = NeonBackground,
    surface = NeonSurface,
    surfaceVariant = NeonSurfaceElevated,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

private val SunsetColorScheme = darkColorScheme(
    primary = SunsetPrimary,
    secondary = SunsetSecondary,
    background = SunsetBackground,
    surface = SunsetSurface,
    surfaceVariant = SunsetSurfaceElevated,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

private val LightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = LightPrimary,
    secondary = LightSecondary,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceElevated,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
    onSurfaceVariant = TextSecondaryLight
)

@Composable
fun DhwaniTheme(
    appTheme: com.yourname.dhwani.domain.repository.AppTheme = com.yourname.dhwani.domain.repository.AppTheme.DARK,
    useDynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val isSystemInDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
    val isDark = when (appTheme) {
        com.yourname.dhwani.domain.repository.AppTheme.LIGHT -> false
        com.yourname.dhwani.domain.repository.AppTheme.SYSTEM -> isSystemInDarkTheme
        else -> true
    }

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) androidx.compose.material3.dynamicDarkColorScheme(context)
            else androidx.compose.material3.dynamicLightColorScheme(context)
        }
        appTheme == com.yourname.dhwani.domain.repository.AppTheme.LIGHT -> LightColorScheme
        appTheme == com.yourname.dhwani.domain.repository.AppTheme.NEON -> NeonColorScheme
        appTheme == com.yourname.dhwani.domain.repository.AppTheme.SUNSET -> SunsetColorScheme
        appTheme == com.yourname.dhwani.domain.repository.AppTheme.SYSTEM -> if (isSystemInDarkTheme) MidnightColorScheme else LightColorScheme
        else -> NeoSkyColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
