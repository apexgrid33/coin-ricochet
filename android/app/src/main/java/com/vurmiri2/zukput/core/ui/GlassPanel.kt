package com.vurmiri2.zukput.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.core.theme.SurfaceRaised

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    accent: Color = Brass,
    corner: Dp = 16.dp,
    innerPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(corner),
        color = SurfaceRaised.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.2f)),
        shadowElevation = 8.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(innerPadding),
            content = content
        )
    }
}
