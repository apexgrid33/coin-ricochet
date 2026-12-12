package com.vurmiri2.zukput.presentation.gameover

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.vurmiri2.zukput.core.theme.BrassPolished
import com.vurmiri2.zukput.core.theme.CopperWarn
import com.vurmiri2.zukput.core.theme.PatinaTeal
import com.vurmiri2.zukput.core.theme.SurfaceLacquer
import com.vurmiri2.zukput.core.theme.TextSecondary
import com.vurmiri2.zukput.core.ui.PrimaryButton
import com.vurmiri2.zukput.core.ui.SecondaryButton
import com.vurmiri2.zukput.core.ui.StarRow
import com.vurmiri2.zukput.core.ui.StatRow
import com.vurmiri2.zukput.core.ui.StatSpec
import com.vurmiri2.zukput.core.ui.TableBackdrop
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.domain.model.RoundSummary

@Composable
fun GameOverScreen(
    summary: RoundSummary,
    onRollAgain: () -> Unit,
    onNextBoard: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()
    val rosette = remember { Animatable(0.7f) }

    LaunchedEffect(summary) {
        if (summary.cleared) {
            rosette.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.5f,
                    stiffness = Spring.StiffnessLow
                )
            )
        } else {
            rosette.snapTo(1f)
        }
    }

    TableBackdrop(
        overlay = listOf(
            Color.Black.copy(alpha = 0.66f),
            Color.Black.copy(alpha = 0.74f),
            Color.Black.copy(alpha = 0.82f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SurfaceLacquer.copy(alpha = 0.95f),
                border = BorderStroke(
                    1.dp,
                    if (summary.cleared) Brass.copy(alpha = 0.4f) else CopperWarn.copy(alpha = 0.4f)
                ),
                shadowElevation = 18.dp,
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (summary.cleared) {
                        Image(
                            painter = painterResource(R.drawable.sprite_4),
                            contentDescription = stringResource(R.string.cd_badge),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(80.dp)
                                .graphicsLayer {
                                    scaleX = rosette.value
                                    scaleY = rosette.value
                                }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Text(
                        text = if (summary.cleared) {
                            stringResource(R.string.result_win)
                        } else {
                            stringResource(R.string.result_lose)
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = if (summary.cleared) BrassPolished else CopperWarn,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (summary.cleared) {
                            stringResource(
                                R.string.result_sub_win,
                                summary.boardIndex + 1,
                                summary.ricochets
                            )
                        } else {
                            stringResource(R.string.result_sub_lose, summary.ricochets)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    if (summary.cleared) {
                        Spacer(modifier = Modifier.height(14.dp))
                        StarRow(earned = summary.stars, starSize = 28.dp)
                    }
                    if (summary.cleanStrike) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    PatinaTeal.copy(alpha = 0.18f),
                                    RoundedCornerShape(18.dp)
                                )
                                .border(
                                    1.dp,
                                    PatinaTeal.copy(alpha = 0.7f),
                                    RoundedCornerShape(18.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.result_clean),
                                style = MaterialTheme.typography.labelSmall,
                                color = PatinaTeal
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    StatRow(
                        specs = listOf(
                            StatSpec(
                                value = stringResource(
                                    R.string.value_plain,
                                    summary.ricochets
                                ),
                                label = stringResource(R.string.stat_ricochets),
                                accent = Brass,
                                isEmpty = false
                            ),
                            StatSpec(
                                value = stringResource(R.string.value_plain, summary.par),
                                label = stringResource(R.string.stat_par),
                                accent = BrassPolished,
                                isEmpty = false
                            ),
                            StatSpec(
                                value = stringResource(
                                    R.string.value_plain,
                                    summary.bestRicochets
                                ),
                                label = stringResource(R.string.stat_best),
                                accent = PatinaTeal,
                                isEmpty = summary.bestRicochets < 0
                            )
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    PrimaryButton(
                        text = stringResource(R.string.cta_roll_again),
                        onClick = onRollAgain,
                        modifier = Modifier.fillMaxWidth(),
                        height = 62.dp
                    )
                    if (summary.hasNextBoard) {
                        Spacer(modifier = Modifier.height(10.dp))
                        PrimaryButton(
                            text = stringResource(R.string.cta_next_board),
                            onClick = onNextBoard,
                            modifier = Modifier.fillMaxWidth(),
                            accent = PatinaTeal,
                            highlight = Color(0xFF7FD4C6),
                            height = 56.dp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryButton(
                        text = stringResource(R.string.cta_menu),
                        onClick = onMenu,
                        modifier = Modifier.fillMaxWidth(),
                        leadingPainter = painterResource(R.drawable.icon_home),
                        leadingDescription = stringResource(R.string.cd_home)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(
                    R.string.boards_subtitle,
                    state.totalStars,
                    state.maxStars
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
