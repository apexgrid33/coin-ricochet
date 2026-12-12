package com.vurmiri2.zukput.data.local

import android.content.Context
import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.model.AppSettings
import com.vurmiri2.zukput.domain.model.PlayerProgress

class GamePreferences(context: Context) {

    private val prefs = context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun readProgress(): PlayerProgress {
        val stars = mutableMapOf<Int, Int>()
        val best = mutableMapOf<Int, Int>()
        val badges = mutableSetOf<Int>()
        for (board in 0 until GameConfig.BOARD_COUNT) {
            val starValue = prefs.getInt(KEY_STARS + board, 0)
            if (starValue > 0) stars[board] = starValue
            val bestValue = prefs.getInt(KEY_BEST + board, -1)
            if (bestValue >= 0) best[board] = bestValue
            if (prefs.getBoolean(KEY_BADGE + board, false)) badges.add(board)
        }
        return PlayerProgress(
            unlockedBoards = prefs.getInt(KEY_UNLOCKED, 1).coerceIn(1, GameConfig.BOARD_COUNT),
            starsByBoard = stars,
            bestRicochetsByBoard = best,
            cleanBadges = badges
        )
    }

    fun writeRound(
        boardIndex: Int,
        unlockedBoards: Int,
        stars: Int,
        bestRicochets: Int,
        cleanStrike: Boolean
    ) {
        val editor = prefs.edit()
        editor.putInt(KEY_UNLOCKED, unlockedBoards)
        if (stars > 0) editor.putInt(KEY_STARS + boardIndex, stars)
        if (bestRicochets >= 0) editor.putInt(KEY_BEST + boardIndex, bestRicochets)
        if (cleanStrike) editor.putBoolean(KEY_BADGE + boardIndex, true)
        editor.apply()
    }

    fun readSettings(): AppSettings = AppSettings(
        slowReplay = prefs.getBoolean(KEY_SLOW, false),
        shotTrails = prefs.getBoolean(KEY_TRAILS, true),
        padOnLeft = prefs.getBoolean(KEY_PAD_LEFT, false)
    )

    fun writeSettings(settings: AppSettings) {
        prefs.edit()
            .putBoolean(KEY_SLOW, settings.slowReplay)
            .putBoolean(KEY_TRAILS, settings.shotTrails)
            .putBoolean(KEY_PAD_LEFT, settings.padOnLeft)
            .apply()
    }

    private companion object {
        const val STORE = "coin_ricochet_store"
        const val KEY_UNLOCKED = "unlocked_boards"
        const val KEY_STARS = "stars_board_"
        const val KEY_BEST = "best_ricochets_board_"
        const val KEY_BADGE = "clean_badge_board_"
        const val KEY_SLOW = "replay_slow"
        const val KEY_TRAILS = "shot_trails"
        const val KEY_PAD_LEFT = "pad_on_left"
    }
}
