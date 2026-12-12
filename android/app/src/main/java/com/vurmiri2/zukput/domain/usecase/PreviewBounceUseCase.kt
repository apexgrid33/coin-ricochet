package com.vurmiri2.zukput.domain.usecase

import com.vurmiri2.zukput.core.config.GameConfig
import com.vurmiri2.zukput.domain.model.Aim
import com.vurmiri2.zukput.domain.model.BoardLayout
import com.vurmiri2.zukput.domain.model.SpinBias
import com.vurmiri2.zukput.domain.model.Vec2

data class AimPreview(
    val path: List<Vec2>,
    val contacts: List<Vec2>
)

class PreviewBounceUseCase(private val simulate: SimulateShotUseCase) {

    operator fun invoke(
        layout: BoardLayout,
        aim: Aim,
        spin: SpinBias,
        contactsWanted: Int
    ): AimPreview {
        var state = simulate.initialState(layout, aim)
        val path = mutableListOf(state.position)
        val contacts = mutableListOf<Vec2>()
        var tail = 0
        while (state.steps < GameConfig.MAX_STEPS && !state.finished) {
            state = simulate.step(state, layout, spin)
            path.add(state.position)
            val hit = state.contact
            if (hit != null && contacts.size < contactsWanted) {
                contacts.add(hit.point)
            }
            if (contacts.size >= contactsWanted) {
                tail++
                if (tail >= GameConfig.PREVIEW_TAIL_STEPS) break
            }
        }
        return AimPreview(path, contacts)
    }
}
