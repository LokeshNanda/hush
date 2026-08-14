package dev.hush.launcher

import android.app.Application
import dev.hush.launcher.di.AppContainer

class HushApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
