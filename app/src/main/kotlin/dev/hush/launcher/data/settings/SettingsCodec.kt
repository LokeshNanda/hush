package dev.hush.launcher.data.settings

/** Favorites are stored as one ';'-joined string because Preferences DataStore
 *  has no ordered-list type and user ordering matters. Component names cannot
 *  contain ';'. */
object SettingsCodec {
    fun encodeFavorites(ids: List<String>): String =
        ids.distinct().take(SettingsRepository.MAX_FAVORITES).joinToString(";")

    fun decodeFavorites(raw: String?): List<String> =
        raw?.split(';')?.filter { it.isNotBlank() } ?: emptyList()
}
