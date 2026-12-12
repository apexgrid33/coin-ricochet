package com.vurmiri2.zukput.presentation.menu

data class MenuUiState(
    val clearedBoards: Int = 0,
    val totalBoards: Int = 0,
    val totalStars: Int = 0,
    val maxStars: Int = 0,
    val cleanBadges: Int = 0,
    val resumeBoardIndex: Int = 0
)
