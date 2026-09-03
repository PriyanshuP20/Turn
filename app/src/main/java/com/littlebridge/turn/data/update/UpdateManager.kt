package com.littlebridge.turn.data.update

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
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

    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Checking)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    /** Track whether the user has already tapped Update (for "returned from Store" state). */
    private var updateAttempted = false

    /** Evaluate update status from current config (cached or fresh). */
    fun evaluate() {
        val decision = checker.evaluate(configRepository.config.value)
        updateState(decision)
    }

    /** Fetch fresh remote config and re-evaluate. */
    suspend fun fetchAndEvaluate() {
        _state.value = UpdateUiState.Checking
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
                playUpdateHandler.startFlexibleUpdate(activity)
            }
            else -> false
        }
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
        val wasForceUpdate = _state.value is UpdateUiState.ForceUpdate
        val versionName = versionProvider.getVersionName()
        _state.value = when (decision.requirement) {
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
