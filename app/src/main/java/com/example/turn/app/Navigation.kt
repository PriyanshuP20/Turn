package com.example.turn.app

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.turn.presentation.game.GameScreen
import com.example.turn.presentation.home.HomeScreen
import com.example.turn.presentation.levels.LevelSelectScreen
import com.example.turn.presentation.settings.SettingsScreen
import com.example.turn.presentation.stats.StatsScreen

object Routes {
    const val HOME = "home"
    const val LEVELS = "levels"
    const val GAME = "game/{levelId}"
    const val SETTINGS = "settings"
    const val STATS = "stats"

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
                    val nextLevelId = "level_%03d".format((levelNumber + 1).coerceAtMost(30))
                    navController.navigate(Routes.game(nextLevelId)) {
                        popUpTo(Routes.game(levelId)) { inclusive = true }
                    }
                },
                onSettingsClick = {
                    navController.navigate(Routes.SETTINGS)
                },
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.STATS) {
            StatsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }
    }
}
