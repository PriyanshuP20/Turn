package com.littlebridge.turn.app;

import android.content.Context;

/** Thin Java bridge: forwards an argument array as Java varargs without a Kotlin spread copy. */
final class StringResolverBridge {
    private StringResolverBridge() {}

    static String resolve(Context context, int id, Object[] args) {
        return context.getString(id, args);
    }
}
