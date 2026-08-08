package com.yourname.dhwani.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.yourname.dhwani.domain.repository.AppDarkMode
import com.yourname.dhwani.domain.repository.AppPalette

// ══════════════════════════════════════════════════════════════════
//  INDIGO INK — Dark
// ══════════════════════════════════════════════════════════════════
private val IndigoInkDarkScheme = darkColorScheme(
    primary                = IndigoInkDarkPrimary,
    onPrimary              = IndigoInkDarkOnPrimary,
    primaryContainer       = IndigoInkDarkPrimaryContainer,
    onPrimaryContainer     = IndigoInkDarkOnPrimaryContainer,
    secondary              = IndigoInkDarkSecondary,
    onSecondary            = IndigoInkDarkOnSecondary,
    secondaryContainer     = IndigoInkDarkSecondaryContainer,
    onSecondaryContainer   = IndigoInkDarkOnSecondaryContainer,
    background             = IndigoInkDarkBackground,
    onBackground           = IndigoInkDarkOnBackground,
    surface                = IndigoInkDarkSurface,
    onSurface              = IndigoInkDarkOnSurface,
    surfaceVariant         = IndigoInkDarkSurfaceVariant,
    onSurfaceVariant       = IndigoInkDarkOnSurfaceVariant,
    surfaceContainer       = IndigoInkDarkSurfaceContainer,
    surfaceContainerHigh   = IndigoInkDarkSurfaceContainerHigh,
    surfaceContainerLow    = IndigoInkDarkSurfaceContainerLow,
    outline                = IndigoInkDarkOutline,
    outlineVariant         = IndigoInkDarkOutlineVariant,
    error                  = IndigoInkDarkError,
)

// ══════════════════════════════════════════════════════════════════
//  INDIGO INK — Light
// ══════════════════════════════════════════════════════════════════
private val IndigoInkLightScheme = lightColorScheme(
    primary                = IndigoInkLightPrimary,
    onPrimary              = IndigoInkLightOnPrimary,
    primaryContainer       = IndigoInkLightPrimaryContainer,
    onPrimaryContainer     = IndigoInkLightOnPrimaryContainer,
    secondary              = IndigoInkLightSecondary,
    onSecondary            = IndigoInkLightOnSecondary,
    secondaryContainer     = IndigoInkLightSecondaryContainer,
    onSecondaryContainer   = IndigoInkLightOnSecondaryContainer,
    background             = IndigoInkLightBackground,
    onBackground           = IndigoInkLightOnBackground,
    surface                = IndigoInkLightSurface,
    onSurface              = IndigoInkLightOnSurface,
    surfaceVariant         = IndigoInkLightSurfaceVariant,
    onSurfaceVariant       = IndigoInkLightOnSurfaceVariant,
    surfaceContainer       = IndigoInkLightSurfaceContainer,
    surfaceContainerHigh   = IndigoInkLightSurfaceContainerHigh,
    surfaceContainerLow    = IndigoInkLightSurfaceContainerLow,
    outline                = IndigoInkLightOutline,
    outlineVariant         = IndigoInkLightOutlineVariant,
    error                  = IndigoInkLightError,
)

// ══════════════════════════════════════════════════════════════════
//  SLATE — Dark
// ══════════════════════════════════════════════════════════════════
private val SlateDarkScheme = darkColorScheme(
    primary                = SlateDarkPrimary,
    onPrimary              = SlateDarkOnPrimary,
    primaryContainer       = SlateDarkPrimaryContainer,
    onPrimaryContainer     = SlateDarkOnPrimaryContainer,
    secondary              = SlateDarkSecondary,
    onSecondary            = SlateDarkOnSecondary,
    secondaryContainer     = SlateDarkSecondaryContainer,
    onSecondaryContainer   = SlateDarkOnSecondaryContainer,
    background             = SlateDarkBackground,
    onBackground           = SlateDarkOnBackground,
    surface                = SlateDarkSurface,
    onSurface              = SlateDarkOnSurface,
    surfaceVariant         = SlateDarkSurfaceVariant,
    onSurfaceVariant       = SlateDarkOnSurfaceVariant,
    surfaceContainer       = SlateDarkSurfaceContainer,
    surfaceContainerHigh   = SlateDarkSurfaceContainerHigh,
    surfaceContainerLow    = SlateDarkSurfaceContainerLow,
    outline                = SlateDarkOutline,
    outlineVariant         = SlateDarkOutlineVariant,
    error                  = SlateDarkError,
)

