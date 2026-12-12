package com.vurmiri2.zukput.data.repository

import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.data.local.GamePreferences
import com.vurmiri2.zukput.domain.model.PlayerProgress
import com.vurmiri2.zukput.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max
import kotlin.math.min

class ProgressRepositoryImpl(private val preferences: GamePreferences) : ProgressRepository {

    private val state = MutableStateFlow(preferences.readProgress())

    override val progress: StateFlow<PlayerProgress> = state.asStateFlow()

    override fun recordRound(
        boardIndex: Int,
        cleared: Boolean,
        ricochets: Int,
        stars: Int,
        cleanStrike: Boolean
    ) {
        val current = state.value
        val keptStars = max(current.starsByBoard[boardIndex] ?: 0, stars)
        val previousBest = current.bestRicochetsByBoard[boardIndex] ?: -1
        val keptBest = when {
            !cleared -> previousBest
            previousBest < 0 -> ricochets
            else -> min(previousBest, ricochets)
        }
        val unlocked = if (cleared) {
            min(max(current.unlockedBoards, boardIndex + 2), GameConfig.BOARD_COUNT)
        } else {
            current.unlockedBoards
        }
        val badges = if (cleanStrike) current.cleanBadges + boardIndex else current.cleanBadges
        val updated = current.copy(
            unlockedBoards = unlocked,
            starsByBoard = if (keptStars > 0) {
                current.starsByBoard + (boardIndex to keptStars)
            } else {
                current.starsByBoard
            },
            bestRicochetsByBoard = if (keptBest >= 0) {
                current.bestRicochetsByBoard + (boardIndex to keptBest)
            } else {
                current.bestRicochetsByBoard
            },
            cleanBadges = badges
        )
        state.value = updated
        preferences.writeRound(boardIndex, unlocked, keptStars, keptBest, cleanStrike)
    }
}
