package dev.hush.launcher.ui.home

import dev.hush.launcher.data.apps.AppInfo
import dev.hush.launcher.domain.LaunchCoordinator
import dev.hush.launcher.fakes.FakeAppRepository
import dev.hush.launcher.fakes.FakeUsageStatsRepository
import dev.hush.launcher.fakes.MainDispatcherRule
import dev.hush.launcher.fakes.testSettingsRepository
import dev.hush.launcher.ui.HushNavigator
import dev.hush.launcher.ui.Screen
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val notes = AppInfo("Notes", "pkg.notes", "Main")
    private val feed = AppInfo("Feed", "pkg.feed", "Main")
    private val repo = FakeAppRepository(listOf(notes, feed))
    private val settings = testSettingsRepository()
    private val usage = FakeUsageStatsRepository()
    private val navigator = HushNavigator()
    private val coordinator = LaunchCoordinator(repo, navigator)

    private fun vm() = HomeViewModel(repo, settings, usage, coordinator, navigator)

    @Test
    fun `favorites follow settings order and drop uninstalled apps`() = runTest {
        settings.setFavorites(listOf(feed.id, "gone.pkg/Main", notes.id))
        val vm = vm()
        assertEquals(listOf(feed, notes), vm.favorites.value)
    }

    @Test
    fun `tapping a distracting favorite goes to pause`() = runTest {
        settings.setFavorites(listOf(feed.id))
        settings.toggleDistracting(feed.id)
        val vm = vm()
        vm.onAppTapped(feed)
        assertEquals(Screen.Pause(feed, 10), navigator.screen.value)
        assertEquals(emptyList<AppInfo>(), repo.launched)
    }

    @Test
    fun `tapping a calm favorite launches it`() = runTest {
        settings.setFavorites(listOf(notes.id))
        val vm = vm()
        vm.onAppTapped(notes)
        assertEquals(listOf(notes), repo.launched)
    }

    @Test
    fun `gestures navigate`() = runTest {
        val vm = vm()
        vm.onSwipeUp()
        assertEquals(Screen.Search, navigator.screen.value)
        navigator.goHome()
        vm.onLongPress()
        assertEquals(Screen.Settings, navigator.screen.value)
    }

    @Test
    fun `screen time formats when permitted`() = runTest {
        usage.millis = (2 * 60 + 14) * 60_000L
        val vm = vm()
        vm.refreshScreenTime()
        assertEquals("2h 14m", vm.screenTimeText.value)
    }

    @Test
    fun `screen time is null without permission`() = runTest {
        usage.millis = null
        val vm = vm()
        vm.refreshScreenTime()
        assertEquals(null, vm.screenTimeText.value)
    }
}
