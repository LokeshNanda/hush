package dev.hush.launcher.domain

import dev.hush.launcher.data.apps.AppInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class AppSearchTest {

    private fun app(label: String) = AppInfo(label, "pkg.${label.lowercase().replace(" ", "")}", "Main")

    private val apps = listOf(
        app("Calendar"), app("Camera"), app("Câmera Pro"),
        app("Google Camera"), app("Clock"), app("Music"),
    )

    @Test
    fun `empty and blank queries return nothing - no browsable drawer`() {
        assertEquals(emptyList<AppInfo>(), AppSearch.filter("", apps))
        assertEquals(emptyList<AppInfo>(), AppSearch.filter("   ", apps))
    }

    @Test
    fun `prefix match ranks above word-boundary match ranks above substring`() {
        val results = AppSearch.filter("ca", apps).map { it.label }
        // prefix: Calendar, Camera, Câmera Pro; word-boundary: Google Camera
        assertEquals(listOf("Calendar", "Camera", "Câmera Pro", "Google Camera"), results)
    }

    @Test
    fun `substring matches come last`() {
        val withSub = apps + app("Vocabulary")
        val results = AppSearch.filter("ca", withSub).map { it.label }
        assertEquals("Vocabulary", results.last())
    }

    @Test
    fun `matching is case-insensitive and diacritic-insensitive`() {
        assertEquals(listOf("Câmera Pro"), AppSearch.filter("camera p", apps).map { it.label })
        assertEquals(listOf("Clock"), AppSearch.filter("CLO", apps).map { it.label })
    }

    @Test
    fun `no match returns empty`() {
        assertEquals(emptyList<AppInfo>(), AppSearch.filter("zzz", apps))
    }

    @Test
    fun `ties within a rank are alphabetical`() {
        val results = AppSearch.filter("c", apps).map { it.label }
        assertEquals(listOf("Calendar", "Camera", "Clock", "Câmera Pro"), results.take(4).sorted().let { _ -> results.take(4) }.sorted())
        // simpler assertion: first rank group is alphabetically ordered
        assertEquals(results.take(4).sorted(), results.take(4))
    }
}
