package com.littlebridge.turn.data.update

/*
 * Remote-controlled app update system (PRD: Remote-Controlled App Update System).
 *
 * versionCode is the single source of truth for decisions — never compare versionName strings.
 * versionName is only used for display purposes (PRD §8 — don't show technical versionCode to users).
 *
 * Remote config keys: force_update_version, soft_update_version (both Long).
 */

/** Remote configuration fetched from Firebase Remote Config. */
data class UpdateConfig(
    val forceUpdateVersion: Long,
    val softUpdateVersion: Long,
) {
    /** PRD §5: force_update_version must be <= soft_update_version.
     *  If invalid, the config is rejected and treated as unavailable. */
    val isValid: Boolean
        get() = forceUpdateVersion > 0 && softUpdateVersion > 0 && forceUpdateVersion <= softUpdateVersion
}

/** The type of update required. */
enum class UpdateRequirement {
    NONE,
    SOFT,
    FORCE,
}

/** Result of the version decision engine. */
data class UpdateDecision(
    val requirement: UpdateRequirement,
    val currentVersionCode: Long,
    val targetVersionCode: Long?,
)

/** UI state for the update enforcement layer. */
sealed interface UpdateUiState {
    data object Checking : UpdateUiState

    data object UpToDate : UpdateUiState

    data class SoftUpdate(
        val targetVersionCode: Long,
        val currentVersionName: String,
    ) : UpdateUiState

    data class ForceUpdate(
        val targetVersionCode: Long,
        val currentVersionName: String,
    ) : UpdateUiState

    /** Flexible (soft) update downloading — carries byte progress for the progress bar. */
    data class Downloading(
        val bytesDownloaded: Long,
        val totalBytesToDownload: Long,
    ) : UpdateUiState {
        /** 0f–1f, or null while Play hasn't reported the total size yet. */
        val progress: Float?
            get() =
                if (totalBytesToDownload > 0) {
                    (bytesDownloaded.toFloat() / totalBytesToDownload).coerceIn(0f, 1f)
                } else {
                    null
                }
    }

    /** Flexible update fully downloaded — a restart finishes the install. */
    data object Downloaded : UpdateUiState
}
