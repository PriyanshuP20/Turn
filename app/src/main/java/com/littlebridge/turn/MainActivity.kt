package com.littlebridge.turn

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.littlebridge.turn.app.Routes
import com.littlebridge.turn.app.TurnNavGraph
import com.littlebridge.turn.app.turnApp
import com.littlebridge.turn.data.ads.core.AdPlacement
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.update.PackageVersionProvider
import com.littlebridge.turn.data.update.UpdateChecker
import com.littlebridge.turn.data.update.UpdateConfigRepository
import com.littlebridge.turn.data.update.UpdateManager
import com.littlebridge.turn.data.update.UpdateUiState
import com.littlebridge.turn.presentation.update.ForceUpdateBottomSheet
import com.littlebridge.turn.presentation.update.SoftUpdateDialog
import com.littlebridge.turn.presentation.update.UpdateDownloadBanner
import com.littlebridge.turn.presentation.update.UpdateOverlayHost
import com.littlebridge.turn.presentation.update.UpdateReadySnackbar
import com.littlebridge.turn.ui.perf.FrameTimeQaMonitor
import com.littlebridge.turn.ui.theme.LocalBackgroundTheme
import com.littlebridge.turn.ui.theme.LocalHighContrast
import com.littlebridge.turn.ui.theme.LocalReducedMotion
import com.littlebridge.turn.ui.theme.TurnTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var soundLifecycleObserver: LifecycleEventObserver? = null

    // Compose state: a warm-start write must recompose the nav host, and
    // the navigate itself must run after the graph exists (LaunchedEffect).
    private var pendingDailyNav by mutableStateOf(false)
    private var updateFetchScheduled = false
    private var consentRequested = false
    private lateinit var updateManager: UpdateManager

    override fun onDestroy() {
        if (turnApp.soundManagerInitialized) turnApp.soundManager.release()
        soundLifecycleObserver?.let { lifecycle.removeObserver(it) }
        soundLifecycleObserver = null
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkDailyIntent(intent)

        // Audio hygiene (task 1.10)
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

        // Track current Activity for ad display
        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> {
                        turnApp.currentAdActivity = this
                    }

                    Lifecycle.Event.ON_PAUSE -> {
                        if (turnApp.currentAdActivity === this) {
                            turnApp.currentAdActivity = null
                        }
                    }

                    else -> {
                        Unit
                    }
                }
            },
        )

        // ── App Update System (PRD: Remote-Controlled App Update System) ──
        val versionProvider = PackageVersionProvider(this)
        updateManager =
            UpdateManager(
                configRepository = UpdateConfigRepository(this),
                checker = UpdateChecker(versionProvider),
                versionProvider = versionProvider,
                context = this,
            )

        // Initial evaluation from cached config. The network fetch is deferred
        // to the first RESUME so it cannot delay cold-start composition (P1-10).
        updateManager.evaluate()

        // Re-evaluate on resume (PRD §12 — especially after returning from Play Store)
        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> {
                        updateManager.recheck()
                        if (!updateFetchScheduled) {
                            updateFetchScheduled = true
                            lifecycleScope.launch { updateManager.fetchAndEvaluate() }
                        }
                        if (!consentRequested) {
                            consentRequested = true
                            // AdsManager.preload() is itself consent-gated (Task 3).
                            lifecycleScope.launch {
                                val granted =
                                    turnApp.adsManager.consentManager().requestConsent(this@MainActivity)
                                if (granted) turnApp.adsManager.preload(AdPlacement.LEVEL_COMPLETE)
                            }
                        }
                        // Bounded UMP retry after a transient failure; the
                        // consent flow stays false until a decision succeeds.
                        lifecycleScope.launch {
                            turnApp.adsManager.consentManager().retryConsentIfNeeded(this@MainActivity)
                        }
                    }

                    else -> {
                        Unit
                    }
                }
            },
        )

        // Resume in-progress immediate update if Activity was recreated (PRD §34)
        updateManager.resumeUpdateIfNeeded(this)

        // Observe flexible downloads — recovers DOWNLOADING / DOWNLOADED
        // states that began before this process existed.
        updateManager.observeFlexibleInstall()

        // Reset selected character if its ad-unlock has expired
        lifecycleScope.launch {
            SettingsRepository(this@MainActivity).cleanupExpiredSelection()
        }

        setContent {
            TurnTheme {
                // Debug/QA frame-time telemetry (no-op in release builds).
                FrameTimeQaMonitor()
                val settingsRepository = turnApp.settingsRepository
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
                val unlockedTheme =
                    when {
                        savedTheme == "sunset" && worlds >= 3 -> "sunset"
                        savedTheme == "aurora" && worlds >= 1 -> "aurora"
                        else -> "midnight"
                    }

                // ── Update enforcement layer (PRD §27) ──
                val updateState by updateManager.state.collectAsState()
                var softUpdateDismissed by remember { mutableStateOf(false) }
                var installSnackbarDismissed by remember { mutableStateOf(false) }

                CompositionLocalProvider(
                    LocalReducedMotion provides reducedMotion,
                    LocalHighContrast provides highContrast,
                    LocalBackgroundTheme provides unlockedTheme,
                ) {
                    val navController = rememberNavController()
                    // Daily deep link (notification open): navigate in a
                    // side effect so the NavHost graph exists first — calling
                    // navigate() during composition crashes on cold start,
                    // and a plain-var flag never re-fired on warm start.
                    if (pendingDailyNav) {
                        LaunchedEffect(Unit) {
                            pendingDailyNav = false
                            navController.navigate(Routes.DAILY)
                        }
                    }
                    // Update overlays render above navigation. A mandatory
                    // update also hides the nav subtree from TalkBack so focus
                    // cannot escape behind the blocker (PRD §27, §28).
                    UpdateOverlayHost(
                        hideContentBehind = updateState is UpdateUiState.ForceUpdate,
                        content = { TurnNavGraph(navController = navController) },
                        overlay = {
                            when (val state = updateState) {
                                is UpdateUiState.ForceUpdate -> {
                                    ForceUpdateBottomSheet(
                                        currentVersionName = state.currentVersionName,
                                        updateAttempted = updateManager.wasUpdateAttempted(),
                                        onUpdateClick = {
                                            lifecycleScope.launch {
                                                val success = updateManager.startUpdate(this@MainActivity)
                                                // State will re-evaluate on resume; the sheet stays
                                            }
                                        },
                                    )
                                }

                                is UpdateUiState.SoftUpdate -> {
                                    if (!softUpdateDismissed) {
                                        SoftUpdateDialog(
                                            currentVersionName = state.currentVersionName,
                                            onUpdateClick = {
                                                softUpdateDismissed = true
                                                lifecycleScope.launch {
                                                    updateManager.startUpdate(this@MainActivity)
                                                }
                                            },
                                            onLaterClick = {
                                                softUpdateDismissed = true
                                            },
                                        )
                                    }
                                }

                                is UpdateUiState.Downloading -> {
                                    UpdateDownloadBanner(progress = state.progress)
                                }

                                is UpdateUiState.Downloaded -> {
                                    if (!installSnackbarDismissed) {
                                        UpdateReadySnackbar(
                                            onRestartClick = { updateManager.completeUpdate() },
                                            onLaterClick = { installSnackbarDismissed = true },
                                        )
                                    }
                                }

                                else -> {
                                    Unit
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // FX-77: reconcile entitlement/expiry after returning from Play.
        turnApp.onMainActivityResumed()
        // Re-evaluate update status after returning from Play Store (PRD §11, §12)
        if (::updateManager.isInitialized) {
            updateManager.recheck()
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
