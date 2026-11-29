package com.littlebridge.turn.data.ads.diagnostics

import com.littlebridge.turn.data.ads.core.AdEligibilityReason
import com.littlebridge.turn.data.ads.core.AdPlacement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Ads diagnostics (PRD §54 / B.15).
 * Records "why no ad" decisions for debugging.
 *
 * Exposed as a StateFlow so the debug panel can display real-time state.
 */
class AdDiagnostics {
    data class DiagnosticEntry(
        val timestamp: Long,
        val placement: AdPlacement,
        val reason: String,
        val detail: String? = null,
    )

    private val _entries = MutableStateFlow<List<DiagnosticEntry>>(emptyList())
    val entries: StateFlow<List<DiagnosticEntry>> = _entries.asStateFlow()

    fun recordBlock(
        placement: AdPlacement,
        reason: AdEligibilityReason,
        detail: String? = null,
    ) {
        val entry =
            DiagnosticEntry(
                timestamp = System.currentTimeMillis(),
                placement = placement,
                reason = reason.name,
                detail = detail,
            )
        _entries.value = (_entries.value + entry).takeLast(MAX_ENTRIES)
    }

    fun recordLoadFailure(
        placement: AdPlacement,
        detail: String,
    ) {
        val entry =
            DiagnosticEntry(
                timestamp = System.currentTimeMillis(),
                placement = placement,
                reason = "LOAD_FAILED",
                detail = detail,
            )
        _entries.value = (_entries.value + entry).takeLast(MAX_ENTRIES)
    }

    fun clear() {
        _entries.value = emptyList()
    }

    companion object {
        private const val MAX_ENTRIES = 50
    }
}
