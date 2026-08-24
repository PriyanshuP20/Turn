package com.example.turn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.turn.app.TurnNavGraph
import com.example.turn.ui.theme.TurnTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TurnTheme {
                val navController = rememberNavController()
                TurnNavGraph(navController = navController)
            }
        }
    }
}
