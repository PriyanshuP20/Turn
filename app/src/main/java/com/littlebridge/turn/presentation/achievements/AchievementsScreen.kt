package com.littlebridge.turn.presentation.achievements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.achievement.Achievements
import com.littlebridge.turn.ui.theme.Mint
import com.littlebridge.turn.ui.theme.Mist
import com.littlebridge.turn.ui.theme.NightElevated
import com.littlebridge.turn.ui.theme.OutlineSoft
import com.littlebridge.turn.ui.theme.Snow
import com.littlebridge.turn.ui.theme.TurnBackground
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction

/** Trophy case (doc: "Achievements"): puzzle-specific, no accounts. */
@Composable
fun AchievementsScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val soundManager = remember { context.turnApp.soundManager }
    val repository = remember(context) { AchievementRepository(context) }
    val unlocked by repository.unlocked.collectAsState(initial = emptySet())

    TurnBackground {
        Column(
            modifier =
                Modifier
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
                    text = stringResource(R.string.achievements_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.achievements_count, unlocked.size, Achievements.ALL.size),
                style = MaterialTheme.typography.labelLarge,
                color = Mint,
                modifier = Modifier.padding(start = 2.dp),
            )

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
            ) {
                items(Achievements.ALL.size) { index ->
                    val achievement = Achievements.ALL[index]
                    val isUnlocked = achievement.id in unlocked
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = NightElevated.copy(alpha = if (isUnlocked) 0.9f else 0.5f),
                    ) {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text =
                                        if (isUnlocked) {
                                            stringResource(
                                                R.string.achievement_unlocked_emoji,
                                            )
                                        } else {
                                            stringResource(R.string.achievement_locked_emoji)
                                        },
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(end = 10.dp),
                                )
                                Text(
                                    text = achievement.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isUnlocked) Snow else Mist,
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = achievement.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUnlocked) Mist else OutlineSoft,
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}