// ══════════════════════════════════════════════════════════════════
//  SLATE — Light
// ══════════════════════════════════════════════════════════════════
private val SlateLightScheme = lightColorScheme(
    primary                = SlateLightPrimary,
    onPrimary              = SlateLightOnPrimary,
    primaryContainer       = SlateLightPrimaryContainer,
    onPrimaryContainer     = SlateLightOnPrimaryContainer,
    secondary              = SlateLightSecondary,
    onSecondary            = SlateLightOnSecondary,
    secondaryContainer     = SlateLightSecondaryContainer,
    onSecondaryContainer   = SlateLightOnSecondaryContainer,
    background             = SlateLightBackground,
    onBackground           = SlateLightOnBackground,
    surface                = SlateLightSurface,
    onSurface              = SlateLightOnSurface,
    surfaceVariant         = SlateLightSurfaceVariant,
    onSurfaceVariant       = SlateLightOnSurfaceVariant,
    surfaceContainer       = SlateLightSurfaceContainer,
    surfaceContainerHigh   = SlateLightSurfaceContainerHigh,
    surfaceContainerLow    = SlateLightSurfaceContainerLow,
    outline                = SlateLightOutline,
    outlineVariant         = SlateLightOutlineVariant,
    error                  = SlateLightError,
)

// ══════════════════════════════════════════════════════════════════
//  FOREST — Dark
// ══════════════════════════════════════════════════════════════════
private val ForestDarkScheme = darkColorScheme(
    primary                = ForestDarkPrimary,
    onPrimary              = ForestDarkOnPrimary,
    primaryContainer       = ForestDarkPrimaryContainer,
    onPrimaryContainer     = ForestDarkOnPrimaryContainer,
    secondary              = ForestDarkSecondary,
    onSecondary            = ForestDarkOnSecondary,
    secondaryContainer     = ForestDarkSecondaryContainer,
    onSecondaryContainer   = ForestDarkOnSecondaryContainer,
    background             = ForestDarkBackground,
    onBackground           = ForestDarkOnBackground,
    surface                = ForestDarkSurface,
    onSurface              = ForestDarkOnSurface,
    surfaceVariant         = ForestDarkSurfaceVariant,
    onSurfaceVariant       = ForestDarkOnSurfaceVariant,
    surfaceContainer       = ForestDarkSurfaceContainer,
    surfaceContainerHigh   = ForestDarkSurfaceContainerHigh,
    surfaceContainerLow    = ForestDarkSurfaceContainerLow,
    outline                = ForestDarkOutline,
    outlineVariant         = ForestDarkOutlineVariant,
    error                  = ForestDarkError,
)

// ══════════════════════════════════════════════════════════════════
//  FOREST — Light
// ══════════════════════════════════════════════════════════════════
private val ForestLightScheme = lightColorScheme(
    primary                = ForestLightPrimary,
    onPrimary              = ForestLightOnPrimary,
    primaryContainer       = ForestLightPrimaryContainer,
    onPrimaryContainer     = ForestLightOnPrimaryContainer,
    secondary              = ForestLightSecondary,
    onSecondary            = ForestLightOnSecondary,
    secondaryContainer     = ForestLightSecondaryContainer,
    onSecondaryContainer   = ForestLightOnSecondaryContainer,
    background             = ForestLightBackground,
    onBackground           = ForestLightOnBackground,
    surface                = ForestLightSurface,
    onSurface              = ForestLightOnSurface,
    surfaceVariant         = ForestLightSurfaceVariant,
    onSurfaceVariant       = ForestLightOnSurfaceVariant,
    surfaceContainer       = ForestLightSurfaceContainer,
    surfaceContainerHigh   = ForestLightSurfaceContainerHigh,
    surfaceContainerLow    = ForestLightSurfaceContainerLow,
    outline                = ForestLightOutline,
    outlineVariant         = ForestLightOutlineVariant,
    error                  = ForestLightError,
)

