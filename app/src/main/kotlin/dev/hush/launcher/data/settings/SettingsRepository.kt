package dev.hush.launcher.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    val settings: Flow<HushSettings> = dataStore.data.map { p ->
        HushSettings(
            favorites = SettingsCodec.decodeFavorites(p[KEY_FAVORITES]),
            distracting = p[KEY_DISTRACTING] ?: emptySet(),
            pauseSeconds = p[KEY_PAUSE_SECONDS] ?: 10,
            use24hClock = p[KEY_USE_24H],
            onboardingDone = p[KEY_ONBOARDING_DONE] ?: false,
            usageHintDismissed = p[KEY_USAGE_HINT_DISMISSED] ?: false,
            defaultHintDismissed = p[KEY_DEFAULT_HINT_DISMISSED] ?: false,
        )
    }

    suspend fun setFavorites(ids: List<String>) =
        dataStore.edit { it[KEY_FAVORITES] = SettingsCodec.encodeFavorites(ids) }

    suspend fun toggleDistracting(id: String) = dataStore.edit { p ->
        val current = p[KEY_DISTRACTING] ?: emptySet()
        p[KEY_DISTRACTING] = if (id in current) current - id else current + id
    }

    suspend fun setPauseSeconds(value: Int) =
        dataStore.edit { it[KEY_PAUSE_SECONDS] = value.coerceIn(3, 60) }

    suspend fun setUse24hClock(value: Boolean?) = dataStore.edit { p ->
        if (value == null) p.remove(KEY_USE_24H) else p[KEY_USE_24H] = value
    }

    suspend fun setOnboardingDone() = dataStore.edit { it[KEY_ONBOARDING_DONE] = true }

    suspend fun setUsageHintDismissed() = dataStore.edit { it[KEY_USAGE_HINT_DISMISSED] = true }

    suspend fun setDefaultHintDismissed() = dataStore.edit { it[KEY_DEFAULT_HINT_DISMISSED] = true }

    companion object {
        const val MAX_FAVORITES = 8
        private val KEY_FAVORITES = stringPreferencesKey("favorites")
        private val KEY_DISTRACTING = stringSetPreferencesKey("distracting_apps")
        private val KEY_PAUSE_SECONDS = intPreferencesKey("pause_seconds")
        private val KEY_USE_24H = booleanPreferencesKey("use_24h_clock")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_USAGE_HINT_DISMISSED = booleanPreferencesKey("usage_hint_dismissed")
        private val KEY_DEFAULT_HINT_DISMISSED = booleanPreferencesKey("default_hint_dismissed")
    }
}
