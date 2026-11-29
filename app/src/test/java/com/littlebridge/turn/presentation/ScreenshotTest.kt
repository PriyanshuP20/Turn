package com.littlebridge.turn.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.domain.model.BoardRotation
import com.littlebridge.turn.domain.model.LevelParser
import com.littlebridge.turn.presentation.game.components.PuzzleBoard
import com.littlebridge.turn.presentation.home.HomeSections
import com.littlebridge.turn.presentation.home.HomeStageFlags
import com.littlebridge.turn.presentation.home.HomeUiState
import com.littlebridge.turn.presentation.home.homeLayout
import com.littlebridge.turn.ui.theme.TurnTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Screenshot/render tests (task 4.3): verifies that key UI components
 * render without crashing under Robolectric's Compose environment.
 *
 * Paparazzi 1.3.5 is incompatible with Compose BOM 2025.08+ (the
 * setRequestedFrameRate API added in Compose 1.8 isn't supported by
 * Paparazzi's layoutlib). Instead, we use Robolectric + createComposeRule
 * to verify that each visual state composes and lays out successfully.
 *
 * On a real device or emulator, these same composables can be captured
 * to bitmaps via `captureToImage()` for pixel-diff regression testing.
 * The render-or-crash verification here catches the most common
 * regressions: missing resources, broken modifiers, invalid state.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun simpleBoard() =
        LevelParser.parseToGameState(
            "screenshot",
            listOf(
                "#######",
                "#R    #",
                "#  #  #",
                "#     #",
                "#    r#",
                "#######",
            ),
        )

    /**
     * Sets content, disables auto-advance (to avoid blocking on infinite
     * animations), advances a few frames, and verifies no exception
     * was thrown during composition or layout.
     */
    private fun renderAndVerify(content: @androidx.compose.runtime.Composable () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent(content)
        // Advance a few frames to trigger composition + layout.
        repeat(3) { composeRule.mainClock.advanceTimeBy(16L) }
        // If we got here without an exception, the composable rendered.
    }

    @Test
    fun `puzzleBoard initial state renders`() {
        val state = simpleBoard()
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_0,
                )
            }
        }
    }

    @Test
    fun `puzzleBoard rotated 90 degrees renders`() {
        val state = simpleBoard()
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_90,
                )
            }
        }
    }

    @Test
    fun `puzzleBoard rotated 180 degrees renders`() {
        val state = simpleBoard()
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_180,
                )
            }
        }
    }

    @Test
    fun `puzzleBoard rotated 270 degrees renders`() {
        val state = simpleBoard()
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_270,
                )
            }
        }
    }

    @Test
    fun `puzzleBoard with walls hidden renders`() {
        val state = simpleBoard()
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_0,
                    wallsHidden = true,
                )
            }
        }
    }

    @Test
    fun `puzzleBoard with fog renders`() {
        val state = simpleBoard()
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_0,
                    fog = true,
                )
            }
        }
    }

    @Test
    fun `puzzleBoard celebrating renders`() {
        val state = simpleBoard()
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_0,
                    celebrate = true,
                )
            }
        }
    }

    @Test
    fun `puzzleBoard with perfect celebration renders`() {
        val state = simpleBoard()
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_0,
                    celebrate = true,
                    perfect = true,
                )
            }
        }
    }

    @Test
    fun `puzzleBoard with drag preview ghosts renders`() {
        val state = simpleBoard()
        val ball = state.objects.firstOrNull { it is com.littlebridge.turn.domain.model.Ball }
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_0,
                    predictedGhosts =
                        if (ball != null) {
                            listOf(
                                ball.id to
                                    com.littlebridge.turn.domain.model
                                        .Position(4, 5),
                            )
                        } else {
                            emptyList()
                        },
                    ghostAlpha = 0.5f,
                )
            }
        }
    }

    @Test
    fun `puzzleBoard with contents hidden renders`() {
        val state = simpleBoard()
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_0,
                    contentsHidden = true,
                )
            }
        }
    }

    @Test
    fun `puzzleBoard with highlight ball renders`() {
        val state = simpleBoard()
        val ball = state.objects.firstOrNull { it is com.littlebridge.turn.domain.model.Ball }
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_0,
                    highlightBallId = ball?.id,
                )
            }
        }
    }

    @Test
    fun `home default renders`() {
        renderAndVerify {
            TurnTheme {
                Box(Modifier.size(width = 360.dp, height = 800.dp)) {
                    HomeSections(
                        state = HomeUiState(),
                        layout = homeLayout(800.dp),
                        flags =
                            HomeStageFlags(
                                onPhoto = true,
                            ),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    @Test
    fun `home reduced motion renders`() {
        renderAndVerify {
            TurnTheme {
                Box(Modifier.size(width = 360.dp, height = 600.dp)) {
                    HomeSections(
                        state = HomeUiState(),
                        layout = homeLayout(600.dp),
                        flags =
                            HomeStageFlags(
                                onPhoto = true,
                                reducedMotion = true,
                            ),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    @Test
    fun `puzzleBoard with bounce paths renders`() {
        val state = simpleBoard()
        val ball = state.objects.firstOrNull { it is com.littlebridge.turn.domain.model.Ball }
        renderAndVerify {
            TurnTheme {
                PuzzleBoard(
                    board = state.board,
                    objects = state.objects,
                    targets = state.targets,
                    rotation = BoardRotation.DEG_0,
                    bouncePaths =
                        if (ball != null) {
                            mapOf(
                                ball.id to
                                    listOf(
                                        com.littlebridge.turn.domain.model
                                            .Position(1, 1),
                                        com.littlebridge.turn.domain.model
                                            .Position(3, 1),
                                        com.littlebridge.turn.domain.model
                                            .Position(3, 5),
                                    ),
                            )
                        } else {
                            emptyMap()
                        },
                )
            }
        }
    }
}
