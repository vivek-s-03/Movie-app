package com.vivek.movieapp

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.vivek.movieapp.di.appModule
import com.vivek.movieapp.di.imageOkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MovieApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MovieApplication)
            modules(appModule)
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient { imageOkHttpClient }
            .crossfade(true)
            .build()
    }
}
