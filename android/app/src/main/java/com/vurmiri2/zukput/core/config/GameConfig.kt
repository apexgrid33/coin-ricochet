package com.vurmiri2.zukput.core.config

object GameConfig {

    const val LOADER_DURATION_MS = 8000L

    const val FIELD_WIDTH = 100f
    const val FIELD_HEIGHT = 130f

    const val COIN_RADIUS = 3.4f
    const val PLATE_RADIUS = 7f
    const val BUMPER_LENGTH = 26f
    const val BUMPER_THICKNESS = 4f

    const val STEP_SECONDS = 0.016f
    const val FRAME_MS_NORMAL = 16L
    const val FRAME_MS_SLOW = 29L
    const val MAX_STEPS = 162
    const val SETTLE_DELAY_MS = 400L

    const val SPEED_DECAY = 0.982f
    const val REST_SPEED = 5f
    const val WALL_RESTITUTION = 0.86f

    const val BASE_SPEED = 45f
    const val POWER_SPEED = 120f
    const val MAX_DRAG_DP = 60f

    const val FACE_A_RESTITUTION = 1.05f
    const val FACE_B_RESTITUTION = 0.92f
    const val FACE_C_RESTITUTION = 0.78f
    const val FACE_A_DEFLECTION = -12f
    const val FACE_B_DEFLECTION = 0f
    const val FACE_C_DEFLECTION = 12f
    const val SPIN_DEFLECTION = 8f

    const val CHALK_PER_BOARD = 3
    const val BOARD_COUNT = 12
    const val PLATE_COUNT = 3
    const val SPARK_LIFETIME_STEPS = 18
    const val PREVIEW_TAIL_STEPS = 26
}
