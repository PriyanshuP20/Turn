package com.littlebridge.turn.presentation.community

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.turn.R
import com.littlebridge.turn.app.PendingGame
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.community.CommunityLevel
import com.littlebridge.turn.data.community.SortOrder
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Community levels browser (task 5.7): browse, like, and play
 * user-uploaded puzzles. Sort by Trending, Newest, or Best.
 */
@Composable
fun CommunityScreen(
    onPlayClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val soundManager = remember { context.turnApp.soundManager }
    val communityRepo = remember { context.turnApp.communityRepository }
    val scope = rememberCoroutineScope()

    var levels by remember { mutableStateOf<List<CommunityLevel>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var sortMode by remember { mutableStateOf(SortOrder.TRENDING) }

    LaunchedEffect(sortMode) {
        loading = true
        levels = withContext(Dispatchers.IO) { communityRepo.browse(sortMode) }
        loading = false
    }

    TurnBackground {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = rememberPressInteraction()
                Text(
                    text = stringResource(R.string.glyph_back),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                    modifier =
                        Modifier
                            .padding(end = 16.dp)
                            .pressScale(backInteraction)
                            .clickable(interactionSource = backInteraction, indication = null) {
                                soundManager.back()
                                onBackClick()
                            },
                )
                Text(
                    text = stringResource(R.string.custom_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Snow,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sort tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SortOrder.entries.forEach { sort ->
                    val tabInteraction = rememberPressInteraction()
                    val isSelected = sortMode == sort
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) Violet else NightElevated,
                        modifier = Modifier.weight(1f).pressScale(tabInteraction),
                    ) {
                        Text(
                            text =
                                when (sort) {
                                    SortOrder.TRENDING -> R.string.community_sort_trending
                                    SortOrder.NEWEST -> R.string.community_sort_newest
                                    SortOrder.BEST -> R.string.community_sort_best
                                }.let { stringResource(it) },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) Snow else Mist,
                            textAlign = TextAlign.Center,
                            modifier =
                                Modifier
                                    .clickable(interactionSource = tabInteraction, indication = null) {
                                        soundManager.tap()
                                        sortMode = sort
                                    }
                                    .padding(vertical = 8.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.community_loading),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Mist,
                    )
                }
            } else if (levels.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.community_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = Snow,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.community_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Mist,
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(levels) { level ->
                        CommunityLevelCard(
                            level = level,
                            onPlay = {
                                soundManager.tap()
                                val parsed = level.toLevel()
                                if (parsed != null) {
                                    PendingGame.reset()
                                    PendingGame.level = parsed
                                    onPlayClick()
                                }
                            },
                            onLike = {
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        communityRepo.toggleLike(level.id)
                                    }
                                    levels =
                                        withContext(Dispatchers.IO) {
                                            communityRepo.browse(sortMode)
                                        }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityLevelCard(
    level: CommunityLevel,
    onPlay: () -> Unit,
    onLike: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NightElevated,
        modifier =
            Modifier
                .fillMaxWidth()
                .pressScale(interaction),
    ) {
        Column(
            modifier =
                Modifier
                    .clickable(interactionSource = interaction, indication = null, onClick = onPlay)
                    .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = level.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Snow,
                )
                val likeInteraction = rememberPressInteraction()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier.clickable(
                            interactionSource = likeInteraction,
                            indication = null,
                            onClick = onLike,
                        ),
                ) {
                    Text(
                        text = if (level.likedByYou) "♥" else "♡",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (level.likedByYou) Mint else Mist,
                    )
                    Spacer(modifier = Modifier.height(0.dp))
                    Text(
                        text = " ${level.likes}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Mist,
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.community_author, level.authorName),
                style = MaterialTheme.typography.labelSmall,
                color = Mist.copy(alpha = 0.7f),
            )
            if (level.difficulty > 0) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text =
                        stringResource(
                            R.string.community_difficulty,
                            "★".repeat(level.difficulty.toInt().coerceIn(1, 5)),
                        ),
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold,
                )
            }
        }
    }
}
