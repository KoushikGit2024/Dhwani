package com.yourname.dhwani.ui.profile

import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.dhwani.prefs.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val dataStore: DataStore<UserPreferences>
) : ViewModel() {

    val username: StateFlow<String> = dataStore.data
        .map { it.username }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = "User"
        )

    val avatarUri: StateFlow<String?> = dataStore.data
        .map { it.avatarUri }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = null
        )

    fun setUsername(name: String) {
        viewModelScope.launch {
            dataStore.updateData { prefs ->
                prefs.copy(username = name)
            }
        }
    }

    fun setAvatarUri(uri: String?) {
        viewModelScope.launch {
            dataStore.updateData { prefs ->
                prefs.copy(avatarUri = uri)
            }
        }
    }
}
