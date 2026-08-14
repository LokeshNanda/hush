package dev.hush.launcher.data.usage

interface UsageStatsRepository {
    fun hasPermission(): Boolean
    suspend fun todayScreenTimeMillis(): Long?
}
