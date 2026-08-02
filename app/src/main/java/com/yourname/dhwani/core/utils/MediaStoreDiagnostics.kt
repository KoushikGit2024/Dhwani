package com.yourname.dhwani.core.utils

import android.content.ContentResolver
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object MediaStoreDiagnostics {
    fun runDiagnostics(contentResolver: ContentResolver, outputDir: File): String {
        Logger.d(Logger.Subsystem.DEBUG, "Running MediaStore Diagnostics...")
        val uri: Uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.IS_MUSIC,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DATA
        )

        // Find suspicious files (e.g., WhatsApp audio)
        val selection = "${MediaStore.Audio.Media.DATA} LIKE '%WhatsApp%'"
        
        val jsonArray = JSONArray()

        try {
            val cursor = contentResolver.query(uri, projection, selection, null, "${MediaStore.Audio.Media.DATE_ADDED} DESC")
            cursor?.use { c ->
                val idCol = c.getColumnIndex(MediaStore.Audio.Media._ID)
                val titleCol = c.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val isMusicCol = c.getColumnIndex(MediaStore.Audio.Media.IS_MUSIC)
                val durationCol = c.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val sizeCol = c.getColumnIndex(MediaStore.Audio.Media.SIZE)
                val mimeCol = c.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
                val dataCol = c.getColumnIndex(MediaStore.Audio.Media.DATA)

                var count = 0
                while (c.moveToNext() && count < 20) {
                    val jsonObj = JSONObject()
                    jsonObj.put("id", c.getLong(idCol))
                    jsonObj.put("title", c.getString(titleCol))
                    jsonObj.put("is_music", c.getInt(isMusicCol))
                    jsonObj.put("duration", c.getLong(durationCol))
                    jsonObj.put("size", c.getLong(sizeCol))
                    jsonObj.put("mime_type", c.getString(mimeCol))
                    jsonObj.put("data_path", c.getString(dataCol))
                    jsonArray.put(jsonObj)
                    count++
                }
            }
            
            val outputFile = File(outputDir, "mediastore_diagnostics.json")
            outputFile.writeText(jsonArray.toString(2))
            Logger.d(Logger.Subsystem.DEBUG, "Diagnostics written to: ${outputFile.absolutePath}")
            return outputFile.absolutePath
        } catch (e: Exception) {
            Logger.e(Logger.Subsystem.DEBUG, "Failed to run diagnostics", e)
            return "Failed: ${e.message}"
        }
    }
}
