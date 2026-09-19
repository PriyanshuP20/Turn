package com.littlebridge.turn.data.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/** Who is playing right now (BACKEND_TRACKER §7 Phase B). */
sealed interface AuthState {
    /** No Firebase session — either signed out or the backend never answered. */
    data object SignedOut : AuthState

    /** Guest session created automatically at first launch. */
    data class Anonymous(val uid: String) : AuthState

    /** Permanent session: guest progress was linked to this Google account. */
    data class Google(
        val uid: String,
        val displayName: String?,
        val email: String?,
        val photoUrl: String? = null,
    ) : AuthState
}

/** Outcome of the Google Sign-In flow, surfaced to Settings / the prompt. */
sealed interface GoogleSignInResult {
    data class Success(val displayName: String?) : GoogleSignInResult

    data object Cancelled : GoogleSignInResult

    /** No OAuth client configured yet — real `google-services.json` missing. */
    data object BackendNotConfigured : GoogleSignInResult

    data class Error(val message: String) : GoogleSignInResult
}

/**
 * Anonymous-first identity (BACKEND_TRACKER §7 Phase B, tracker #6):
 *  - the game plays fully offline with no account;
 *  - a guest (anonymous) session is created best-effort at launch so a later
 *    Google sign-in can *link* to it — progress made before signing in
 *    survives the upgrade;
 *  - Google Sign-In goes through Credential Manager (one-tap) and links the
 *    credential to the current guest user.
 *
 * Every Firebase call is guarded: with an unconfigured/placeholder
 * `google-services.json` the repository reports [backendReady] == false and
 * all flows degrade to clean no-ops instead of crashing.
 */
