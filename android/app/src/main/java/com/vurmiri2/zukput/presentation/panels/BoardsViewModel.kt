package com.vurmiri2.zukput.presentation.panels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.repository.ProgressRepository
import com.vurmiri2.zukput.domain.usecase.GenerateBoardUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BoardTile(
    val index: Int,
    val par: Int,
    val stars: Int,
    val bestRicochets: Int,
    val cleanBadge: Boolean,
    val unlocked: Boolean
)

data class BoardsUiState(
    val tiles: List<BoardTile> = emptyList(),
    val totalStars: Int = 0,
    val maxStars: Int = GameConfig.BOARD_COUNT * 3
)

class BoardsViewModel(
    private val generateBoard: GenerateBoardUseCase,
    progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BoardsUiState())
    val state: StateFlow<BoardsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            progressRepository.progress.collect { progress ->
                val tiles = (0 until GameConfig.BOARD_COUNT).map { index ->
                    BoardTile(
                        index = index,
                        par = generateBoard.parFor(index),
                        stars = progress.starsByBoard[index] ?: 0,
                        bestRicochets = progress.bestRicochetsByBoard[index] ?: -1,
                        cleanBadge = progress.cleanBadges.contains(index),
                        unlocked = index < progress.unlockedBoards
                    )
                }
                _state.update { it.copy(tiles = tiles, totalStars = progress.totalStars) }
            }
        }
    }
}
