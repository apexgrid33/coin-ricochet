package com.vurmiri2.zukput.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.core.theme.BrassPolished
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StarRow(
    earned: Int,
    modifier: Modifier = Modifier,
    total: Int = 3,
    starSize: Dp = 26.dp,
    spacing: Dp = 8.dp,
    earnedColor: Color = Brass,
    emptyColor: Color = Color(0xFF2A2620)
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            val filled = index < earned
            Canvas(modifier = Modifier.size(starSize)) {
                val centre = Offset(size.width / 2f, size.height / 2f)
                val outer = size.minDimension / 2f
                drawPath(
                    path = starPath(centre, outer, outer * 0.46f),
                    color = if (filled) earnedColor else emptyColor
                )
                if (filled) {
                    drawPath(
                        path = starPath(centre, outer * 0.52f, outer * 0.24f),
                        color = BrassPolished
                    )
                }
            }
        }
    }
}

private fun starPath(centre: Offset, outer: Float, inner: Float): Path {
    val path = Path()
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outer else inner
        val angle = (-PI / 2.0) + i * PI / 5.0
        val x = centre.x + (radius * cos(angle)).toFloat()
        val y = centre.y + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
