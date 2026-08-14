package dev.hush.launcher.domain

enum class ForegroundEventType { RESUMED, PAUSED }

data class ForegroundEvent(
    val packageName: String,
    val timestamp: Long,
    val type: ForegroundEventType,
)

/**
 * Sums foreground time from resume/pause event pairs between [dayStart] and [now].
 * Intervals straddling [dayStart] are clamped; unclosed intervals count until [now].
 */
fun sumForegroundMillis(events: List<ForegroundEvent>, dayStart: Long, now: Long): Long {
    val openSince = mutableMapOf<String, Long>()
    var total = 0L
    for (event in events.sortedBy { it.timestamp }) {
        when (event.type) {
            ForegroundEventType.RESUMED ->
                openSince[event.packageName] = event.timestamp.coerceAtLeast(dayStart)
            ForegroundEventType.PAUSED ->
                openSince.remove(event.packageName)?.let { start ->
                    total += (event.timestamp.coerceAtMost(now) - start).coerceAtLeast(0)
                }
        }
    }
    for (start in openSince.values) total += (now - start).coerceAtLeast(0)
    return total
}
