package com.littlebridge.turn.data.update

import android.util.Log

/**
 * Version decision engine (PRD §3, §41).
 *
 * Canonical business rules:
 *   versionCode < force_update_version         → FORCE
 *   force_update_version <= versionCode < soft_update_version → SOFT
 *   versionCode >= soft_update_version         → NONE
 *
 * Comparison is strictly `<` (not `<=`) — equal version codes do not trigger update.
 * Invalid config → NONE (fail-open, PRD §5).
 */
class UpdateChecker(
    private val versionProvider: VersionProvider,
) {
    companion object {
        private const val TAG = "UpdateChecker"
    }

    /** Evaluate the update requirement against the given config. */
    fun evaluate(config: UpdateConfig?): UpdateDecision {
        val currentVersionCode = versionProvider.getVersionCode()

        if (config == null) {
            Log.d(TAG, "No config available — NO_UPDATE (fail-open)")
            return UpdateDecision(UpdateRequirement.NONE, currentVersionCode, null)
        }

        if (!config.isValid) {
            Log.w(TAG, "Invalid config: force=${config.forceUpdateVersion}, soft=${config.softUpdateVersion} — NO_UPDATE")
            return UpdateDecision(UpdateRequirement.NONE, currentVersionCode, null)
        }

        val decision =
            when {
                currentVersionCode < config.forceUpdateVersion -> {
                    Log.d(TAG, "currentCode=$currentVersionCode < force=${config.forceUpdateVersion} → FORCE")
                    UpdateDecision(UpdateRequirement.FORCE, currentVersionCode, config.forceUpdateVersion)
                }

                currentVersionCode < config.softUpdateVersion -> {
                    Log.d(TAG, "currentCode=$currentVersionCode < soft=${config.softUpdateVersion} → SOFT")
                    UpdateDecision(UpdateRequirement.SOFT, currentVersionCode, config.softUpdateVersion)
                }

                else -> {
                    Log.d(TAG, "currentCode=$currentVersionCode >= soft=${config.softUpdateVersion} → NONE")
                    UpdateDecision(UpdateRequirement.NONE, currentVersionCode, null)
                }
            }

        return decision
    }
}
