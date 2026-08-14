package dev.hush.launcher.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HushNavigator {
    private val _screen = MutableStateFlow<Screen>(Screen.Home)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    fun go(screen: Screen) { _screen.value = screen }
    fun goHome() { _screen.value = Screen.Home }
}
