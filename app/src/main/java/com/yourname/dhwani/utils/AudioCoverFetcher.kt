package com.yourname.dhwani.utils

import android.media.MediaMetadataRetriever
import android.net.Uri
import coil.ImageLoader
import coil.decode.DataSource
import coil.decode.ImageSource
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.fetch.SourceResult
import coil.request.Options
import okio.Buffer

class AudioCoverFetcher(
    private val data: Uri,
    private val options: Options
) : Fetcher {

    override suspend fun fetch(): FetchResult? {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(options.context, data)
            val picture = retriever.embeddedPicture
            if (picture != null) {
                return SourceResult(
                    source = ImageSource(
                        source = Buffer().write(picture),
                        context = options.context
                    ),
                    mimeType = "image/jpeg",
                    dataSource = DataSource.DISK
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return null
    }

    class Factory : Fetcher.Factory<Uri> {
        override fun create(data: Uri, options: Options, imageLoader: ImageLoader): Fetcher? {
            // Only intercept media audio content URIs
            if (data.scheme == "content" && data.toString().contains("audio/media")) {
                return AudioCoverFetcher(data, options)
            }
            return null
        }
    }
}
