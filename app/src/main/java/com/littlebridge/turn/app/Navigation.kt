package com.littlebridge.turn.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import com.littlebridge.turn.data.analytics.ScreenTracker
import com.littlebridge.turn.presentation.achievements.AchievementsScreen
import com.littlebridge.turn.presentation.characters.CharactersScreen
import com.littlebridge.turn.presentation.custom.CustomLevelsScreen
import com.littlebridge.turn.presentation.daily.DailyScreen
import com.littlebridge.turn.presentation.editor.EditorScreen
import com.littlebridge.turn.presentation.endless.EndlessScreen
import com.littlebridge.turn.presentation.game.GameScreen
import com.littlebridge.turn.presentation.home.HomeScreen
import com.littlebridge.turn.presentation.levels.LevelSelectScreen
import com.littlebridge.turn.presentation.monetization.PremiumScreenContainer
import com.littlebridge.turn.presentation.profile.ProfileScreen
import com.littlebridge.turn.presentation.settings.SettingsScreen

object Routes {
    const val HOME = "home"
    const val LEVELS = "levels"
    const val GAME = "game/{levelId}"
    const val SETTINGS = "settings"
    const val ACHIEVEMENTS = "achievements"
    const val DAILY = "daily"
    const val ENDLESS = "endless"
    const val CUSTOM = "custom"
    const val EDITOR = "editor"
    const val CHARACTERS = "characters"
    const val PREMIUM = "premium"
    const val PROFILE = "profile"
    const val CAMPAIGN_COMPLETE = "campaign_complete"

    fun game(levelId: String) = "game/$levelId"
}

/**
 * Navigate to a static (argument-less) destination without stacking
 * duplicates. Rapid taps during transitions used to pile up identical
 * entries and race pops until the NavHost rendered nothing (gray screen
 * recoverable only by restart) — with single-top, re-tapping the current
 * screen is a no-op and the stack can never corrupt that way.
 */
private fun NavHostController.navigateSingleTop(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}

/**
 * Pop only when something sits above the start destination.
 * Bare popBackStack() happily pops the start destination too — a stale tap
 * landing mid-transition could empty the whole stack, leaving a NavHost
 * with nothing to render (gray screen, restart-only recovery).
 */
private fun NavHostController.popBackStackSafe(): Boolean {
    if (previousBackStackEntry == null) return false
    return popBackStack()
}

