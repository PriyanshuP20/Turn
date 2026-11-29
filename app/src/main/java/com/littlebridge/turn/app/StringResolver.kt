package com.littlebridge.turn.app

import android.content.Context

/**
 * Resolves localized text for layers that have no Compose `LocalContext`,
 * notably [com.littlebridge.turn.presentation.game.GameViewModel].
 *
 * Implemented by the application so hint/tutorial text follows the same
 * locale tables as the composables; callers pass resource ids, never English.
 */
fun interface StringResolver {
    fun get(
        id: Int,
        vararg args: Any,
    ): String
}

/** Android-backed implementation; [context] should be locale-scoped. */
fun stringResolver(context: Context): StringResolver = StringResolver { id, args -> StringResolverBridge.resolve(context, id, args) }
