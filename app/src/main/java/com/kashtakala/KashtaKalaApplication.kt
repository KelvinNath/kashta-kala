package com.kashtakala

import android.app.Application
import coil.Coil
import coil.ImageLoader
import com.kashtakala.di.AppContainer

class KashtaKalaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Coil.setImageLoader(
            ImageLoader.Builder(this)
                .crossfade(true)
                .respectCacheHeaders(false)
                .build(),
        )
    }
}
