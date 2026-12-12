package com.vurmiri2.zukput.data.sample

import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.model.Aim
import com.vurmiri2.zukput.domain.model.BoardLayout
import com.vurmiri2.zukput.domain.model.Bumper
import com.vurmiri2.zukput.domain.model.Plate
import com.vurmiri2.zukput.domain.model.Vec2

object SampleData {

    val BOARD_PARS = listOf(3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 6, 6)

    fun parFor(boardIndex: Int): Int = BOARD_PARS.getOrElse(boardIndex) { 5 }

    private fun bar(x: Float, y: Float, angle: Float) = Bumper(
        centre = Vec2(x, y),
        angleDegrees = angle,
        length = GameConfig.BUMPER_LENGTH,
        thickness = GameConfig.BUMPER_THICKNESS
    )

    val FALLBACK_BOARD = BoardLayout(
        index = 0,
        par = 4,
        launchSpot = Vec2(50f, 114f),
        defaultAim = Aim(Math.toRadians(-108.0).toFloat(), 0.84f),
        solutionAim = Aim(Math.toRadians(-90.0).toFloat(), 1f),
        plates = listOf(
            Plate(0, Vec2(50f, 88f)),
            Plate(1, Vec2(50f, 58f)),
            Plate(2, Vec2(50f, 26f))
        ),
        bumpers = listOf(
            bar(20f, 70f, 40f),
            bar(80f, 70f, 140f),
            bar(22f, 38f, 115f),
            bar(78f, 38f, 65f)
        ),
        robustness = 9
    )
}
