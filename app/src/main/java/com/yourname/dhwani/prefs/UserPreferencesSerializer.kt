package com.yourname.dhwani.prefs

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import java.io.InputStream
import java.io.OutputStream
import org.json.JSONObject

object UserPreferencesSerializer : Serializer<UserPreferences> {

    override val defaultValue: UserPreferences = UserPreferences()

    override suspend fun readFrom(input: InputStream): UserPreferences {
        return try {
            val text = input.readBytes().decodeToString()
            if (text.isBlank()) {
                defaultValue
            } else {
                val json = JSONObject(text)
                UserPreferences(
                    darkMode = json.optBoolean("darkMode", true),
                    lastSongId = if (json.has("lastSongId") && !json.isNull("lastSongId")) {
                        json.getLong("lastSongId")
                    } else {
                        null
                    },
                    lastPositionMs = json.optLong("lastPositionMs", 0L)
                )
            }
        } catch (e: Exception) {
            throw CorruptionException("Cannot read user prefs", e)
        }
    }

    override suspend fun writeTo(t: UserPreferences, output: OutputStream) {
        val json = JSONObject().apply {
            put("darkMode", t.darkMode)
            if (t.lastSongId != null) {
                put("lastSongId", t.lastSongId)
            }
            put("lastPositionMs", t.lastPositionMs)
        }
        output.write(json.toString().encodeToByteArray())
    }
}

