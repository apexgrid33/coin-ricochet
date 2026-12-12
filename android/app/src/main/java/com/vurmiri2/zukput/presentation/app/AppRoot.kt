package com.vurmiri2.zukput.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vurmiri2.zukput.core.di.AppViewModelFactory
import com.vurmiri2.zukput.core.navigation.Screen
import com.vurmiri2.zukput.presentation.game.GameScreen
import com.vurmiri2.zukput.presentation.gameover.GameOverScreen
import com.vurmiri2.zukput.presentation.menu.MenuScreen
import com.vurmiri2.zukput.presentation.panels.BoardsPanel
import com.vurmiri2.zukput.presentation.panels.HowToPlayPanel
import com.vurmiri2.zukput.presentation.panels.SettingsPanel
import com.vurmiri2.zukput.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            (context as? Activity)?.finish()
        }
    }

    AnimatedContent(
        targetState = screen,
        transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(320)) },
        label = "appScreens",
        modifier = Modifier.fillMaxSize()
    ) { target ->
        when (target) {
            Screen.Splash -> SplashScreen(onFinished = { appViewModel.leaveSplash() })
            Screen.Menu -> MenuScreen(
                onPlay = { boardIndex -> appViewModel.playBoard(boardIndex) },
                onBoards = { appViewModel.openPanel(Screen.Boards) },
                onRules = { appViewModel.openPanel(Screen.Rules) },
                onSettings = { appViewModel.openPanel(Screen.Settings) }
            )
            Screen.Boards -> BoardsPanel(
                onPlayBoard = { boardIndex -> appViewModel.playBoard(boardIndex) },
                onMenu = { appViewModel.goToMenu() }
            )
            Screen.Rules -> HowToPlayPanel(onMenu = { appViewModel.goToMenu() })
            Screen.Settings -> SettingsPanel(onMenu = { appViewModel.goToMenu() })
            is Screen.Game -> GameScreen(
                boardIndex = target.boardIndex,
                token = target.token,
                onRoundFinished = { summary -> appViewModel.showResult(summary) },
                onMenu = { appViewModel.goToMenu() }
            )
            is Screen.GameOver -> GameOverScreen(
                summary = target.summary,
                onRollAgain = { appViewModel.replayBoard(target.summary.boardIndex) },
                onNextBoard = { appViewModel.replayBoard(target.summary.boardIndex + 1) },
                onMenu = { appViewModel.goToMenu() }
            )
        }
    }
}
