package com.littlebridge.turn.presentation.profile

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.littlebridge.turn.BuildConfig
import com.littlebridge.turn.R
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.ads.ui.AdsBanner
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.auth.GoogleSignInResult
import com.littlebridge.turn.data.monetization.entitlement.EntitlementType
import com.littlebridge.turn.presentation.home.HomeIcon
import com.littlebridge.turn.presentation.home.HomeIconKind
import com.littlebridge.turn.presentation.stats.ExplorerProgressCard
import com.littlebridge.turn.presentation.stats.PuzzleStyleCard
import com.littlebridge.turn.presentation.stats.RotationBalanceCard
import com.littlebridge.turn.presentation.stats.SeedOfWeekCard
import com.littlebridge.turn.presentation.stats.StatsGrid
import com.littlebridge.turn.presentation.stats.StatsUiState
import com.littlebridge.turn.presentation.stats.StreakCard
import com.littlebridge.turn.presentation.stats.TrophyCaseCard
import com.littlebridge.turn.presentation.stats.WorldProgressCard
import com.littlebridge.turn.presentation.stats.rememberStatsViewModel
import com.littlebridge.turn.ui.theme.HomeBackdrop
import com.littlebridge.turn.ui.theme.HomeTheme
import com.littlebridge.turn.ui.theme.JourneyTheme
import com.littlebridge.turn.ui.theme.isLargeScreen
import com.littlebridge.turn.ui.theme.maxContentWidth
import com.littlebridge.turn.ui.theme.pressScale
import com.littlebridge.turn.ui.theme.rememberPressInteraction
import kotlinx.coroutines.launch

private val TitleShadow =
    Shadow(
        color = Color.Black.copy(alpha = 0.55f),
        offset = Offset(0f, 2f),
        blurRadius = 6f,
    )

/** Full bleed on phones, capped and centered on tablets/foldables. */
private fun Modifier.profileContentWidth(): Modifier =
    this
        .fillMaxSize()
        .maxContentWidth()
        .wrapContentWidth(Alignment.CenterHorizontally)

/**
 * Player profile: identity (Google sign-in data or guest), the full
 * "Your Journey" report (moved from the former Stats screen), premium
 * membership and account actions. Visual language follows the home screen
 * it launches from.
 */
