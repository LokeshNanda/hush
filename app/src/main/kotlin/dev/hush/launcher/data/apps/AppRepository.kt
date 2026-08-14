package dev.hush.launcher.data.apps

import kotlinx.coroutines.flow.StateFlow

interface AppRepository {
    val apps: StateFlow<List<AppInfo>>
    fun launch(app: AppInfo): Boolean
    fun refresh()
}
