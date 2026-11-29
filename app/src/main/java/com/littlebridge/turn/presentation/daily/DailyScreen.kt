package com.littlebridge.turn.presentation.daily

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.turn.R
import com.littlebridge.turn.app.Challenge
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.daily.DailyRepository
import com.littlebridge.turn.data.daily.LeaderboardEntry
import com.littlebridge.turn.domain.model.Level
import com.littlebridge.turn.presentation.endless.generateSolvableWith
import com.littlebridge.turn.presentation.game.components.PuzzleBoard
import com.littlebridge.turn.ui.theme.Gold
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * One puzzle a day, same for everyone (doc: "Daily Puzzle"). Deterministic
 * from the date, so no server is needed.
 */
@Composable
fun DailyScreen(
    onPlayClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val soundManager = remember { context.turnApp.soundManager }
    val dailyRepository = remember(context) { DailyRepository(context) }

    val today = LocalDate.now()
    val epochDay = today.toEpochDay()
    val result by dailyRepository.getResult(epochDay).collectAsState(
        initial =
            com.littlebridge.turn.data.daily
                .DailyEntry(epochDay, false, Int.MAX_VALUE, 0),
    )
    val streak by dailyRepository.streakEndingAt(epochDay).collectAsState(initial = 0)

    // Daily modifier rotation (doc #12): each day of week gets a fixed modifier.
    val dailyChallenge = remember(epochDay) { dailyChallengeFor(epochDay) }
    val dailyModifierName = dailyChallengeName(dailyChallenge)

    var level by remember { mutableStateOf<Level?>(null) }
    LaunchedEffect(epochDay) {
        level =
            withContext(Dispatchers.Default) {
                // Physics modifiers change solvability — a MIRROR daily on
                // a base-validated board can be impossible.  Walk seeds
                // until one survives the day's modifier rules.
                generateSolvableWith(
                    listOfNotNull(dailyChallenge),
                    seed = epochDay * 1_000_003L,
                    difficulty = 3,
                )?.first
            }
    }

    TurnBackground {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = rememberPressInteraction()
                Text(
                    text = stringResource(R.string.glyph_back),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier
                            .padding(end = 16.dp)
                            .pressScale(backInteraction)
                            .clickable(
                                interactionSource = backInteraction,
                                indication = null,
                            ) {
                                soundManager.back()
                                onBackClick()
                            },
                )
                Text(
                    text = stringResource(R.string.daily_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                )
            }

            val adsManager = remember(context) { context.turnApp.adsManager }
            if (adsManager.canShow(com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM)) {
                com.littlebridge.turn.data.ads.ui.AdsBanner(
                    placement = com.littlebridge.turn.data.ads.core.AdPlacement.HOME_BOTTOM,
                )
            }

            Spacer(modifier = Modifier.weight(0.8f))

            Text(
                text = today.format(DateTimeFormatter.ofPattern("EEEE · MMM d")),
                style = MaterialTheme.typography.titleMedium,
                color = Mist,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.daily_puzzle_number, puzzleNumber(epochDay)),
                style = MaterialTheme.typography.labelLarge,
                color = Violet,
            )

            // Daily modifier label (doc #12).
            if (dailyChallenge != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dailyModifierName,
                    style = MaterialTheme.typography.labelMedium,
                    color = Gold,
                )
            }

            if (streak > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = pluralStringResource(R.plurals.streak_days_format, streak, streak),
                    style = MaterialTheme.typography.labelLarge,
                    color = Gold,
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Box(
                modifier = Modifier.fillMaxWidth(0.62f),
                contentAlignment = Alignment.Center,
            ) {
                val currentLevel = level
                if (currentLevel == null) {
                    CircularProgressIndicator(color = Violet, modifier = Modifier.padding(40.dp))
                } else {
                    PuzzleBoard(
                        board = currentLevel.toGameState().board,
                        objects = currentLevel.toGameState().objects,
                        targets = currentLevel.toGameState().targets,
                        rotation = currentLevel.toGameState().rotation,
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            when {
                result.completed -> {
                    Text(
                        text = stringResource(R.string.daily_solved),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Mint,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text =
                            "★".repeat(result.stars) + "☆".repeat(3 - result.stars) +
                                "   " + stringResource(R.string.daily_result_turns_format, result.bestMoves),
                        style = MaterialTheme.typography.titleMedium,
                        color = Snow,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.daily_next_puzzle_countdown, hoursUntilTomorrow()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Mist,
                    )
                }

                else -> {
                    DailyPillButton(
                        label =
                            if (level == null) {
                                stringResource(
                                    R.string.daily_generating,
                                )
                            } else {
                                stringResource(R.string.daily_play_button)
                            },
                        enabled = level != null,
                        onClick = {
                            val currentLevel = level
                            if (currentLevel != null) {
                                soundManager.tap()
                                PendingGame.reset()
                                PendingGame.level = currentLevel
                                PendingGame.challenge = dailyChallenge
                                PendingGame.stackedChallenges = listOfNotNull(dailyChallenge)
                                onPlayClick()
                            }
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Daily leaderboard (task 5.5) ─────────────────
            DailyLeaderboardSection(epochDay = epochDay)

            Spacer(modifier = Modifier.height(24.dp))

            // Last 7 days (doc: "daily history").
            val week by dailyRepository.history(epochDay, days = 7).collectAsState(initial = emptyList())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                week.forEach { entry ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "★".repeat(entry.stars).ifEmpty { stringResource(R.string.daily_history_empty) },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (entry.completed) Gold else Mist.copy(alpha = 0.4f),
                        )
                        Text(
                            text = stringResource(R.string.daily_history_day, (entry.epochDay % 10).toInt()),
                            style = MaterialTheme.typography.labelSmall,
                            color = Mist.copy(alpha = 0.6f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

fun puzzleNumber(epochDay: Long): Long = (epochDay - EPOCH_BASE).coerceAtLeast(1)

/** Rotating daily modifier based on day-of-week (doc #12). */
private fun dailyChallengeFor(epochDay: Long): Challenge? {
    // Map day-of-week (0=Mon … 6=Sun) to a modifier; null = no modifier.
    return when ((epochDay % 7).toInt()) {
        0 -> Challenge.FOG
        1 -> Challenge.BLIND
        2 -> Challenge.MIRROR
        3 -> Challenge.MEMORY
        4 -> Challenge.HIDDEN_WALLS
        5 -> Challenge.FOG
        else -> null
    }
}

@Composable
private fun dailyChallengeName(challenge: Challenge?): String =
    when (challenge) {
        Challenge.FOG -> stringResource(R.string.modifier_fog)
        Challenge.BLIND -> stringResource(R.string.modifier_blind)
        Challenge.MIRROR -> stringResource(R.string.modifier_mirror)
        Challenge.MEMORY -> stringResource(R.string.modifier_memory)
        Challenge.HIDDEN_WALLS -> stringResource(R.string.modifier_hidden_walls)
        Challenge.NO_UNDO -> stringResource(R.string.modifier_no_undo)
        Challenge.MAX_TURNS -> stringResource(R.string.modifier_limited_turns)
        Challenge.FRAGILE -> stringResource(R.string.modifier_fragile)
        null -> ""
    }

@Composable
private fun hoursUntilTomorrow(): String {
    val now = Instant.now()
    val tomorrow =
        LocalDate
            .now()
            .plusDays(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
    val minutes =
        java.time.Duration
            .between(now, tomorrow)
            .toMinutes()
    return stringResource(R.string.countdown_format, minutes / 60, minutes % 60)
}

private const val EPOCH_BASE = 19723L // 2024-01-01

// ═══════════════════════════════════════════════════════════════════
// DAILY LEADERBOARD (task 5.5)
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun DailyLeaderboardSection(epochDay: Long) {
    val context = LocalContext.current
    val authState by context.turnApp.authRepository.state
        .collectAsStateWithLifecycle()
    var scores by remember { mutableStateOf<List<LeaderboardEntry>?>(null) }
    LaunchedEffect(epochDay) {
        scores =
            withContext(Dispatchers.IO) {
                context.turnApp.leaderboardRepository.getTopScores(epochDay)
            }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.leaderboard_title),
            style = MaterialTheme.typography.labelLarge,
            color = Mist,
            letterSpacing = 3.sp,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        when {
            scores == null -> {
                Text(
                    text = stringResource(R.string.leaderboard_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Mist,
                )
            }

            scores!!.isEmpty() -> {
                Text(
                    text = stringResource(R.string.leaderboard_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Mist,
                )
            }

            else -> {
                scores!!.forEach { entry ->
                    LeaderboardRow(entry)
                }
            }
        }
        // Sign-in nudge: guests can view the leaderboard but can't post.
        if (authState !is AuthState.Google) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.leaderboard_sign_in_prompt),
                style = MaterialTheme.typography.bodySmall,
                color = Mist,
            )
        }
    }
}

@Composable
internal fun LeaderboardRow(entry: LeaderboardEntry) {
    val bg = if (entry.isYou) Violet.copy(alpha = 0.15f) else NightElevated.copy(alpha = 0.5f)
    val nameColor = if (entry.isYou) Mint else Snow
    val rankLabel = stringResource(R.string.leaderboard_rank_format, entry.rank)
    val displayName =
        if (entry.isYou) {
            stringResource(R.string.leaderboard_you)
        } else if (entry.isAnonymous || entry.displayName.isBlank()) {
            stringResource(R.string.leaderboard_anonymous, entry.rank)
        } else {
            entry.displayName
        }
    val scoreLabel = stringResource(R.string.leaderboard_moves_format, entry.moves, entry.stars)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = rankLabel,
                style = MaterialTheme.typography.labelLarge,
                color = Gold,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(36.dp),
            )
            Text(
                text = displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = nameColor,
                fontWeight = if (entry.isYou) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = scoreLabel,
                style = MaterialTheme.typography.labelMedium,
                color = Mist,
            )
        }
    }
}

@Composable
private fun DailyPillButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(50),
        color = if (enabled) Violet else NightElevated.copy(alpha = 0.6f),
        modifier =
            Modifier
                .fillMaxWidth()
                .pressScale(interaction),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = Snow,
            textAlign = TextAlign.Center,
            modifier =
                Modifier
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = enabled,
                        onClick = onClick,
                    ).padding(vertical = 16.dp),
        )
    }
}