@Composable
fun TurnNavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val app = context.turnApp

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = Modifier.fillMaxSize(),
    ) {
        composable(Routes.HOME) {
            TrackScreen("home", app.analytics)
            HomeScreen(
                onPlayClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "home_play"))
                    navController.navigateSingleTop(Routes.LEVELS)
                },
                onLevelsClick = {
                    app.analytics.log(AnalyticsEvents.HOME_MODE_TAP, mapOf("mode" to "levels"))
                    navController.navigateSingleTop(Routes.LEVELS)
                },
                onSettingsClick = {
                    app.analytics.log(AnalyticsEvents.HOME_SECONDARY_TAP, mapOf("item" to "settings"))
                    navController.navigateSingleTop(Routes.SETTINGS)
                },
                onStatsClick = {
                    app.analytics.log(AnalyticsEvents.HOME_SECONDARY_TAP, mapOf("item" to "stats"))
                    navController.navigateSingleTop(Routes.PROFILE)
                },
                onDailyClick = {
                    app.analytics.log(AnalyticsEvents.HOME_MODE_TAP, mapOf("mode" to "daily"))
                    navController.navigateSingleTop(Routes.DAILY)
                },
                onEndlessClick = {
                    app.analytics.log(AnalyticsEvents.HOME_MODE_TAP, mapOf("mode" to "endless"))
                    navController.navigateSingleTop(Routes.ENDLESS)
                },
                onCreateClick = {
                    app.analytics.log(AnalyticsEvents.HOME_SECONDARY_TAP, mapOf("item" to "create"))
                    navController.navigateSingleTop(Routes.CUSTOM)
                },
                onCharactersClick = {
                    app.analytics.log(AnalyticsEvents.HOME_SECONDARY_TAP, mapOf("item" to "characters"))
                    navController.navigateSingleTop(Routes.CHARACTERS)
                },
                onPremiumClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "home_premium"))
                    navController.navigateSingleTop(Routes.PREMIUM)
                },
                onProfileClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "home_profile"))
                    navController.navigateSingleTop(Routes.PROFILE)
                },
            )
        }

        composable(Routes.LEVELS) {
            TrackScreen("levels", app.analytics)
            LevelSelectScreen(
                onLevelClick = { levelId ->
                    val levelNum = levelId.removePrefix("level_").toIntOrNull() ?: 1
                    val world = ((levelNum - 1) / 10) + 1
                    app.analytics.log(
                        AnalyticsEvents.LEVEL_SELECTED,
                        mapOf("level" to levelId, "world" to world),
                    )
                    navController.navigate(Routes.game(levelId))
                },
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "levels_back"))
                    navController.popBackStackSafe()
                },
            )
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(navArgument("levelId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getString("levelId") ?: "level_001"
            TrackScreen("game", app.analytics)
            GameScreen(
                levelId = levelId,
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "game_back", "level" to levelId))
                    navController.popBackStackSafe()
                },
                onNextLevel = {
                    app.analytics.log(AnalyticsEvents.NEXT_LEVEL_TAP, mapOf("level" to levelId))
                    // FX-68: a challenge validated for this board must not leak
                    // into the next one. Consume it exactly once here.
                    PendingGame.consumeChallenge()
                    val levelNumber = levelId.removePrefix("level_").toIntOrNull() ?: 1
                    if (levelNumber >= 100) {
                        // Last campaign level — celebrate instead of replaying it.
                        navController.navigate(Routes.CAMPAIGN_COMPLETE) {
                            popUpTo(Routes.game(levelId)) { inclusive = true }
                        }
                    } else {
                        val nextLevelId = "level_%03d".format(levelNumber + 1)
                        navController.navigate(Routes.game(nextLevelId)) {
                            popUpTo(Routes.game(levelId)) { inclusive = true }
                        }
                    }
                },
                onSettingsClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "game_settings"))
                    navController.navigateSingleTop(Routes.SETTINGS)
                },
                onPremiumClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "game_premium"))
                    navController.navigateSingleTop(Routes.PREMIUM)
                },
            )
        }

        composable(Routes.SETTINGS) {
            TrackScreen("settings", app.analytics)
            SettingsScreen(
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "settings_back"))
                    navController.popBackStackSafe()
                },
                onCharactersClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "settings_characters"))
                    navController.navigateSingleTop(Routes.CHARACTERS)
                },
                onPremiumClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "settings_premium"))
                    navController.navigateSingleTop(Routes.PREMIUM)
                },
            )
        }

        composable(Routes.ACHIEVEMENTS) {
            TrackScreen("achievements", app.analytics)
            AchievementsScreen(
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "achievements_back"))
                    navController.popBackStackSafe()
                },
            )
        }

        composable(Routes.DAILY) {
            TrackScreen("daily", app.analytics)
            DailyScreen(
                onPlayClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "daily_play"))
                    navController.navigate(Routes.game("daily"))
                },
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "daily_back"))
                    navController.popBackStackSafe()
                },
            )
        }

        composable(Routes.ENDLESS) {
            TrackScreen("endless", app.analytics)
            EndlessScreen(
                onPlayClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "endless_play"))
                    navController.navigate(Routes.game("endless"))
                },
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "endless_back"))
                    navController.popBackStackSafe()
                },
            )
        }

        composable(Routes.CUSTOM) {
            TrackScreen("custom", app.analytics)
            CustomLevelsScreen(
                onPlayLevel = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "custom_play"))
                    navController.navigate(Routes.game(PendingGame.level?.id ?: "custom"))
                },
                onCreateClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "custom_create"))
                    navController.navigateSingleTop(Routes.EDITOR)
                },
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "custom_back"))
                    navController.popBackStackSafe()
                },
            )
        }

        composable(Routes.EDITOR) {
            TrackScreen("editor", app.analytics)
            EditorScreen(
                onSaved = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "editor_saved"))
                    navController.popBackStack(Routes.CUSTOM, inclusive = false)
                },
                onPlayInLab = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "editor_play_lab"))
                    navController.navigate(Routes.game("sandbox"))
                },
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "editor_back"))
                    navController.popBackStackSafe()
                },
            )
        }

        composable(Routes.CHARACTERS) {
            TrackScreen("characters", app.analytics)
            CharactersScreen(
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "characters_back"))
                    navController.popBackStackSafe()
                },
            )
        }

        composable(Routes.CAMPAIGN_COMPLETE) {
            TrackScreen("campaign_complete", app.analytics)
            com.littlebridge.turn.presentation.complete.CampaignCompleteScreen(
                onEndless = {
                    // The celebration is a one-shot — pop it so back never
                    // returns to it from the destination it leads to.
                    navController.navigate(Routes.ENDLESS) {
                        launchSingleTop = true
                        popUpTo(Routes.CAMPAIGN_COMPLETE) { inclusive = true }
                    }
                },
                onJourney = {
                    navController.navigate(Routes.LEVELS) {
                        launchSingleTop = true
                        popUpTo(Routes.CAMPAIGN_COMPLETE) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.PREMIUM) {
            TrackScreen("premium", app.analytics)
            PremiumScreenContainer(
                onDismiss = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "premium_dismiss"))
                    navController.popBackStackSafe()
                },
            )
        }

        composable(Routes.PROFILE) {
            TrackScreen("profile", app.analytics)
            ProfileScreen(
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "profile_back"))
                    navController.popBackStackSafe()
                },
                onUpgradeClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "profile_premium"))
                    navController.navigateSingleTop(Routes.PREMIUM)
                },
                onAchievementsClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "profile_achievements"))
                    navController.navigateSingleTop(Routes.ACHIEVEMENTS)
                },
            )
        }
    }
}

/**
 * Tracks screen view + exit duration via [ScreenTracker].
 * Place inside each composable destination — the tracker fires
 * SCREEN_VIEW on enter and SCREEN_EXIT on dispose.
 */
@Composable
private fun TrackScreen(
    screenName: String,
    analytics: com.littlebridge.turn.data.analytics.Analytics,
) {
    val tracker = remember { ScreenTracker(analytics, screenName) }
    DisposableEffect(screenName) {
        tracker.enter()
        onDispose { tracker.exit() }
    }
}
