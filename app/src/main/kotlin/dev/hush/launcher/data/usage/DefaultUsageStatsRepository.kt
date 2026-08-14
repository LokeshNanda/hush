package dev.hush.launcher.data.usage

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import dev.hush.launcher.domain.ForegroundEvent
import dev.hush.launcher.domain.ForegroundEventType
import dev.hush.launcher.domain.sumForegroundMillis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId

class DefaultUsageStatsRepository(private val context: Context) : UsageStatsRepository {

    override fun hasPermission(): Boolean {
        val appOps = context.getSystemService(AppOpsManager::class.java)
        val mode = if (Build.VERSION.SDK_INT >= 29) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    override suspend fun todayScreenTimeMillis(): Long? = withContext(Dispatchers.Default) {
        if (!hasPermission()) return@withContext null
        val usm = context.getSystemService(UsageStatsManager::class.java)
        val dayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val now = System.currentTimeMillis()
        // Query from an hour before midnight so intervals straddling midnight
        // have their RESUMED event included; summation clamps to dayStart.
        val events = usm.queryEvents(dayStart - 60 * 60_000, now)
        val mapped = buildList {
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                // MOVE_TO_FOREGROUND/BACKGROUND == ACTIVITY_RESUMED/PAUSED values; valid on API 26+.
                @Suppress("DEPRECATION")
                when (event.eventType) {
                    UsageEvents.Event.MOVE_TO_FOREGROUND ->
                        add(ForegroundEvent(event.packageName, event.timeStamp, ForegroundEventType.RESUMED))
                    UsageEvents.Event.MOVE_TO_BACKGROUND ->
                        add(ForegroundEvent(event.packageName, event.timeStamp, ForegroundEventType.PAUSED))
                }
            }
        }
        sumForegroundMillis(mapped, dayStart, now)
    }
}
