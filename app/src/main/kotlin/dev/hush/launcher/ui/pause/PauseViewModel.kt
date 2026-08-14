package dev.hush.launcher.ui.pause

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Countdown for the pause-before-open screen. Derives remaining time from a
 * monotonic clock each tick (never accumulates delays, never reads wall
 * clock) so neither process suspension nor changing the system time can
 * shorten the pause.
 */
class PauseViewModel(
    private val totalSeconds: Int,
    private val elapsedRealtime: () -> Long,
    private val scope: CoroutineScope,
    private val onFinished: () -> Unit,
) {
    private val _secondsLeft = MutableStateFlow(totalSeconds)
    val secondsLeft: StateFlow<Int> = _secondsLeft.asStateFlow()

    private var job: Job? = null

    fun start() {
        if (job != null) return
        val endAt = elapsedRealtime() + totalSeconds * 1_000L
        job = scope.launch {
            while (true) {
                val remainingMillis = endAt - elapsedRealtime()
                if (remainingMillis <= 0) {
                    _secondsLeft.value = 0
                    onFinished()
                    return@launch
                }
                _secondsLeft.value = ((remainingMillis + 999) / 1_000).toInt()
                delay(minOf(remainingMillis, 250L))
            }
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
    }
}
