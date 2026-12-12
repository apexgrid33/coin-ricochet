package com.vurmiri2.zukput.presentation.menu

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vurmiri2.zukput.R
import com.vurmiri2.zukput.core.di.AppViewModelFactory
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.core.theme.BrassPolished
import com.vurmiri2.zukput.core.theme.PatinaTeal
import com.vurmiri2.zukput.core.theme.SurfaceLacquer
import com.vurmiri2.zukput.core.theme.TextSecondary
import com.vurmiri2.zukput.core.ui.PrimaryButton
import com.vurmiri2.zukput.core.ui.SecondaryButton
import com.vurmiri2.zukput.core.ui.StatRow
import com.vurmiri2.zukput.core.ui.StatSpec
import com.vurmiri2.zukput.core.ui.TableBackdrop

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onBoards: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    MenuContent(
        state = state,
        onPlay = onPlay,
        onBoards = onBoards,
        onRules = onRules,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: (Int) -> Unit,
    onBoards: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    TableBackdrop(
        overlay = listOf(
            Color.Black.copy(alpha = 0.10f),
            Color.Black.copy(alpha = 0.22f),
            Color.Black.copy(alpha = 0.34f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 26.dp)
                        .size(118.dp)
                )
                HeroTableau(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }
            MenuSheet(
                state = state,
                onPlay = onPlay,
                onBoards = onBoards,
                onRules = onRules,
                onSettings = onSettings
            )
        }
    }
}

@Composable
private fun HeroTableau(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val start = Offset(size.width * 0.28f, size.height * 0.74f)
            val end = Offset(size.width * 0.72f, size.height * 0.26f)
            drawLine(
                color = Brass.copy(alpha = 0.55f),
                start = start,
                end = Offset(size.width * 0.46f, size.height * 0.34f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(3.dp.toPx(), 9.dp.toPx())
                )
            )
            drawLine(
                color = Brass.copy(alpha = 0.4f),
                start = Offset(size.width * 0.46f, size.height * 0.34f),
                end = end,
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(3.dp.toPx(), 9.dp.toPx())
                )
            )
            drawCircle(
                color = PatinaTeal.copy(alpha = 0.5f),
                radius = 9.dp.toPx(),
                center = Offset(size.width * 0.46f, size.height * 0.34f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
        }
        Image(
            painter = painterResource(R.drawable.sprite_3),
            contentDescription = stringResource(R.string.cd_bumper),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = (-18).dp, y = (-24).dp)
                .rotate(-24f)
                .width(104.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(5.dp))
        )
        Image(
            painter = painterResource(R.drawable.sprite_3),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = 72.dp, y = 44.dp)
                .rotate(38f)
                .width(92.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(5.dp))
        )
        Image(
            painter = painterResource(R.drawable.sprite_1),
            contentDescription = stringResource(R.string.cd_coin),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 46.dp, y = (-26).dp)
                .rotate(10f)
                .size(56.dp)
        )
        Image(
            painter = painterResource(R.drawable.sprite_2),
            contentDescription = stringResource(R.string.cd_plate),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-44).dp, y = 22.dp)
                .size(62.dp)
        )
        Image(
            painter = painterResource(R.drawable.sprite_4),
            contentDescription = stringResource(R.string.cd_badge),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-30).dp, y = (-18).dp)
                .size(40.dp)
        )
        Image(
            painter = painterResource(R.drawable.sprite_5),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 34.dp, y = 10.dp)
                .size(34.dp)
                .alpha(0.16f)
        )
        Image(
            painter = painterResource(R.drawable.sprite_5),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-14).dp, y = (-54).dp)
                .size(26.dp)
                .alpha(0.12f)
        )
    }
}

@Composable
private fun MenuSheet(
    state: MenuUiState,
    onPlay: (Int) -> Unit,
    onBoards: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = sheetShape,
        color = SurfaceLacquer.copy(alpha = 0.94f),
        shadowElevation = 22.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(4.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = Brass.copy(alpha = 0.3f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                            2.dp.toPx(),
                            2.dp.toPx()
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.brand_title),
                style = MaterialTheme.typography.headlineMedium,
                color = BrassPolished,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.menu_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            StatRow(
                specs = listOf(
                    StatSpec(
                        value = stringResource(
                            R.string.value_fraction,
                            state.resumeBoardIndex + 1,
                            state.totalBoards
                        ),
                        label = stringResource(R.string.stat_unlocked),
                        accent = Brass,
                        isEmpty = state.totalBoards == 0
                    ),
                    StatSpec(
                        value = stringResource(
                            R.string.value_fraction,
                            state.totalStars,
                            state.maxStars
                        ),
                        label = stringResource(R.string.stat_stars),
                        accent = BrassPolished,
                        isEmpty = state.maxStars == 0
                    ),
                    StatSpec(
                        value = stringResource(R.string.value_plain, state.cleanBadges),
                        label = stringResource(R.string.stat_badges),
                        accent = PatinaTeal,
                        isEmpty = state.cleanBadges == 0,
                        painter = painterResource(R.drawable.sprite_4),
                        painterDescription = stringResource(R.string.cd_badge)
                    )
                )
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.menu_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryButton(
                text = stringResource(R.string.cta_play),
                onClick = { onPlay(state.resumeBoardIndex) },
                modifier = Modifier.fillMaxWidth(),
                height = 62.dp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_boards),
                    onClick = onBoards,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_rules),
                    onClick = onRules,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_settings),
                    onClick = onSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
