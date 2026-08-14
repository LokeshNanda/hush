package dev.hush.launcher.domain

import dev.hush.launcher.domain.ForegroundEventType.PAUSED
import dev.hush.launcher.domain.ForegroundEventType.RESUMED
import org.junit.Assert.assertEquals
import org.junit.Test

class UsageEventsSummerTest {

    private val dayStart = 1_000_000L
    private val now = 2_000_000L

    private fun e(pkg: String, t: Long, type: ForegroundEventType) = ForegroundEvent(pkg, t, type)

    @Test
    fun `simple closed interval`() {
        val events = listOf(e("a", 1_100_000, RESUMED), e("a", 1_160_000, PAUSED))
        assertEquals(60_000, sumForegroundMillis(events, dayStart, now))
    }

    @Test
    fun `interval straddling midnight is clamped to dayStart`() {
        val events = listOf(e("a", 900_000, RESUMED), e("a", 1_060_000, PAUSED))
        assertEquals(60_000, sumForegroundMillis(events, dayStart, now))
    }

    @Test
    fun `unclosed interval is clamped to now`() {
        val events = listOf(e("a", 1_940_000, RESUMED))
        assertEquals(60_000, sumForegroundMillis(events, dayStart, now))
    }

    @Test
    fun `interleaved apps sum independently`() {
        val events = listOf(
            e("a", 1_100_000, RESUMED),
            e("b", 1_110_000, RESUMED),
            e("a", 1_130_000, PAUSED),   // a: 30s
            e("b", 1_150_000, PAUSED),   // b: 40s
        )
        assertEquals(70_000, sumForegroundMillis(events, dayStart, now))
    }

    @Test
    fun `paused without resumed is ignored`() {
        val events = listOf(e("a", 1_100_000, PAUSED))
        assertEquals(0, sumForegroundMillis(events, dayStart, now))
    }

    @Test
    fun `out-of-order events are sorted before summing`() {
        val events = listOf(e("a", 1_160_000, PAUSED), e("a", 1_100_000, RESUMED))
        assertEquals(60_000, sumForegroundMillis(events, dayStart, now))
    }

    @Test
    fun `double resume keeps the later start`() {
        val events = listOf(
            e("a", 1_100_000, RESUMED),
            e("a", 1_120_000, RESUMED),
            e("a", 1_130_000, PAUSED),
        )
        assertEquals(10_000, sumForegroundMillis(events, dayStart, now))
    }

    @Test
    fun `empty events is zero`() {
        assertEquals(0, sumForegroundMillis(emptyList(), dayStart, now))
    }
}
