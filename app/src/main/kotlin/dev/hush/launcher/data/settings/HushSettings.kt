package dev.hush.launcher.data.settings

data class HushSettings(
    val favorites: List<String> = emptyList(),
    val distracting: Set<String> = emptySet(),
    val pauseSeconds: Int = 10,
    val use24hClock: Boolean? = null,
    val onboardingDone: Boolean = false,
    val usageHintDismissed: Boolean = false,
    val defaultHintDismissed: Boolean = false,
)
