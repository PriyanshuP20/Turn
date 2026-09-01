package com.littlebridge.turn.app

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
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
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onPlayClick = {
                    navController.navigate(Routes.LEVELS)
                },
                onLevelsClick = {
                    navController.navigate(Routes.LEVELS)
                },
                onSettingsClick = {
                    navController.navigate(Routes.SETTINGS)
                },
                onStatsClick = {
                    navController.navigate(Routes.STATS)
                },
                onDailyClick = {
                    navController.navigate(Routes.DAILY)
                },
                onEndlessClick = {
                    navController.navigate(Routes.ENDLESS)
                },
                onCreateClick = {
                    navController.navigate(Routes.CUSTOM)
                },
                onCharactersClick = {
                    navController.navigate(Routes.CHARACTERS)
                },
                onPremiumClick = {
                    navController.navigate(Routes.PREMIUM)
                },
            )
        }

        composable(Routes.LEVELS) {
            LevelSelectScreen(
                onLevelClick = { levelId ->
                    navController.navigate(Routes.game(levelId))
                },
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(navArgument("levelId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getString("levelId") ?: "level_001"
            GameScreen(
                levelId = levelId,
                onBackClick = {
                    navController.popBackStack()
                },
                onNextLevel = {
                    val levelNumber = levelId.removePrefix("level_").toIntOrNull() ?: 1
                    val nextLevelId = "level_%03d".format((levelNumber + 1).coerceAtMost(100))
                    navController.navigate(Routes.game(nextLevelId)) {
                        popUpTo(Routes.game(levelId)) { inclusive = true }
                    }
                },
                onSettingsClick = {
                    navController.navigate(Routes.SETTINGS)
                },
                onPremiumClick = {
                    navController.navigate(Routes.PREMIUM)
                },
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onCharactersClick = {
                    navController.navigate(Routes.CHARACTERS)
                },
                onPremiumClick = {
                    navController.navigate(Routes.PREMIUM)
                },
            )
        }

        composable(Routes.STATS) {
            StatsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAchievementsClick = {
                    navController.navigate(Routes.ACHIEVEMENTS)
                },
            )
        }

        composable(Routes.ACHIEVEMENTS) {
            AchievementsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.DAILY) {
            DailyScreen(
                onPlayClick = {
                    navController.navigate(Routes.game("daily"))
                },
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.ENDLESS) {
            EndlessScreen(
                onPlayClick = {
                    navController.navigate(Routes.game("endless"))
                },
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.CUSTOM) {
            CustomLevelsScreen(
                onPlayLevel = {
                    navController.navigate(Routes.game(PendingGame.level?.id ?: "custom"))
                },
                onCreateClick = {
                    navController.navigate(Routes.EDITOR)
                },
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.EDITOR) {
            EditorScreen(
                onSaved = {
                    navController.popBackStack(Routes.CUSTOM, inclusive = false)
                },
                onPlayInLab = {
                    navController.navigate(Routes.game("sandbox"))
                },
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.CHARACTERS) {
            CharactersScreen(
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.PREMIUM) {
            PremiumScreenContainer(
                onDismiss = {
                    navController.popBackStack()
                },
            )
        }
    }
}
