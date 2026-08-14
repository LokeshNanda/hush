package dev.hush.launcher.ui.onboarding

import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.hush.launcher.data.settings.HushSettings
import dev.hush.launcher.di.AppContainer
import dev.hush.launcher.ui.settings.AppPicker
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(container: AppContainer) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val apps by container.appRepository.apps.collectAsState()
    val settings by container.settingsRepository.settings
        .collectAsState(initial = HushSettings())
    var step by remember { mutableIntStateOf(0) }

    val roleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { step = 2 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(32.dp),
    ) {
        when (step) {
            0 -> {
                Spacer(Modifier.height(120.dp))
                Text("hush", style = MaterialTheme.typography.displayLarge)
                Spacer(Modifier.height(24.dp))
                Text(
                    "a calm home for your phone. no icons, no feeds, no noise — " +
                        "just the apps you choose, as words on a page.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "begin",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.clickable { step = 1 }.padding(vertical = 24.dp),
                )
            }
            1 -> {
                AppPicker(
                    apps = apps,
                    selectedIds = settings.favorites.toSet(),
                    onToggle = { app ->
                        scope.launch {
                            val current = settings.favorites
                            container.settingsRepository.setFavorites(
                                if (app.id in current) current - app.id else current + app.id,
                            )
                        }
                    },
                    title = "pick a few favorites (max 8)",
                )
                Text(
                    "next",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.clickable {
                        if (Build.VERSION.SDK_INT >= 29) {
                            val roleManager = context.getSystemService(RoleManager::class.java)
                            if (roleManager == null) {
                                try {
                                    context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                                } catch (_: Exception) {
                                }
                            } else if (!roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                                roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                                return@clickable
                            }
                        } else {
                            try {
                                context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                            } catch (_: Exception) {
                            }
                        }
                        step = 2
                    }.padding(vertical = 24.dp),
                )
            }
            else -> {
                Spacer(Modifier.height(120.dp))
                Text("one last thing", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                Text(
                    "hush can show today's screen time. it never leaves your phone — " +
                        "hush has no internet access at all.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    "enable screen time",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.clickable {
                        try {
                            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        } catch (_: Exception) {
                        }
                    }.padding(vertical = 12.dp),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "done",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.clickable {
                        scope.launch { container.settingsRepository.setOnboardingDone() }
                    }.padding(vertical = 24.dp),
                )
            }
        }
    }
}
