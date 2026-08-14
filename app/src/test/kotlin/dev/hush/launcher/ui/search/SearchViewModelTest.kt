package dev.hush.launcher.ui.search

import dev.hush.launcher.data.apps.AppInfo
import dev.hush.launcher.domain.LaunchCoordinator
import dev.hush.launcher.fakes.FakeAppRepository
import dev.hush.launcher.fakes.MainDispatcherRule
import dev.hush.launcher.fakes.testSettingsRepository
import dev.hush.launcher.ui.HushNavigator
import dev.hush.launcher.ui.Screen
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val notes = AppInfo("Notes", "pkg.notes", "Main")
    private val news = AppInfo("News Feed", "pkg.news", "Main")
    private val clock = AppInfo("Clock", "pkg.clock", "Main")
    private val repo = FakeAppRepository(listOf(clock, news, notes))
    private val settings = testSettingsRepository()
    private val navigator = HushNavigator()
    private val coordinator = LaunchCoordinator(repo, navigator)

    private fun vm() = SearchViewModel(repo, settings, coordinator)

    @Test
    fun `empty query yields no results`() = runTest {
        assertEquals(emptyList<AppInfo>(), vm().results.value)
    }

    @Test
    fun `query filters and ranks`() = runTest {
        val vm = vm()
        vm.onQueryChange("n")
        assertEquals(listOf("News Feed", "Notes"), vm.results.value.map { it.label })
    }

    @Test
    fun `onGo launches the top result`() = runTest {
        val vm = vm()
        vm.onQueryChange("not")
        vm.onGo()
        assertEquals(listOf(notes), repo.launched)
        assertEquals(Screen.Home, navigator.screen.value)
    }

    @Test
    fun `onGo with no results does nothing`() = runTest {
        val vm = vm()
        vm.onQueryChange("zzz")
        vm.onGo()
        assertEquals(emptyList<AppInfo>(), repo.launched)
    }

    @Test
    fun `distracting result routes to pause`() = runTest {
        settings.toggleDistracting(news.id)
        val vm = vm()
        vm.onQueryChange("news")
        vm.onResultTapped(news)
        assertEquals(Screen.Pause(news, 10), navigator.screen.value)
        assertEquals(emptyList<AppInfo>(), repo.launched)
    }
}
