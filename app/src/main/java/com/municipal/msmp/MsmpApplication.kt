package com.municipal.msmp

import android.app.Application
import com.municipal.msmp.di.AppContainer

/**
 * Custom Application class initializing the MSMP dependency container.
 */
class MsmpApplication : Application() {

    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
