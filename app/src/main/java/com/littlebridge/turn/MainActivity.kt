package com.littlebridge.turn

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import com.littlebridge.turn.app.Routes
import com.littlebridge.turn.app.TurnNavGraph
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.ui.theme.LocalBackgroundTheme
import com.littlebridge.turn.ui.theme.LocalHighContrast
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.TurnTheme

class MainActivity : ComponentActivity() {
    private var soundLifecycleObserver: LifecycleEventObserver? = null
    private var pendingDailyNav = false

    override fun onDestroy() {
        // Free the audio pool + abandon focus at teardown (task 1.10).
        // Guarded so a never-touched SoundManager is not lazily built here.
        if (turnApp.soundManagerInitialized) turnApp.soundManager.release()
        soundLifecycleObserver?.let { lifecycle.removeObserver(it) }
        soundLifecycleObserver = null
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Dark native splash (task 1.13): must run before super.onCreate so
        // the first frame is the dark splash, never a white flash.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Deep link from daily reminder notification (task 5.1).
        checkDailyIntent(intent)

        // Audio hygiene (task 1.10): pause our SoundPool effects when the
        // app leaves the foreground; resume when it returns.
        val soundManager = turnApp.soundManager
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START -> soundManager.setBackgrounded(false)
                    Lifecycle.Event.ON_STOP -> soundManager.setBackgrounded(true)
                    else -> Unit
                }
            }
        lifecycle.addObserver(observer)
        soundLifecycleObserver = observer

        // Track current Activity for ad display (full-screen ads need an Activity)
        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> turnApp.currentAdActivity = this
                    Lifecycle.Event.ON_PAUSE -> {
                        if (turnApp.currentAdActivity === this) {
                            turnApp.currentAdActivity = null
                        }
                    }
                    else -> Unit
                }
            },
        )

        // Request UMP consent on first launch (GDPR/CCPA compliance for ads)
        lifecycleScope.launch {
            turnApp.adsManager.consentManager().requestConsent(this@MainActivity)
        }

        // Reset selected character if its ad-unlock has expired (3h limit)
        lifecycleScope.launch {
            SettingsRepository(this@MainActivity).cleanupExpiredSelection()
        }

        setContent {
            TurnTheme {
                val settingsRepository = turnApp.settingsRepository
                // Reduced motion (task 3.6): honor both the in-app setting
                // AND the system "remove animations" accessibility toggles
                // (animator duration scale 0 → no motion, full stop).
                val reducedMotionSetting by settingsRepository.reducedMotion.collectAsState(initial = false)
                val systemAnimationsOff =
                    remember {
                        Settings.Global.getFloat(
                            contentResolver,
                            Settings.Global.ANIMATOR_DURATION_SCALE,
                            1f,
                        ) == 0f
                    }
                val reducedMotion = reducedMotionSetting || systemAnimationsOff
                val highContrast by settingsRepository.highContrast.collectAsState(initial = false)
                val savedTheme by settingsRepository.theme.collectAsState(initial = "midnight")
                val progressRepository = remember { ProgressRepository(this) }
                val completedLevels by progressRepository.completedLevelNumbers.collectAsState(initial = emptySet())
                val worlds = SettingsRepository.completedWorlds(completedLevels)
                // Board collectibles (doc: "Board Collectibles"): worlds unlock worlds.
                val unlockedTheme =
                    when {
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
                    // Consume deep-link from notification (task 5.1).
                    if (pendingDailyNav) {
                        pendingDailyNav = false
                        navController.navigate(Routes.DAILY)
                    }
                    TurnNavGraph(navController = navController)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        checkDailyIntent(intent)
    }

    private fun checkDailyIntent(intent: Intent?) {
        if (intent?.action == "com.littlebridge.turn.DAILY") {
            pendingDailyNav = true
        }
    }
}
