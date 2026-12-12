package com.vurmiri2.zukput.domain.repository

import com.vurmiri2.zukput.domain.model.AppSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {

    val settings: StateFlow<AppSettings>

    fun setSlowReplay(slow: Boolean)

    fun setShotTrails(enabled: Boolean)

    fun setPadOnLeft(left: Boolean)
}
