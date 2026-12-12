package com.vurmiri2.zukput.domain.usecase

import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.model.Aim
import com.vurmiri2.zukput.domain.model.BoardLayout
import com.vurmiri2.zukput.domain.model.SpinBias

class VerifyBoardSolvableUseCase(private val simulate: SimulateShotUseCase) {

    operator fun invoke(layout: BoardLayout): Int {
        var clearing = 0
        val neighbours = listOf(-0.021f, 0f, 0.021f)
        val powers = listOf(-0.02f, 0f, 0.02f)
        neighbours.forEach { angleOffset ->
            powers.forEach { powerOffset ->
                val aim = Aim(
                    layout.solutionAim.angleRadians + angleOffset,
                    (layout.solutionAim.power + powerOffset).coerceIn(0f, 1f)
                )
                if (clears(layout, aim)) clearing++
            }
        }
        for (angleStep in 0 until 36) {
            val angle = Math.toRadians(-172.0 + angleStep * 4.6).toFloat()
            for (powerStep in 0 until 4) {
                val aim = Aim(angle, 0.55f + powerStep * 0.15f)
                if (clears(layout, aim)) clearing++
            }
        }
        return clearing
    }

    fun clears(layout: BoardLayout, aim: Aim): Boolean = runShot(layout, aim).cleared

    fun runShot(layout: BoardLayout, aim: Aim) = run {
        var state = simulate.initialState(layout, aim)
        while (!state.finished && state.steps < GameConfig.MAX_STEPS) {
            state = simulate.step(state, layout, SpinBias.None)
        }
        state
    }
}
