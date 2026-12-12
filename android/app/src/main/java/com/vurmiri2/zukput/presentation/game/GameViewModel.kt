package com.vurmiri2.zukput.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.model.Aim
import com.vurmiri2.zukput.domain.model.BoardLayout
import com.vurmiri2.zukput.domain.model.RoundSummary
import com.vurmiri2.zukput.domain.model.ShotState
import com.vurmiri2.zukput.domain.model.SpinBias
import com.vurmiri2.zukput.domain.model.Vec2
import com.vurmiri2.zukput.domain.repository.ProgressRepository
import com.vurmiri2.zukput.domain.repository.SettingsRepository
import com.vurmiri2.zukput.domain.usecase.GenerateBoardUseCase
import com.vurmiri2.zukput.domain.usecase.PreviewBounceUseCase
import com.vurmiri2.zukput.domain.usecase.ScoreShotUseCase
import com.vurmiri2.zukput.domain.usecase.SimulateShotUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.atan2

class GameViewModel(
    private val generateBoard: GenerateBoardUseCase,
    private val simulateShot: SimulateShotUseCase,
    private val previewBounce: PreviewBounceUseCase,
    private val scoreShot: ScoreShotUseCase,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events = eventChannel.receiveAsFlow()

    private var loopJob: Job? = null
    private var preparedKey = -1
    private var dragOrigin: Vec2? = null
    private var sparkCounter = 0

    fun prepare(boardIndex: Int, token: Int) {
        if (preparedKey == token) return
        preparedKey = token
        loopJob?.cancel()
        loopJob = null
        dragOrigin = null
        while (eventChannel.tryReceive().isSuccess) {
            continue
        }
        _state.value = GameUiState(phase = GamePhase.Loading, boardIndex = boardIndex)
        viewModelScope.launch {
            val layout = withContext(Dispatchers.Default) { generateBoard(boardIndex) }
            val settings = settingsRepository.settings.value
            val progress = progressRepository.progress.value
            _state.update {
                it.copy(
                    phase = GamePhase.Idle,
                    layout = layout,
                    par = layout.par,
                    bestRicochets = progress.bestRicochetsByBoard[boardIndex] ?: -1,
                    coin = layout.launchSpot,
                    plateStates = simulateShot.startingPlateStates(layout),
                    aim = layout.defaultAim,
                    padOnLeft = settings.padOnLeft,
                    chalkLeft = GameConfig.CHALK_PER_BOARD
                )
            }
            refreshPreview()
        }
    }

    fun onAimStart(point: Vec2) {
        if (!_state.value.canAim) return
        dragOrigin = point
        _state.update { it.copy(phase = GamePhase.Aiming) }
    }

    fun onAimMove(point: Vec2) {
        val origin = dragOrigin ?: return
        if (!_state.value.canAim) return
        val pull = origin - point
        if (pull.length() < 1.5f) return
        val angle = atan2(pull.y, pull.x)
        val power = (pull.length() / PULL_RANGE).coerceIn(0.08f, 1f)
        _state.update { it.copy(aim = Aim(angle, power)) }
        refreshPreview()
    }

    fun onAimRelease() {
        val origin = dragOrigin
        dragOrigin = null
        if (_state.value.phase != GamePhase.Aiming) return
        _state.update { it.copy(phase = GamePhase.Idle) }
        if (origin != null && _state.value.aim.power > 0.12f) roll()
    }

    fun onAimCancel() {
        dragOrigin = null
        if (_state.value.phase == GamePhase.Aiming) {
            _state.update { it.copy(phase = GamePhase.Idle) }
        }
    }

    fun armChalk() {
        val current = _state.value
        if (current.phase != GamePhase.Idle) return
        if (current.chalkArmed || current.chalkLeft <= 0) return
        _state.update {
            it.copy(
                chalkArmed = true,
                chalkLeft = it.chalkLeft - 1,
                chalkUsed = it.chalkUsed + 1
            )
        }
        refreshPreview()
    }

    fun setSpin(bias: SpinBias) {
        if (_state.value.phase != GamePhase.Idle) return
        _state.update { it.copy(spin = bias) }
        refreshPreview()
    }

    fun roll() {
        val current = _state.value
        val layout = current.layout ?: return
        if (current.phase != GamePhase.Idle) return
        loopJob?.cancel()
        val aim = current.aim
        val slow = settingsRepository.settings.value.slowReplay
        val frame = if (slow) GameConfig.FRAME_MS_SLOW else GameConfig.FRAME_MS_NORMAL
        _state.update {
            it.copy(
                phase = GamePhase.Rolling,
                ricochets = 0,
                chalkArmed = false,
                preview = null,
                sparks = emptyList(),
                trail = emptyList(),
                coinSpin = 0f,
                coin = layout.launchSpot,
                plateStates = simulateShot.startingPlateStates(layout)
            )
        }
        loopJob = viewModelScope.launch {
            var shot = simulateShot.initialState(layout, aim)
            val path = mutableListOf(shot.position)
            while (isActive && !shot.finished) {
                val previous = shot.position
                shot = simulateShot.step(shot, layout, current.spin)
                path.add(shot.position)
                publish(shot, previous)
                delay(frame)
            }
            if (!isActive) return@launch
            finishRound(layout, shot, path.toList())
        }
    }

    fun openPause() {
        if (_state.value.phase == GamePhase.Loading) return
        _state.update { it.copy(pauseVisible = true) }
    }

    fun closePause() {
        _state.update { it.copy(pauseVisible = false) }
    }

    fun restartBoard() {
        val layout = _state.value.layout ?: return
        loopJob?.cancel()
        loopJob = null
        dragOrigin = null
        _state.update {
            it.copy(
                phase = GamePhase.Idle,
                pauseVisible = false,
                ricochets = 0,
                coin = layout.launchSpot,
                coinSpin = 0f,
                plateStates = simulateShot.startingPlateStates(layout),
                aim = layout.defaultAim,
                sparks = emptyList(),
                trail = emptyList(),
                chalkLeft = GameConfig.CHALK_PER_BOARD,
                chalkArmed = false,
                chalkUsed = 0,
                spin = SpinBias.None
            )
        }
        refreshPreview()
    }

    fun pause() {
        loopJob?.cancel()
        loopJob = null
        val layout = _state.value.layout
        if (_state.value.rolling && layout != null) {
            _state.update {
                it.copy(
                    phase = GamePhase.Idle,
                    coin = layout.launchSpot,
                    coinSpin = 0f,
                    ricochets = 0,
                    plateStates = simulateShot.startingPlateStates(layout),
                    sparks = emptyList()
                )
            }
        }
    }

    override fun onCleared() {
        loopJob?.cancel()
        super.onCleared()
    }

    private fun publish(shot: ShotState, previous: Vec2) {
        val travelled = shot.position.distanceTo(previous)
        val hit = shot.contact
        _state.update { current ->
            val aged = current.sparks
                .map { it.copy(age = it.age + 1) }
                .filter { it.age < GameConfig.SPARK_LIFETIME_STEPS }
            val sparks = if (hit != null) {
                sparkCounter++
                aged + SparkFx(sparkCounter, hit.point, 0, hit.face == null)
            } else {
                aged
            }
            current.copy(
                coin = shot.position,
                coinSpin = current.coinSpin + travelled * 2.5f,
                ricochets = shot.ricochets,
                plateStates = shot.plateStates,
                sparks = sparks
            )
        }
    }

    private suspend fun finishRound(layout: BoardLayout, shot: ShotState, path: List<Vec2>) {
        val keepTrail = settingsRepository.settings.value.shotTrails
        _state.update {
            it.copy(
                phase = GamePhase.Settled,
                trail = if (keepTrail) path else emptyList()
            )
        }
        delay(GameConfig.SETTLE_DELAY_MS)
        val chalkUsed = _state.value.chalkUsed
        val stars = scoreShot(shot.ricochets, layout.par, shot.cleared)
        val clean = scoreShot.cleanStrike(shot.cleared, chalkUsed)
        progressRepository.recordRound(layout.index, shot.cleared, shot.ricochets, stars, clean)
        val best = progressRepository.progress.value.bestRicochetsByBoard[layout.index] ?: -1
        eventChannel.send(
            GameEvent.RoundFinished(
                RoundSummary(
                    boardIndex = layout.index,
                    par = layout.par,
                    ricochets = shot.ricochets,
                    cleared = shot.cleared,
                    stars = stars,
                    cleanStrike = clean,
                    bestRicochets = best,
                    hasNextBoard = shot.cleared && layout.index + 1 < GameConfig.BOARD_COUNT
                )
            )
        )
    }

    private fun refreshPreview() {
        val current = _state.value
        val layout = current.layout ?: return
        if (!current.canAim) return
        val contacts = if (current.chalkArmed) 2 else 1
        val preview = previewBounce(layout, current.aim, current.spin, contacts)
        _state.update { it.copy(preview = preview) }
    }

    private companion object {
        const val PULL_RANGE = 34f
    }
}
