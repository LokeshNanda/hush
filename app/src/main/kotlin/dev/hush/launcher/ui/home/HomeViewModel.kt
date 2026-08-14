package dev.hush.launcher.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.hush.launcher.data.apps.AppInfo
import dev.hush.launcher.data.apps.AppRepository
import dev.hush.launcher.data.settings.HushSettings
import dev.hush.launcher.data.settings.SettingsRepository
import dev.hush.launcher.data.usage.UsageStatsRepository
import dev.hush.launcher.domain.LaunchCoordinator
import dev.hush.launcher.domain.ScreenTimeFormatter
import dev.hush.launcher.ui.HushNavigator
import dev.hush.launcher.ui.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    appRepository: AppRepository,
    private val settingsRepository: SettingsRepository,
    private val usageStatsRepository: UsageStatsRepository,
    private val coordinator: LaunchCoordinator,
    private val navigator: HushNavigator,
) : ViewModel() {

    val settings: StateFlow<HushSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, HushSettings())

    val favorites: StateFlow<List<AppInfo>> =
        combine(appRepository.apps, settings) { apps, s ->
            s.favorites.mapNotNull { id -> apps.firstOrNull { it.id == id } }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _screenTimeText = MutableStateFlow<String?>(null)
    val screenTimeText: StateFlow<String?> = _screenTimeText.asStateFlow()

    fun refreshScreenTime() {
        viewModelScope.launch {
            _screenTimeText.value =
                usageStatsRepository.todayScreenTimeMillis()?.let(ScreenTimeFormatter::format)
        }
    }

    fun dismissUsageHint() {
        viewModelScope.launch { settingsRepository.setUsageHintDismissed() }
    }

    fun dismissDefaultHint() {
        viewModelScope.launch { settingsRepository.setDefaultHintDismissed() }
    }

    fun onAppTapped(app: AppInfo) = coordinator.requestLaunch(app, settings.value)
    fun onSwipeUp() = navigator.go(Screen.Search)
    fun onLongPress() = navigator.go(Screen.Settings)
}