// ══════════════════════════════════════════════════════════════════
//  ROSEWOOD — Dark
// ══════════════════════════════════════════════════════════════════
private val RosewoodDarkScheme = darkColorScheme(
    primary                = RosewoodDarkPrimary,
    onPrimary              = RosewoodDarkOnPrimary,
    primaryContainer       = RosewoodDarkPrimaryContainer,
    onPrimaryContainer     = RosewoodDarkOnPrimaryContainer,
    secondary              = RosewoodDarkSecondary,
    onSecondary            = RosewoodDarkOnSecondary,
    secondaryContainer     = RosewoodDarkSecondaryContainer,
    onSecondaryContainer   = RosewoodDarkOnSecondaryContainer,
    background             = RosewoodDarkBackground,
    onBackground           = RosewoodDarkOnBackground,
    surface                = RosewoodDarkSurface,
    onSurface              = RosewoodDarkOnSurface,
    surfaceVariant         = RosewoodDarkSurfaceVariant,
    onSurfaceVariant       = RosewoodDarkOnSurfaceVariant,
    surfaceContainer       = RosewoodDarkSurfaceContainer,
    surfaceContainerHigh   = RosewoodDarkSurfaceContainerHigh,
    surfaceContainerLow    = RosewoodDarkSurfaceContainerLow,
    outline                = RosewoodDarkOutline,
    outlineVariant         = RosewoodDarkOutlineVariant,
    error                  = RosewoodDarkError,
)

// ══════════════════════════════════════════════════════════════════
//  ROSEWOOD — Light
// ══════════════════════════════════════════════════════════════════
private val RosewoodLightScheme = lightColorScheme(
    primary                = RosewoodLightPrimary,
    onPrimary              = RosewoodLightOnPrimary,
    primaryContainer       = RosewoodLightPrimaryContainer,
    onPrimaryContainer     = RosewoodLightOnPrimaryContainer,
    secondary              = RosewoodLightSecondary,
    onSecondary            = RosewoodLightOnSecondary,
    secondaryContainer     = RosewoodLightSecondaryContainer,
    onSecondaryContainer   = RosewoodLightOnSecondaryContainer,
    background             = RosewoodLightBackground,
    onBackground           = RosewoodLightOnBackground,
    surface                = RosewoodLightSurface,
    onSurface              = RosewoodLightOnSurface,
    surfaceVariant         = RosewoodLightSurfaceVariant,
    onSurfaceVariant       = RosewoodLightOnSurfaceVariant,
    surfaceContainer       = RosewoodLightSurfaceContainer,
    surfaceContainerHigh   = RosewoodLightSurfaceContainerHigh,
    surfaceContainerLow    = RosewoodLightSurfaceContainerLow,
    outline                = RosewoodLightOutline,
    outlineVariant         = RosewoodLightOutlineVariant,
    error                  = RosewoodLightError,
)

// ══════════════════════════════════════════════════════════════════
//  PRISM — Dark & Light
// ══════════════════════════════════════════════════════════════════
private val PrismDarkScheme = darkColorScheme(
    primary                = PrismDarkPrimary,
    onPrimary              = PrismDarkOnPrimary,
    primaryContainer       = PrismDarkPrimaryContainer,
    onPrimaryContainer     = PrismDarkOnPrimaryContainer,
    secondary              = PrismDarkSecondary,
    onSecondary            = PrismDarkOnSecondary,
    secondaryContainer     = PrismDarkSecondaryContainer,
    onSecondaryContainer   = PrismDarkOnSecondaryContainer,
    background             = PrismDarkBackground,
    onBackground           = PrismDarkOnBackground,
    surface                = PrismDarkSurface,
    onSurface              = PrismDarkOnSurface,
    surfaceVariant         = PrismDarkSurfaceVariant,
    onSurfaceVariant       = PrismDarkOnSurfaceVariant,
    surfaceContainer       = PrismDarkSurfaceContainer,
    surfaceContainerHigh   = PrismDarkSurfaceContainerHigh,
    surfaceContainerLow    = PrismDarkSurfaceContainerLow,
    outline                = PrismDarkOutline,
    outlineVariant         = PrismDarkOutlineVariant,
    error                  = PrismDarkError,
)

