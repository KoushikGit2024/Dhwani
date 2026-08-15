package com.yourname.dhwani

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

import coil.ImageLoader
import coil.ImageLoaderFactory
import com.yourname.dhwani.utils.AudioCoverFetcher

@HiltAndroidApp
class DhwaniApp : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(AudioCoverFetcher.Factory())
            }
            .build()
    }
}

