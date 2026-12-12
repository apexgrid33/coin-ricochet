package com.vurmiri2.zukput.domain.usecase

import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.model.Aim
import com.vurmiri2.zukput.domain.model.BoardLayout
import com.vurmiri2.zukput.domain.model.Bumper
import com.vurmiri2.zukput.domain.model.Contact
import com.vurmiri2.zukput.domain.model.PlateState
import com.vurmiri2.zukput.domain.model.RibFace
import com.vurmiri2.zukput.domain.model.ShotState
import com.vurmiri2.zukput.domain.model.SpinBias
import com.vurmiri2.zukput.domain.model.Vec2
import com.vurmiri2.zukput.domain.model.directionOf
import kotlin.math.max
import kotlin.math.min

class SimulateShotUseCase {

    fun initialState(layout: BoardLayout, aim: Aim): ShotState {
        val speed = GameConfig.BASE_SPEED + aim.power.coerceIn(0f, 1f) * GameConfig.POWER_SPEED
        return ShotState(
            position = layout.launchSpot,
            velocity = directionOf(aim.angleRadians) * speed,
            plateStates = startingPlateStates(layout)
        )
    }

    fun startingPlateStates(layout: BoardLayout): List<PlateState> =
        layout.plates.map { if (it.index == 0) PlateState.Next else PlateState.Pending }

    fun step(state: ShotState, layout: BoardLayout, spin: SpinBias): ShotState {
        if (state.finished) return state

        var position = state.position + state.velocity * GameConfig.STEP_SECONDS
        var velocity = state.velocity
        var ricochets = state.ricochets
        var contact: Contact? = null
        var lastBumper = state.lastBumper
        var cooldown = max(0, state.cooldown - 1)

        val radius = GameConfig.COIN_RADIUS
        if (position.x < radius) {
            position = Vec2(radius, position.y)
            velocity = Vec2(-velocity.x * GameConfig.WALL_RESTITUTION, velocity.y)
            ricochets++
            contact = Contact(position, null)
        } else if (position.x > GameConfig.FIELD_WIDTH - radius) {
            position = Vec2(GameConfig.FIELD_WIDTH - radius, position.y)
            velocity = Vec2(-velocity.x * GameConfig.WALL_RESTITUTION, velocity.y)
            ricochets++
            contact = Contact(position, null)
        }
        if (position.y < radius) {
            position = Vec2(position.x, radius)
            velocity = Vec2(velocity.x, -velocity.y * GameConfig.WALL_RESTITUTION)
            ricochets++
            contact = Contact(position, null)
        } else if (position.y > GameConfig.FIELD_HEIGHT - radius) {
            position = Vec2(position.x, GameConfig.FIELD_HEIGHT - radius)
            velocity = Vec2(velocity.x, -velocity.y * GameConfig.WALL_RESTITUTION)
            ricochets++
            contact = Contact(position, null)
        }

        layout.bumpers.forEachIndexed { index, bumper ->
            if (contact?.face != null) return@forEachIndexed
            if (cooldown > 0 && index == lastBumper) return@forEachIndexed
            val hit = resolveBumper(position, velocity, bumper, spin)
            if (hit != null) {
                position = hit.position
                velocity = hit.velocity
                ricochets++
                lastBumper = index
                cooldown = 3
                contact = Contact(hit.contactPoint, hit.face)
            }
        }

        val plateStates = state.plateStates.toMutableList()
        var targetIndex = state.targetIndex
        layout.plates.forEach { plate ->
            val current = plateStates.getOrNull(plate.index) ?: return@forEach
            if (current == PlateState.Cleared || current == PlateState.Locked) return@forEach
            if (position.distanceTo(plate.centre) < GameConfig.PLATE_RADIUS) {
                if (plate.index == targetIndex) {
                    plateStates[plate.index] = PlateState.Cleared
                    targetIndex++
                    if (targetIndex < plateStates.size) {
                        plateStates[targetIndex] = PlateState.Next
                    }
                } else {
                    plateStates[plate.index] = PlateState.Locked
                }
            }
        }

        velocity = velocity * GameConfig.SPEED_DECAY
        val steps = state.steps + 1
        val cleared = targetIndex >= GameConfig.PLATE_COUNT
        val settled = !cleared &&
            (velocity.length() < GameConfig.REST_SPEED || steps >= GameConfig.MAX_STEPS)

        return state.copy(
            position = position,
            velocity = velocity,
            travelled = state.travelled + state.velocity.length() * GameConfig.STEP_SECONDS,
            ricochets = ricochets,
            steps = steps,
            targetIndex = targetIndex,
            plateStates = plateStates,
            lastBumper = lastBumper,
            cooldown = cooldown,
            contact = contact,
            settled = settled,
            cleared = cleared
        )
    }

    private data class BumperHit(
        val position: Vec2,
        val velocity: Vec2,
        val contactPoint: Vec2,
        val face: RibFace
    )

    private fun resolveBumper(
        position: Vec2,
        velocity: Vec2,
        bumper: Bumper,
        spin: SpinBias
    ): BumperHit? {
        val axis = directionOf(Math.toRadians(bumper.angleDegrees.toDouble()).toFloat())
        val half = bumper.length / 2f
        val start = bumper.centre - axis * half
        val toPoint = position - start
        val projection = toPoint.dot(axis)
        val clamped = min(max(projection, 0f), bumper.length)
        val closest = start + axis * clamped
        val gap = position.distanceTo(closest)
        val contactDistance = GameConfig.COIN_RADIUS + bumper.thickness / 2f
        if (gap >= contactDistance) return null

        val normal = if (gap < 0.0001f) {
            Vec2(-axis.y, axis.x)
        } else {
            (position - closest).normalized()
        }
        val incoming = velocity.dot(normal)
        val t = (clamped / bumper.length).coerceIn(0f, 1f)
        val face = when {
            t < 0.33f -> RibFace.Polished
            t < 0.66f -> RibFace.Flat
            else -> RibFace.Patina
        }
        val restitution = when (face) {
            RibFace.Polished -> GameConfig.FACE_A_RESTITUTION
            RibFace.Flat -> GameConfig.FACE_B_RESTITUTION
            RibFace.Patina -> GameConfig.FACE_C_RESTITUTION
        }
        val faceOffset = when (face) {
            RibFace.Polished -> GameConfig.FACE_A_DEFLECTION
            RibFace.Flat -> GameConfig.FACE_B_DEFLECTION
            RibFace.Patina -> GameConfig.FACE_C_DEFLECTION
        }
        val spinOffset = when (spin) {
            SpinBias.Left -> -GameConfig.SPIN_DEFLECTION
            SpinBias.None -> 0f
            SpinBias.Right -> GameConfig.SPIN_DEFLECTION
        }
        val reflected = if (incoming < 0f) velocity - normal * (2f * incoming) else velocity
        val deflected = reflected.rotated(
            Math.toRadians((faceOffset + spinOffset).toDouble()).toFloat()
        ) * restitution
        val pushed = closest + normal * (contactDistance + 0.15f)
        return BumperHit(pushed, deflected, closest, face)
    }
}
