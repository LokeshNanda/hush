package dev.hush.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.hush.launcher.di.AppContainer
import dev.hush.launcher.ui.home.HomeScreen
import dev.hush.launcher.ui.home.HomeViewModel
import dev.hush.launcher.ui.search.SearchScreen
import dev.hush.launcher.ui.search.SearchViewModel
import dev.hush.launcher.ui.settings.SettingsScreen

@Composable
fun HushApp(container: AppContainer) {
    val screen by container.navigator.screen.collectAsState()

    // One back rule: everything goes home; back on Home is swallowed.
    // A HOME activity must never finish.
    BackHandler(enabled = true) { container.navigator.goHome() }

    Surface(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen",
        ) { s ->
            when (s) {
                is Screen.Home -> {
                    val vm: HomeViewModel = viewModel {
                        HomeViewModel(
                            container.appRepository,
                            container.settingsRepository,
                            container.coordinator,
                            container.navigator,
                        )
                    }
                    HomeScreen(vm, screenTimeText = null, onEnableScreenTime = null)
                }
                is Screen.Search -> {
                    val vm: SearchViewModel = viewModel {
                        SearchViewModel(container.appRepository, container.settingsRepository, container.coordinator)
                    }
                    SearchScreen(vm)
                }
                is Screen.Pause -> { /* Task 13 */ }
                is Screen.Settings -> SettingsScreen(container)
            }
        }
    }
}
