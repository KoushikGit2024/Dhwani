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
                val queueIdsJson = json.optJSONArray("queueIds")
                val queueIdsList = mutableListOf<String>()
                if (queueIdsJson != null) {
                    for (i in 0 until queueIdsJson.length()) {
                        queueIdsList.add(queueIdsJson.getString(i))
                    }
                }
                
                UserPreferences(
                    darkMode = json.optBoolean("darkMode", true),
                    lastSongId = if (json.has("lastSongId") && !json.isNull("lastSongId")) {
                        json.getLong("lastSongId")
                    } else {
                        null
                    },
                    lastPositionMs = json.optLong("lastPositionMs", 0L),
                    queueIds = queueIdsList,
                    queueIndex = json.optInt("queueIndex", -1),
                    queueTitle = if (json.has("queueTitle") && !json.isNull("queueTitle")) json.getString("queueTitle") else null,
                    username = json.optString("username", "User"),
                    avatarUri = if (json.has("avatarUri") && !json.isNull("avatarUri")) json.getString("avatarUri") else null,
                    bio = json.optString("bio", "I love listening to music on Dhwani!"),
                    joinedDate = json.optLong("joinedDate", System.currentTimeMillis())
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
            
            val queueIdsArray = org.json.JSONArray()
            t.queueIds.forEach { queueIdsArray.put(it) }
            put("queueIds", queueIdsArray)
            put("queueIndex", t.queueIndex)
            if (t.queueTitle != null) {
                put("queueTitle", t.queueTitle)
            }
            put("username", t.username)
            if (t.avatarUri != null) {
                put("avatarUri", t.avatarUri)
            }
            put("bio", t.bio)
            put("joinedDate", t.joinedDate)
        }
        output.write(json.toString().encodeToByteArray())
    }
}

