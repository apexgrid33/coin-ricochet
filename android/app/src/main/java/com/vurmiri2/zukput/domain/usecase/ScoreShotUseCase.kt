package com.vurmiri2.zukput.domain.usecase

class ScoreShotUseCase {

    operator fun invoke(ricochets: Int, par: Int, cleared: Boolean): Int = when {
        !cleared -> 0
        ricochets <= par - 2 -> 3
        ricochets <= par -> 2
        else -> 1
    }

    fun cleanStrike(cleared: Boolean, chalkUsed: Int): Boolean = cleared && chalkUsed == 0
}
