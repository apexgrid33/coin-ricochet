package com.vurmiri2.zukput.domain.usecase

import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.model.Aim
import com.vurmiri2.zukput.domain.model.BoardLayout
import com.vurmiri2.zukput.domain.model.Bumper
import com.vurmiri2.zukput.domain.model.Plate
import com.vurmiri2.zukput.domain.model.SpinBias
import com.vurmiri2.zukput.domain.model.Vec2
import com.vurmiri2.zukput.domain.model.directionOf
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class GenerateBoardUseCase(
    private val simulate: SimulateShotUseCase,
    private val verify: VerifyBoardSolvableUseCase,
    private val fallback: BoardLayout,
    private val pars: List<Int>
) {

    private val cache = mutableMapOf<Int, BoardLayout>()

    fun parFor(boardIndex: Int): Int = pars.getOrElse(boardIndex) { 5 }

    operator fun invoke(boardIndex: Int): BoardLayout {
        cache[boardIndex]?.let { return it }
        val par = parFor(boardIndex)
        for (attempt in 0 until 20) {
            val seed = (boardIndex * 7919) xor (attempt * 104729)
            val candidate = build(boardIndex, par, Random(seed)) ?: continue
            val robustness = verify(candidate)
            if (robustness >= 3) {
                val accepted = candidate.copy(robustness = robustness)
                cache[boardIndex] = accepted
                return accepted
            }
        }
        val safe = fallback.copy(index = boardIndex, par = par)
        cache[boardIndex] = safe
        return safe
    }

    private fun build(boardIndex: Int, par: Int, rng: Random): BoardLayout? {
        val launch = Vec2(22f + rng.nextFloat() * 56f, 114f)
        val bumpers = placeBumpers(rng, launch)
        if (bumpers.size < 4) return null

        val draft = BoardLayout(
            index = boardIndex,
            par = par,
            launchSpot = launch,
            defaultAim = Aim(0f, 0f),
            solutionAim = Aim(0f, 0f),
            plates = emptyList(),
            bumpers = bumpers,
            robustness = 0
        )

        for (candidate in 0 until 12) {
            val angle = Math.toRadians(-152.0 + rng.nextDouble() * 124.0).toFloat()
            val power = 0.62f + rng.nextFloat() * 0.38f
            val aim = Aim(angle, power)
            val path = tracePath(draft, aim)
            if (path.size < 40) continue
            val lengths = cumulativeLengths(path)
            val total = lengths.last()
            if (total < 95f) continue

            SPACINGS.forEach { fractions ->
                val plates = fractions.mapIndexed { index, fraction ->
                    Plate(index, pointAt(path, lengths, total * fraction))
                }
                if (platesAreLegal(plates, bumpers, launch)) {
                    val layout = draft.copy(plates = plates, solutionAim = aim, defaultAim = aim)
                    val resolved = verify.runShot(layout, aim)
                    if (resolved.cleared && resolved.ricochets in 1..par) {
                        val offset = (if (rng.nextBoolean()) 1f else -1f) * (9f + rng.nextFloat() * 8f)
                        return layout.copy(
                            defaultAim = Aim(
                                angle + Math.toRadians(offset.toDouble()).toFloat(),
                                (power - 0.12f).coerceIn(0.5f, 1f)
                            )
                        )
                    }
                }
            }
        }
        return null
    }

    private fun placeBumpers(rng: Random, launch: Vec2): List<Bumper> {
        val wanted = 4 + rng.nextInt(3)
        val placed = mutableListOf<Bumper>()
        var guard = 0
        while (placed.size < wanted && guard < 240) {
            guard++
            val centre = Vec2(16f + rng.nextFloat() * 68f, 22f + rng.nextFloat() * 74f)
            if (centre.distanceTo(launch) < 24f) continue
            if (placed.any { it.centre.distanceTo(centre) < 24f }) continue
            placed.add(
                Bumper(
                    centre = centre,
                    angleDegrees = rng.nextFloat() * 180f,
                    length = GameConfig.BUMPER_LENGTH,
                    thickness = GameConfig.BUMPER_THICKNESS
                )
            )
        }
        return placed
    }

    private fun tracePath(layout: BoardLayout, aim: Aim): List<Vec2> {
        var state = simulate.initialState(layout, aim)
        val path = mutableListOf(state.position)
        while (!state.finished && state.steps < GameConfig.MAX_STEPS) {
            state = simulate.step(state, layout, SpinBias.None)
            path.add(state.position)
        }
        return path
    }

    private fun cumulativeLengths(path: List<Vec2>): List<Float> {
        val lengths = mutableListOf(0f)
        for (i in 1 until path.size) {
            lengths.add(lengths[i - 1] + path[i].distanceTo(path[i - 1]))
        }
        return lengths
    }

    private fun pointAt(path: List<Vec2>, lengths: List<Float>, target: Float): Vec2 {
        for (i in lengths.indices) {
            if (lengths[i] >= target) return path[i]
        }
        return path.last()
    }

    private fun platesAreLegal(plates: List<Plate>, bumpers: List<Bumper>, launch: Vec2): Boolean {
        plates.forEach { plate ->
            val p = plate.centre
            if (p.x < 10f || p.x > 90f || p.y < 11f || p.y > 119f) return false
            if (p.distanceTo(launch) < 16f) return false
            if (bumpers.any { distanceToBar(p, it) < 8.4f }) return false
        }
        for (i in plates.indices) {
            for (j in i + 1 until plates.size) {
                if (plates[i].centre.distanceTo(plates[j].centre) < 18f) return false
            }
        }
        return true
    }

    private fun distanceToBar(point: Vec2, bumper: Bumper): Float {
        val axis = directionOf(Math.toRadians(bumper.angleDegrees.toDouble()).toFloat())
        val half = bumper.length / 2f
        val start = bumper.centre - axis * half
        val projection = (point - start).dot(axis)
        val clamped = min(max(projection, 0f), bumper.length)
        return point.distanceTo(start + axis * clamped)
    }

    private companion object {
        val SPACINGS = listOf(
            listOf(0.22f, 0.52f, 0.82f),
            listOf(0.18f, 0.46f, 0.74f),
            listOf(0.28f, 0.58f, 0.88f),
            listOf(0.24f, 0.60f, 0.90f)
        )
    }
}
