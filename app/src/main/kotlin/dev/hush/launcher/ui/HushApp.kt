package dev.hush.launcher.ui

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.hush.launcher.di.AppContainer
import dev.hush.launcher.domain.isDefaultLauncher
import dev.hush.launcher.ui.home.HomeScreen
import dev.hush.launcher.ui.home.HomeViewModel
import dev.hush.launcher.ui.onboarding.OnboardingScreen
import dev.hush.launcher.ui.pause.PauseScreen
import dev.hush.launcher.ui.search.SearchScreen
import dev.hush.launcher.ui.search.SearchViewModel
import dev.hush.launcher.ui.settings.SettingsScreen

@Composable
fun HushApp(container: AppContainer) {
    val screen by container.navigator.screen.collectAsState()

    // One back rule: everything goes home; back on Home is swallowed.
    // A HOME activity must never finish.
    BackHandler(enabled = true) { container.navigator.goHome() }

    // Guard: if the paused app gets uninstalled mid-countdown, bail to Home
    // instead of leaving the user stranded on a pause screen for a dead app.
    val apps by container.appRepository.apps.collectAsState()
    LaunchedEffect(screen, apps) {
        val paused = screen
        if (paused is Screen.Pause && apps.isNotEmpty() && apps.none { it.id == paused.app.id }) {
            container.navigator.goHome()
        }
    }

    val appSettings by container.settingsRepository.settings.collectAsState(initial = null)
    Surface(modifier = Modifier.fillMaxSize()) {
        when {
            appSettings == null -> Unit // one-frame blank while DataStore loads
            !appSettings!!.onboardingDone -> OnboardingScreen(container)
            else -> AnimatedContent(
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
                                container.usageStatsRepository,
                                container.coordinator,
                                container.navigator,
                            )
                        }
                        val screenTime by vm.screenTimeText.collectAsState()
                        val settings by vm.settings.collectAsState()
                        val context = LocalContext.current
                        var isDefault by remember { mutableStateOf(isDefaultLauncher(context)) }
                        LifecycleResumeEffect(Unit) {
                            isDefault = isDefaultLauncher(context)
                            onPauseOrDispose { }
                        }
                        HomeScreen(
                            vm = vm,
                            screenTimeText = screenTime,
                            onEnableScreenTime = if (screenTime == null && !settings.usageHintDismissed) {
                                {
                                    try {
                                        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                                    } catch (_: Exception) {
                                    }
                                }
                            } else null,
                            showDefaultHint = !isDefault && !appSettings!!.defaultHintDismissed,
                        )
                    }
                    is Screen.Search -> {
                        val vm: SearchViewModel = viewModel {
                            SearchViewModel(container.appRepository, container.settingsRepository, container.coordinator)
                        }
                        SearchScreen(vm)
                    }
                    is Screen.Pause -> {
                        PauseScreen(
                            app = s.app,
                            pauseSeconds = s.pauseSeconds,
                            onLaunch = {
                                if (container.navigator.screen.value == s) {
                                    container.coordinator.launchNow(s.app)
                                }
                            },
                            onAbandon = { container.navigator.goHome() },
                        )
                    }
                    is Screen.Settings -> SettingsScreen(container)
                }
            }
        }
    }
}
