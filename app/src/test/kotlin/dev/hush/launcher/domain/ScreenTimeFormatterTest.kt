package dev.hush.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenTimeFormatterTest {

    @Test fun `zero is 0m`() = assertEquals("0m", ScreenTimeFormatter.format(0))
    @Test fun `sub-minute rounds down to 0m`() = assertEquals("0m", ScreenTimeFormatter.format(59_000))
    @Test fun `59 minutes has no hours part`() = assertEquals("59m", ScreenTimeFormatter.format(59 * 60_000L))
    @Test fun `exact hour is 1h 0m`() = assertEquals("1h 0m", ScreenTimeFormatter.format(60 * 60_000L))
    @Test fun `2h14m formats`() = assertEquals("2h 14m", ScreenTimeFormatter.format((2 * 60 + 14) * 60_000L))
    @Test fun `negative clamps to 0m`() = assertEquals("0m", ScreenTimeFormatter.format(-5_000))
    @Test fun `absurd values still format`() = assertEquals("26h 0m", ScreenTimeFormatter.format(26 * 60 * 60_000L))
}
