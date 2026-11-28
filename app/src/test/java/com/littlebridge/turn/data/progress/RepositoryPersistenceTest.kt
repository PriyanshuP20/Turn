package com.littlebridge.turn.data.progress

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.data.daily.DailyRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Repository persistence coverage (audit P1-15): verifies that the real
 * DataStore-backed repositories actually round-trip values across a new
 * repository instance, not just that their in-memory flows update.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class RepositoryPersistenceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun settingsSurviveANewRepositoryInstance() =
        runTest {
            val repo = SettingsRepository(context)
            repo.setSoundEnabled(false)
            repo.setHapticsEnabled(false)
            repo.setTheme("aurora")
            repo.setLeftHanded(true)
            repo.markElementsSeen(setOf("PORTAL", "WIND"))

            val fresh = SettingsRepository(context)
            assertFalse(fresh.soundEnabled.first())
            assertFalse(fresh.hapticsEnabled.first())
            assertEquals("aurora", fresh.theme.first())
            assertTrue(fresh.leftHanded.first())
            assertEquals(setOf("PORTAL", "WIND"), fresh.seenElements.first())
        }

    @Test
    fun lifetimeStatsAccumulateAndReset() =
        runTest {
            val repo = StatsRepository(context)
            repo.reset()
            repo.recordRotation(clockwise = true)
            repo.recordRotation(clockwise = true)
            repo.recordRotation(clockwise = false)

            val fresh = StatsRepository(context)
            assertEquals(3, fresh.totalTurns.first())
            assertEquals(2, fresh.clockwiseCount.first())
            assertEquals(1, fresh.counterClockwiseCount.first())

            fresh.reset()
            assertEquals(0, StatsRepository(context).totalTurns.first())
        }

    @Test
    fun dailyResultsKeepBestMovesAndStars() =
        runTest {
            val repo = DailyRepository(context)
            val day = 20_260_000L
            repo.recordResult(day, moves = 12, stars = 2)
            repo.recordResult(day, moves = 9, stars = 1)

            val restored = DailyRepository(context).getResult(day).first()
            assertTrue(restored.completed)
            assertEquals(9, restored.bestMoves)
            assertEquals(2, restored.stars)
            // Ending on the following (unplayed) day still counts the run
            // ending today; only one consecutive day has been recorded.
            assertEquals(1, DailyRepository(context).streakEndingAt(day + 1).first())
        }

    @Test
    fun progressLevelResultReplayAndCoinsSurviveRestart() =
        runTest {
            val repo = ProgressRepository(context)
            repo.saveLevelResult("level_042", moves = 7, stars = 3)
            repo.saveLevelResult("level_042", moves = 5, stars = 2)
            repo.saveReplay("level_042", "CWCW")
            repo.addCoinsCollected(11)

            val fresh = ProgressRepository(context)
            val progress = fresh.getLevelProgress("level_042").first()
            assertTrue(progress.completed)
            assertEquals(5, progress.bestMoves)
            assertEquals(3, progress.stars)
            assertEquals("CWCW", fresh.getReplay("level_042").first())
            assertEquals(11, fresh.totalCoinsCollected.first())
        }
}
