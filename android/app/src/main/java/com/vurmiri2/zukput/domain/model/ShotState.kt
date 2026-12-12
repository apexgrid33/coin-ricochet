package com.vurmiri2.zukput.domain.model

data class ShotState(
    val position: Vec2,
    val velocity: Vec2,
    val travelled: Float = 0f,
    val ricochets: Int = 0,
    val steps: Int = 0,
    val targetIndex: Int = 0,
    val plateStates: List<PlateState> = emptyList(),
    val lastBumper: Int = -1,
    val cooldown: Int = 0,
    val contact: Contact? = null,
    val settled: Boolean = false,
    val cleared: Boolean = false
) {
    val finished: Boolean get() = settled || cleared
}
