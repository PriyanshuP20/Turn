package com.littlebridge.turn.presentation.achievements

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.achievement.Achievement
import com.littlebridge.turn.data.achievement.AchievementRepository
import com.littlebridge.turn.data.achievement.Achievements
import com.littlebridge.turn.ui.theme.AchievementTheme
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.StoryBody
import com.littlebridge.turn.ui.theme.achievementAccentColor
import com.littlebridge.turn.ui.theme.achievementIconRes
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction

/** Trophy room: a premium, colorful achievement collection (doc: "Achievements"). */
@Composable
fun AchievementsScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val soundManager = remember { context.turnApp.soundManager }
    val repository = remember(context) { AchievementRepository(context) }
    val unlocked by repository.unlocked.collectAsState(initial = emptySet())

    AchievementBackdrop {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp),
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            AchievementsHeader(onBackClick = onBackClick, soundManager = soundManager)
            Spacer(modifier = Modifier.height(16.dp))
            AchievementProgressHero(
                unlockedCount = unlocked.size,
                total = Achievements.ALL.size,
            )
            Spacer(modifier = Modifier.height(16.dp))
            AchievementList(unlocked = unlocked)
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ── Header ──────────────────────────────────────────────────────────────

@Composable
private fun AchievementsHeader(
    onBackClick: () -> Unit,
    soundManager: com.littlebridge.turn.ui.audio.SoundManager,
) {
    val backInteraction = rememberPressInteraction()
    val backDescription = stringResource(R.string.cd_back)
    Box(modifier = Modifier.fillMaxWidth()) {
        // Premium circular back button — left.
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .pressScale(backInteraction)
                    .clickable(
                        interactionSource = backInteraction,
                        indication = null,
                    ) {
                        soundManager.back()
                        onBackClick()
                    }
                    .semantics { contentDescription = backDescription },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircularButton(size)
            }
            Icon(
                painter = painterResource(R.drawable.ic_ach_back),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
        // Luminous title — centered.
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.achievements_title),
                style =
                    AchievementTheme.screenTitle.copy(
                        brush =
                            Brush.verticalGradient(
                                listOf(Color.White, Color(0xFFD9C8FF), Color(0xFFFF9ED4)),
                            ),
                    ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            GoldDiamondDivider()
        }
    }
}

/** Gold line — diamond — gold line ornament under the title. */
@Composable
private fun GoldDiamondDivider() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .width(48.dp)
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color(0xFFE8930C), Color(0xFFFFE08A)),
                        ),
                    ),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Canvas(modifier = Modifier.size(10.dp)) {
            drawDiamondOrnament(size)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier =
                Modifier
                    .width(48.dp)
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFFE08A), Color(0xFFE8930C), Color.Transparent),
                        ),
                    ),
        )
    }
}

// ── Progress Hero ───────────────────────────────────────────────────────

@Composable
private fun AchievementProgressHero(
    unlockedCount: Int,
    total: Int,
) {
    val reducedMotion = LocalReducedMotion.current
    val fraction = if (total > 0) unlockedCount.toFloat() / total else 0f
    val animatedFraction = animateProgress(fraction, reducedMotion)

    Box(modifier = Modifier.fillMaxWidth()) {
        // Outer glow.
        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
            drawHeroGlow(size)
        }
        // Card body.
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(AchievementTheme.cardCorner))
                    .background(AchievementTheme.cardUnlockedBrush)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Trophy emblem.
                Canvas(modifier = Modifier.size(72.dp)) {
                    drawTrophyEmblem(size)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.count_format, unlockedCount, total),
                        style =
                            AchievementTheme.bigNumber.copy(
                                brush =
                                    Brush.verticalGradient(
                                        listOf(Color.White, Color(0xFFFFE08A)),
                                    ),
                            ),
                    )
                    Text(
                        text = stringResource(R.string.achievements_unlocked_label),
                        style =
                            TextStyle(
                                fontFamily = StoryBody,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                            ),
                        color = Color(0xFF5FE8C8),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PremiumProgressBar(fraction = animatedFraction)
                }
            }
        }
    }
}

@Composable
private fun PremiumProgressBar(fraction: Float) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(AchievementTheme.track),
    ) {
        if (fraction > 0f) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(fraction)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF3BC98B), Color(0xFF3EC8F0), Color(0xFF8A5CF6)),
                            ),
                        ),
            )
        }
        // Sparkle at the endpoint.
        if (fraction > 0.02f) {
            Canvas(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp),
            ) {
                drawProgressSparkle(size, fraction)
            }
        }
    }
}

// ── Achievement List ────────────────────────────────────────────────────

