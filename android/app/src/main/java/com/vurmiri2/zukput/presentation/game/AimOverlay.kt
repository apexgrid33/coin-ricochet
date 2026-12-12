package com.vurmiri2.zukput.presentation.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.core.theme.CopperWarn
import com.vurmiri2.zukput.core.theme.PatinaTeal
import com.vurmiri2.zukput.domain.model.Vec2

@Composable
fun AimOverlay(state: GameUiState, unitPx: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        fun toOffset(point: Vec2) = Offset(point.x * unitPx, point.y * unitPx)

        if (state.trail.size > 2) {
            var index = 1
            while (index < state.trail.size) {
                drawLine(
                    color = Brass.copy(alpha = 0.22f),
                    start = toOffset(state.trail[index - 1]),
                    end = toOffset(state.trail[index]),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                index++
            }
        }

        val preview = state.preview
        if (state.canAim && preview != null && preview.path.size > 4) {
            var index = 2
            while (index < preview.path.size) {
                val point = toOffset(preview.path[index])
                drawCircle(
                    color = Brass.copy(alpha = 0.72f),
                    radius = 1.6.dp.toPx(),
                    center = point
                )
                index += 4
            }
            preview.contacts.forEachIndexed { contactIndex, contact ->
                drawCircle(
                    color = PatinaTeal.copy(alpha = if (contactIndex == 0) 0.95f else 0.7f),
                    radius = 6.dp.toPx(),
                    center = toOffset(contact),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            val last = preview.path.last()
            drawCircle(
                color = Brass.copy(alpha = 0.85f),
                radius = 8.dp.toPx(),
                center = toOffset(last),
                style = Stroke(width = 2.dp.toPx())
            )

            val coin = toOffset(state.coin)
            val gaugeRadius = 18.dp.toPx()
            val power = state.aim.power.coerceIn(0f, 1f)
            drawArc(
                color = Color.Black.copy(alpha = 0.35f),
                startAngle = 130f,
                sweepAngle = 280f,
                useCenter = false,
                topLeft = Offset(coin.x - gaugeRadius, coin.y - gaugeRadius),
                size = Size(gaugeRadius * 2f, gaugeRadius * 2f),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = lerp(Brass, CopperWarn, power),
                startAngle = 130f,
                sweepAngle = 280f * power,
                useCenter = false,
                topLeft = Offset(coin.x - gaugeRadius, coin.y - gaugeRadius),
                size = Size(gaugeRadius * 2f, gaugeRadius * 2f),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
