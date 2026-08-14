package dev.hush.launcher.domain

import dev.hush.launcher.data.apps.AppInfo
import dev.hush.launcher.data.settings.HushSettings
import dev.hush.launcher.fakes.FakeAppRepository
import dev.hush.launcher.ui.HushNavigator
import dev.hush.launcher.ui.Screen
import org.junit.Assert.assertEquals
import org.junit.Test

class LaunchCoordinatorTest {

    private val calmApp = AppInfo("Notes", "pkg.notes", "Main")
    private val distractingApp = AppInfo("Feed", "pkg.feed", "Main")
    private val repo = FakeAppRepository()
    private val navigator = HushNavigator()
    private val coordinator = LaunchCoordinator(repo, navigator)

    @Test
    fun `non-distracting app launches immediately and lands on home`() {
        navigator.go(Screen.Search)
        val settings = HushSettings(distracting = setOf(distractingApp.id))
        coordinator.requestLaunch(calmApp, settings)
        assertEquals(listOf(calmApp), repo.launched)
        assertEquals(Screen.Home, navigator.screen.value)
    }

    @Test
    fun `distracting app routes to pause screen without launching`() {
        val settings = HushSettings(distracting = setOf(distractingApp.id))
        coordinator.requestLaunch(distractingApp, settings)
        assertEquals(emptyList<AppInfo>(), repo.launched)
        assertEquals(Screen.Pause(distractingApp, settings.pauseSeconds), navigator.screen.value)
    }

    @Test
    fun `custom pauseSeconds flows into the pause screen`() {
        val settings = HushSettings(distracting = setOf(distractingApp.id), pauseSeconds = 25)
        coordinator.requestLaunch(distractingApp, settings)
        assertEquals(emptyList<AppInfo>(), repo.launched)
        assertEquals(Screen.Pause(distractingApp, 25), navigator.screen.value)
    }

    @Test
    fun `launchNow launches and goes home - pause completion path`() {
        navigator.go(Screen.Pause(distractingApp, 10))
        coordinator.launchNow(distractingApp)
        assertEquals(listOf(distractingApp), repo.launched)
        assertEquals(Screen.Home, navigator.screen.value)
    }
}