@Composable
private fun AchievementList(unlocked: Set<String>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(AchievementTheme.cardSpacing),
        modifier = Modifier.fillMaxWidth(),
    ) {
        itemsIndexed(Achievements.ALL) { _, achievement ->
            val isUnlocked = achievement.id in unlocked
            val isSecret = achievement.id in Achievements.SECRET_IDS
            val displayAchievement =
                if (isSecret && !isUnlocked) {
                    achievement
                } else if (isSecret && isUnlocked) {
                    Achievements.reveal(achievement.id) ?: achievement
                } else {
                    achievement
                }
            AchievementCard(
                achievement = displayAchievement,
                isUnlocked = isUnlocked,
                isSecret = isSecret,
                accent = achievementAccentColor(achievement.id),
                iconRes = achievementIconRes(achievement.id),
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

// ── Achievement Card ────────────────────────────────────────────────────

@Composable
private fun AchievementCard(
    achievement: Achievement,
    isUnlocked: Boolean,
    isSecret: Boolean,
    accent: Color,
    iconRes: Int,
) {
    val reducedMotion = LocalReducedMotion.current
    val glow = rememberInfiniteTransition(label = "glow")
    val glowAlpha by glow.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.35f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(2400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "glowAlpha",
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        if (isUnlocked && !reducedMotion) {
            Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                drawCardGlow(size, accent, glowAlpha)
            }
        }
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = if (isUnlocked && !reducedMotion) 4.dp else 0.dp)
                    .clip(RoundedCornerShape(AchievementTheme.cardCorner))
                    .background(
                        if (isUnlocked) {
                            AchievementTheme.cardUnlockedBrush
                        } else {
                            AchievementTheme.cardLockedBrush
                        },
                    ),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCardBorder(size, isUnlocked, accent)
            }
            AchievementCardContent(
                achievement = achievement,
                isUnlocked = isUnlocked,
                isSecret = isSecret,
                accent = accent,
                iconRes = iconRes,
                reducedMotion = reducedMotion,
            )
        }
    }
}

@Composable
private fun AchievementCardContent(
    achievement: Achievement,
    isUnlocked: Boolean,
    isSecret: Boolean,
    accent: Color,
    iconRes: Int,
    reducedMotion: Boolean,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AchievementBadge(
            iconRes = iconRes,
            accent = accent,
            isUnlocked = isUnlocked,
            modifier = Modifier.size(AchievementTheme.badgeSize),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(achievement.titleRes),
                style = AchievementTheme.cardTitle,
                color =
                    if (isUnlocked) {
                        AchievementTheme.textPrimary
                    } else {
                        AchievementTheme.cardTitleLocked
                    },
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(achievement.descriptionRes),
                style = AchievementTheme.cardBody,
                color =
                    if (isUnlocked) {
                        AchievementTheme.cardBodyColor
                    } else {
                        AchievementTheme.cardBodyLocked
                    },
            )
            if (isSecret && !isUnlocked) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.achievement_secret_label),
                    style =
                        TextStyle(
                            fontFamily = StoryBody,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.sp,
                            letterSpacing = 2.sp,
                        ),
                    color = Color(0xFFB14BF4).copy(alpha = 0.7f),
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (isUnlocked) {
            CompletionIndicator(
                pulse = !reducedMotion,
                modifier = Modifier.size(32.dp),
            )
        } else {
            LockedIndicator(modifier = Modifier.size(28.dp))
        }
    }
}

// ── Badge ───────────────────────────────────────────────────────────────

@Composable
private fun AchievementBadge(
    iconRes: Int,
    accent: Color,
    isUnlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawBadge(size, accent, isUnlocked)
        }
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (isUnlocked) Color(0xFFFFE08A) else Color(0xFF8B7FB8),
            modifier = Modifier.size(24.dp),
        )
    }
}

// ── Completion indicator ────────────────────────────────────────────────

@Composable
private fun CompletionIndicator(
    pulse: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "check")
    val scale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(1600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "checkScale",
    )
    val alpha = if (pulse) scale else 1f
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier =
                Modifier.fillMaxSize().graphicsLayer {
                    scaleX = alpha
                    scaleY = alpha
                },
        ) {
            drawCheckRing(size)
        }
        Icon(
            painter = painterResource(R.drawable.ic_ach_check),
            contentDescription = stringResource(R.string.cd_unlocked),
            tint = Color.White,
            modifier = Modifier.size(16.dp),
        )
    }
}

// ── Locked indicator ────────────────────────────────────────────────────

@Composable
private fun LockedIndicator(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLockRing(size)
        }
        Icon(
            painter = painterResource(R.drawable.ic_ach_lock),
            contentDescription = stringResource(R.string.cd_locked),
            tint = AchievementTheme.textSecondary,
            modifier = Modifier.size(14.dp),
        )
    }
}

// ── Animation helpers ───────────────────────────────────────────────────

@Composable
private fun animateProgress(
    target: Float,
    reducedMotion: Boolean,
): Float {
    if (reducedMotion) return target
    val animated =
        androidx.compose.animation.core.animateFloatAsState(
            targetValue = target,
            animationSpec = tween(1200, easing = FastOutSlowInEasing),
            label = "progressFill",
        )
    return animated.value
}
