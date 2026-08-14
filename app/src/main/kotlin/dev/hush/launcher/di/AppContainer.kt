package dev.hush.launcher.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import dev.hush.launcher.data.apps.AppRepository
import dev.hush.launcher.data.apps.DefaultAppRepository
import dev.hush.launcher.data.settings.SettingsRepository
import dev.hush.launcher.data.usage.DefaultUsageStatsRepository
import dev.hush.launcher.data.usage.UsageStatsRepository
import dev.hush.launcher.domain.LaunchCoordinator
import dev.hush.launcher.ui.HushNavigator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

private val Context.dataStore by preferencesDataStore(name = "hush_settings")

/** Manual DI. Everything here is an app-process-lifetime singleton. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settingsRepository by lazy { SettingsRepository(appContext.dataStore) }
    val appRepository: AppRepository by lazy { DefaultAppRepository(appContext, appScope) }
    val usageStatsRepository: UsageStatsRepository by lazy { DefaultUsageStatsRepository(appContext) }
    val navigator = HushNavigator()
    val coordinator by lazy { LaunchCoordinator(appRepository, navigator) }
}
