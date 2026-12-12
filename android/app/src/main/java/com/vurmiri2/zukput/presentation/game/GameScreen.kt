package com.vurmiri2.zukput.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vurmiri2.zukput.R
import com.vurmiri2.zukput.core.di.AppViewModelFactory
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.core.theme.BrassPolished
import com.vurmiri2.zukput.core.theme.FeltWarm
import com.vurmiri2.zukput.core.theme.PatinaTeal
import com.vurmiri2.zukput.core.theme.SurfaceRaised
import com.vurmiri2.zukput.core.theme.TextSecondary
import com.vurmiri2.zukput.core.theme.TextTertiary
import com.vurmiri2.zukput.core.ui.BrassChip
import com.vurmiri2.zukput.core.ui.PrimaryButton
import com.vurmiri2.zukput.core.ui.TableBackdrop
import com.vurmiri2.zukput.domain.model.RoundSummary
import com.vurmiri2.zukput.domain.model.SpinBias
import com.vurmiri2.zukput.domain.model.Vec2
import com.vurmiri2.zukput.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    boardIndex: Int,
    token: Int,
    onRoundFinished: (RoundSummary) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(boardIndex, token) {
        gameViewModel.prepare(boardIndex, token)
    }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.RoundFinished -> onRoundFinished(event.summary)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onPause = { gameViewModel.openPause() },
        onRoll = { gameViewModel.roll() },
        onChalk = { gameViewModel.armChalk() },
        onSpin = { bias -> gameViewModel.setSpin(bias) },
        onAimStart = { point -> gameViewModel.onAimStart(point) },
        onAimMove = { point -> gameViewModel.onAimMove(point) },
        onAimRelease = { gameViewModel.onAimRelease() },
        onAimCancel = { gameViewModel.onAimCancel() }
    )

    if (state.pauseVisible) {
        PauseDialog(
            onResume = { gameViewModel.closePause() },
            onRestart = { gameViewModel.restartBoard() },
            onMenu = onMenu
        )
    }
}

@Composable
private fun GameContent(
    state: GameUiState,
    onPause: () -> Unit,
    onRoll: () -> Unit,
    onChalk: () -> Unit,
    onSpin: (SpinBias) -> Unit,
    onAimStart: (Vec2) -> Unit,
    onAimMove: (Vec2) -> Unit,
    onAimRelease: () -> Unit,
    onAimCancel: () -> Unit
) {
    TableBackdrop(
        overlay = listOf(
            Color.Black.copy(alpha = 0.34f),
            Color.Black.copy(alpha = 0.46f),
            Color.Black.copy(alpha = 0.58f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(state = state, onPause = onPause)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val frame = 12.dp
                    val widthCandidate = minOf(maxWidth, 360.dp)
                    val heightFromWidth = (widthCandidate - frame * 2) * 1.3f + frame * 2
                    val boardWidth = if (heightFromWidth > maxHeight) {
                        (maxHeight - frame * 2) / 1.3f + frame * 2
                    } else {
                        widthCandidate
                    }
                    if (state.layout == null) {
                        BoardPlaceholder()
                    } else {
                        BoardCanvas(
                            state = state,
                            boardWidth = boardWidth,
                            onAimStart = onAimStart,
                            onAimMove = onAimMove,
                            onAimRelease = onAimRelease,
                            onAimCancel = onAimCancel
                        )
                    }
                }
            }
            ChipStrip(state = state, onChalk = onChalk, onSpin = onSpin)
            ControlBar(state = state, onRoll = onRoll)
        }
    }
}

@Composable
private fun BoardPlaceholder() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = Brass)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.loading_board),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun GameHeader(state: GameUiState, onPause: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(Color.Black.copy(alpha = 0.32f))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onPause,
            shape = CircleShape,
            color = SurfaceRaised,
            border = BorderStroke(1.dp, Brass.copy(alpha = 0.24f)),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.icon_pause),
                    contentDescription = stringResource(R.string.cd_pause),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.board_label, state.boardIndex + 1),
                style = MaterialTheme.typography.titleMedium,
                color = BrassPolished
            )
            Text(
                text = if (state.bestRicochets >= 0) {
                    stringResource(R.string.header_par_best, state.par, state.bestRicochets)
                } else {
                    stringResource(R.string.header_par_only, state.par)
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
        }
        Box(
            modifier = Modifier
                .width(86.dp)
                .height(38.dp)
                .background(FeltWarm, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.ricochet_chip, state.ricochets),
                style = MaterialTheme.typography.labelSmall,
                color = Brass,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}

@Composable
private fun ChipStrip(
    state: GameUiState,
    onChalk: () -> Unit,
    onSpin: (SpinBias) -> Unit
) {
    val chalkState = when {
        state.chalkArmed -> stringResource(R.string.state_armed)
        state.chalkLeft > 0 -> stringResource(R.string.state_ready)
        else -> stringResource(R.string.state_empty)
    }
    val selectedLabel = stringResource(R.string.state_selected)
    val unselectedLabel = stringResource(R.string.state_unselected)
    val arrangement = if (state.padOnLeft) Arrangement.Start else Arrangement.End
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = arrangement,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BrassChip(
            label = stringResource(R.string.chalk_label, state.chalkLeft),
            selected = state.chalkArmed,
            onClick = onChalk,
            enabled = state.chalkLeft > 0 && !state.chalkArmed && !state.rolling,
            accent = PatinaTeal,
            state = chalkState
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.spin_title),
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary
        )
        listOf(
            SpinBias.Left to stringResource(R.string.spin_left),
            SpinBias.None to stringResource(R.string.spin_none),
            SpinBias.Right to stringResource(R.string.spin_right)
        ).forEach { entry ->
            BrassChip(
                label = entry.second,
                selected = state.spin == entry.first,
                onClick = { onSpin(entry.first) },
                enabled = !state.rolling,
                accent = Brass,
                state = if (state.spin == entry.first) selectedLabel else unselectedLabel,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
private fun ControlBar(state: GameUiState, onRoll: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
            .height(104.dp),
        shape = RoundedCornerShape(22.dp),
        color = SurfaceRaised.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, Brass.copy(alpha = 0.24f)),
        shadowElevation = 20.dp,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier.padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            PrimaryButton(
                text = if (state.rolling) {
                    stringResource(R.string.cta_rolling)
                } else {
                    stringResource(R.string.cta_roll)
                },
                onClick = onRoll,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.phase == GamePhase.Idle,
                height = 72.dp,
                caption = stringResource(R.string.game_caption)
            )
        }
    }
}
