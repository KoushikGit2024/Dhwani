package com.yourname.dhwani.prefs

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import java.io.InputStream
import java.io.OutputStream
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class UserPreferencesSurrogate(
    val darkMode: Boolean = true,
    val lastSongId: Long? = null,
    val lastPositionMs: Long = 0L
)

object UserPreferencesSerializer : Serializer<UserPreferences> {

    override val defaultValue: UserPreferences = UserPreferences()

    override suspend fun readFrom(input: InputStream): UserPreferences {
        return try {
            val text = input.readBytes().decodeToString()
            if (text.isBlank()) {
                defaultValue
            } else {
                val s = Json.decodeFromString(UserPreferencesSurrogate.serializer(), text)
                UserPreferences(
                    darkMode = s.darkMode,
                    lastSongId = s.lastSongId,
                    lastPositionMs = s.lastPositionMs
                )
            }
        } catch (e: Exception) {
            throw CorruptionException("Cannot read user prefs", e)
        }
    }

    override suspend fun writeTo(t: UserPreferences, output: OutputStream) {
        val s = UserPreferencesSurrogate(
            darkMode = t.darkMode,
            lastSongId = t.lastSongId,
            lastPositionMs = t.lastPositionMs
        )
        val json = Json.encodeToString(UserPreferencesSurrogate.serializer(), s)
        output.write(json.encodeToByteArray())
    }
}

