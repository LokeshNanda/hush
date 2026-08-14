package dev.hush.launcher.data.apps

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.Collator

/**
 * Installed-app list and launching, backed by LauncherApps. v1 is primary
 * profile only; LauncherApps is already user-parameterized for a v2
 * work-profile pass.
 */
class DefaultAppRepository(
    private val context: Context,
    private val scope: CoroutineScope,
) : AppRepository {

    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    override val apps: StateFlow<List<AppInfo>> = _apps.asStateFlow()

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageAdded(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackageRemoved(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackageChanged(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackagesAvailable(p: Array<out String>?, u: UserHandle?, r: Boolean) = refresh()
        override fun onPackagesUnavailable(p: Array<out String>?, u: UserHandle?, r: Boolean) = refresh()
    }

    init {
        // App-process-lifetime singleton: never unregistered, by design.
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        refresh()
    }

    override fun refresh() {
        scope.launch(Dispatchers.Default) {
            val collator = Collator.getInstance()
            val list = launcherApps
                .getActivityList(null, Process.myUserHandle())
                .filter { it.applicationInfo.packageName != context.packageName }
                .map {
                    AppInfo(
                        label = it.label.toString(),
                        packageName = it.applicationInfo.packageName,
                        activityClassName = it.componentName.className,
                    )
                }
                .sortedWith(compareBy(collator) { it.label })
            _apps.value = list
        }
    }

    override fun launch(app: AppInfo): Boolean = try {
        launcherApps.startMainActivity(
            ComponentName(app.packageName, app.activityClassName),
            Process.myUserHandle(),
            null,
            null,
        )
        true
    } catch (e: Exception) {
        // App uninstalled/disabled between list refresh and tap.
        Log.w("hush", "launch failed for ${app.id}", e)
        refresh()
        false
    }
}