@Composable
fun ProfileScreen(
    onBackClick: () -> Unit = {},
    onUpgradeClick: () -> Unit = {},
    onAchievementsClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val app = context.turnApp
    val scope = rememberCoroutineScope()
    val soundManager = app.soundManager
    val adsManager = remember(context) { context.turnApp.adsManager }

    val authState by app.authRepository.state.collectAsStateWithLifecycle()
    val entitlementType by app.monetizationManager.entitlementType.collectAsStateWithLifecycle(
        initialValue = EntitlementType.NONE,
    )
    val statsViewModel = rememberStatsViewModel()
    val journey by statsViewModel.state.collectAsStateWithLifecycle()
    val homeBgId =
        remember(context) {
            context.resources.getIdentifier("home_bg", "drawable", context.packageName)
        }

    fun signIn() {
        soundManager.tap()
        scope.launch {
            when (val result = app.authRepository.signInWithGoogle(context)) {
                is GoogleSignInResult.Success -> {
                    app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "success"))
                    Toast.makeText(context, context.getString(R.string.toast_sign_in_success), Toast.LENGTH_SHORT).show()
                }

                GoogleSignInResult.Cancelled -> {
                    app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "cancelled"))
                }

                GoogleSignInResult.BackendNotConfigured -> {
                    app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "backend_not_configured"))
                    Toast.makeText(context, context.getString(R.string.toast_cloud_not_configured), Toast.LENGTH_SHORT).show()
                }

                is GoogleSignInResult.Error -> {
                    app.analytics.log(AnalyticsEvents.GOOGLE_SIGN_IN, mapOf("result" to "error", "message" to result.message))
                    Toast.makeText(context, context.getString(R.string.toast_sign_in_failed, result.message), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun signOut() {
        soundManager.tap()
        app.analytics.log(AnalyticsEvents.SIGN_OUT)
        scope.launch { app.authRepository.signOut() }
    }

    HomeBackdrop(artId = homeBgId) {
        Column(
            modifier =
                Modifier
                    .profileContentWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isLargeScreen()) 40.dp else HomeTheme.horizontalPadding)
                    .padding(top = 12.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProfileTopBar(onBackClick = {
                soundManager.tap()
                onBackClick()
            })

            Spacer(modifier = Modifier.height(16.dp))

            PremiumCard(
                isPremium = entitlementType != EntitlementType.NONE,
                onUpgradeClick = {
                    soundManager.tap()
                    onUpgradeClick()
                },
            )

            Spacer(modifier = Modifier.height(14.dp))

            IdentityCard(authState = authState)

            Spacer(modifier = Modifier.height(14.dp))

            if (journey.isLoading) {
                Text(
                    text = stringResource(R.string.stats_loading),
                    style = HomeTheme.progressSecondary,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            } else {
                JourneySections(
                    state = journey,
                    showAd = adsManager.canShow(AdPlacement.STATS_BOTTOM),
                    onAchievementsClick = {
                        soundManager.tap()
                        onAchievementsClick()
                    },
                    onRingTap = { soundManager.tap() },
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            AccountCard(
                authState = authState,
                onSignIn = ::signIn,
                onSignOut = ::signOut,
            )

            Spacer(modifier = Modifier.height(14.dp))

            AboutCard()

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                style = HomeTheme.progressSecondary,
                color = Color.White.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** The moved "Your Journey" sections, in their original order with ad slots. */
@Composable
private fun JourneySections(
    state: StatsUiState,
    showAd: Boolean,
    onAchievementsClick: () -> Unit,
    onRingTap: () -> Unit,
) {
    ExplorerProgressCard(state)
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    StreakCard(state)
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    WorldProgressCard(state)
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    StatsGrid(state)
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    RotationBalanceCard(state, onRingTap = onRingTap)
    if (showAd) {
        Spacer(modifier = Modifier.height(14.dp))
        AdsBanner(placement = AdPlacement.STATS_BOTTOM)
    }
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    // Style + trophy sit side-by-side only when the viewport can host two
    // ~135dp columns without mid-word breaks; phones stack them full-width.
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth > 520.dp) {
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PuzzleStyleCard(state, modifier = Modifier.weight(1.15f).fillMaxHeight())
                TrophyCaseCard(
                    state = state,
                    onViewAll = onAchievementsClick,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(JourneyTheme.cardSpacing)) {
                PuzzleStyleCard(state, modifier = Modifier.fillMaxWidth())
                TrophyCaseCard(
                    state = state,
                    onViewAll = onAchievementsClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
    if (showAd) {
        Spacer(modifier = Modifier.height(14.dp))
        AdsBanner(placement = AdPlacement.STATS_BOTTOM)
    }
    Spacer(modifier = Modifier.height(JourneyTheme.cardSpacing))
    SeedOfWeekCard()
    Spacer(modifier = Modifier.height(24.dp))
    if (showAd) {
        AdsBanner(placement = AdPlacement.STATS_BOTTOM)
    }
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
internal fun ProfileTopBar(onBackClick: () -> Unit) {
    val interaction = rememberPressInteraction()
    val backDescription = stringResource(R.string.cd_back)
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier =
                Modifier
                    .size(48.dp)
                    .background(
                        brush =
                            Brush.verticalGradient(
                                colors = listOf(HomeTheme.barDeepTop, HomeTheme.barDeepBottom),
                            ),
                        shape = CircleShape,
                    ).pressScale(interaction)
                    .clickable(interactionSource = interaction, indication = null, onClick = onBackClick)
                    .semantics {
                        // The chevron is a canvas drawing, so TalkBack needs an
                        // explicit name on the node that owns the click.
                        contentDescription = backDescription
                        role = Role.Button
                    },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val stroke = 3.dp.toPx()
                drawLine(
                    color = Color.White,
                    start = Offset(size.width * 0.65f, size.height * 0.2f),
                    end = Offset(size.width * 0.3f, size.height * 0.5f),
                    strokeWidth = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
                drawLine(
                    color = Color.White,
                    start = Offset(size.width * 0.3f, size.height * 0.5f),
                    end = Offset(size.width * 0.65f, size.height * 0.8f),
                    strokeWidth = stroke,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
            }
        }
        Text(
            text = stringResource(R.string.profile_title),
            style = HomeTheme.ctaLabel.copy(shadow = TitleShadow, letterSpacing = 4.sp),
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun IdentityCard(authState: AuthState) {
    val name =
        when (authState) {
            is AuthState.Google -> authState.displayName ?: authState.email ?: "Google account"
            else -> stringResource(R.string.profile_guest_name)
        }
    val subtitle =
        when (authState) {
            is AuthState.Google -> {
                if (authState.displayName != null) {
                    authState.email
                } else {
                    null
                } ?: stringResource(R.string.settings_desc_signed_in)
            }

            else -> {
                stringResource(R.string.settings_desc_guest)
            }
        }
    val badge = if (authState is AuthState.Google) "GOOGLE" else "GUEST"
    val badgeTint = if (authState is AuthState.Google) HomeTheme.meterText else HomeTheme.textSecondary
    val initial =
        when (authState) {
            is AuthState.Google -> {
                (authState.displayName ?: authState.email)?.firstOrNull()?.uppercase() ?: "G"
            }

            else -> {
                null
            }
        }
    val photoUrl = (authState as? AuthState.Google)?.photoUrl

    Surface(
        shape = RoundedCornerShape(HomeTheme.cardCorner),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            brush =
                                Brush.verticalGradient(
                                    colors = listOf(HomeTheme.barDeepTop, HomeTheme.barDeepBottom),
                                ),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (photoUrl != null) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else if (initial != null) {
                    Text(
                        text = initial,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                    )
                } else {
                    HomeIcon(
                        kind = HomeIconKind.CHARACTER,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = name,
                    style = HomeTheme.premiumTitleStyle,
                    color = HomeTheme.textPrimary,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = HomeTheme.premiumBodyStyle,
                    color = HomeTheme.textSecondary,
                    maxLines = 2,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier =
                            Modifier
                                .size(8.dp)
                                .background(badgeTint, CircleShape),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = badge,
                        style = HomeTheme.secondaryLabel,
                        color = badgeTint,
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountCard(
    authState: AuthState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(HomeTheme.cardCorner),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.settings_section_account),
                style = HomeTheme.secondaryLabel,
                color = HomeTheme.textSecondary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (authState is AuthState.Google) {
                // Email already shows in the identity card above — prefer the
                // display name here so the row never clips mid-address.
                val name = authState.displayName ?: "Google"
                AccountRow(
                    title =
                        stringResource(
                            R.string.settings_title_signed_in,
                            name,
                        ),
                    description = stringResource(R.string.settings_desc_signed_in),
                    actionLabel = stringResource(R.string.settings_action_sign_out),
                    onClick = onSignOut,
                )
            } else {
                AccountRow(
                    title = stringResource(R.string.settings_title_sign_in),
                    description = stringResource(R.string.settings_desc_guest),
                    actionLabel = stringResource(R.string.settings_action_sign_in),
                    onClick = onSignIn,
                )
            }
        }
    }
}

/** Settings-style account row: person bubble, title + description, pill action. */
@Composable
private fun AccountRow(
    title: String,
    description: String,
    actionLabel: String,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .background(
                        brush =
                            Brush.verticalGradient(
                                colors = listOf(HomeTheme.barDeepTop, HomeTheme.barDeepBottom),
                            ),
                        shape = CircleShape,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            HomeIcon(
                kind = HomeIconKind.CHARACTER,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = HomeTheme.premiumTitleStyle,
                color = HomeTheme.textPrimary,
                maxLines = 2,
            )
            Text(
                text = description,
                style = HomeTheme.premiumBodyStyle,
                color = HomeTheme.textSecondary,
                maxLines = 2,
            )
        }
        NavyPillButton(label = actionLabel, onClick = onClick)
    }
}

@Composable
private fun NavyPillButton(
    label: String,
    onClick: () -> Unit,
) {
    val interaction = rememberPressInteraction()
    Box(
        modifier =
            Modifier
                .background(
                    brush =
                        Brush.verticalGradient(
                            colors = listOf(HomeTheme.barDeepTop, HomeTheme.barDeepBottom),
                        ),
                    shape = RoundedCornerShape(14.dp),
                ).pressScale(interaction, pressedScale = 0.97f)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = HomeTheme.premiumUpgradeStyle,
            color = Color.White,
            maxLines = 1,
        )
    }
}

/** About section copied from Settings: version, privacy policy, sound credits. */
@Composable
private fun AboutCard() {
    val context = LocalContext.current

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    Surface(
        shape = RoundedCornerShape(HomeTheme.cardCorner),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.settings_section_about),
                style = HomeTheme.secondaryLabel,
                color = HomeTheme.textSecondary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            AboutRow(
                title = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                description = stringResource(R.string.about_tagline),
            )
            ProfileDivider()
            AboutRow(
                title = stringResource(R.string.settings_title_privacy),
                description = stringResource(R.string.settings_desc_privacy),
                actionLabel = stringResource(R.string.settings_action_view),
                onClick = { openUrl(PRIVACY_POLICY_URL) },
            )
            ProfileDivider()
            AboutRow(
                title = stringResource(R.string.settings_title_sound_credits),
                description = stringResource(R.string.settings_desc_sound_credits),
                actionLabel = stringResource(R.string.settings_action_view),
                onClick = { openUrl(SOUND_CREDITS_URL) },
            )
        }
    }
}

@Composable
private fun AboutRow(
    title: String,
    description: String,
    actionLabel: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = HomeTheme.premiumTitleStyle,
                color = HomeTheme.textPrimary,
                maxLines = 1,
            )
            Text(
                text = description,
                style = HomeTheme.premiumBodyStyle,
                color = HomeTheme.textSecondary,
                maxLines = 2,
            )
        }
        if (actionLabel != null && onClick != null) {
            NavyPillButton(label = actionLabel, onClick = onClick)
        }
    }
}

@Composable
private fun ProfileDivider() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .height(1.dp)
                .background(HomeTheme.textPrimary.copy(alpha = 0.08f)),
    )
}

private const val PRIVACY_POLICY_URL = "https://turn-b4f1c.web.app/privacy-policy.html"
private const val SOUND_CREDITS_URL = "https://kenney.nl/assets/interface-sounds"

@Composable
private fun PremiumCard(
    isPremium: Boolean,
    onUpgradeClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(HomeTheme.cardCorner),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(42.dp)
                        .background(
                            brush =
                                Brush.verticalGradient(
                                    colors = listOf(HomeTheme.premiumCrownTop, HomeTheme.premiumCrownBottom),
                                ),
                            shape = CircleShape,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                HomeIcon(
                    kind = HomeIconKind.CROWN,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                TierChip(isPremium = isPremium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.premium_title),
                    style = HomeTheme.premiumTitleStyle,
                    color = HomeTheme.premiumTitle,
                    maxLines = 1,
                )
                Text(
                    text =
                        if (isPremium) {
                            stringResource(R.string.profile_premium_active)
                        } else {
                            stringResource(R.string.home_premium_subtitle)
                        },
                    style = HomeTheme.premiumBodyStyle,
                    color = HomeTheme.premiumBody,
                    maxLines = 2,
                )
            }
            if (!isPremium) {
                UpgradeMiniButton(onClick = onUpgradeClick)
            }
        }
    }
}

/** Membership tier chip: gold PREMIUM, or REGULAR USER when not purchased. */
@Composable
private fun TierChip(isPremium: Boolean) {
    Box(
        modifier =
            Modifier
                .background(
                    brush =
                        if (isPremium) {
                            Brush.verticalGradient(
                                colors = listOf(HomeTheme.premiumCrownTop, HomeTheme.premiumCrownBottom),
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFE8E4F2), Color(0xFFD5CFE4)),
                            )
                        },
                    shape = RoundedCornerShape(8.dp),
                ).padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text =
                if (isPremium) {
                    stringResource(R.string.profile_tier_premium)
                } else {
                    stringResource(R.string.profile_tier_regular)
                },
            style = HomeTheme.premiumUpgradeStyle.copy(fontSize = 10.sp, lineHeight = 13.sp),
            color = if (isPremium) HomeTheme.premiumTitle else HomeTheme.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun UpgradeMiniButton(onClick: () -> Unit) {
    val interaction = rememberPressInteraction()
    Box(
        modifier =
            Modifier
                .background(
                    brush =
                        Brush.verticalGradient(
                            colors = listOf(HomeTheme.premiumUpgradeTop, HomeTheme.premiumUpgradeBottom),
                        ),
                    shape = RoundedCornerShape(18.dp),
                ).pressScale(interaction, pressedScale = 0.97f)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.home_premium_upgrade),
            style = HomeTheme.premiumUpgradeStyle,
            color = Color.White,
            maxLines = 1,
        )
    }
}
