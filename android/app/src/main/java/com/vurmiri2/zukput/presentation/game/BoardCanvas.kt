package com.vurmiri2.zukput.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vurmiri2.zukput.R
import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.core.theme.BrassPatina
import com.vurmiri2.zukput.core.theme.BrassPolished
import com.vurmiri2.zukput.core.theme.FeltWarm
import com.vurmiri2.zukput.core.theme.LacquerDeep
import com.vurmiri2.zukput.core.theme.OnBrass
import com.vurmiri2.zukput.core.theme.PatinaTeal
import com.vurmiri2.zukput.core.theme.RailWood
import com.vurmiri2.zukput.domain.model.Bumper
import com.vurmiri2.zukput.domain.model.Plate
import com.vurmiri2.zukput.domain.model.PlateState
import com.vurmiri2.zukput.domain.model.Vec2

@Composable
fun BoardCanvas(
    state: GameUiState,
    boardWidth: Dp,
    onAimStart: (Vec2) -> Unit,
    onAimMove: (Vec2) -> Unit,
    onAimRelease: () -> Unit,
    onAimCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val frame = 12.dp
    val inner = boardWidth - frame * 2
    val unit = inner / 100f
    val innerHeight = unit * GameConfig.FIELD_HEIGHT
    val shape = RoundedCornerShape(14.dp)
    val unitPx = with(LocalDensity.current) { unit.toPx() }
    val layout = state.layout

    Box(
        modifier = modifier
            .size(boardWidth, innerHeight + frame * 2)
            .shadow(16.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(RailWood, Color(0xFF2A2010))))
            .border(2.dp, Brush.linearGradient(listOf(RailWood, Brass, RailWood)), shape)
            .padding(frame)
    ) {
        Box(
            modifier = Modifier
                .size(inner, innerHeight)
                .clip(RoundedCornerShape(6.dp))
                .pointerInput(unitPx, layout) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            onAimStart(Vec2(offset.x / unitPx, offset.y / unitPx))
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            onAimMove(
                                Vec2(
                                    change.position.x / unitPx,
                                    change.position.y / unitPx
                                )
                            )
                        },
                        onDragEnd = { onAimRelease() },
                        onDragCancel = { onAimCancel() }
                    )
                }
        ) {
            FeltSurface()
            if (layout != null) {
                layout.bumpers.forEach { bumper ->
                    BumperBar(bumper = bumper, unit = unit)
                }
                layout.plates.forEach { plate ->
                    PlateMark(
                        plate = plate,
                        unit = unit,
                        plateState = state.plateStates.getOrElse(plate.index) {
                            PlateState.Pending
                        }
                    )
                }
            }
            AimOverlay(state = state, unitPx = unitPx)
            state.sparks.forEach { spark ->
                SparkMark(spark = spark, unit = unit)
            }
            CoinMark(position = state.coin, spin = state.coinSpin, unit = unit)
        }
    }
}

@Composable
private fun FeltSurface() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(FeltWarm, LacquerDeep),
                center = Offset(size.width / 2f, size.height * 0.42f),
                radius = size.maxDimension * 0.78f
            ),
            alpha = 0.97f
        )
        val pitch = 12.dp.toPx()
        var x = -size.height
        while (x < size.width) {
            drawLine(
                color = Color.Black.copy(alpha = 0.10f),
                start = Offset(x, 0f),
                end = Offset(x + size.height, size.height),
                strokeWidth = 1f
            )
            x += pitch
        }
    }
}

@Composable
private fun BumperBar(bumper: Bumper, unit: Dp) {
    val length = unit * bumper.length
    val thickness = unit * bumper.thickness
    Box(
        modifier = Modifier
            .offset(
                x = unit * bumper.centre.x - length / 2f,
                y = unit * bumper.centre.y - thickness / 2f
            )
            .size(length, thickness)
            .rotate(bumper.angleDegrees)
            .clip(RoundedCornerShape(4.dp))
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_3),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(BrassPolished.copy(alpha = 0.30f))
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color.Transparent)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(BrassPatina.copy(alpha = 0.48f))
            )
        }
    }
}

@Composable
private fun PlateMark(plate: Plate, unit: Dp, plateState: PlateState) {
    val diameter = unit * 14f
    val isNext = plateState == PlateState.Next
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(isNext) {
        if (isNext) {
            pulse.animateTo(
                targetValue = 1.14f,
                animationSpec = repeatable(
                    iterations = 4,
                    animation = tween(340),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
        pulse.snapTo(1f)
    }
    val ringColor = when (plateState) {
        PlateState.Next -> PatinaTeal
        PlateState.Cleared -> Brass
        PlateState.Locked -> BrassPatina
        PlateState.Pending -> BrassPatina
    }
    val stateLabel = when (plateState) {
        PlateState.Next -> stringResource(R.string.state_next_target)
        PlateState.Cleared -> stringResource(R.string.state_cleared)
        PlateState.Locked -> stringResource(R.string.state_locked)
        PlateState.Pending -> stringResource(R.string.state_pending)
    }
    Box(
        modifier = Modifier
            .offset(
                x = unit * plate.centre.x - diameter / 2f,
                y = unit * plate.centre.y - diameter / 2f
            )
            .size(diameter)
            .graphicsLayer {
                scaleX = pulse.value
                scaleY = pulse.value
            }
            .alpha(if (plateState == PlateState.Locked) 0.45f else 1f)
            .semantics { stateDescription = stateLabel },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_2),
            contentDescription = stringResource(R.string.cd_plate),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = ringColor,
                radius = size.minDimension / 2f - 2.dp.toPx(),
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
        Text(
            text = stringResource(R.string.plate_number, plate.index + 1),
            style = MaterialTheme.typography.headlineMedium,
            color = BrassPolished
        )
        if (plateState == PlateState.Cleared) {
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = stringResource(R.string.cd_badge),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(diameter * 0.38f)
            )
        }
    }
}

@Composable
private fun CoinMark(position: Vec2, spin: Float, unit: Dp) {
    val diameter = unit * 7.6f
    Box(
        modifier = Modifier
            .offset(
                x = unit * position.x - diameter / 2f,
                y = unit * position.y - diameter / 2f
            )
            .size(diameter)
            .shadow(8.dp, CircleShape)
            .graphicsLayer { rotationZ = spin }
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_1),
            contentDescription = stringResource(R.string.cd_coin),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun SparkMark(spark: SparkFx, unit: Dp) {
    val progress = spark.age.toFloat() / GameConfig.SPARK_LIFETIME_STEPS
    val diameter = unit * (if (spark.strong) 12f else 10f)
    Box(
        modifier = Modifier
            .offset(
                x = unit * spark.position.x - diameter / 2f,
                y = unit * spark.position.y - diameter / 2f
            )
            .size(diameter)
            .graphicsLayer {
                val scale = 0.6f + progress * 0.7f
                scaleX = scale
                scaleY = scale
                alpha = (1f - progress).coerceIn(0f, 1f)
            }
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_5),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}
