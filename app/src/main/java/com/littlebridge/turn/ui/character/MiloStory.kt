package com.littlebridge.turn.ui.character

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.littlebridge.turn.R

/**
 * Milo agency + story beats (doc #15).
 *
 * Milo is no longer cosmetic-only.  At key moments — level start, win,
 * stuck, first rotation — Milo offers a one-line narrative beat that
 * ties the mechanic to the world.  Beats are keyed by chapter and moment
 * so they don't repeat within a session.
 *
 * Copy lives in `strings_journey.xml`: [beatRes] stays pure and unit-testable
 * (like StatsMath), while [beat] resolves the resource for the current locale.
 */
object MiloStory {
    enum class Moment { START, FIRST_TURN, WIN, STUCK, PERFECT, FAILED }

    private val startBeatIds =
        intArrayOf(
            R.string.journey_milo_start_chapter_0,
            R.string.journey_milo_start_chapter_1,
            R.string.journey_milo_start_chapter_2,
            R.string.journey_milo_start_chapter_3,
            R.string.journey_milo_start_chapter_4,
            R.string.journey_milo_start_chapter_5,
            R.string.journey_milo_start_chapter_6,
            R.string.journey_milo_start_chapter_7,
            R.string.journey_milo_start_chapter_8,
            R.string.journey_milo_start_chapter_9,
            R.string.journey_milo_start_chapter_10,
        )

    /** Small dispatcher: each moment's selection logic lives in its own pure helper. */
    @StringRes
    fun beatRes(
        chapterIndex: Int,
        moment: Moment,
    ): Int =
        when (moment) {
            Moment.START -> startBeatRes(chapterIndex)
            Moment.FIRST_TURN -> firstTurnBeatRes(chapterIndex)
            Moment.WIN -> winBeatRes(chapterIndex)
            Moment.PERFECT -> R.string.journey_milo_perfect
            Moment.STUCK -> R.string.journey_milo_stuck
            Moment.FAILED -> R.string.journey_milo_failed
        }

    @StringRes
    private fun startBeatRes(chapterIndex: Int): Int = startBeatIds.getOrNull(chapterIndex) ?: R.string.journey_milo_start_default

    @StringRes
    private fun firstTurnBeatRes(chapterIndex: Int): Int =
        if (chapterIndex == 0) R.string.journey_milo_first_turn_chapter_0 else R.string.journey_milo_first_turn_default

    @StringRes
    private fun winBeatRes(chapterIndex: Int): Int =
        if (chapterIndex == 0) R.string.journey_milo_win_chapter_0 else R.string.journey_milo_win_default

    /** Localized story beat for the current composition's locale. */
    @Composable
    fun beat(
        chapterIndex: Int,
        moment: Moment,
    ): String = stringResource(beatRes(chapterIndex, moment))
}
