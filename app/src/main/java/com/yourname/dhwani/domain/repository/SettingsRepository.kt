package com.yourname.dhwani.domain.repository

import kotlinx.coroutines.flow.Flow

enum class AppPalette {
    INDIGO_INK, SLATE, FOREST, ROSEWOOD,
    PRISM, SUNSET, AURORA, VAPORWAVE, REEF;

    fun displayName(): String = when (this) {
        INDIGO_INK -> "Indigo Ink"
        SLATE -> "Slate"
        FOREST -> "Forest"
        ROSEWOOD -> "Rosewood"
        PRISM -> "Neon Prism"
        SUNSET -> "Sunset Ember"
        AURORA -> "Aurora Borealis"
        VAPORWAVE -> "Retro Vaporwave"
        REEF -> "Tropical Reef"
    }
}

enum class AppDarkMode {
    SYSTEM, DARK, LIGHT;

    fun displayName(): String = when (this) {
        SYSTEM -> "System"
        DARK -> "Dark"
        LIGHT -> "Light"
    }
}

interface SettingsRepository {
    val appPalette: Flow<AppPalette>
    val appDarkMode: Flow<AppDarkMode>
    val lastTourVersionCode: Flow<Int>

    suspend fun setAppPalette(palette: AppPalette)
    suspend fun setAppDarkMode(mode: AppDarkMode)
    suspend fun setLastTourVersionCode(versionCode: Int)
}
