package com.yourname.dhwani.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yourname.dhwani.domain.repository.AppDarkMode
import com.yourname.dhwani.domain.repository.AppPalette
import com.yourname.dhwani.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class LocalSettingsRepository @Inject constructor(
    private val context: Context
) : SettingsRepository {

    private val PALETTE_KEY = stringPreferencesKey("app_palette")
    private val DARK_MODE_KEY = stringPreferencesKey("app_dark_mode")
    private val TOUR_VERSION_CODE_KEY = androidx.datastore.preferences.core.intPreferencesKey("tour_version_code")

    override val appPalette: Flow<AppPalette> = context.dataStore.data.map { preferences ->
        runCatching {
            AppPalette.valueOf(preferences[PALETTE_KEY] ?: AppPalette.INDIGO_INK.name)
        }.getOrDefault(AppPalette.INDIGO_INK)
    }

    override val appDarkMode: Flow<AppDarkMode> = context.dataStore.data.map { preferences ->
        runCatching {
            AppDarkMode.valueOf(preferences[DARK_MODE_KEY] ?: AppDarkMode.SYSTEM.name)
        }.getOrDefault(AppDarkMode.SYSTEM)
    }

    override suspend fun setAppPalette(palette: AppPalette) {
        context.dataStore.edit { preferences ->
            preferences[PALETTE_KEY] = palette.name
        }
    }

    override suspend fun setAppDarkMode(mode: AppDarkMode) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = mode.name
        }
    }

    override val lastTourVersionCode: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[TOUR_VERSION_CODE_KEY] ?: -1
    }

    override suspend fun setLastTourVersionCode(versionCode: Int) {
        context.dataStore.edit { preferences ->
            preferences[TOUR_VERSION_CODE_KEY] = versionCode
        }
    }
}
