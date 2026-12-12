package com.vurmiri2.zukput.presentation.app

import androidx.lifecycle.ViewModel
import com.vurmiri2.zukput.core.navigation.Screen
import com.vurmiri2.zukput.domain.model.RoundSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = mutableListOf<Screen>()
    private var roundToken = 0

    fun openPanel(target: Screen) {
        val current = _screen.value
        if (current != Screen.Splash) backStack.add(current)
        _screen.value = target
    }

    fun leaveSplash() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun playBoard(boardIndex: Int) {
        roundToken++
        openPanel(Screen.Game(boardIndex, roundToken))
    }

    fun replayBoard(boardIndex: Int) {
        roundToken++
        _screen.value = Screen.Game(boardIndex, roundToken)
    }

    fun showResult(summary: RoundSummary) {
        _screen.value = Screen.GameOver(summary)
    }

    fun goToMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }
}
