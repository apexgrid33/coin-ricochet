package com.vurmiri2.zukput.presentation.panels

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vurmiri2.zukput.R
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.core.theme.BrassPatina
import com.vurmiri2.zukput.core.theme.BrassPolished
import com.vurmiri2.zukput.core.theme.OnBrass
import com.vurmiri2.zukput.core.theme.PatinaTeal
import com.vurmiri2.zukput.core.theme.TextSecondary
import com.vurmiri2.zukput.core.theme.TextTertiary
import com.vurmiri2.zukput.core.ui.GlassPanel
import com.vurmiri2.zukput.core.ui.SectionHeader
import com.vurmiri2.zukput.core.ui.TableBackdrop

@Composable
fun HowToPlayPanel(onMenu: () -> Unit) {
    TableBackdrop(
        overlay = listOf(
            Color.Black.copy(alpha = 0.62f),
            Color.Black.copy(alpha = 0.72f),
            Color.Black.copy(alpha = 0.80f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            SectionHeader(
                title = stringResource(R.string.rules_title),
                subtitle = stringResource(R.string.rules_subtitle),
                onMenu = onMenu
            )
            Spacer(modifier = Modifier.height(6.dp))
            RuleRow(step = 1, text = stringResource(R.string.rule_one)) { AimDiagram() }
            Spacer(modifier = Modifier.height(10.dp))
            RuleRow(step = 2, text = stringResource(R.string.rule_two)) { BounceDiagram() }
            Spacer(modifier = Modifier.height(10.dp))
            RuleRow(step = 3, text = stringResource(R.string.rule_three)) { RibDiagram() }
            Spacer(modifier = Modifier.height(10.dp))
            RuleRow(step = 4, text = stringResource(R.string.rule_four)) { OrderDiagram() }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.rules_footer),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RuleRow(step: Int, text: String, diagram: @Composable () -> Unit) {
    GlassPanel(modifier = Modifier.fillMaxWidth(), innerPadding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(Brass, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.rule_step, step),
                    style = MaterialTheme.typography.labelSmall,
                    color = OnBrass
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(64.dp, 46.dp),
                contentAlignment = Alignment.Center
            ) {
                diagram()
            }
        }
    }
}

@Composable
private fun AimDiagram() {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                color = Brass.copy(alpha = 0.8f),
                start = Offset(size.width * 0.78f, size.height * 0.8f),
                end = Offset(size.width * 0.2f, size.height * 0.2f),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(2.5.dp.toPx(), 5.dp.toPx())
                )
            )
        }
        Image(
            painter = painterResource(R.drawable.sprite_1),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(20.dp)
        )
    }
}

@Composable
private fun BounceDiagram() {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val hit = Offset(size.width * 0.5f, size.height * 0.3f)
            drawLine(
                color = Brass.copy(alpha = 0.75f),
                start = Offset(size.width * 0.12f, size.height * 0.85f),
                end = hit,
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = PatinaTeal.copy(alpha = 0.75f),
                start = hit,
                end = Offset(size.width * 0.92f, size.height * 0.78f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = PatinaTeal,
                radius = 6.dp.toPx(),
                center = hit,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun RibDiagram() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .rotate(-14f)
            .clip(RoundedCornerShape(4.dp))
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_3),
            contentDescription = stringResource(R.string.cd_bumper),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(BrassPolished.copy(alpha = 0.5f))
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Brass.copy(alpha = 0.35f))
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(BrassPatina.copy(alpha = 0.6f))
            )
        }
    }
}

@Composable
private fun OrderDiagram() {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_2),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = stringResource(R.string.plate_number, index + 1),
                    style = MaterialTheme.typography.labelSmall,
                    color = OnBrass
                )
            }
        }
    }
}
