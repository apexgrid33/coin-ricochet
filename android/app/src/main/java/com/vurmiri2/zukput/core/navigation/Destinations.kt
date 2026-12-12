package com.vurmiri2.zukput.core.navigation

import com.vurmiri2.zukput.domain.model.RoundSummary

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data object Boards : Screen

    data object Rules : Screen

    data object Settings : Screen

    data class Game(val boardIndex: Int, val token: Int) : Screen

    data class GameOver(val summary: RoundSummary) : Screen
}
