package com.littlebridge.turn.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.Configuration
import androidx.work.WorkManager
import com.littlebridge.turn.BuildConfig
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TurnApplication :
    Application(),
    Configuration.Provider {
    companion object {
        /** Factory access to app-scoped services where no Context is available. */
        lateinit var instance: TurnApplication
            private set

        /** One second after foreground — enough for the first frame to land. */
        const val DEFERRED_INIT_DELAY_MS = 1_000L

        private const val TAG = "TurnApplication"
    }

    /** Single source of WorkManager configuration for this process. */
    override val workManagerConfiguration: Configuration by lazy {
        Configuration
            .Builder()
            .setMinimumLoggingLevel(Log.INFO)
            .build()
    }

    /** App-lifetime scope for fire-and-forget work (auth at launch, sync). */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Guards the one-time deferred initializer across foreground cycles. */
    private var deferredInitScheduled = false

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    val progressRepository: ProgressRepository by lazy { ProgressRepository(this) }

    /** Guest/Google identity (BACKEND_TRACKER §7 Phase B). */
    val authRepository: AuthRepository by lazy {
        AuthRepository(context = this, migrationProvider = { cloudSyncRepository })
    }

    /** Firebase Analytics + Crashlytics sink (collection starts gated off). */
    val analytics: Analytics by lazy { Analytics(this) }

    /**
     * Ads Remote Config is owned once here so both the ads stack and the
     * consent manager read the same fetched values.
     */
    private val adRemoteConfig: AdRemoteConfig by lazy { AdRemoteConfig(this) }

    /**
     * App-scoped UMP manager. Ads and measurement both derive their consent
     * state from this single instance; changing a choice in Settings updates
     * every consumer through its flows.
     */
    val adConsentManager: AdConsentManager by lazy {
        AdConsentManager(context = this, configProvider = { adRemoteConfig.config.value })
    }

    /** Locale-aware text access for non-UI layers (Task 10). */
    val stringResolver: StringResolver by lazy { stringResolver(this) }

    /** Cloud save / restore of the local DataStores (BACKEND_TRACKER §7 Phase C). */
    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(this, authRepository, analytics, applicationScope)
    }

    /** Daily puzzle global leaderboard (task 5.5). */
    val leaderboardRepository: LeaderboardRepository by lazy {
        LeaderboardRepository(authRepository, analytics)
    }

    /** Community levels: upload, browse, like (task 5.7). */
    val communityRepository: com.littlebridge.turn.data.community.CommunityRepository by lazy {
        com.littlebridge.turn.data.community
            .CommunityRepository(authRepository, analytics)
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
    val monetizationManager: MonetizationManager by lazy { MonetizationManager(this) }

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
        val remoteConfig = adRemoteConfig
        val consentManager = adConsentManager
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
        val admobProvider =
            AdMobProvider(
                context = this,
                consentManager = consentManager,
                isDebug = BuildConfig.DEBUG,
                activityProvider = { currentAdActivity },
                configFlow = remoteConfig.config,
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
        instance = this

        // The only WorkManager initialization path. The library's default
        // Startup initializer is removed from the manifest, so this must run
        // before any screen, receiver or worker calls getInstance(). The log
        // marker keeps WorkManager's own init tag observable in logcat now
        // that the library's default Startup initializer is removed.
        if (!WorkManager.isInitialized()) {
            Log.i("WM-WrkMgrInitializer", "Initializing WorkManager with app configuration.")
            WorkManager.initialize(this, workManagerConfiguration)
        }

        // Per-device animation calibration (task 2.8): scale animation
        // durations based on display refresh rate and device capability.
        @Suppress("DEPRECATION")
        val refreshRate =
            (getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager)
                .defaultDisplay
                ?.refreshRate ?: 60f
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

        // Cloud sync must exist from launch: its init-block collector runs
        // the post-Google-sign-in restore. It used to be first touched inside
        // GameScreen, so restore never ran until a game was opened.
        cloudSyncRepository

        // Privacy gate: no Firebase Analytics or Crashlytics collection until
        // UMP has a decision. Analytics keeps local logging and its on-device
        // ring buffer available while the gate is closed, and replays queued
        // Crashlytics keys once collection is allowed. Analytics handles
        // missing Firebase config and the debug-build Crashlytics opt-out.
        analytics.setMeasurementEnabled(false)
        applicationScope.launch {
            adConsentManager.canRequestAdsFlow.collect { allowed ->
                analytics.setMeasurementEnabled(allowed)
            }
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

        // Everything below used to launch from Application.onCreate (~12
        // coroutines, four independent Remote Config fetches). It is now
        // deferred until the first foreground is settled — see
        // [scheduleDeferredInit] (audit P1-10).

        // Cloud save on app background (§7 C.1, tracker #2 spec).
        // Also track foreground/background for nudge notifications (PRD §20, §21).
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) {
                    nudgeScheduler.onForeground()
                    if (!deferredInitScheduled) {
                        deferredInitScheduled = true
                        scheduleDeferredInit()
                    }
                }

                override fun onStop(owner: LifecycleOwner) {
                    nudgeScheduler.onBackground()
                    applicationScope.launch { cloudSyncRepository.syncOnBackground() }
                }
            },
        )

        // App-open ad lifecycle (disabled by default, PRD §14 / B.10)
        com.littlebridge.turn.data.ads.core
            .AppOpenAdObserver(this)
            .register()
    }

    /**
     * Re-validate Play entitlements whenever MainActivity resumes (expiry,
     * revocation, purchases completed in Play Store). MainActivity owns the
     * lifecycle callback and must call this from `onResume()`; keeping the
     * coroutine here avoids booking a second app-scoped scope in the Activity.
     */
    fun onMainActivityResumed() {
        applicationScope.launch {
            runCatching { monetizationManager.onResume() }
                .onFailure { Log.w(TAG, "Monetization resume validation failed", it) }
        }
    }

    /**
     * Non-essential startup work runs once, shortly after the first
     * foreground, so cold-start composition never competes with it. Remote
     * Config is fetched by exactly one owner for all four consumers.
     */
    private fun scheduleDeferredInit() {
        applicationScope.launch {
            delay(DEFERRED_INIT_DELAY_MS)
            adsManager.refreshConfig()
            nudgeScheduler.initialize()
            monetizationManager.initialize()
            val adEntitlement = adsManager.entitlementRepository
            applicationScope.launch {
                monetizationManager.entitlementType.collect { type ->
                    analytics.setCrashlyticsKey("entitlement", type.name.lowercase())
                    adEntitlement.setPremium(
                        type != com.littlebridge.turn.data.monetization.entitlement.EntitlementType.NONE,
                    )
                }
            }
            startAnalyticsCollectors()
        }
    }

    /** Crashlytics context keys. Deferred with [scheduleDeferredInit]. */
    private fun startAnalyticsCollectors() {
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
        applicationScope.launch {
            settingsRepository.soundEnabled.collect { v -> analytics.setCrashlyticsKey("sound_enabled", v) }
        }
        applicationScope.launch {
            settingsRepository.hapticsEnabled.collect { v -> analytics.setCrashlyticsKey("haptics_enabled", v) }
        }
        applicationScope.launch {
            settingsRepository.reducedMotion.collect { v -> analytics.setCrashlyticsKey("reduced_motion", v) }
        }
        applicationScope.launch {
            settingsRepository.highContrast.collect { v -> analytics.setCrashlyticsKey("high_contrast", v) }
        }
        applicationScope.launch {
            settingsRepository.selectedCharacter.collect { v ->
                analytics.setCrashlyticsKey("selected_character", v ?: "classic")
            }
        }
        applicationScope.launch {
            authRepository.state.collect { state ->
                val label =
                    when (state) {
                        is AuthState.Anonymous -> "anonymous"
                        is AuthState.Google -> "google"
                        AuthState.SignedOut -> "signed_out"
                    }
                analytics.setCrashlyticsKey("auth_state", label)
                val uid =
                    when (state) {
                        is AuthState.Anonymous -> state.uid
                        is AuthState.Google -> state.uid
                        AuthState.SignedOut -> null
                    }
                if (uid != null) analytics.setCrashlyticsUserId(uid)
            }
        }
    }
}

val Context.turnApp: TurnApplication
    get() = applicationContext as TurnApplication
