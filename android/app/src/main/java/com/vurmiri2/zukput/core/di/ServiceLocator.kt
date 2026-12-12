package com.vurmiri2.zukput.core.di

import android.content.Context
import com.vurmiri2.zukput.data.local.GamePreferences
import com.vurmiri2.zukput.data.repository.ProgressRepositoryImpl
import com.vurmiri2.zukput.data.repository.SettingsRepositoryImpl
import com.vurmiri2.zukput.data.sample.SampleData
import com.vurmiri2.zukput.domain.repository.ProgressRepository
import com.vurmiri2.zukput.domain.repository.SettingsRepository
import com.vurmiri2.zukput.domain.usecase.GenerateBoardUseCase
import com.vurmiri2.zukput.domain.usecase.PreviewBounceUseCase
import com.vurmiri2.zukput.domain.usecase.ScoreShotUseCase
import com.vurmiri2.zukput.domain.usecase.SimulateShotUseCase
import com.vurmiri2.zukput.domain.usecase.VerifyBoardSolvableUseCase

object ServiceLocator {

    private var appContext: Context? = null
    private var preferences: GamePreferences? = null
    private var progress: ProgressRepository? = null
    private var settings: SettingsRepository? = null

    val simulateShot: SimulateShotUseCase by lazy { SimulateShotUseCase() }
    val previewBounce: PreviewBounceUseCase by lazy { PreviewBounceUseCase(simulateShot) }
    val verifyBoard: VerifyBoardSolvableUseCase by lazy { VerifyBoardSolvableUseCase(simulateShot) }
    val scoreShot: ScoreShotUseCase by lazy { ScoreShotUseCase() }
    val generateBoard: GenerateBoardUseCase by lazy {
        GenerateBoardUseCase(
            simulateShot,
            verifyBoard,
            SampleData.FALLBACK_BOARD,
            SampleData.BOARD_PARS
        )
    }

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    val progressRepository: ProgressRepository
        get() = progress ?: ProgressRepositoryImpl(requirePreferences()).also { progress = it }

    val settingsRepository: SettingsRepository
        get() = settings ?: SettingsRepositoryImpl(requirePreferences()).also { settings = it }

    private fun requirePreferences(): GamePreferences {
        val existing = preferences
        if (existing != null) return existing
        val context = appContext ?: throw IllegalStateException(NOT_READY)
        val created = GamePreferences(context)
        preferences = created
        return created
    }

    private const val NOT_READY = "ServiceLocator.init was not called"
}