class AuthRepository(private val context: Context) {
    private val _state = MutableStateFlow<AuthState>(initialState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val credentialManager by lazy { CredentialManager.create(context) }

    /** True when a real (non-placeholder) Firebase config is present. */
    val backendReady: Boolean by lazy {
        runCatching { FirebaseApp.getApps(context).isNotEmpty() && serverClientId() != null }
            .getOrDefault(false)
    }

    /** Web OAuth client id from the generated resources, or null pre-setup. */
    private fun serverClientId(): String? =
        runCatching {
            val id = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
            if (id != 0) context.getString(id) else null
        }.getOrNull()

    private fun initialState(): AuthState {
        val user = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull() ?: return AuthState.SignedOut
        return if (user.isAnonymous) {
            AuthState.Anonymous(user.uid)
        } else {
            AuthState.Google(
                user.uid,
                user.displayName.nonBlank() ?: user.providerData.mapNotNull { it.displayName.nonBlank() }.firstOrNull(),
                user.email,
                user.photoUrl?.toString(),
            )
        }
    }

    /** Best available display name: Firebase profile → provider data → the
     * Google credential's name/given name. */
    private fun resolveDisplayName(
        user: com.google.firebase.auth.FirebaseUser,
        googleCredential: GoogleIdTokenCredential,
    ): String? =
        user.displayName.nonBlank()
            ?: user.providerData.mapNotNull { it.displayName.nonBlank() }.firstOrNull()
            ?: googleCredential.displayName.nonBlank()
            ?: googleCredential.givenName.nonBlank()

    /** Empty/whitespace profile fields are as useless as null — normalize once here. */
    private fun String?.nonBlank(): String? = this?.takeIf { it.isNotBlank() }

    /** Best-effort guest session at app start; never throws, offline-safe. */
    suspend fun signInAnonymously() {
        if (_state.value !is AuthState.SignedOut) return
        val result =
            runCatching {
                FirebaseAuth.getInstance().signInAnonymously().await().user
            }.getOrNull() ?: return
        if (result != null && _state.value is AuthState.SignedOut) {
            _state.value = AuthState.Anonymous(result.uid)
        }
    }

    /**
     * One-tap Google Sign-In. Links the credential to the current guest
     * account when one exists (progress survives), signs in directly
     * otherwise. Returns a [GoogleSignInResult] for the UI to surface.
     */
    suspend fun signInWithGoogle(activityContext: Context): GoogleSignInResult {
        val serverClientId =
            serverClientId()
                ?: return GoogleSignInResult.BackendNotConfigured

        val googleIdOption =
            GetGoogleIdOption.Builder()
                .setServerClientId(serverClientId)
                .setFilterByAuthorizedAccounts(false)
                .build()
        val request =
            GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

        val credential =
            try {
                credentialManager.getCredential(activityContext, request).credential
            } catch (e: GetCredentialCancellationException) {
                return GoogleSignInResult.Cancelled
            } catch (e: GetCredentialException) {
                return GoogleSignInResult.Error(e.message ?: "Sign-in failed")
            } catch (e: Exception) {
                return GoogleSignInResult.Error(e.message ?: "Sign-in unavailable")
            }

        // Credential Manager may return either a GoogleIdTokenCredential
        // directly or a CustomCredential wrapping the same data — handle both.
        val googleCredential: GoogleIdTokenCredential =
            when (credential) {
                is GoogleIdTokenCredential -> credential
                is CustomCredential ->
                    runCatching {
                        GoogleIdTokenCredential.createFrom(credential.data)
                    }.getOrElse {
                        return GoogleSignInResult.Error("Unexpected credential type")
                    }
                else -> return GoogleSignInResult.Error("Unexpected credential type")
            }
        val idToken = googleCredential.idToken
        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)

        val auth =
            runCatching { FirebaseAuth.getInstance() }.getOrNull()
                ?: return GoogleSignInResult.BackendNotConfigured

        return runCatching {
            val currentUser = auth.currentUser
            val user =
                if (currentUser != null && currentUser.isAnonymous) {
                    // Upgrade the guest — keep-best cloud merge then carries the
                    // pre-sign-in progress into the permanent account (§7 C.3).
                    currentUser.linkWithCredential(firebaseCredential).await().user
                } else {
                    auth.signInWithCredential(firebaseCredential).await().user
                }
            val resolved = user ?: return GoogleSignInResult.Error("No user after sign-in")
            // linkWithCredential often leaves the top-level profile blank —
            // the name/photo only exist in provider data or the Google
            // credential itself.  Resolve once, then persist onto the
            // Firebase profile so every later read (initialState, UI) sees it.
            val displayName = resolveDisplayName(resolved, googleCredential)
            val photoUrl =
                resolved.photoUrl?.toString()
                    ?: googleCredential.profilePictureUri?.toString()
            if (resolved.displayName.nonBlank() == null && displayName != null) {
                runCatching {
                    resolved
                        .updateProfile(
                            com.google.firebase.auth.UserProfileChangeRequest
                                .Builder()
                                .setDisplayName(displayName)
                                .apply {
                                    photoUrl?.let { setPhotoUri(android.net.Uri.parse(it)) }
                                }
                                .build(),
                        )
                        .await()
                }
            }
            _state.value =
                AuthState.Google(
                    uid = resolved.uid,
                    displayName = displayName,
                    email = resolved.email ?: googleCredential.id,
                    photoUrl = photoUrl,
                )
            GoogleSignInResult.Success(displayName)
        }.getOrElse {
            // Link can fail with credential-already-in-use when this Google
            // account has cloud data from another device — fall back to a
            // plain sign-in so the player still gets in.
            runCatching {
                val user =
                    auth.signInWithCredential(firebaseCredential).await().user
                        ?: return GoogleSignInResult.Error(it.message ?: "Sign-in failed")
                _state.value =
                    AuthState.Google(
                        uid = user.uid,
                        displayName = resolveDisplayName(user, googleCredential),
                        email = user.email ?: googleCredential.id,
                        photoUrl = user.photoUrl?.toString() ?: googleCredential.profilePictureUri?.toString(),
                    )
                GoogleSignInResult.Success(resolveDisplayName(user, googleCredential))
            }.getOrElse {
                GoogleSignInResult.Error(it.message ?: "Sign-in failed")
            }
        }
    }

    /** Clears the Firebase session and the Credential Manager state. */
    suspend fun signOut() {
        runCatching { FirebaseAuth.getInstance().signOut() }
        runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
        _state.value = AuthState.SignedOut
        // Anonymous-first: sign-out falls straight back to a fresh guest
        // session — otherwise uid stays null and leaderboard/community/sync
        // silently no-op for the rest of the session.
        signInAnonymously()
    }

    /** Current uid when a session (guest or Google) exists, else null. */
    fun currentUid(): String? =
        when (val s = _state.value) {
            is AuthState.Anonymous -> s.uid
            is AuthState.Google -> s.uid
            AuthState.SignedOut -> null
        }

    /** Current display name when signed in, else null. */
    fun currentDisplayName(): String? =
        when (val s = _state.value) {
            is AuthState.Anonymous -> "Player"
            is AuthState.Google -> s.displayName
            AuthState.SignedOut -> null
        }
}
