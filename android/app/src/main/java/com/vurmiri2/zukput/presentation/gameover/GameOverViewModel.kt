package com.vurmiri2.zukput.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameOverUiState(
    val totalStars: Int = 0,
    val maxStars: Int = GameConfig.BOARD_COUNT * 3,
    val clearedBoards: Int = 0,
    val cleanBadges: Int = 0
)

class GameOverViewModel(progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            progressRepository.progress.collect { progress ->
                _state.update {
                    it.copy(
                        totalStars = progress.totalStars,
                        clearedBoards = progress.clearedBoards,
                        cleanBadges = progress.badgeCount
                    )
                }
            }
        }
    }
}
