package com.vurmiri2.zukput.domain.model

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class Vec2(val x: Float, val y: Float) {

    operator fun plus(other: Vec2): Vec2 = Vec2(x + other.x, y + other.y)

    operator fun minus(other: Vec2): Vec2 = Vec2(x - other.x, y - other.y)

    operator fun times(factor: Float): Vec2 = Vec2(x * factor, y * factor)

    fun dot(other: Vec2): Float = x * other.x + y * other.y

    fun length(): Float = hypot(x, y)

    fun normalized(): Vec2 {
        val len = length()
        return if (len <= 0.0001f) Vec2(0f, -1f) else Vec2(x / len, y / len)
    }

    fun rotated(radians: Float): Vec2 {
        val c = cos(radians)
        val s = sin(radians)
        return Vec2(x * c - y * s, x * s + y * c)
    }

    fun distanceTo(other: Vec2): Float = hypot(x - other.x, y - other.y)
}

fun directionOf(radians: Float): Vec2 = Vec2(cos(radians), sin(radians))
