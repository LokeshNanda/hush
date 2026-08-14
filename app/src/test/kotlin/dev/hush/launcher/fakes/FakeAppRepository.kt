package dev.hush.launcher.fakes

import dev.hush.launcher.data.apps.AppInfo
import dev.hush.launcher.data.apps.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeAppRepository(initial: List<AppInfo> = emptyList()) : AppRepository {
    val appsFlow = MutableStateFlow(initial)
    override val apps: StateFlow<List<AppInfo>> = appsFlow
    val launched = mutableListOf<AppInfo>()
    var launchResult = true
    var refreshCount = 0

    override fun launch(app: AppInfo): Boolean {
        launched += app
        return launchResult
    }

    override fun refresh() { refreshCount++ }
}
