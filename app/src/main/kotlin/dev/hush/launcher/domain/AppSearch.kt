package dev.hush.launcher.domain

import dev.hush.launcher.data.apps.AppInfo
import java.text.Normalizer

/**
 * Ranked type-to-find over installed apps. An empty query deliberately returns
 * nothing: hush has no browsable app drawer.
 */
object AppSearch {

    fun filter(query: String, apps: List<AppInfo>): List<AppInfo> {
        val q = normalize(query.trim())
        if (q.isEmpty()) return emptyList()
        return apps
            .mapNotNull { app ->
                val label = normalize(app.label)
                val rank = when {
                    label.startsWith(q) -> 0
                    label.split(' ').any { it.startsWith(q) } -> 1
                    label.contains(q) -> 2
                    else -> return@mapNotNull null
                }
                rank to app
            }
            .sortedWith(compareBy({ it.first }, { it.second.label.lowercase() }))
            .map { it.second }
    }

    private fun normalize(s: String): String =
        Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
}
