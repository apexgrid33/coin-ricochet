package com.vurmiri2.zukput.presentation.game

import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.model.Aim
import com.vurmiri2.zukput.domain.model.BoardLayout
import com.vurmiri2.zukput.domain.model.PlateState
import com.vurmiri2.zukput.domain.model.RoundSummary
import com.vurmiri2.zukput.domain.model.SpinBias
import com.vurmiri2.zukput.domain.model.Vec2
import com.vurmiri2.zukput.domain.usecase.AimPreview

enum class GamePhase { Loading, Idle, Aiming, Rolling, Settled }

data class SparkFx(val id: Int, val position: Vec2, val age: Int, val strong: Boolean)

data class GameUiState(
    val phase: GamePhase = GamePhase.Loading,
    val boardIndex: Int = 0,
    val par: Int = 4,
    val bestRicochets: Int = -1,
    val layout: BoardLayout? = null,
    val coin: Vec2 = Vec2(50f, 114f),
    val coinSpin: Float = 0f,
    val plateStates: List<PlateState> = emptyList(),
    val ricochets: Int = 0,
    val aim: Aim = Aim(0f, 0.6f),
    val preview: AimPreview? = null,
    val sparks: List<SparkFx> = emptyList(),
    val trail: List<Vec2> = emptyList(),
    val chalkLeft: Int = GameConfig.CHALK_PER_BOARD,
    val chalkArmed: Boolean = false,
    val chalkUsed: Int = 0,
    val spin: SpinBias = SpinBias.None,
    val padOnLeft: Boolean = false,
    val pauseVisible: Boolean = false
) {
    val canAim: Boolean get() = phase == GamePhase.Idle || phase == GamePhase.Aiming
    val rolling: Boolean get() = phase == GamePhase.Rolling || phase == GamePhase.Settled
}

sealed interface GameEvent {
    data class RoundFinished(val summary: RoundSummary) : GameEvent
}
