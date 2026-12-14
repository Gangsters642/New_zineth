package com.zenith.assistant

import android.app.Application
import com.zenith.assistant.di.AppContainer

class ZenithApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
