package com.vurmiri2.zukput.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            progressRepository.progress.collect { progress ->
                _state.update {
                    it.copy(
                        clearedBoards = progress.clearedBoards,
                        totalBoards = GameConfig.BOARD_COUNT,
                        totalStars = progress.totalStars,
                        maxStars = GameConfig.BOARD_COUNT * 3,
                        cleanBadges = progress.badgeCount,
                        resumeBoardIndex = (progress.unlockedBoards - 1)
                            .coerceIn(0, GameConfig.BOARD_COUNT - 1)
                    )
                }
            }
        }
    }
}
