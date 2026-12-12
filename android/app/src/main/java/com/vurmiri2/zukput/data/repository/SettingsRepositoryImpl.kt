package com.vurmiri2.zukput.data.repository

import com.vurmiri2.zukput.data.local.GamePreferences
import com.vurmiri2.zukput.domain.model.AppSettings
import com.vurmiri2.zukput.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(private val preferences: GamePreferences) : SettingsRepository {

    private val state = MutableStateFlow(preferences.readSettings())

    override val settings: StateFlow<AppSettings> = state.asStateFlow()

    override fun setSlowReplay(slow: Boolean) = persist(state.value.copy(slowReplay = slow))

    override fun setShotTrails(enabled: Boolean) = persist(state.value.copy(shotTrails = enabled))

    override fun setPadOnLeft(left: Boolean) = persist(state.value.copy(padOnLeft = left))

    private fun persist(updated: AppSettings) {
        state.value = updated
        preferences.writeSettings(updated)
    }
}
