package dev.hush.launcher.data.apps

data class AppInfo(
    val label: String,
    val packageName: String,
    val activityClassName: String,
) {
    val id: String get() = "$packageName/$activityClassName"
}
