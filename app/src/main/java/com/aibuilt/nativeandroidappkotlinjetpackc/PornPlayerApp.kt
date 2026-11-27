package com.aibuilt.nativeandroidappkotlinjetpackc

import android.app.Application
import android.content.Context
import com.aibuilt.nativeandroidappkotlinjetpackc.data.LocalStore
import com.aibuilt.nativeandroidappkotlinjetpackc.data.VideoRepository
import com.aibuilt.nativeandroidappkotlinjetpackc.data.sites.PornhubSite
import com.aibuilt.nativeandroidappkotlinjetpackc.data.sites.Site
import com.aibuilt.nativeandroidappkotlinjetpackc.data.sites.XVideosSite
import com.aibuilt.nativeandroidappkotlinjetpackc.data.sites.XnxxSite

class PornPlayerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(context: Context) {
    val sites: List<Site> = listOf(PornhubSite(), XVideosSite(), XnxxSite())
    val repository: VideoRepository = VideoRepository(sites)
    val store: LocalStore = LocalStore(context.applicationContext)
}
