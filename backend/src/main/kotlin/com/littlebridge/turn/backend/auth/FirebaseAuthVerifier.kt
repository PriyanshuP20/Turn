package com.littlebridge.turn.backend.auth

import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseToken
import java.io.ByteArrayInputStream
import java.io.InputStream

/**
 * Verifies Firebase ID tokens sent by the Android app.
 *
 * The app already uses Firebase Auth (anonymous + Google sign-in).
 * The Render backend verifies the Firebase ID token in the Authorization
 * header to authenticate requests, so we don't need a separate auth system.
 */
class FirebaseAuthVerifier(
    private val projectId: String,
) {
    private val firebaseAuth: FirebaseAuth by lazy {
        val options = FirebaseOptions.builder()
            .setProjectId(projectId)
            .build()

        val app = FirebaseApp.getApps().firstOrNull()
            ?: FirebaseApp.initializeApp(options)

        FirebaseAuth.getInstance(app)
    }

    /**
     * Verifies a Firebase ID token and returns the UID if valid.
     * Returns null if the token is invalid, expired, or revoked.
     */
    fun verify(token: String): String? {
        return try {
            val decodedToken: FirebaseToken = firebaseAuth.verifyIdToken(token)
            decodedToken.uid
        } catch (e: Exception) {
            null
        }
    }
}
