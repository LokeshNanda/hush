package dev.hush.launcher.data.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsCodecTest {

    @Test
    fun `round-trip preserves order`() {
        val ids = listOf("a/x", "b/y", "c/z")
        assertEquals(ids, SettingsCodec.decodeFavorites(SettingsCodec.encodeFavorites(ids)))
    }

    @Test
    fun `encode dedupes and caps at 8`() {
        val ids = (1..12).map { "pkg$it/Main" } + "pkg1/Main"
        val decoded = SettingsCodec.decodeFavorites(SettingsCodec.encodeFavorites(ids))
        assertEquals(8, decoded.size)
        assertEquals("pkg1/Main", decoded.first())
    }

    @Test
    fun `decode of null and empty is empty list`() {
        assertEquals(emptyList<String>(), SettingsCodec.decodeFavorites(null))
        assertEquals(emptyList<String>(), SettingsCodec.decodeFavorites(""))
    }
}
