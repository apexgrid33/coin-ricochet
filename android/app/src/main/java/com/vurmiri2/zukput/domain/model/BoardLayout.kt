package com.vurmiri2.zukput.domain.model

enum class PlateState { Next, Pending, Cleared, Locked }

enum class RibFace { Polished, Flat, Patina }

enum class SpinBias { Left, None, Right }

data class Plate(val index: Int, val centre: Vec2)

data class Bumper(val centre: Vec2, val angleDegrees: Float, val length: Float, val thickness: Float)

data class Aim(val angleRadians: Float, val power: Float)

data class BoardLayout(
    val index: Int,
    val par: Int,
    val launchSpot: Vec2,
    val defaultAim: Aim,
    val solutionAim: Aim,
    val plates: List<Plate>,
    val bumpers: List<Bumper>,
    val robustness: Int
)

data class Contact(val point: Vec2, val face: RibFace?)

data class RoundSummary(
    val boardIndex: Int,
    val par: Int,
    val ricochets: Int,
    val cleared: Boolean,
    val stars: Int,
    val cleanStrike: Boolean,
    val bestRicochets: Int,
    val hasNextBoard: Boolean
)

data class PlayerProgress(
    val unlockedBoards: Int,
    val starsByBoard: Map<Int, Int>,
    val bestRicochetsByBoard: Map<Int, Int>,
    val cleanBadges: Set<Int>
) {
    val totalStars: Int get() = starsByBoard.values.sum()
    val clearedBoards: Int get() = starsByBoard.count { it.value > 0 }
    val badgeCount: Int get() = cleanBadges.size
}

data class AppSettings(
    val slowReplay: Boolean,
    val shotTrails: Boolean,
    val padOnLeft: Boolean
)
