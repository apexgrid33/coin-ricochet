package com.vurmiri2.zukput.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vurmiri2.zukput.core.theme.NumericStyle
import com.vurmiri2.zukput.core.theme.SurfaceRaised
import com.vurmiri2.zukput.core.theme.TextTertiary

data class StatSpec(
    val value: String,
    val label: String,
    val accent: Color,
    val isEmpty: Boolean,
    val painter: Painter? = null,
    val painterDescription: String? = null
)

@Composable
fun StatCard(spec: StatSpec, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(76.dp)
            .background(SurfaceRaised.copy(alpha = 0.88f), RoundedCornerShape(14.dp))
            .border(1.dp, spec.accent.copy(alpha = 0.34f), RoundedCornerShape(14.dp))
    ) {
        Box(
            modifier = Modifier
                .padding(start = 10.dp, top = 10.dp)
                .size(8.dp)
                .background(spec.accent, CircleShape)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (spec.painter != null) {
                    Image(
                        painter = spec.painter,
                        contentDescription = spec.painterDescription,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = spec.value,
                    style = NumericStyle,
                    color = spec.accent
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = spec.label,
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StatRow(specs: List<StatSpec>, modifier: Modifier = Modifier) {
    val visible = specs.filterNot { it.isEmpty }
    if (visible.size < 2) return
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        visible.forEach { spec ->
            StatCard(spec = spec, modifier = Modifier.weight(1f))
        }
    }
}