private val PrismLightScheme = lightColorScheme(
    primary                = PrismLightPrimary,
    onPrimary              = PrismLightOnPrimary,
    primaryContainer       = PrismLightPrimaryContainer,
    onPrimaryContainer     = PrismLightOnPrimaryContainer,
    secondary              = PrismLightSecondary,
    onSecondary            = PrismLightOnSecondary,
    secondaryContainer     = PrismLightSecondaryContainer,
    onSecondaryContainer   = PrismLightOnSecondaryContainer,
    background             = PrismLightBackground,
    onBackground           = PrismLightOnBackground,
    surface                = PrismLightSurface,
    onSurface              = PrismLightOnSurface,
    surfaceVariant         = PrismLightSurfaceVariant,
    onSurfaceVariant       = PrismLightOnSurfaceVariant,
    surfaceContainer       = PrismLightSurfaceContainer,
    surfaceContainerHigh   = PrismLightSurfaceContainerHigh,
    surfaceContainerLow    = PrismLightSurfaceContainerLow,
    outline                = PrismLightOutline,
    outlineVariant         = PrismLightOutlineVariant,
    error                  = PrismLightError,
)

// ══════════════════════════════════════════════════════════════════
//  SUNSET — Dark & Light
// ══════════════════════════════════════════════════════════════════
private val SunsetDarkScheme = darkColorScheme(
    primary                = SunsetDarkPrimary,
    onPrimary              = SunsetDarkOnPrimary,
    primaryContainer       = SunsetDarkPrimaryContainer,
    onPrimaryContainer     = SunsetDarkOnPrimaryContainer,
    secondary              = SunsetDarkSecondary,
    onSecondary            = SunsetDarkOnSecondary,
    secondaryContainer     = SunsetDarkSecondaryContainer,
    onSecondaryContainer   = SunsetDarkOnSecondaryContainer,
    background             = SunsetDarkBackground,
    onBackground           = SunsetDarkOnBackground,
    surface                = SunsetDarkSurface,
    onSurface              = SunsetDarkOnSurface,
    surfaceVariant         = SunsetDarkSurfaceVariant,
    onSurfaceVariant       = SunsetDarkOnSurfaceVariant,
    surfaceContainer       = SunsetDarkSurfaceContainer,
    surfaceContainerHigh   = SunsetDarkSurfaceContainerHigh,
    surfaceContainerLow    = SunsetDarkSurfaceContainerLow,
    outline                = SunsetDarkOutline,
    outlineVariant         = SunsetDarkOutlineVariant,
    error                  = SunsetDarkError,
)

private val SunsetLightScheme = lightColorScheme(
    primary                = SunsetLightPrimary,
    onPrimary              = SunsetLightOnPrimary,
    primaryContainer       = SunsetLightPrimaryContainer,
    onPrimaryContainer     = SunsetLightOnPrimaryContainer,
    secondary              = SunsetLightSecondary,
    onSecondary            = SunsetLightOnSecondary,
    secondaryContainer     = SunsetLightSecondaryContainer,
    onSecondaryContainer   = SunsetLightOnSecondaryContainer,
    background             = SunsetLightBackground,
    onBackground           = SunsetLightOnBackground,
    surface                = SunsetLightSurface,
    onSurface              = SunsetLightOnSurface,
    surfaceVariant         = SunsetLightSurfaceVariant,
    onSurfaceVariant       = SunsetLightOnSurfaceVariant,
    surfaceContainer       = SunsetLightSurfaceContainer,
    surfaceContainerHigh   = SunsetLightSurfaceContainerHigh,
    surfaceContainerLow    = SunsetLightSurfaceContainerLow,
    outline                = SunsetLightOutline,
    outlineVariant         = SunsetLightOutlineVariant,
    error                  = SunsetLightError,
)

// ══════════════════════════════════════════════════════════════════
//  AURORA — Dark & Light
// ══════════════════════════════════════════════════════════════════
private val AuroraDarkScheme = darkColorScheme(
    primary                = AuroraDarkPrimary,
    onPrimary              = AuroraDarkOnPrimary,
    primaryContainer       = AuroraDarkPrimaryContainer,
    onPrimaryContainer     = AuroraDarkOnPrimaryContainer,
    secondary              = AuroraDarkSecondary,
    onSecondary            = AuroraDarkOnSecondary,
    secondaryContainer     = AuroraDarkSecondaryContainer,
    onSecondaryContainer   = AuroraDarkOnSecondaryContainer,
    background             = AuroraDarkBackground,
    onBackground           = AuroraDarkOnBackground,
    surface                = AuroraDarkSurface,
    onSurface              = AuroraDarkOnSurface,
    surfaceVariant         = AuroraDarkSurfaceVariant,
    onSurfaceVariant       = AuroraDarkOnSurfaceVariant,
    surfaceContainer       = AuroraDarkSurfaceContainer,
    surfaceContainerHigh   = AuroraDarkSurfaceContainerHigh,
    surfaceContainerLow    = AuroraDarkSurfaceContainerLow,
    outline                = AuroraDarkOutline,
    outlineVariant         = AuroraDarkOutlineVariant,
    error                  = AuroraDarkError,
)

