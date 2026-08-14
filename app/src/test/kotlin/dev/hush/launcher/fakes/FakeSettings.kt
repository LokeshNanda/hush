package dev.hush.launcher.fakes

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import dev.hush.launcher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

/** In-memory DataStore<Preferences> so tests use the real SettingsRepository logic. */
class InMemoryPreferencesStore : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())
    override val data = state
    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
        state.value = transform(state.value)
        return state.value
    }
}

fun testSettingsRepository() = SettingsRepository(InMemoryPreferencesStore())
