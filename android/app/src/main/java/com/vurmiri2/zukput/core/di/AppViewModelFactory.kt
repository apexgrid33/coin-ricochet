package com.vurmiri2.zukput.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vurmiri2.zukput.presentation.app.AppViewModel
import com.vurmiri2.zukput.presentation.game.GameViewModel
import com.vurmiri2.zukput.presentation.gameover.GameOverViewModel
import com.vurmiri2.zukput.presentation.menu.MenuViewModel
import com.vurmiri2.zukput.presentation.panels.BoardsViewModel
import com.vurmiri2.zukput.presentation.panels.SettingsViewModel
import com.vurmiri2.zukput.presentation.splash.SplashViewModel

object AppViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when (modelClass) {
            AppViewModel::class.java -> AppViewModel()
            SplashViewModel::class.java -> SplashViewModel()
            MenuViewModel::class.java -> MenuViewModel(ServiceLocator.progressRepository)
            GameViewModel::class.java -> GameViewModel(
                ServiceLocator.generateBoard,
                ServiceLocator.simulateShot,
                ServiceLocator.previewBounce,
                ServiceLocator.scoreShot,
                ServiceLocator.progressRepository,
                ServiceLocator.settingsRepository
            )
            GameOverViewModel::class.java -> GameOverViewModel(ServiceLocator.progressRepository)
            BoardsViewModel::class.java -> BoardsViewModel(
                ServiceLocator.generateBoard,
                ServiceLocator.progressRepository
            )
            SettingsViewModel::class.java -> SettingsViewModel(ServiceLocator.settingsRepository)
            else -> throw IllegalArgumentException(UNKNOWN_VIEW_MODEL + modelClass.name)
        }
        return created as T
    }

    private const val UNKNOWN_VIEW_MODEL = "Unsupported ViewModel: "
}
