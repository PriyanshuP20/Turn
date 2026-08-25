package com.littlebridge.turn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import com.littlebridge.turn.app.TurnNavGraph
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.ui.theme.LocalBackgroundTheme
import com.littlebridge.turn.ui.theme.LocalHighContrast
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.TurnTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TurnTheme {
                val settingsRepository = turnApp.settingsRepository
                val reducedMotion by settingsRepository.reducedMotion.collectAsState(initial = false)
                val highContrast by settingsRepository.highContrast.collectAsState(initial = false)
                val savedTheme by settingsRepository.theme.collectAsState(initial = "midnight")
                val progressRepository = remember { ProgressRepository(this) }
                val completedLevels by progressRepository.completedLevelNumbers.collectAsState(initial = emptySet())
                val worlds = completedLevels
                    .groupBy { (it - 1) / 5 }
                    .count { (_, levels) -> levels.size >= 5 }
                // Board collectibles (doc: "Board Collectibles"): worlds unlock worlds.
                val unlockedTheme = when {
                    savedTheme == "sunset" && worlds >= 3 -> "sunset"
                    savedTheme == "aurora" && worlds >= 1 -> "aurora"
                    else -> "midnight"
                }

                CompositionLocalProvider(
                    LocalReducedMotion provides reducedMotion,
                    LocalHighContrast provides highContrast,
                    LocalBackgroundTheme provides unlockedTheme,
                ) {
                    val navController = rememberNavController()
                    TurnNavGraph(navController = navController)
                }
            }
        }
    }
}
