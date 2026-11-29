package com.littlebridge.turn.data.progress

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.app.Challenge
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.PendingGameSnapshot
import com.littlebridge.turn.app.PersistedGameSnapshot
import com.littlebridge.turn.app.PersistedGameState
import com.littlebridge.turn.app.PersistedObject
import com.littlebridge.turn.app.PersistedPosition
import com.littlebridge.turn.app.RunIdentity
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.GameStatus
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.domain.model.LevelObject
import com.littlebridge.turn.domain.model.LevelRules
import com.littlebridge.turn.domain.model.LevelTarget
import com.littlebridge.turn.domain.model.Position
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Process-death restore tests (task 4.4): verifies the full DataStore
 * save → restore → clear cycle that protects the player's in-progress
 * daily / endless / custom / sandbox game across process kills.
 *
 * Uses Robolectric for a real DataStore-backed Context.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PendingGameStoreProcessDeathTest {
    private lateinit var store: PendingGameStore

    private fun sampleLevel(
        id: String = "daily_2024_01_01",
        rows: Int = 5,
        columns: Int = 4,
    ) = Level(
        id = id,
        version = 1,
        name = "Daily Puzzle",
        rows = rows,
        columns = columns,
        tiles = listOf("....", ".#..", "..B.", ".T..", "...."),
        objects =
            listOf(
                LevelObject(id = "b1", type = "ball", color = "RED", row = 2, column = 2),
                LevelObject(id = "b2", type = "ball", color = "BLUE", row = 4, column = 2),
            ),
        targets =
            listOf(
                LevelTarget(id = "t1", color = "RED", row = 3, column = 1),
            ),
        rules = LevelRules(maxMoves = 5, allowUndo = true, bounce = true),
    )

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        store = PendingGameStore(context)
    }

    @After
    fun teardown() =
        runTest {
            store.clear()
            // Reset the in-memory PendingGame singleton.
            PendingGame.restore(
                PendingGameSnapshot(
                    level = null,
                    challenge = null,
                    endlessDifficulty = 0,
                    seedCode = null,
                    sandbox = false,
                ),
            )
        }

    @Test
    fun `save then restore returns the same level`() =
        runTest {
            val level = sampleLevel()
            val snapshot =
                PendingGameSnapshot(
                    level = level,
                    challenge = Challenge.MIRROR,
                    endlessDifficulty = 3,
                    seedCode = "ABC123",
                    sandbox = false,
                )

            store.save(snapshot)
            val restored = store.restore().first()

            assertNotNull(restored)
            assertEquals(level, restored!!.level)
            assertEquals(Challenge.MIRROR, restored.challenge)
            assertEquals(3, restored.endlessDifficulty)
            assertEquals("ABC123", restored.seedCode)
            assertEquals(false, restored.sandbox)
        }

    @Test
    fun `restore returns null when nothing was saved`() =
        runTest {
            val restored = store.restore().first()
            assertNull(restored)
        }

    @Test
    fun `clear removes the saved payload`() =
        runTest {
            val level = sampleLevel()
            store.save(
                PendingGameSnapshot(
                    level = level,
                    challenge = Challenge.BLIND,
                    endlessDifficulty = 1,
                    seedCode = "XYZ",
                    sandbox = true,
                ),
            )

            // Verify it was saved.
            assertNotNull(store.restore().first())

            // Clear it (simulates normal game screen exit).
            store.clear()

            // Restore should now return null.
            assertNull(store.restore().first())
        }

    @Test
    fun `process death simulation - save then create new store instance`() =
        runTest {
            // Simulate process death: save with one store instance, then
            // create a brand new store (as a new process would).
            val level = sampleLevel(id = "endless_42")
            store.save(
                PendingGameSnapshot(
                    level = level,
                    challenge = Challenge.MAX_TURNS,
                    endlessDifficulty = 5,
                    seedCode = "END42",
                    sandbox = false,
                ),
            )

            // Simulate new process: new Context, new store instance.
            val context = ApplicationProvider.getApplicationContext<Context>()
            val newStore = PendingGameStore(context)
            val restored = newStore.restore().first()

            assertNotNull(restored)
            assertEquals(level, restored!!.level)
            assertEquals(Challenge.MAX_TURNS, restored.challenge)
            assertEquals(5, restored.endlessDifficulty)
            assertEquals("END42", restored.seedCode)
        }

    @Test
    fun `save with null level clears the level key`() =
        runTest {
            // First save a real level.
            store.save(
                PendingGameSnapshot(
                    level = sampleLevel(),
                    challenge = null,
                    endlessDifficulty = 0,
                    seedCode = null,
                    sandbox = false,
                ),
            )
            assertNotNull(store.restore().first())

            // Now save with null level — should clear.
            store.save(
                PendingGameSnapshot(
                    level = null,
                    challenge = null,
                    endlessDifficulty = 0,
                    seedCode = null,
                    sandbox = false,
                ),
            )
            assertNull(store.restore().first())
        }

    @Test
    fun `save with null challenge preserves other fields`() =
        runTest {
            val level = sampleLevel()
            store.save(
                PendingGameSnapshot(
                    level = level,
                    challenge = null,
                    endlessDifficulty = 2,
                    seedCode = "SEED",
                    sandbox = true,
                ),
            )
            val restored = store.restore().first()
            assertNotNull(restored)
            assertEquals(level, restored!!.level)
            assertNull(restored.challenge)
            assertEquals(2, restored.endlessDifficulty)
            assertEquals("SEED", restored.seedCode)
            assertTrue(restored.sandbox)
        }

    @Test
    fun `overwrite - second save replaces first`() =
        runTest {
            val level1 = sampleLevel(id = "daily_1")
            store.save(
                PendingGameSnapshot(
                    level = level1,
                    challenge = Challenge.NO_UNDO,
                    endlessDifficulty = 1,
                    seedCode = "FIRST",
                    sandbox = false,
                ),
            )

            val level2 = sampleLevel(id = "daily_2")
            store.save(
                PendingGameSnapshot(
                    level = level2,
                    challenge = Challenge.FOG,
                    endlessDifficulty = 7,
                    seedCode = "SECOND",
                    sandbox = true,
                ),
            )

            val restored = store.restore().first()
            assertNotNull(restored)
            assertEquals(level2, restored!!.level)
            assertEquals(Challenge.FOG, restored.challenge)
            assertEquals(7, restored.endlessDifficulty)
            assertEquals("SECOND", restored.seedCode)
            assertTrue(restored.sandbox)
        }

    @Test
    fun `full process death cycle - save, simulate death, restore into PendingGame`() =
        runTest {
            // 1. Player starts a daily puzzle — the launching screen saves
            //    the payload.
            val level = sampleLevel(id = "daily_2024_06_15")
            val originalSnapshot =
                PendingGameSnapshot(
                    level = level,
                    challenge = Challenge.MIRROR,
                    endlessDifficulty = 0,
                    seedCode = "DAILY0615",
                    sandbox = false,
                )
            store.save(originalSnapshot)

            // 2. Process death: the in-memory PendingGame is wiped.
            PendingGame.restore(
                PendingGameSnapshot(
                    level = null,
                    challenge = null,
                    endlessDifficulty = 0,
                    seedCode = null,
                    sandbox = false,
                ),
            )
            assertNull(PendingGame.snapshot().level)

            // 3. App restarts — the game screen checks the store and restores.
            val context = ApplicationProvider.getApplicationContext<Context>()
            val newStore = PendingGameStore(context)
            val restored = newStore.restore().first()
            assertNotNull(restored)

            // 4. Apply the restored snapshot to PendingGame.
            PendingGame.restore(restored!!)
            assertEquals(level, PendingGame.snapshot().level)
            assertEquals(Challenge.MIRROR, PendingGame.snapshot().challenge)
            assertEquals("DAILY0615", PendingGame.snapshot().seedCode)

            // 5. Normal exit — clear the store.
            newStore.clear()
            assertNull(newStore.restore().first())
        }

    @Test
    fun `process death restores snapshot`() =
        runTest {
            // Valid tile legend ('b' is a blue target) so toGameState() can
            // rebuild the board that the saved run is overlaid onto.
            val level = sampleLevel().copy(tiles = listOf("....", ".#..", "..B.", ".b..", "...."))
            val persisted =
                PersistedGameState(
                    levelId = level.id,
                    objects = listOf(PersistedObject("ball_r_2_2", "BALL", "RED", 3, 2)),
                    rotation = "DEG_90",
                    moveCount = 4,
                    status = "PLAYING",
                    history =
                        listOf(
                            PersistedGameSnapshot(
                                objects = listOf(PersistedObject("ball_r_2_2", "BALL", "RED", 2, 2)),
                                rotation = "DEG_0",
                                moveCount = 3,
                                collectedCoins = listOf(PersistedPosition(2, 2)),
                                wallHits = mapOf("ball_r_2_2" to 1),
                            ),
                        ),
                    physicsMode = "BOUNCE",
                    allowUndo = true,
                    declaredMaxMoves = 7,
                    fragileMode = true,
                    mirrorMode = false,
                    wallHits = mapOf("ball_r_2_2" to 1),
                    collectedCoins = listOf(PersistedPosition(2, 2)),
                )
            store.save(
                PendingGameSnapshot(
                    level = level,
                    challenge = Challenge.FRAGILE,
                    endlessDifficulty = 2,
                    seedCode = "SNAP123",
                    sandbox = false,
                    gameState = persisted,
                ),
            )

            // New process: a fresh store instance reads the DataStore payload.
            val context = ApplicationProvider.getApplicationContext<Context>()
            val restored = PendingGameStore(context).restore().first()

            assertNotNull(restored)
            assertEquals(level, restored!!.level)
            assertEquals(persisted, restored.gameState)

            val rebuilt = restored.gameState!!.applyTo(level.toGameState())
            assertEquals(4, rebuilt.moveCount)
            assertEquals(BoardRotation.DEG_90, rebuilt.rotation)
            assertEquals(GameStatus.PLAYING, rebuilt.status)
            assertEquals(1, rebuilt.history.size)
            assertEquals(setOf(Position(2, 2)), rebuilt.collectedCoins)
            assertEquals(mapOf("ball_r_2_2" to 1), rebuilt.wallHits)
            assertEquals(true, rebuilt.fragileMode)
        }

    @Test
    fun `late dispose clear cannot erase a newer session payload`() =
        runTest {
            // The old game screen's onDispose launches clear() on the app
            // scope. If the next screen saves before that coroutine runs,
            // the stale clear must be a no-op: the token identifies the
            // session whose payload may be removed.
            val oldSession = PendingGameStore.newSession()
            val newSession = PendingGameStore.newSession()
            val level = sampleLevel(id = "daily_dispose_race")
            store.save(
                PendingGameSnapshot(level, Challenge.MIRROR, 1, "OLD", false),
                session = oldSession,
            )

            // Simulate the racing order: new screen restores and saves, then
            // the previous screen's delayed dispose finally executes.
            assertNotNull(store.restore().first())
            store.save(
                PendingGameSnapshot(level, Challenge.FOG, 2, "NEW", false),
                session = newSession,
            )
            store.clear(oldSession)

            val restored = store.restore().first()
            assertNotNull(restored)
            assertEquals(level, restored!!.level)
            assertEquals(Challenge.FOG, restored.challenge)
            assertEquals("NEW", restored.seedCode)

            // The owning session's own dispose still clears its payload.
            store.clear(newSession)
            assertNull(store.restore().first())
        }

    @Test
    fun `run identity and rules survive data store round trip`() =
        runTest {
            val identity = RunIdentity.new("SEED9")
            store.save(
                PendingGameSnapshot(
                    level = sampleLevel(),
                    challenge = Challenge.MAX_TURNS,
                    endlessDifficulty = 3,
                    seedCode = "SEED9",
                    sandbox = false,
                    runIdentity = identity,
                    endlessSolvedThisRun = 5,
                    mirror = true,
                    fragile = true,
                    allowUndo = false,
                    maxTurns = 7,
                    restoredMaxTurns = 7,
                ),
            )

            val restored = store.restore().first()!!
            assertEquals(identity, restored.runIdentity)
            assertEquals(5, restored.endlessSolvedThisRun)
            assertTrue(restored.mirror)
            assertTrue(restored.fragile)
            assertFalse(restored.allowUndo)
            assertEquals(7, restored.maxTurns)
            assertEquals(7, restored.restoredMaxTurns)
        }

    @Test
    fun `stale run identity cannot match a fresh launch`() =
        runTest {
            val old = RunIdentity.new("OLD")
            val saved =
                PersistedGameState(
                    levelId = "daily",
                    objects = emptyList(),
                    rotation = "DEG_0",
                    moveCount = 4,
                    status = "PLAYING",
                    history = emptyList(),
                    physicsMode = "SLIDE",
                    allowUndo = true,
                    declaredMaxMoves = 5,
                    fragileMode = false,
                    mirrorMode = false,
                    wallHits = emptyMap(),
                    collectedCoins = emptyList(),
                    runIdentity = old,
                )
            PendingGame.reset()
            PendingGame.runIdentity = old
            assertTrue(PendingGame.isCurrentRun(saved, "daily"))

            PendingGame.startRun("FRESH")
            assertFalse(PendingGame.isCurrentRun(saved, "daily"))
        }

    @Test
    fun `all challenge types survive round trip`() =
        runTest {
            val level = sampleLevel()
            for (challenge in Challenge.entries) {
                store.save(
                    PendingGameSnapshot(
                        level = level,
                        challenge = challenge,
                        endlessDifficulty = 1,
                        seedCode = null,
                        sandbox = false,
                    ),
                )
                val restored = store.restore().first()
                assertNotNull(restored)
                assertEquals(challenge, restored!!.challenge)
            }
        }

    @Test
    fun `sandbox flag survives round trip`() =
        runTest {
            val level = sampleLevel()
            for (sandbox in listOf(true, false)) {
                store.save(
                    PendingGameSnapshot(
                        level = level,
                        challenge = null,
                        endlessDifficulty = 0,
                        seedCode = null,
                        sandbox = sandbox,
                    ),
                )
                val restored = store.restore().first()
                assertNotNull(restored)
                assertEquals(sandbox, restored!!.sandbox)
            }
        }
}
