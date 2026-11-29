package com.littlebridge.turn.data.update

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.InstallStatus
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.analytics.AnalyticsEvents
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Orchestrates the update system (PRD §10, §23, §26).
 *
 * Layers:
 *   UpdateConfigRepository → UpdateChecker → UpdateManager → Update UI
 *
 * The manager exposes a [StateFlow] of [UpdateUiState] that the UI layer observes.
 * It re-evaluates on startup, on resume, and after remote config refresh.
 */
class UpdateManager(
    private val configRepository: UpdateConfigRepository,
    private val checker: UpdateChecker,
    private val versionProvider: VersionProvider,
    context: Context,
) {
    companion object {
        private const val TAG = "UpdateManager"
    }

    private val appUpdateManager = AppUpdateManagerFactory.create(context)
    private val playUpdateHandler = PlayUpdateHandler(appUpdateManager)
    private val analytics = Analytics(context)
    private val notifier = UpdateNotifier(context.applicationContext)

    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Checking)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    /** Track whether the user has already tapped Update (for "returned from Store" state). */
    private var updateAttempted = false

    private var installListenerRegistered = false

    /** Throttles progress notifications — only post when the percent changes. */
    private var lastNotifiedPercent = -1

    private val installStateListener =
        InstallStateUpdatedListener { state ->
            onInstallState(state)
        }

    /** Evaluate update status from current config (cached or fresh). */
    fun evaluate() {
        val decision = checker.evaluate(configRepository.config.value)
        updateState(decision)
    }

    /** Fetch fresh remote config and re-evaluate. */
    suspend fun fetchAndEvaluate() {
        // Don't reset to Checking while a flexible download is in flight or
        // finished — DOWNLOADED emits no further listener events, so the
        // install snackbar state would be lost permanently.
        if (_state.value !is UpdateUiState.Downloading &&
            _state.value !is UpdateUiState.Downloaded
        ) {
            _state.value = UpdateUiState.Checking
        }
        configRepository.fetchAndActivate()
        evaluate()
    }

    /** Re-evaluate after returning from Play Store (PRD §11, §12). */
    fun recheck() {
        Log.d(TAG, "Rechecking update status")
        evaluate()
    }

    /** Launch the appropriate update flow for the current state. */
    suspend fun startUpdate(activity: Activity): Boolean {
        updateAttempted = true
        return when (val current = _state.value) {
            is UpdateUiState.ForceUpdate -> {
                Log.d(TAG, "Starting immediate update")
                playUpdateHandler.startImmediateUpdate(activity)
            }

            is UpdateUiState.SoftUpdate -> {
                Log.d(TAG, "Starting flexible update")
                // Listener must be attached before the flow starts so no
                // DOWNLOADING/DOWNLOADED transition is missed.
                observeFlexibleInstall()
                playUpdateHandler.startFlexibleUpdate(activity)
            }

            else -> {
                false
            }
        }
    }

    /**
     * Observe flexible-install progress. Safe to call repeatedly — the
     * listener registers once; the one-shot status check recovers
     * DOWNLOADING / DOWNLOADED across process death.
     */
    fun observeFlexibleInstall() {
        if (!installListenerRegistered) {
            playUpdateHandler.registerInstallListener(installStateListener)
            installListenerRegistered = true
        }
        playUpdateHandler.fetchInstallStatus { status, downloaded, total ->
            if (_state.value is UpdateUiState.ForceUpdate) return@fetchInstallStatus
            when (status) {
                InstallStatus.DOWNLOADING -> onInstallProgress(downloaded, total)
                InstallStatus.DOWNLOADED -> onInstallDownloaded()
                else -> Unit
            }
        }
    }

    /** Install a downloaded flexible update — restarts the app into the new version. */
    fun completeUpdate() {
        analytics.log(AnalyticsEvents.UPDATE_RESTART_TAPPED, emptyMap())
        notifier.cancel()
        playUpdateHandler.completeUpdate()
    }

    private fun onInstallState(state: InstallState) {
        // Never let a background flexible download cover the mandatory
        // force-update blocker — the immediate flow supersedes it. Terminal
        // states still run so the progress notification is cleaned up.
        val forceBlocking = _state.value is UpdateUiState.ForceUpdate
        when (state.installStatus()) {
            InstallStatus.PENDING -> {
                if (!forceBlocking) {
                    onInstallProgress(0, state.totalBytesToDownload())
                }
            }

            InstallStatus.DOWNLOADING -> {
                if (!forceBlocking) {
                    onInstallProgress(state.bytesDownloaded(), state.totalBytesToDownload())
                }
            }

            InstallStatus.DOWNLOADED -> {
                if (!forceBlocking) {
                    onInstallDownloaded()
                }
            }

            InstallStatus.INSTALLED -> {
                notifier.cancel()
                if (!forceBlocking) _state.value = UpdateUiState.UpToDate
            }

            InstallStatus.FAILED, InstallStatus.CANCELED -> {
                Log.w(
                    TAG,
                    "Flexible update ${if (state.installStatus() == InstallStatus.FAILED) {
                        "failed (code=${state.installErrorCode()})"
                    } else {
                        "cancelled"
                    }}",
                )
                notifier.cancel()
                if (!forceBlocking) {
                    _state.value = UpdateUiState.Checking
                    evaluate()
                }
            }

            else -> {
                Log.d(TAG, "Install status: ${state.installStatus()}")
            }
        }
    }

    private fun onInstallProgress(
        downloaded: Long,
        total: Long,
    ) {
        val downloading = UpdateUiState.Downloading(downloaded, total)
        _state.value = downloading
        val percent = downloading.progress?.let { (it * 100).toInt() }
        // -1 stands in for "unknown/indeterminate" so null doesn't
        // repost the notification on every download tick.
        val percentKey = percent ?: -1
        if (percentKey != lastNotifiedPercent) {
            lastNotifiedPercent = percentKey
            notifier.showProgress(percent)
        }
    }

    private fun onInstallDownloaded() {
        if (_state.value is UpdateUiState.Downloaded) return
        _state.value = UpdateUiState.Downloaded
        notifier.showReadyToInstall()
        analytics.log(AnalyticsEvents.UPDATE_DOWNLOAD_COMPLETED, emptyMap())
    }

    /** Resume an in-progress immediate update if the activity was recreated (PRD §34). */
    fun resumeUpdateIfNeeded(activity: Activity) {
        playUpdateHandler.resumeImmediateUpdateIfNeeded(activity)
    }

    /** Check if the force update blocker should be active. */
    fun isForceUpdateRequired(): Boolean = _state.value is UpdateUiState.ForceUpdate

    /** Whether the user has already attempted to update (returned from Store). */
    fun wasUpdateAttempted(): Boolean = updateAttempted

    private fun updateState(decision: UpdateDecision) {
        // A flexible download in flight (or finished) survives re-evaluation —
        // only an escalation to FORCE may interrupt it.
        if (decision.requirement != UpdateRequirement.FORCE &&
            (_state.value is UpdateUiState.Downloading || _state.value is UpdateUiState.Downloaded)
        ) {
            Log.d(TAG, "Keeping ${_state.value} — download active")
            return
        }
        val wasForceUpdate = _state.value is UpdateUiState.ForceUpdate
        val versionName = versionProvider.getVersionName()
        _state.value =
            when (decision.requirement) {
                UpdateRequirement.FORCE -> {
                    val target = decision.targetVersionCode ?: 0
                    analytics.log(
                        if (wasForceUpdate) AnalyticsEvents.UPDATE_BLOCKER_RESHOWN else AnalyticsEvents.UPDATE_BLOCKER_SHOWN,
                        mapOf(
                            "current_version_code" to decision.currentVersionCode,
                            "target_version_code" to target,
                            "update_type" to "force",
                        ),
                    )
                    UpdateUiState.ForceUpdate(target, versionName)
                }

                UpdateRequirement.SOFT -> {
                    val target = decision.targetVersionCode ?: 0
                    analytics.log(
                        AnalyticsEvents.UPDATE_AVAILABLE_SOFT,
                        mapOf(
                            "current_version_code" to decision.currentVersionCode,
                            "target_version_code" to target,
                            "update_type" to "soft",
                        ),
                    )
                    UpdateUiState.SoftUpdate(target, versionName)
                }

                UpdateRequirement.NONE -> {
                    UpdateUiState.UpToDate
                }
            }
        Log.d(TAG, "Update state: ${_state.value}")
    }
}
