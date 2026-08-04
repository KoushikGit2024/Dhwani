package com.yourname.dhwani.domain.repository

import kotlinx.coroutines.flow.Flow

enum class AppTheme {
    SYSTEM, LIGHT, DARK, NEON, SUNSET
}

interface SettingsRepository {
    val appTheme: Flow<AppTheme>
    val useDynamicColor: Flow<Boolean>

    suspend fun setAppTheme(theme: AppTheme)
    suspend fun setUseDynamicColor(useDynamic: Boolean)
}
