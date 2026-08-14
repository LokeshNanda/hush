package dev.hush.launcher.ui.pause

import android.os.SystemClock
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.hush.launcher.data.apps.AppInfo

@Composable
fun PauseScreen(
    app: AppInfo,
    pauseSeconds: Int,
    onLaunch: () -> Unit,
    onAbandon: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val vm = remember(app.id) {
        PauseViewModel(
            totalSeconds = pauseSeconds,
            elapsedRealtime = SystemClock::elapsedRealtime,
            scope = scope,
            onFinished = onLaunch,
        )
    }
    val secondsLeft by vm.secondsLeft.collectAsState()

    // Start on entry; cancel when the screen leaves composition for any
    // reason (HOME press, back, uninstall-pop). Never launch from background.
    DisposableEffect(vm) {
        vm.start()
        onDispose { vm.cancel() }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(32.dp),
    ) {
        Spacer(Modifier.height(120.dp))
        Text("breathe", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(48.dp))
        Text("$secondsLeft", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(16.dp))
        Text("${app.label.lowercase()} will open", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.weight(1f))
        Text(
            "i'll skip it",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .clickable(onClick = {
                    vm.cancel()
                    onAbandon()
                })
                .padding(24.dp),
        )
    }
}