private val AuroraLightScheme = lightColorScheme(
    primary                = AuroraLightPrimary,
    onPrimary              = AuroraLightOnPrimary,
    primaryContainer       = AuroraLightPrimaryContainer,
    onPrimaryContainer     = AuroraLightOnPrimaryContainer,
    secondary              = AuroraLightSecondary,
    onSecondary            = AuroraLightOnSecondary,
    secondaryContainer     = AuroraLightSecondaryContainer,
    onSecondaryContainer   = AuroraLightOnSecondaryContainer,
    background             = AuroraLightBackground,
    onBackground           = AuroraLightOnBackground,
    surface                = AuroraLightSurface,
    onSurface              = AuroraLightOnSurface,
    surfaceVariant         = AuroraLightSurfaceVariant,
    onSurfaceVariant       = AuroraLightOnSurfaceVariant,
    surfaceContainer       = AuroraLightSurfaceContainer,
    surfaceContainerHigh   = AuroraLightSurfaceContainerHigh,
    surfaceContainerLow    = AuroraLightSurfaceContainerLow,
    outline                = AuroraLightOutline,
    outlineVariant         = AuroraLightOutlineVariant,
    error                  = AuroraLightError,
)

// ══════════════════════════════════════════════════════════════════
//  VAPORWAVE — Dark & Light
// ══════════════════════════════════════════════════════════════════
private val VaporwaveDarkScheme = darkColorScheme(
    primary                = VaporwaveDarkPrimary,
    onPrimary              = VaporwaveDarkOnPrimary,
    primaryContainer       = VaporwaveDarkPrimaryContainer,
    onPrimaryContainer     = VaporwaveDarkOnPrimaryContainer,
    secondary              = VaporwaveDarkSecondary,
    onSecondary            = VaporwaveDarkOnSecondary,
    secondaryContainer     = VaporwaveDarkSecondaryContainer,
    onSecondaryContainer   = VaporwaveDarkOnSecondaryContainer,
    background             = VaporwaveDarkBackground,
    onBackground           = VaporwaveDarkOnBackground,
    surface                = VaporwaveDarkSurface,
    onSurface              = VaporwaveDarkOnSurface,
    surfaceVariant         = VaporwaveDarkSurfaceVariant,
    onSurfaceVariant       = VaporwaveDarkOnSurfaceVariant,
    surfaceContainer       = VaporwaveDarkSurfaceContainer,
    surfaceContainerHigh   = VaporwaveDarkSurfaceContainerHigh,
    surfaceContainerLow    = VaporwaveDarkSurfaceContainerLow,
    outline                = VaporwaveDarkOutline,
    outlineVariant         = VaporwaveDarkOutlineVariant,
    error                  = VaporwaveDarkError,
)

private val VaporwaveLightScheme = lightColorScheme(
    primary                = VaporwaveLightPrimary,
    onPrimary              = VaporwaveLightOnPrimary,
    primaryContainer       = VaporwaveLightPrimaryContainer,
    onPrimaryContainer     = VaporwaveLightOnPrimaryContainer,
    secondary              = VaporwaveLightSecondary,
    onSecondary            = VaporwaveLightOnSecondary,
    secondaryContainer     = VaporwaveLightSecondaryContainer,
    onSecondaryContainer   = VaporwaveLightOnSecondaryContainer,
    background             = VaporwaveLightBackground,
    onBackground           = VaporwaveLightOnBackground,
    surface                = VaporwaveLightSurface,
    onSurface              = VaporwaveLightOnSurface,
    surfaceVariant         = VaporwaveLightSurfaceVariant,
    onSurfaceVariant       = VaporwaveLightOnSurfaceVariant,
    surfaceContainer       = VaporwaveLightSurfaceContainer,
    surfaceContainerHigh   = VaporwaveLightSurfaceContainerHigh,
    surfaceContainerLow    = VaporwaveLightSurfaceContainerLow,
    outline                = VaporwaveLightOutline,
    outlineVariant         = VaporwaveLightOutlineVariant,
    error                  = VaporwaveLightError,
)

