package com.example.turn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.example.turn.app.TurnNavGraph
import com.example.turn.app.turnApp
import com.example.turn.ui.theme.LocalHighContrast
import com.example.turn.ui.theme.LocalReducedMotion
import com.example.turn.ui.theme.TurnTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TurnTheme {
                val settingsRepository = turnApp.settingsRepository
                val reducedMotion by settingsRepository.reducedMotion.collectAsState(initial = false)
                val highContrast by settingsRepository.highContrast.collectAsState(initial = false)

                CompositionLocalProvider(
                    LocalReducedMotion provides reducedMotion,
                    LocalHighContrast provides highContrast,
                ) {
                    val navController = rememberNavController()
                    TurnNavGraph(navController = navController)
                }
            }
        }
    }
}
