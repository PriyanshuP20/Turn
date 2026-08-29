package com.littlebridge.turn.ui.theme

import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

/**
 * Responsive layout helpers (task 2.5: tablet / landscape / foldable).
 *
 * The game was designed portrait-first.  On tablets and foldables the
 * content should not stretch edge-to-edge — it should cap at a readable
 * width and center.  These helpers provide that cap without requiring
 * every screen to import `widthIn` and pick a number.
 */

/** Max content width for full-screen lists / menus. */
private val MAX_CONTENT_WIDTH = 720.dp

/** Max board width — the game board should not be wider than this. */
private val MAX_BOARD_WIDTH = 600.dp

/**
 * Caps the composable's width at [max] dp and centers it within the
 * available space.  On phones this is a no-op (screen < max dp).
 * On tablets / foldables / landscape it prevents stretching.
 */
fun Modifier.maxContentWidth(
    max: androidx.compose.ui.unit.Dp = MAX_CONTENT_WIDTH,
): Modifier = this.widthIn(max = max)

/** Caps at the board-specific max width (slightly narrower than menus). */
fun Modifier.maxBoardWidth(): Modifier = this.widthIn(max = MAX_BOARD_WIDTH)

/**
 * True if the current configuration is a large screen (tablet / foldable
 * unfolded / landscape on a tall phone).  Used to switch between
 * single-column and multi-column layouts.
 */
@Composable
fun isLargeScreen(): Boolean = LocalConfiguration.current.screenWidthDp >= 600

/** True if the current configuration is in landscape orientation. */
@Composable
fun isLandscape(): Boolean = LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
