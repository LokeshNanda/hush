package dev.hush.launcher.ui.home

import android.content.Intent
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    vm: HomeViewModel,
    screenTimeText: String?,
    onEnableScreenTime: (() -> Unit)?,
    showDefaultHint: Boolean = false,
) {
    val favorites by vm.favorites.collectAsState()
    val settings by vm.settings.collectAsState()
    val context = LocalContext.current

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(60_000 - (System.currentTimeMillis() % 60_000)) // tick on the minute
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            vm.refreshScreenTime()
            delay(60_000)
        }
    }

    val use24h = settings.use24hClock ?: DateFormat.is24HourFormat(context)
    val timePattern = if (use24h) "HH:mm" else "h:mm"
    val timeText = now.format(DateTimeFormatter.ofPattern(timePattern, Locale.getDefault()))
    val dateText = now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (totalDrag < -100.dp.toPx()) vm.onSwipeUp()
                        totalDrag = 0f
                    },
                    onDragCancel = { totalDrag = 0f },
                ) { _, dragAmount -> totalDrag += dragAmount }
            }
            .combinedClickable(onClick = {}, onLongClick = { vm.onLongPress() })
            .safeDrawingPadding()
            .padding(horizontal = 32.dp, vertical = 48.dp),
    ) {
        Text(timeText, style = MaterialTheme.typography.displayLarge)
        Text(dateText, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(64.dp))

        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            if (favorites.isEmpty()) {
                Text("swipe up to find apps", style = MaterialTheme.typography.bodyMedium)
            }
            favorites.forEach { app ->
                Text(
                    text = app.label.lowercase(),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.combinedClickable(
                        onClick = { vm.onAppTapped(app) },
                        onLongClick = { vm.onLongPress() },
                    ),
                )
            }
        }

        Spacer(Modifier.weight(1f))
        when {
            screenTimeText != null ->
                Text("$screenTimeText today", style = MaterialTheme.typography.bodyMedium)
            onEnableScreenTime != null ->
                Text(
                    "enable screen time",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.combinedClickable(
                        onClick = onEnableScreenTime,
                        onLongClick = { vm.dismissUsageHint() },
                    ),
                )
        }
        if (showDefaultHint) {
            Text(
                "hush isn't your home app yet — tap to fix",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.combinedClickable(
                    onClick = {
                        try {
                            context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                        } catch (_: Exception) {
                        }
                    },
                    onLongClick = { vm.dismissDefaultHint() },
                ),
            )
        }
    }
}
