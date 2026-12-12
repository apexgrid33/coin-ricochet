package com.vurmiri2.zukput.presentation.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vurmiri2.zukput.R
import com.vurmiri2.zukput.core.di.AppViewModelFactory
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.core.theme.BrassPolished
import com.vurmiri2.zukput.core.theme.SurfaceRaised
import com.vurmiri2.zukput.core.theme.TextTertiary
import com.vurmiri2.zukput.core.ui.SectionHeader
import com.vurmiri2.zukput.core.ui.StarRow
import com.vurmiri2.zukput.core.ui.TableBackdrop

@Composable
fun BoardsPanel(onPlayBoard: (Int) -> Unit, onMenu: () -> Unit) {
    val boardsViewModel: BoardsViewModel = viewModel(factory = AppViewModelFactory)
    val state by boardsViewModel.state.collectAsStateWithLifecycle()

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
                title = stringResource(R.string.boards_title),
                subtitle = stringResource(
                    R.string.boards_subtitle,
                    state.totalStars,
                    state.maxStars
                ),
                onMenu = onMenu
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.tiles) { tile ->
                    BoardTileCard(tile = tile, onPlayBoard = onPlayBoard)
                }
            }
        }
    }
}

@Composable
private fun BoardTileCard(tile: BoardTile, onPlayBoard: (Int) -> Unit) {
    val lockedLabel = stringResource(R.string.board_locked)
    Surface(
        onClick = { onPlayBoard(tile.index) },
        enabled = tile.unlocked,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceRaised.copy(alpha = 0.88f),
        border = BorderStroke(
            1.dp,
            if (tile.unlocked) Brass.copy(alpha = 0.34f) else Brass.copy(alpha = 0.12f)
        ),
        modifier = Modifier
            .height(110.dp)
            .fillMaxWidth()
            .alpha(if (tile.unlocked) 1f else 0.42f)
            .semantics { if (!tile.unlocked) stateDescription = lockedLabel }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.value_plain, tile.index + 1),
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrassPolished
                )
                if (tile.cleanBadge) {
                    Image(
                        painter = painterResource(R.drawable.sprite_4),
                        contentDescription = stringResource(R.string.cd_badge),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (tile.unlocked) {
                StarRow(earned = tile.stars, starSize = 13.dp, spacing = 4.dp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.board_par, tile.par),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            } else {
                Text(
                    text = lockedLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            }
        }
    }
}
