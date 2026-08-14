package dev.hush.launcher.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.hush.launcher.data.apps.AppInfo
import dev.hush.launcher.data.apps.AppRepository
import dev.hush.launcher.data.settings.HushSettings
import dev.hush.launcher.data.settings.SettingsRepository
import dev.hush.launcher.domain.LaunchCoordinator
import dev.hush.launcher.ui.HushNavigator
import dev.hush.launcher.ui.Screen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    appRepository: AppRepository,
    settingsRepository: SettingsRepository,
    private val coordinator: LaunchCoordinator,
    private val navigator: HushNavigator,
) : ViewModel() {

    val settings: StateFlow<HushSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, HushSettings())

    val favorites: StateFlow<List<AppInfo>> =
        combine(appRepository.apps, settings) { apps, s ->
            s.favorites.mapNotNull { id -> apps.firstOrNull { it.id == id } }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun onAppTapped(app: AppInfo) = coordinator.requestLaunch(app, settings.value.distracting)
    fun onSwipeUp() = navigator.go(Screen.Search)
    fun onLongPress() = navigator.go(Screen.Settings)
}
