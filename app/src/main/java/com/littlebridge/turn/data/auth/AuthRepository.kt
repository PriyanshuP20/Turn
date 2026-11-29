package com.littlebridge.turn.data.auth

import android.content.Context
import android.util.Log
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
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/** Who is playing right now (BACKEND_TRACKER §7 Phase B). */
sealed interface AuthState {
    /** No Firebase session — either signed out or the backend never answered. */
    data object SignedOut : AuthState

    /** Guest session created automatically at first launch. */
    data class Anonymous(
        val uid: String,
    ) : AuthState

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
    data class Success(
        val displayName: String?,
    ) : GoogleSignInResult

    data object Cancelled : GoogleSignInResult

    /** No OAuth client configured yet — real `google-services.json` missing. */
    data object BackendNotConfigured : GoogleSignInResult

    data class Error(
        val message: String,
    ) : GoogleSignInResult
}

/** Firebase Auth's code for a credential already bound to another account. */
private const val CREDENTIAL_ALREADY_IN_USE = "ERROR_CREDENTIAL_ALREADY_IN_USE"

private const val TAG = "AuthRepository"

/** The Google credential fields needed for Firebase sign-in and profile display. */
internal data class GoogleIdentity(
    val idToken: String,
    val id: String,
    val displayName: String?,
    val givenName: String?,
    val profilePictureUri: String?,
)

/** Snapshot of the Firebase user fields used to build [AuthState]. */
internal data class AuthUserSnapshot(
    val uid: String,
    val isAnonymous: Boolean,
    val displayName: String?,
    val email: String?,
    val photoUrl: String?,
    val providerDisplayNames: List<String>,
)

/** Firebase Auth operations used by sign-in — injectable for unit tests. */
internal interface GoogleAuthGateway {
    fun currentUser(): AuthUserSnapshot?

    /** Best-effort fresh guest session; null when the backend is unavailable. */
    suspend fun signInAnonymously(): AuthUserSnapshot?

    suspend fun linkGoogleCredential(idToken: String): AuthUserSnapshot

    suspend fun signInWithGoogleCredential(idToken: String): AuthUserSnapshot

    suspend fun updateProfile(
        displayName: String,
        photoUrl: String?,
    )
}

/** Session view used by cloud sync (state plus the SDK's actual uid). */
internal interface SyncSession {
    val state: StateFlow<AuthState>

    fun currentUid(): String?

    /**
     * The uid Firebase Auth is really signed into. After a failed guest
     * migration the SDK is on the Google account while [state] still reports
     * the guest — sync must not issue writes keyed to the guest in that window.
     */
    fun currentFirebaseUid(): String?

    /**
     * FX-91: true while the local stores still hold data left behind by a
     * previously signed-out account. Cloud pushes and guest→account imports
     * must be blocked until the player explicitly chooses keep/erase.
     */
    fun hasUnclaimedLocalData(): Boolean
}

/**
 * FX-91: persisted provenance of the data in the local stores. A sign-out
 * marks the departing uid so a *new* guest cannot import its leftover data
 * into a different account. Persisted (not just in memory) so process death
 * cannot bypass the gate.
 */
internal interface LocalDataOwnerStore {
    fun taintedOwner(): String?

    fun markTainted(ownerUid: String)

    fun clearTaint()
}

/** SharedPreferences-backed provenance; no Firebase/DataStore dependency. */
internal class SharedPrefsLocalDataOwnerStore(
    context: Context,
) : LocalDataOwnerStore {
    private val prefs = context.applicationContext.getSharedPreferences("turn_local_data_owner", Context.MODE_PRIVATE)

    override fun taintedOwner(): String? = prefs.getString(KEY_TAINTED_OWNER, null)

    override fun markTainted(ownerUid: String) {
        prefs.edit().putString(KEY_TAINTED_OWNER, ownerUid).apply()
    }

    override fun clearTaint() {
        prefs.edit().remove(KEY_TAINTED_OWNER).apply()
    }

    private companion object {
        const val KEY_TAINTED_OWNER = "tainted_owner"
    }
}

/** Guest-progress migration, implemented by the cloud-sync repository. */
internal interface GuestMigration {
    suspend fun migrateGuestToAccount(
        oldUid: String,
        newUid: String,
    ): Boolean
}

private fun FirebaseUser.snapshot(): AuthUserSnapshot =
    AuthUserSnapshot(
        uid = uid,
        isAnonymous = isAnonymous,
        displayName = displayName,
        email = email,
        photoUrl = photoUrl?.toString(),
        providerDisplayNames = providerData.mapNotNull { it.displayName },
    )

/** Production [GoogleAuthGateway]: every call goes to the live FirebaseAuth session. */
internal class FirebaseGoogleAuthGateway : GoogleAuthGateway {
    override fun currentUser(): AuthUserSnapshot? = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()?.snapshot()

