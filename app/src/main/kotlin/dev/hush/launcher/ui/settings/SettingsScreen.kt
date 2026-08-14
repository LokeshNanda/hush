package dev.hush.launcher.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.hush.launcher.data.settings.HushSettings
import dev.hush.launcher.di.AppContainer
import dev.hush.launcher.domain.move
import kotlinx.coroutines.launch

private enum class PickerMode { None, Favorites, Distracting }

@Composable
fun SettingsScreen(container: AppContainer) {
    val settings by container.settingsRepository.settings
        .collectAsState(initial = HushSettings())
    val apps by container.appRepository.apps.collectAsState()
    val scope = rememberCoroutineScope()
    var picker by remember { mutableStateOf(PickerMode.None) }

    // Ghost favorites (uninstalled apps still in the stored list) would otherwise
    // consume the 8-cap and can't be removed via the picker or reordered correctly.
    // Prune against the live app list before every mutation. If apps hasn't loaded
    // yet, use the stored list unchanged so we don't wipe favorites prematurely.
    val currentFavorites = if (apps.isNotEmpty()) {
        settings.favorites.filter { id -> apps.any { it.id == id } }
    } else {
        settings.favorites
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 32.dp, vertical = 24.dp),
    ) {
        when (picker) {
            PickerMode.Favorites -> {
                AppPicker(
                    apps = apps,
                    selectedIds = currentFavorites.toSet(),
                    onToggle = { app ->
                        scope.launch {
                            val current = currentFavorites
                            container.settingsRepository.setFavorites(
                                if (app.id in current) current - app.id else current + app.id,
                            )
                        }
                    },
                    title = "favorites (max 8) — tap done when finished",
                )
                Text(
                    "done",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .clickable { picker = PickerMode.None }
                        .padding(vertical = 12.dp),
                )
            }
            PickerMode.Distracting -> {
                AppPicker(
                    apps = apps,
                    selectedIds = settings.distracting,
                    onToggle = { app ->
                        scope.launch { container.settingsRepository.toggleDistracting(app.id) }
                    },
                    title = "distracting apps — these pause before opening",
                )
                Text(
                    "done",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .clickable { picker = PickerMode.None }
                        .padding(vertical = 12.dp),
                )
            }
            PickerMode.None -> Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("settings", style = MaterialTheme.typography.displayLarge)
                Spacer(Modifier.height(32.dp))

                Text("favorites", style = MaterialTheme.typography.titleLarge)
                currentFavorites.forEachIndexed { index, id ->
                    val label = apps.firstOrNull { it.id == id }?.label?.lowercase() ?: return@forEachIndexed
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text("↑  ", Modifier.clickable {
                            scope.launch { container.settingsRepository.setFavorites(currentFavorites.move(index, -1)) }
                        })
                        Text("↓  ", Modifier.clickable {
                            scope.launch { container.settingsRepository.setFavorites(currentFavorites.move(index, +1)) }
                        })
                        Text("✕", Modifier.clickable {
                            scope.launch { container.settingsRepository.setFavorites(currentFavorites - id) }
                        })
                    }
                }
                Text(
                    "edit favorites",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.clickable { picker = PickerMode.Favorites }.padding(vertical = 8.dp),
                )
                Spacer(Modifier.height(24.dp))

                Text("distracting apps", style = MaterialTheme.typography.titleLarge)
                Text(
                    "${settings.distracting.size} selected — edit",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.clickable { picker = PickerMode.Distracting }.padding(vertical = 8.dp),
                )
                Spacer(Modifier.height(24.dp))

                Text("pause duration", style = MaterialTheme.typography.titleLarge)
                Row(Modifier.padding(vertical = 8.dp)) {
                    Text("−   ", style = MaterialTheme.typography.titleLarge, modifier = Modifier.clickable {
                        scope.launch { container.settingsRepository.setPauseSeconds(settings.pauseSeconds - 5) }
                    })
                    Text("${settings.pauseSeconds}s", style = MaterialTheme.typography.bodyLarge)
                    Text("   +", style = MaterialTheme.typography.titleLarge, modifier = Modifier.clickable {
                        scope.launch { container.settingsRepository.setPauseSeconds(settings.pauseSeconds + 5) }
                    })
                }
                Spacer(Modifier.height(24.dp))

                Text("clock", style = MaterialTheme.typography.titleLarge)
                val clockLabel = when (settings.use24hClock) {
                    null -> "system"
                    true -> "24-hour"
                    false -> "12-hour"
                }
                Text(
                    clockLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.clickable {
                        scope.launch {
                            container.settingsRepository.setUse24hClock(
                                when (settings.use24hClock) {
                                    null -> false
                                    false -> true
                                    true -> null
                                },
                            )
                        }
                    }.padding(vertical = 8.dp),
                )
            }
        }
    }
}
