package com.littlebridge.turn.data.progress

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.domain.model.Position
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Task 9: lifetime coins are credited once per (levelId, coinPosition).
 * Replaying a level — including its doubled reward — must not farm coins.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ProgressRepositoryCoinLedgerTest {
    private lateinit var repo: ProgressRepository
    private val coins = setOf(Position(3, 2), Position(2, 3))

    @Before
    fun setup() {
        repo = ProgressRepository(ApplicationProvider.getApplicationContext<Context>())
    }

    @After
    fun teardown() =
        runTest {
            repo.resetProgress()
        }

    @Test
    fun replayDoesNotRecreditCoins() =
        runTest {
            repo.seedCoinLedger()

            assertEquals(2, repo.creditCoins("level_001", coins))
            assertEquals(2, repo.totalCoinsCollected.first())

            // Completing and replaying the same level credits nothing new.
            repo.saveLevelResult("level_001", 5, 3)
            assertEquals(0, repo.creditCoins("level_001", coins))
            assertEquals(2, repo.totalCoinsCollected.first())

            // The rewarded double is also once-per-position, never farmable.
            assertEquals(2, repo.creditCoins("level_001", coins, bonus = true))
            assertEquals(0, repo.creditCoins("level_001", coins, bonus = true))
            assertEquals(4, repo.totalCoinsCollected.first())
        }

    @Test
    fun legacyCompletedLevelsAreSeededWithoutRecrediting() =
        runTest {
            // An existing player's lifetime coins and completed levels predate
            // the ledger: neither may be lost, and replay must not re-credit.
            repo.addCoinsCollected(7)
            repo.saveLevelResult("level_002", 4, 2)
            repo.seedCoinLedger()

            assertEquals(0, repo.creditCoins("level_002", coins))
            assertEquals(7, repo.totalCoinsCollected.first())

            // Levels not completed at migration time remain eligible.
            assertEquals(2, repo.creditCoins("level_003", coins))
            assertEquals(9, repo.totalCoinsCollected.first())
        }

    @Test
    fun partialReplayOnlyCreditsNewCoinPositions() =
        runTest {
            repo.seedCoinLedger()
            assertEquals(1, repo.creditCoins("level_004", setOf(Position(1, 1))))
            assertEquals(1, repo.creditCoins("level_004", setOf(Position(1, 1), Position(2, 2))))
            assertEquals(2, repo.totalCoinsCollected.first())
        }
}