    override suspend fun signInAnonymously(): AuthUserSnapshot? =
        runCatching {
            FirebaseAuth
                .getInstance()
                .signInAnonymously()
                .await()
                .user
                ?.snapshot()
        }.getOrNull()

    override suspend fun linkGoogleCredential(idToken: String): AuthUserSnapshot {
        val user =
            FirebaseAuth.getInstance().currentUser
                ?: throw FirebaseAuthException("ERROR_NO_CURRENT_USER", "No guest session to link")
        val linked =
            user.linkWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await().user
                ?: error("No user after linking")
        return linked.snapshot()
    }

    override suspend fun signInWithGoogleCredential(idToken: String): AuthUserSnapshot {
        val signedIn =
            FirebaseAuth
                .getInstance()
                .signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
                .await()
                .user ?: error("No user after sign-in")
        return signedIn.snapshot()
    }

    override suspend fun updateProfile(
        displayName: String,
        photoUrl: String?,
    ) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val request =
            UserProfileChangeRequest
                .Builder()
                .setDisplayName(displayName)
                .apply { photoUrl?.let { setPhotoUri(android.net.Uri.parse(it)) } }
                .build()
        user.updateProfile(request).await()
    }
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
class AuthRepository internal constructor(
    private val context: Context,
    private val authGateway: GoogleAuthGateway = FirebaseGoogleAuthGateway(),
    private val migrationProvider: () -> GuestMigration?,
    private val dataOwner: LocalDataOwnerStore = SharedPrefsLocalDataOwnerStore(context),
    /** Test seam: clearing Credential Manager state never completes under
     * Robolectric, so sign-out tests inject a no-op. Production uses the real
     * Credential Manager. */
    private val clearCredentialState: suspend () -> Unit = {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    },
) : SyncSession {
    private val _state = MutableStateFlow<AuthState>(initialState())
    override val state: StateFlow<AuthState> = _state.asStateFlow()

    /** Test seam: inject a known session and gateways without booting Firebase. */
    internal constructor(
        context: Context,
        initialState: AuthState,
        authGateway: GoogleAuthGateway,
        migrationProvider: () -> GuestMigration?,
        dataOwner: LocalDataOwnerStore = SharedPrefsLocalDataOwnerStore(context),
        clearCredentialState: suspend () -> Unit = {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        },
    ) : this(context, authGateway, migrationProvider, dataOwner, clearCredentialState) {
        _state.value = initialState
    }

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

    /** Empty/whitespace profile fields are as useless as null — normalize once here. */
    private fun String?.nonBlank(): String? = this?.takeIf { it.isNotBlank() }

    /** Best-effort guest session at app start; never throws, offline-safe. */
    suspend fun signInAnonymously() {
        if (_state.value !is AuthState.SignedOut) return
        val result = runCatching { authGateway.signInAnonymously() }.getOrNull() ?: return
        if (_state.value is AuthState.SignedOut) {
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
            GetGoogleIdOption
                .Builder()
                .setServerClientId(serverClientId)
                .setFilterByAuthorizedAccounts(false)
                .build()
        val request =
            GetCredentialRequest
                .Builder()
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
                is GoogleIdTokenCredential -> {
                    credential
                }

                is CustomCredential -> {
                    runCatching {
                        GoogleIdTokenCredential.createFrom(credential.data)
                    }.getOrElse {
                        return GoogleSignInResult.Error("Unexpected credential type")
                    }
                }

                else -> {
                    return GoogleSignInResult.Error("Unexpected credential type")
                }
            }
        runCatching { FirebaseAuth.getInstance() }.getOrNull()
            ?: return GoogleSignInResult.BackendNotConfigured
        return signInWithGoogleIdentity(
            GoogleIdentity(
                idToken = googleCredential.idToken,
                id = googleCredential.id,
                displayName = googleCredential.displayName,
                givenName = googleCredential.givenName,
                profilePictureUri = googleCredential.profilePictureUri?.toString(),
            ),
        )
    }

    /**
     * Links the current guest or signs in directly, then exposes the resulting
     * session. Only a credential-already-in-use collision may trigger the
     * fallback: every other failure keeps the guest uid intact.
     */
    internal suspend fun signInWithGoogleIdentity(identity: GoogleIdentity): GoogleSignInResult {
        val currentUser = runCatching { authGateway.currentUser() }.getOrNull()
        val attempt =
            runCatching {
                if (currentUser != null && currentUser.isAnonymous) {
                    authGateway.linkGoogleCredential(identity.idToken)
                } else {
                    authGateway.signInWithGoogleCredential(identity.idToken)
                }
            }
        val resolved =
            attempt.getOrNull()
                ?: return recoverFromLinkFailure(attempt.exceptionOrNull(), currentUser, identity)
        return applySignedInUser(resolved, identity)
    }

    /**
     * A failed link is recoverable only when the credential is already tied to
     * an existing account. Sign in to learn that account's uid, migrate the
     * guest's local progress there, and *only then* switch the exposed state.
     */
    private suspend fun recoverFromLinkFailure(
        failure: Throwable?,
        currentUser: AuthUserSnapshot?,
        identity: GoogleIdentity,
    ): GoogleSignInResult {
        if (failure !is FirebaseAuthException || failure.errorCode != CREDENTIAL_ALREADY_IN_USE) {
            return GoogleSignInResult.Error(failure?.message ?: "Sign-in failed")
        }
        val signedIn =
            runCatching { authGateway.signInWithGoogleCredential(identity.idToken) }.getOrNull()
                ?: return GoogleSignInResult.Error("Sign-in failed after account collision")
        val oldUid = currentUser?.takeIf { it.isAnonymous }?.uid
        val tainted = runCatching { dataOwner.taintedOwner() }.getOrNull()
        if (oldUid != null && oldUid != signedIn.uid) {
            if (tainted != null && tainted != signedIn.uid) {
                // FX-91: this guest was created by signOut() and still holds
                // the previous account's local data. Sign-in proceeds, but
                // the automatic guest→account import is suppressed — the
                // player must choose keep/erase first (see acknowledgeLocalDataKeep).
                Log.i(TAG, "Sign-in: skipping guest import; local data belongs to a previous account")
            } else {
                val migrated =
                    runCatching {
                        migrationProvider()?.migrateGuestToAccount(oldUid, signedIn.uid) ?: false
                    }.getOrDefault(false)
                if (!migrated) return GoogleSignInResult.Error("Guest progress migration failed")
                if (tainted == signedIn.uid) dataOwner.clearTaint()
            }
        }
        return applySignedInUser(signedIn, identity)
    }

    /** Resolve the best profile fields once and publish the permanent session. */
    private suspend fun applySignedInUser(
        user: AuthUserSnapshot,
        identity: GoogleIdentity,
    ): GoogleSignInResult {
        val displayName =
            user.displayName.nonBlank()
                ?: user.providerDisplayNames.mapNotNull { it.nonBlank() }.firstOrNull()
                ?: identity.displayName.nonBlank()
                ?: identity.givenName.nonBlank()
        val photoUrl = user.photoUrl ?: identity.profilePictureUri
        if (user.displayName.nonBlank() == null && displayName != null) {
            runCatching { authGateway.updateProfile(displayName, photoUrl) }
        }
        // Returning to the account that owns the local data makes it claimed again.
        if (runCatching { dataOwner.taintedOwner() }.getOrNull() == user.uid) {
            dataOwner.clearTaint()
        }
        _state.value =
            AuthState.Google(
                uid = user.uid,
                displayName = displayName,
                email = user.email ?: identity.id,
                photoUrl = photoUrl,
            )
        return GoogleSignInResult.Success(displayName)
    }

    /**
     * Clears the Firebase session and the Credential Manager state.
     *
     * FX-91: the local stores are deliberately *not* wiped here (device data
     * survives sign-out by design), but they are marked as belonging to the
     * departing account. Until the player explicitly opts in, a fresh guest
     * must not import that data into another account and cloud pushes are
     * blocked (see [SyncSession.hasUnclaimedLocalData]). The keep/erase choice
     * itself is a Settings/UI concern; [acknowledgeLocalDataKeep] and
     * `CloudSyncRepository.eraseLocalProgress` are the data-side hooks.
     */
    suspend fun signOut() {
        val departingUid = currentUid()
        runCatching { FirebaseAuth.getInstance().signOut() }
        runCatching { clearCredentialState() }
        _state.value = AuthState.SignedOut
        if (departingUid != null) {
            dataOwner.markTainted(departingUid)
        }
        // Anonymous-first: sign-out falls straight back to a fresh guest
        // session — otherwise uid stays null and leaderboard/community/sync
        // silently no-op for the rest of the session.
        signInAnonymously()
    }

    /**
     * FX-91 explicit "keep my local data" consent. Call from Settings only
     * after the player has chosen to keep the current guest's data; from then
     * on guest→account import and cloud pushes are allowed again.
     */
    fun acknowledgeLocalDataKeep() {
        dataOwner.clearTaint()
    }

    /** The uid Firebase Auth itself is signed into (may differ after a failed link). */
    override fun currentFirebaseUid(): String? = runCatching { authGateway.currentUser()?.uid }.getOrNull()

    override fun hasUnclaimedLocalData(): Boolean = runCatching { dataOwner.taintedOwner() != null }.getOrDefault(false)

    /** Current uid when a session (guest or Google) exists, else null. */
    override fun currentUid(): String? =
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