// ══════════════════════════════════════════════════════════════════
//  REEF — Dark & Light
// ══════════════════════════════════════════════════════════════════
private val ReefDarkScheme = darkColorScheme(
    primary                = ReefDarkPrimary,
    onPrimary              = ReefDarkOnPrimary,
    primaryContainer       = ReefDarkPrimaryContainer,
    onPrimaryContainer     = ReefDarkOnPrimaryContainer,
    secondary              = ReefDarkSecondary,
    onSecondary            = ReefDarkOnSecondary,
    secondaryContainer     = ReefDarkSecondaryContainer,
    onSecondaryContainer   = ReefDarkOnSecondaryContainer,
    background             = ReefDarkBackground,
    onBackground           = ReefDarkOnBackground,
    surface                = ReefDarkSurface,
    onSurface              = ReefDarkOnSurface,
    surfaceVariant         = ReefDarkSurfaceVariant,
    onSurfaceVariant       = ReefDarkOnSurfaceVariant,
    surfaceContainer       = ReefDarkSurfaceContainer,
    surfaceContainerHigh   = ReefDarkSurfaceContainerHigh,
    surfaceContainerLow    = ReefDarkSurfaceContainerLow,
    outline                = ReefDarkOutline,
    outlineVariant         = ReefDarkOutlineVariant,
    error                  = ReefDarkError,
)

private val ReefLightScheme = lightColorScheme(
    primary                = ReefLightPrimary,
    onPrimary              = ReefLightOnPrimary,
    primaryContainer       = ReefLightPrimaryContainer,
    onPrimaryContainer     = ReefLightOnPrimaryContainer,
    secondary              = ReefLightSecondary,
    onSecondary            = ReefLightOnSecondary,
    secondaryContainer     = ReefLightSecondaryContainer,
    onSecondaryContainer   = ReefLightOnSecondaryContainer,
    background             = ReefLightBackground,
    onBackground           = ReefLightOnBackground,
    surface                = ReefLightSurface,
    onSurface              = ReefLightOnSurface,
    surfaceVariant         = ReefLightSurfaceVariant,
    onSurfaceVariant       = ReefLightOnSurfaceVariant,
    surfaceContainer       = ReefLightSurfaceContainer,
    surfaceContainerHigh   = ReefLightSurfaceContainerHigh,
    surfaceContainerLow    = ReefLightSurfaceContainerLow,
    outline                = ReefLightOutline,
    outlineVariant         = ReefLightOutlineVariant,
    error                  = ReefLightError,
)

// ══════════════════════════════════════════════════════════════════
//  DhwaniTheme — entry point
// ══════════════════════════════════════════════════════════════════
@Composable
fun DhwaniTheme(
    palette: AppPalette = AppPalette.INDIGO_INK,
    darkMode: AppDarkMode = AppDarkMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (darkMode) {
        AppDarkMode.DARK   -> true
        AppDarkMode.LIGHT  -> false
        AppDarkMode.SYSTEM -> isSystemDark
    }

    val colorScheme = when (palette) {
        AppPalette.INDIGO_INK -> if (isDark) IndigoInkDarkScheme else IndigoInkLightScheme
        AppPalette.SLATE      -> if (isDark) SlateDarkScheme      else SlateLightScheme
        AppPalette.FOREST     -> if (isDark) ForestDarkScheme      else ForestLightScheme
        AppPalette.ROSEWOOD   -> if (isDark) RosewoodDarkScheme    else RosewoodLightScheme
        AppPalette.PRISM      -> if (isDark) PrismDarkScheme       else PrismLightScheme
        AppPalette.SUNSET     -> if (isDark) SunsetDarkScheme      else SunsetLightScheme
        AppPalette.AURORA     -> if (isDark) AuroraDarkScheme      else AuroraLightScheme
        AppPalette.VAPORWAVE  -> if (isDark) VaporwaveDarkScheme   else VaporwaveLightScheme
        AppPalette.REEF       -> if (isDark) ReefDarkScheme        else ReefLightScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        shapes      = Shapes,
        content     = content
    )
}
