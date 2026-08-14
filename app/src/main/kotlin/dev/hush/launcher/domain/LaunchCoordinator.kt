package dev.hush.launcher.domain

import dev.hush.launcher.data.apps.AppInfo
import dev.hush.launcher.data.apps.AppRepository
import dev.hush.launcher.data.settings.HushSettings
import dev.hush.launcher.ui.HushNavigator
import dev.hush.launcher.ui.Screen

/** Single routing point for "user wants to open this app". */
class LaunchCoordinator(
    private val appRepository: AppRepository,
    private val navigator: HushNavigator,
) {
    fun requestLaunch(app: AppInfo, settings: HushSettings) {
        if (app.id in settings.distracting) {
            navigator.go(Screen.Pause(app, settings.pauseSeconds))
        } else {
            launchNow(app)
        }
    }

    fun launchNow(app: AppInfo) {
        appRepository.launch(app)
        navigator.goHome()
    }
}
