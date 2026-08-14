package dev.hush.launcher.domain

import dev.hush.launcher.data.apps.AppInfo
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
        coordinator.requestLaunch(calmApp, distracting = setOf(distractingApp.id))
        assertEquals(listOf(calmApp), repo.launched)
        assertEquals(Screen.Home, navigator.screen.value)
    }

    @Test
    fun `distracting app routes to pause screen without launching`() {
        coordinator.requestLaunch(distractingApp, distracting = setOf(distractingApp.id))
        assertEquals(emptyList<AppInfo>(), repo.launched)
        assertEquals(Screen.Pause(distractingApp), navigator.screen.value)
    }

    @Test
    fun `launchNow launches and goes home - pause completion path`() {
        navigator.go(Screen.Pause(distractingApp))
        coordinator.launchNow(distractingApp)
        assertEquals(listOf(distractingApp), repo.launched)
        assertEquals(Screen.Home, navigator.screen.value)
    }
}
