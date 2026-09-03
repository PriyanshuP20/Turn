package com.littlebridge.turn.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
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
import com.littlebridge.turn.presentation.settings.SettingsScreen
import com.littlebridge.turn.presentation.stats.StatsScreen

object Routes {
    const val HOME = "home"
    const val LEVELS = "levels"
    const val GAME = "game/{levelId}"
    const val SETTINGS = "settings"
    const val STATS = "stats"
    const val ACHIEVEMENTS = "achievements"
    const val DAILY = "daily"
    const val ENDLESS = "endless"
    const val CUSTOM = "custom"
    const val EDITOR = "editor"
    const val CHARACTERS = "characters"
    const val PREMIUM = "premium"

    fun game(levelId: String) = "game/$levelId"
}

@Composable
fun TurnNavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val app = context.turnApp

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
    ) {
        composable(Routes.HOME) {
            TrackScreen("home", app.analytics)
            HomeScreen(
                onPlayClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "home_play"))
                    navController.navigate(Routes.LEVELS)
                },
                onLevelsClick = {
                    app.analytics.log(AnalyticsEvents.HOME_MODE_TAP, mapOf("mode" to "levels"))
                    navController.navigate(Routes.LEVELS)
                },
                onSettingsClick = {
                    app.analytics.log(AnalyticsEvents.HOME_SECONDARY_TAP, mapOf("item" to "settings"))
                    navController.navigate(Routes.SETTINGS)
                },
                onStatsClick = {
                    app.analytics.log(AnalyticsEvents.HOME_SECONDARY_TAP, mapOf("item" to "stats"))
                    navController.navigate(Routes.STATS)
                },
                onDailyClick = {
                    app.analytics.log(AnalyticsEvents.HOME_MODE_TAP, mapOf("mode" to "daily"))
                    navController.navigate(Routes.DAILY)
                },
                onEndlessClick = {
                    app.analytics.log(AnalyticsEvents.HOME_MODE_TAP, mapOf("mode" to "endless"))
                    navController.navigate(Routes.ENDLESS)
                },
                onCreateClick = {
                    app.analytics.log(AnalyticsEvents.HOME_SECONDARY_TAP, mapOf("item" to "create"))
                    navController.navigate(Routes.CUSTOM)
                },
                onCharactersClick = {
                    app.analytics.log(AnalyticsEvents.HOME_SECONDARY_TAP, mapOf("item" to "characters"))
                    navController.navigate(Routes.CHARACTERS)
                },
                onPremiumClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "home_premium"))
                    navController.navigate(Routes.PREMIUM)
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
                    navController.popBackStack()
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
                    navController.popBackStack()
                },
                onNextLevel = {
                    app.analytics.log(AnalyticsEvents.NEXT_LEVEL_TAP, mapOf("level" to levelId))
                    val levelNumber = levelId.removePrefix("level_").toIntOrNull() ?: 1
                    val nextLevelId = "level_%03d".format((levelNumber + 1).coerceAtMost(100))
                    navController.navigate(Routes.game(nextLevelId)) {
                        popUpTo(Routes.game(levelId)) { inclusive = true }
                    }
                },
                onSettingsClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "game_settings"))
                    navController.navigate(Routes.SETTINGS)
                },
                onPremiumClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "game_premium"))
                    navController.navigate(Routes.PREMIUM)
                },
            )
        }

        composable(Routes.SETTINGS) {
            TrackScreen("settings", app.analytics)
            SettingsScreen(
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "settings_back"))
                    navController.popBackStack()
                },
                onCharactersClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "settings_characters"))
                    navController.navigate(Routes.CHARACTERS)
                },
                onPremiumClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "settings_premium"))
                    navController.navigate(Routes.PREMIUM)
                },
            )
        }

        composable(Routes.STATS) {
            TrackScreen("stats", app.analytics)
            StatsScreen(
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "stats_back"))
                    navController.popBackStack()
                },
                onAchievementsClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "stats_achievements"))
                    navController.navigate(Routes.ACHIEVEMENTS)
                },
            )
        }

        composable(Routes.ACHIEVEMENTS) {
            TrackScreen("achievements", app.analytics)
            AchievementsScreen(
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "achievements_back"))
                    navController.popBackStack()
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
                    navController.popBackStack()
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
                    navController.popBackStack()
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
                    navController.navigate(Routes.EDITOR)
                },
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "custom_back"))
                    navController.popBackStack()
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
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.CHARACTERS) {
            TrackScreen("characters", app.analytics)
            CharactersScreen(
                onBackClick = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "characters_back"))
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.PREMIUM) {
            TrackScreen("premium", app.analytics)
            PremiumScreenContainer(
                onDismiss = {
                    app.analytics.log(AnalyticsEvents.NAVIGATION_TAP, mapOf("action" to "premium_dismiss"))
                    navController.popBackStack()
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
