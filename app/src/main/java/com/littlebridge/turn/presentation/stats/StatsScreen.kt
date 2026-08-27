package com.littlebridge.turn.presentation.stats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.StatsRepository
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.Violet
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction

private const val LEVELS_PER_WORLD = 5
private const val TOTAL_LEVELS = 61

/**
 * "Your journey" profile (doc: "Personal Statistics"): lifetime play data,
 * no accounts required.
 */
@Composable
fun StatsScreen(
    onBackClick: () -> Unit,
    onAchievementsClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val progressRepository = remember(context) { ProgressRepository(context) }
    val statsRepository = remember(context) { StatsRepository(context) }
    val soundManager = remember { context.turnApp.soundManager }

    val levelsSolved by progressRepository.totalLevelsCompleted.collectAsState(initial = 0)
    val completedNumbers by progressRepository.completedLevelNumbers.collectAsState(initial = emptySet())
    val perfectLevels by progressRepository.perfectLevels.collectAsState(initial = 0)
    val totalTurns by statsRepository.totalTurns.collectAsState(initial = 0)
    val clockwise by statsRepository.clockwiseCount.collectAsState(initial = 0)
    val counterClockwise by statsRepository.counterClockwiseCount.collectAsState(initial = 0)
    val skipTokens by progressRepository.skipTokens.collectAsState(initial = 0)

    val worldsCompleted = completedNumbers
        .groupBy { (it - 1) / LEVELS_PER_WORLD }
        .count { (_, levels) -> levels.size >= LEVELS_PER_WORLD }
    val perfectRate = if (levelsSolved > 0) perfectLevels * 100 / levelsSolved else 0
    val favoriteRotation = when {
        clockwise == 0 && counterClockwise == 0 -> "—"
        clockwise >= counterClockwise -> "↻ Clockwise"
        else -> "↺ Counter-clockwise"
    }

    // Playful thinking style (doc: "Thinking Style").
    val style = when {
        levelsSolved == 0 -> "THE NEWCOMER 🌱" to "Every world starts with one turn."
        perfectRate >= 60 -> "THE PLANNER 🧠" to "You usually think several rotations ahead."
        counterClockwise > clockwise * 2 -> "THE REBEL 🌀" to "You take the road less rotated."
        clockwise > counterClockwise * 2 -> "THE MACHINE ⚙️" to "Clockwise efficiency, always."
        perfectRate in 1..29 -> "THE EXPLORER 🧭" to "You wander, you wonder, you win."
        else -> "THE TURNER 🔄" to "Balanced, steady, unstoppable."
    }

    TurnBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = rememberPressInteraction()
                Text(
                    text = "←",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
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
                    text = "YOUR JOURNEY",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            SectionHeader("PROGRESS")
            StatRow("Levels solved", "$levelsSolved / $TOTAL_LEVELS")
            StatRow("Perfect solutions", "$perfectLevels", valueColor = Mint)
            StatRow("Worlds completed", "$worldsCompleted")

            Spacer(modifier = Modifier.height(22.dp))

            SectionHeader("PLAY")
            StatRow("Total turns", "$totalTurns")
            StatRow("Most used rotation", favoriteRotation)
            StatRow("Perfect rate", "$perfectRate%")

            Spacer(modifier = Modifier.height(22.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NightElevated.copy(alpha = 0.85f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "YOUR PUZZLE STYLE",
                        style = MaterialTheme.typography.labelMedium,
                        color = Violet,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = style.first,
                        style = MaterialTheme.typography.titleLarge,
                        color = Mint,
                    )
                    Text(
                        text = style.second,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Mist,
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Seed of Week (doc #17): deterministic weekly seed, shareable.
            val weekSeed = java.time.LocalDate.now().let { date ->
                date.toEpochDay() / 7 * 7
            }
            val weekSeedCode = com.littlebridge.turn.domain.generate.SeedCodec.encode(weekSeed)
            SectionHeader("SEED OF WEEK")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NightElevated.copy(alpha = 0.85f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "Share this seed with friends:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Mist,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = weekSeedCode,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Mint,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Same seed = same puzzle for everyone this week.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Mist.copy(alpha = 0.7f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Puzzle fingerprint (doc #18): self-comparison metrics.
            SectionHeader("PUZZLE FINGERPRINT")
            StatRow("Avg turns per solve",
                if (levelsSolved > 0) "${totalTurns / levelsSolved}" else "—")
            StatRow("Rotation balance",
                if (clockwise + counterClockwise > 0) {
                    val pct = clockwise * 100 / (clockwise + counterClockwise)
                    "↻ $pct% / ↺ ${100 - pct}%"
                } else "—")
            StatRow("Skip tokens", "$skipTokens")

            Spacer(modifier = Modifier.height(26.dp))

            val achievementsInteraction = rememberPressInteraction()
            Text(
                text = "🏆  ACHIEVEMENTS",
                style = MaterialTheme.typography.titleMedium,
                color = Violet,
                modifier = Modifier
                    .pressScale(achievementsInteraction)
                    .clickable(
                        interactionSource = achievementsInteraction,
                        indication = null,
                    ) {
                        soundManager.tap()
                        onAchievementsClick()
                    },
            )

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = Violet,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    valueColor: Color = Snow,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = Mist,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor,
        )
    }
}
