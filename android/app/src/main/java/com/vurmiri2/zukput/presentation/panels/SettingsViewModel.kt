package com.vurmiri2.zukput.presentation.panels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vurmiri2.zukput.domain.model.AppSettings
import com.vurmiri2.zukput.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(
        slowReplay = false,
        shotTrails = true,
        padOnLeft = false
    )
)

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { current ->
                _state.value = SettingsUiState(current)
            }
        }
    }

    fun setSlowReplay(slow: Boolean) = settingsRepository.setSlowReplay(slow)

    fun setShotTrails(enabled: Boolean) = settingsRepository.setShotTrails(enabled)

    fun setPadOnLeft(left: Boolean) = settingsRepository.setPadOnLeft(left)
}
