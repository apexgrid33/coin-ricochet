package com.vurmiri2.zukput.presentation.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vurmiri2.zukput.R
import com.vurmiri2.zukput.core.di.AppViewModelFactory
import com.vurmiri2.zukput.core.theme.Brass
import com.vurmiri2.zukput.core.theme.BrassPolished
import com.vurmiri2.zukput.core.theme.PatinaTeal
import com.vurmiri2.zukput.core.theme.TextSecondary
import com.vurmiri2.zukput.core.ui.BrassChip
import com.vurmiri2.zukput.core.ui.GlassPanel
import com.vurmiri2.zukput.core.ui.SectionHeader
import com.vurmiri2.zukput.core.ui.TableBackdrop

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelFactory)
    val state by settingsViewModel.state.collectAsStateWithLifecycle()
    val selectedLabel = stringResource(R.string.state_selected)
    val unselectedLabel = stringResource(R.string.state_unselected)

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
                title = stringResource(R.string.settings_title),
                subtitle = stringResource(R.string.settings_subtitle),
                onMenu = onMenu
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingRow(
                title = stringResource(R.string.setting_speed_title),
                body = stringResource(R.string.setting_speed_body),
                firstLabel = stringResource(R.string.setting_speed_normal),
                secondLabel = stringResource(R.string.setting_speed_slow),
                firstSelected = !state.settings.slowReplay,
                accent = Brass,
                selectedLabel = selectedLabel,
                unselectedLabel = unselectedLabel,
                onFirst = { settingsViewModel.setSlowReplay(false) },
                onSecond = { settingsViewModel.setSlowReplay(true) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingRow(
                title = stringResource(R.string.setting_trails_title),
                body = stringResource(R.string.setting_trails_body),
                firstLabel = stringResource(R.string.setting_on),
                secondLabel = stringResource(R.string.setting_off),
                firstSelected = state.settings.shotTrails,
                accent = PatinaTeal,
                selectedLabel = selectedLabel,
                unselectedLabel = unselectedLabel,
                onFirst = { settingsViewModel.setShotTrails(true) },
                onSecond = { settingsViewModel.setShotTrails(false) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingRow(
                title = stringResource(R.string.setting_pad_title),
                body = stringResource(R.string.setting_pad_body),
                firstLabel = stringResource(R.string.setting_pad_right),
                secondLabel = stringResource(R.string.setting_pad_left),
                firstSelected = !state.settings.padOnLeft,
                accent = BrassPolished,
                selectedLabel = selectedLabel,
                unselectedLabel = unselectedLabel,
                onFirst = { settingsViewModel.setPadOnLeft(false) },
                onSecond = { settingsViewModel.setPadOnLeft(true) }
            )
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    body: String,
    firstLabel: String,
    secondLabel: String,
    firstSelected: Boolean,
    accent: Color,
    selectedLabel: String,
    unselectedLabel: String,
    onFirst: () -> Unit,
    onSecond: () -> Unit
) {
    GlassPanel(modifier = Modifier.fillMaxWidth(), accent = accent, innerPadding = 14.dp) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = BrassPolished
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrassChip(
                label = firstLabel,
                selected = firstSelected,
                onClick = onFirst,
                modifier = Modifier.weight(1f),
                accent = accent,
                state = if (firstSelected) selectedLabel else unselectedLabel
            )
            BrassChip(
                label = secondLabel,
                selected = !firstSelected,
                onClick = onSecond,
                modifier = Modifier.weight(1f),
                accent = accent,
                state = if (firstSelected) unselectedLabel else selectedLabel
            )
        }
    }
}
