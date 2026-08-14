package dev.hush.launcher.fakes

import dev.hush.launcher.data.usage.UsageStatsRepository

class FakeUsageStatsRepository(var millis: Long? = null) : UsageStatsRepository {
    override fun hasPermission() = millis != null
    override suspend fun todayScreenTimeMillis() = millis
}
