package com.vurmiri2.zukput.domain.repository

import com.vurmiri2.zukput.domain.model.PlayerProgress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {

    val progress: StateFlow<PlayerProgress>

    fun recordRound(
        boardIndex: Int,
        cleared: Boolean,
        ricochets: Int,
        stars: Int,
        cleanStrike: Boolean
    )
}
