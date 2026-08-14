package dev.hush.launcher.data.settings

import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.PreferencesSerializer
import app.cash.turbine.test
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SettingsRepositoryTest {

    @get:Rule
    val tmp = TemporaryFolder()

    // DEVIATION from the brief's stated fallback: PreferenceDataStoreFactory.createWithPath
    // on the jvmAndroid target is sugar over the same java.io.File-based FileStorage as
    // create(produceFile = ...) (verified by decompiling datastore-preferences-core-android
    // 1.1.7 — createWithPath just wraps the Path in a Function0<File> and delegates). On
    // Windows, java.io.File.renameTo() cannot overwrite an existing destination (confirmed
    // with a standalone repro), so any *second* write to the same DataStore file fails with
    // "Unable to rename ... This likely means that there are multiple instances of
    // DataStore for this file." Constructing the Storage directly with OkioStorage +
    // okio.FileSystem.SYSTEM routes the rename through Okio's NIO-based atomic move, which
    // handles Windows overwrite correctly. Still real Preferences DataStore, still a plain
    // JVM unit test, no Robolectric, no production code touched.
    private fun runWithRepo(block: suspend (SettingsRepository) -> Unit) = runTest {
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())
        val storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) {
            File(tmp.newFolder(), "test.preferences_pb").toOkioPath()
        }
        val dataStore = PreferenceDataStoreFactory.create(storage = storage, scope = scope)
        block(SettingsRepository(dataStore))
        scope.cancel()
    }

    @Test
    fun `defaults are sane`() = runWithRepo { repo ->
        repo.settings.test {
            val s = awaitItem()
            assertEquals(emptyList<String>(), s.favorites)
            assertEquals(emptySet<String>(), s.distracting)
            assertEquals(10, s.pauseSeconds)
            assertEquals(null, s.use24hClock)
            assertEquals(false, s.onboardingDone)
        }
    }

    @Test
    fun `favorites round-trip preserves order and caps at 8`() = runWithRepo { repo ->
        repo.setFavorites((1..10).map { "pkg$it/Main" })
        repo.settings.test {
            val favorites = awaitItem().favorites
            assertEquals(8, favorites.size)
            assertEquals("pkg1/Main", favorites.first())
            assertEquals("pkg8/Main", favorites.last())
        }
    }

    @Test
    fun `toggleDistracting adds then removes`() = runWithRepo { repo ->
        repo.toggleDistracting("a/x")
        repo.settings.test { assertEquals(setOf("a/x"), awaitItem().distracting) }
        repo.toggleDistracting("a/x")
        repo.settings.test { assertEquals(emptySet<String>(), awaitItem().distracting) }
    }

    @Test
    fun `pause seconds clamps to 3-60`() = runWithRepo { repo ->
        repo.setPauseSeconds(1)
        repo.settings.test { assertEquals(3, awaitItem().pauseSeconds) }
        repo.setPauseSeconds(600)
        repo.settings.test { assertEquals(60, awaitItem().pauseSeconds) }
    }

    @Test
    fun `default hint dismissed defaults false then sticks once set`() = runWithRepo { repo ->
        repo.settings.test { assertEquals(false, awaitItem().defaultHintDismissed) }
        repo.setDefaultHintDismissed()
        repo.settings.test { assertEquals(true, awaitItem().defaultHintDismissed) }
    }
}
