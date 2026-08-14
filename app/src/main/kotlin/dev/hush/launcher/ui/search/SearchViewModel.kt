package dev.hush.launcher.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.hush.launcher.data.apps.AppInfo
import dev.hush.launcher.data.apps.AppRepository
import dev.hush.launcher.data.settings.HushSettings
import dev.hush.launcher.data.settings.SettingsRepository
import dev.hush.launcher.domain.AppSearch
import dev.hush.launcher.domain.LaunchCoordinator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class SearchViewModel(
    appRepository: AppRepository,
    settingsRepository: SettingsRepository,
    private val coordinator: LaunchCoordinator,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val settings: StateFlow<HushSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, HushSettings())

    val results: StateFlow<List<AppInfo>> =
        combine(appRepository.apps, _query) { apps, q -> AppSearch.filter(q, apps) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun onQueryChange(q: String) { _query.value = q }

    fun onResultTapped(app: AppInfo) = coordinator.requestLaunch(app, settings.value.distracting)

    fun onGo() { results.value.firstOrNull()?.let(::onResultTapped) }
}
