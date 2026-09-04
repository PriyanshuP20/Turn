package com.littlebridge.turn.app

import android.app.Application
import com.littlebridge.turn.BuildConfig
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.littlebridge.turn.data.ads.analytics.AdAnalytics
import com.littlebridge.turn.data.ads.analytics.FirebaseAdEventLogger
import com.littlebridge.turn.data.ads.cache.AdCache
import com.littlebridge.turn.data.ads.consent.AdConsentManager
import com.littlebridge.turn.data.ads.core.AdsManager
import com.littlebridge.turn.data.ads.diagnostics.AdDiagnostics
import com.littlebridge.turn.data.ads.eligibility.AdEligibilityChecker
import com.littlebridge.turn.data.ads.entitlement.EntitlementRepository
import com.littlebridge.turn.data.ads.frequency.AdFrequencyTracker
import com.littlebridge.turn.data.ads.orchestrator.AdOrchestrator
import com.littlebridge.turn.data.ads.preload.AdPreloader
import com.littlebridge.turn.data.ads.providers.admob.AdMobProvider
import com.littlebridge.turn.data.ads.registry.AdProviderRegistry
import com.littlebridge.turn.data.ads.remoteconfig.AdRemoteConfig
import com.littlebridge.turn.data.ads.reward.RewardTransactionManager
import com.littlebridge.turn.data.ads.session.AdSessionTracker
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.daily.LeaderboardRepository
import com.littlebridge.turn.data.monetization.MonetizationManager
import com.littlebridge.turn.data.notifications.nudge.LocalNudgeScheduler
import com.littlebridge.turn.data.notifications.nudge.NotificationAnalytics
import com.littlebridge.turn.data.notifications.nudge.NotificationConfigRepository
import com.littlebridge.turn.data.notifications.nudge.NotificationPersistence
import com.littlebridge.turn.data.progress.ProgressRepository
import com.littlebridge.turn.data.progress.SettingsRepository
import com.littlebridge.turn.data.sync.CloudSyncRepository
import com.littlebridge.turn.ui.audio.HapticsManager
import com.littlebridge.turn.ui.audio.SoundManager
import com.littlebridge.turn.ui.theme.GameMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TurnApplication : Application() {
    /** App-lifetime scope for fire-and-forget work (auth at launch, sync). */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    val progressRepository: ProgressRepository by lazy { ProgressRepository(this) }

    /** Guest/Google identity (BACKEND_TRACKER §7 Phase B). */
    val authRepository: AuthRepository by lazy { AuthRepository(this) }

    /** Firebase Analytics + Crashlytics sink. */
    val analytics: Analytics by lazy { Analytics(this) }

    /** Cloud save / restore of the local DataStores (BACKEND_TRACKER §7 Phase C). */
    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(this, authRepository, analytics, applicationScope)
    }

    /** Daily puzzle global leaderboard (task 5.5). */
    val leaderboardRepository: LeaderboardRepository by lazy {
        LeaderboardRepository(authRepository, analytics, backendClient)
    }

    /** Community levels: upload, browse, like (task 5.7). */
    val communityRepository: com.littlebridge.turn.data.community.CommunityRepository by lazy {
        com.littlebridge.turn.data.community.CommunityRepository(authRepository, analytics, backendClient)
    }

    // --- Render backend integration (dynamic content + config) ---

    /** Shared HTTP client for all backend API calls. */
    val backendClient: com.littlebridge.turn.data.backend.BackendClient by lazy {
        com.littlebridge.turn.data.backend.BackendClient()
    }

    /** Dynamic campaign levels from backend (falls back to local assets). */
    val backendLevelRepository: com.littlebridge.turn.data.backend.BackendLevelRepository by lazy {
        com.littlebridge.turn.data.backend.BackendLevelRepository(
            backendClient,
            com.littlebridge.turn.data.level.LevelRepository(this),
        )
    }

    /** Dynamic characters from backend (falls back to local enum). */
    val backendCharacterRepository: com.littlebridge.turn.data.backend.BackendCharacterRepository by lazy {
        com.littlebridge.turn.data.backend.BackendCharacterRepository(backendClient)
    }

    /** Dynamic worlds from backend (falls back to local themes). */
    val backendWorldRepository: com.littlebridge.turn.data.backend.BackendWorldRepository by lazy {
        com.littlebridge.turn.data.backend.BackendWorldRepository(backendClient)
    }

    /** Ad and premium configuration from backend (admin-controlled). */
    val backendConfigRepository: com.littlebridge.turn.data.backend.BackendConfigRepository by lazy {
        com.littlebridge.turn.data.backend.BackendConfigRepository(backendClient)
    }

    /** Preloads all static backend data at startup for zero-delay screen loads. */
    val backendPreloader: com.littlebridge.turn.data.backend.BackendPreloader by lazy {
        com.littlebridge.turn.data.backend.BackendPreloader(
            backendLevelRepository,
            backendCharacterRepository,
            backendWorldRepository,
            backendConfigRepository,
        ).also { preloader ->
            backendLevelRepository.preloader = preloader
            backendCharacterRepository.preloader = preloader
            backendWorldRepository.preloader = preloader
            backendConfigRepository.preloader = preloader
        }
    }

    /** Tracks whether [soundManager] was ever created, so teardown skips
     *  lazy construction only to immediately release it (task 1.10). */
    var soundManagerInitialized: Boolean = false
        private set

    val soundManager: SoundManager by lazy {
        soundManagerInitialized = true
        SoundManager(this, settingsRepository.soundEnabled)
    }

    val hapticsManager: HapticsManager by lazy { HapticsManager(this) }

    // Monetization / Premium (PREMIUM_USER_FLOW_SPEC)
    val monetizationManager: MonetizationManager by lazy {
        MonetizationManager(this).also {
            it.config.backendConfigRepository = backendConfigRepository
            it.config.backendPreloader = backendPreloader
        }
    }

    // Local notification nudging (PRD — Remote-Config-Driven Local Notification Nudging)
    val nudgeConfigRepository: NotificationConfigRepository by lazy { NotificationConfigRepository(this) }
    val nudgeScheduler: LocalNudgeScheduler by lazy {
        LocalNudgeScheduler(
            this,
            nudgeConfigRepository,
            NotificationAnalytics(analytics),
            NotificationPersistence(this),
        )
    }

    // Ads infrastructure (ADS_SPEC_PLAN — single release)
    // All wired via manual DI following the existing TurnApplication pattern.

    /** Current Activity for ad display — set from MainActivity.onResume/onPause.
     *  Null-checked for isFinishing/isDestroyed to avoid showing ads on dead activities. */
    @Volatile
    var currentAdActivity: android.app.Activity? = null
        get() = field?.let { if (!it.isFinishing && !it.isDestroyed) it else null }

    val adsManager: AdsManager by lazy {
        val remoteConfig = AdRemoteConfig(this)
        remoteConfig.backendConfigRepository = backendConfigRepository
        remoteConfig.backendPreloader = backendPreloader
        val consentManager = AdConsentManager(this)
        val entitlementRepository = EntitlementRepository()
        val sessionTracker = AdSessionTracker()
        val frequencyTracker = AdFrequencyTracker()
        val eligibilityChecker = AdEligibilityChecker(sessionTracker, frequencyTracker)
        val cache = AdCache()
        val analytics = AdAnalytics(FirebaseAdEventLogger(this))
        val diagnostics = AdDiagnostics()
        val preloader = AdPreloader(cache)

        // Provider registry — register all compiled-in providers
        val registry = AdProviderRegistry()
        val admobProvider = AdMobProvider(
            context = this,
            consentManager = consentManager,
            isDebug = BuildConfig.DEBUG,
            activityProvider = { currentAdActivity },
        )
        admobProvider.initialize(this)
        registry.register(admobProvider)

        val orchestrator = AdOrchestrator(registry, cache, preloader, analytics)
        val rewardTransactionManager = RewardTransactionManager()

        AdsManager(
            remoteConfig = remoteConfig,
            consentManager = consentManager,
            entitlementRepository = entitlementRepository,
            sessionTracker = sessionTracker,
            frequencyTracker = frequencyTracker,
            eligibilityChecker = eligibilityChecker,
            orchestrator = orchestrator,
            cache = cache,
            rewardTransactionManager = rewardTransactionManager,
            analytics = analytics,
            diagnostics = diagnostics,
        )
    }

    override fun onCreate() {
        super.onCreate()

        // Per-device animation calibration (task 2.8): scale animation
        // durations based on display refresh rate and device capability.
        @Suppress("DEPRECATION")
        val refreshRate =
            (getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager)
                .defaultDisplay?.refreshRate ?: 60f
        val isLowEnd =
            (getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager).isLowRamDevice
        GameMotion.configureForDevice(refreshRate = refreshRate, isLowEnd = isLowEnd)

        // Notification channel for daily reminders (task 5.1).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(
                    "turn_daily",
                    "Daily Turn reminders",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Reminds you when today's daily puzzle is ready"
                }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        // Zero-friction guest session (§7 B.1): best-effort, silent when the
        // backend is unconfigured or offline — local play never depends on it.
        applicationScope.launch { authRepository.signInAnonymously() }

        // Disable Crashlytics collection in debug builds
        if (BuildConfig.DEBUG) {
            com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance()
                .setCrashlyticsCollectionEnabled(false)
        }

        // ── Global Crashlytics custom keys ───────────────────────────
        // These persist across the session and appear in every crash
        // report, giving context without requiring PII.
        analytics.setCrashlyticsKeys(
            mapOf(
                "app_version" to BuildConfig.VERSION_NAME,
                "build_type" to if (BuildConfig.DEBUG) "debug" else "release",
                "device_refresh_rate" to refreshRate,
                "is_low_end_device" to isLowEnd,
                "android_api" to Build.VERSION.SDK_INT,
            ),
        )

        // Progress keys — updated as the player advances.
        applicationScope.launch {
            progressRepository.completedLevelNumbers.collect { completed ->
                val count = completed.size
                val currentWorld = ((count) / SettingsRepository.LEVELS_PER_WORLD) + 1
                analytics.setCrashlyticsKeys(
                    mapOf(
                        "progress_completed" to count,
                        "progress_current_world" to currentWorld,
                    ),
                )
            }
        }
        applicationScope.launch {
            progressRepository.totalCoinsCollected.collect { coins ->
                analytics.setCrashlyticsKey("total_coins", coins)
            }
        }

        // Settings keys — reflect user preferences that could affect rendering/audio.
        applicationScope.launch {
            settingsRepository.soundEnabled.collect { v ->
                analytics.setCrashlyticsKey("sound_enabled", v)
            }
        }
        applicationScope.launch {
            settingsRepository.hapticsEnabled.collect { v ->
                analytics.setCrashlyticsKey("haptics_enabled", v)
            }
        }
        applicationScope.launch {
            settingsRepository.reducedMotion.collect { v ->
                analytics.setCrashlyticsKey("reduced_motion", v)
            }
        }
        applicationScope.launch {
            settingsRepository.highContrast.collect { v ->
                analytics.setCrashlyticsKey("high_contrast", v)
            }
        }
        applicationScope.launch {
            settingsRepository.selectedCharacter.collect { v ->
                analytics.setCrashlyticsKey("selected_character", v ?: "classic")
            }
        }

        // Auth state key — distinguishes anonymous, Google, or signed-out users.
        applicationScope.launch {
            authRepository.state.collect { state ->
                val authLabel =
                    when (state) {
                        is AuthState.Anonymous -> "anonymous"
                        is AuthState.Google -> "google"
                        AuthState.SignedOut -> "signed_out"
                    }
                analytics.setCrashlyticsKey("auth_state", authLabel)
            }
        }

        // Premium entitlement key — helps diagnose monetization-related crashes.
        applicationScope.launch {
            monetizationManager.entitlementType.collect { type ->
                analytics.setCrashlyticsKey(
                    "entitlement",
                    type.name.lowercase(),
                )
            }
        }

        // Ads: fetch remote config on startup (best-effort, never blocks)
        applicationScope.launch { adsManager.refreshConfig() }

        // Monetization: initialize billing + entitlement on startup
        applicationScope.launch {
            monetizationManager.initialize()
            // Sync premium state to the ad system's EntitlementRepository
            val adEntitlement = adsManager.entitlementRepository
            monetizationManager.entitlementType.collect { type ->
                adEntitlement.setPremium(type != com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE)
            }
        }

        // Local notification nudging: initialize scheduler on startup
        applicationScope.launch { nudgeScheduler.initialize() }

        // Set Crashlytics user ID when auth state changes (not PII — just
        // the Firebase UID, so we can correlate crashes with a user).
        applicationScope.launch {
            authRepository.state.collect { state ->
                val uid = when (state) {
                    is AuthState.Anonymous -> state.uid
                    is AuthState.Google -> state.uid
                    AuthState.SignedOut -> null
                }
                if (uid != null) {
                    analytics.setCrashlyticsUserId(uid)
                }
            }
        }

        // Cloud save on app background (§7 C.1, tracker #2 spec).
        // Also track foreground/background for nudge notifications (PRD §20, §21).
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) {
                    nudgeScheduler.onForeground()
                }
                override fun onStop(owner: LifecycleOwner) {
                    nudgeScheduler.onBackground()
                    applicationScope.launch { cloudSyncRepository.syncOnBackground() }
                }
            },
        )

        // App-open ad lifecycle (disabled by default, PRD §14 / B.10)
        com.littlebridge.turn.data.ads.core.AppOpenAdObserver(this).register()
    }
}

val Context.turnApp: TurnApplication
    get() = applicationContext as TurnApplication
