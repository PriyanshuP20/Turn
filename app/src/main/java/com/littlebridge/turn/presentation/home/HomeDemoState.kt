package com.littlebridge.turn.presentation.home

import com.littlebridge.turn.R
import com.littlebridge.turn.domain.engine.GameEngine
import com.littlebridge.turn.domain.engine.PhysicsEngine
import com.littlebridge.turn.domain.model.GameState

/** Explicit beats of the self-solving home preview. */
internal enum class HomeDemoPhase { PLAYING, SETTLING, SOLVED, RESET }

/** One frame of the preview: the real game state, the current beat and Learn tip. */
internal data class HomeDemoState(
    val game: GameState,
    val phase: HomeDemoPhase,
    val tipIndex: Int,
)

/** Self-contained Learn content — never the in-game hint system. */
internal val HOME_LEARN_TIPS: List<Int> =
    listOf(
        R.string.home_learn_gravity,
        R.string.home_learn_rotation,
        R.string.home_learn_target,
    )

/**
 * Advances the showcase by one beat. PLAYING applies a real clockwise turn and
 * settles it with the real engine; a real target match enters SETTLING so the
 * renderer can finish rotating and animating the ball. Only then does SOLVED
 * appear, holding for [SOLVED_HOLD_MS] before RESET restores the opening frame.
 */
internal fun nextDemoState(
    current: HomeDemoState,
    physics: PhysicsEngine,
    initial: GameState,
): HomeDemoState =
    when (current.phase) {
        HomeDemoPhase.PLAYING -> {
            val settled =
                physics.settle(
                    current.game.copy(rotation = current.game.rotation.rotateClockwise()),
                )
            current.copy(
                game = settled,
                phase =
                    if (GameEngine(physics).isSolved(settled)) {
                        HomeDemoPhase.SETTLING
                    } else {
                        HomeDemoPhase.PLAYING
                    },
            )
        }

        // The caller waits out the visual reveal delay before advancing this
        // beat — the caption must never lead the ball on screen.
        HomeDemoPhase.SETTLING -> {
            current.copy(phase = HomeDemoPhase.SOLVED)
        }

        HomeDemoPhase.SOLVED -> {
            current.copy(game = initial, phase = HomeDemoPhase.RESET)
        }

        HomeDemoPhase.RESET -> {
            current.copy(game = initial, phase = HomeDemoPhase.PLAYING)
        }
    }

/**
 * Reduced-motion users get one static frame: the same real board advanced to
 * its solved position with the same real physics, with no loop running.
 */
internal fun staticSolvedDemo(
    initial: GameState,
    physics: PhysicsEngine,
): HomeDemoState {
    val engine = GameEngine(physics)
    var game = initial
    var remainingTurns = 4
    while (remainingTurns > 0) {
        if (engine.isSolved(game)) break
        remainingTurns--
        game = physics.settle(game.copy(rotation = game.rotation.rotateClockwise()))
    }
    return HomeDemoState(
        game = game,
        phase = if (engine.isSolved(game)) HomeDemoPhase.SOLVED else HomeDemoPhase.PLAYING,
        tipIndex = 0,
    )
}
