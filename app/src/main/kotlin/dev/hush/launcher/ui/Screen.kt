package dev.hush.launcher.ui

import dev.hush.launcher.data.apps.AppInfo

sealed interface Screen {
    data object Home : Screen
    data object Search : Screen
    data class Pause(val app: AppInfo, val pauseSeconds: Int) : Screen
    data object Settings : Screen
}
