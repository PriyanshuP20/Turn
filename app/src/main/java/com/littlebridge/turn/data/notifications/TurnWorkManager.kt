package com.littlebridge.turn.data.notifications

import android.content.Context
import androidx.work.WorkManager

/**
 * The only production entry point for [WorkManager].
 *
 * [com.littlebridge.turn.app.TurnApplication] implements
 * [androidx.work.Configuration.Provider] and initializes WorkManager in
 * `onCreate()`, so by the time any screen, receiver or worker runs there is
 * exactly one singleton and no consumer can accidentally bypass setup.
 */
internal object TurnWorkManager {
    fun get(context: Context): WorkManager = WorkManager.getInstance(context.applicationContext)
}
