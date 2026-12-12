package com.vurmiri2.zukput.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.core.theme.SurfaceLacquer
import com.vurmiri2.zukput.core.theme.TextPrimary
import com.vurmiri2.zukput.core.theme.TextTertiary

@Composable
fun BrassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Color = Brass,
    state: String? = null
) {
    val shape = RoundedCornerShape(12.dp)
    val border = when {
        !enabled -> BorderStroke(1.dp, accent.copy(alpha = 0.12f))
        selected -> BorderStroke(1.5.dp, accent)
        else -> BorderStroke(1.dp, accent.copy(alpha = 0.26f))
    }
    val fill = when {
        !enabled -> SurfaceLacquer.copy(alpha = 0.4f)
        selected -> accent.copy(alpha = 0.22f)
        else -> SurfaceLacquer.copy(alpha = 0.92f)
    }
    val textColor = when {
        !enabled -> TextTertiary.copy(alpha = 0.5f)
        selected -> accent
        else -> TextPrimary
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = Color.Transparent,
        modifier = modifier
            .height(48.dp)
            .defaultMinSize(minWidth = 48.dp)
            .semantics {
                contentDescription = label
                if (state != null) stateDescription = state
            }
    ) {
        Box(
            modifier = Modifier
                .background(fill, shape)
                .border(border, shape)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor
            )
        }
    }
}
