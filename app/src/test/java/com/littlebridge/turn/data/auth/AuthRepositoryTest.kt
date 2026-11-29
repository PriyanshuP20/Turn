package com.littlebridge.turn.data.auth

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Google-link hardening (P0-5): a transient link failure must leave the guest
 * uid alone; only ERROR_CREDENTIAL_ALREADY_IN_USE may migrate the guest's
 * local progress and then switch to the existing account.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class AuthRepositoryTest {
    private class FakeGateway : GoogleAuthGateway {
        var current: AuthUserSnapshot? = null
        var anonymousUser: AuthUserSnapshot? = null
        var linkError: Throwable? = null
        var signedIn: AuthUserSnapshot = account()
        val events = mutableListOf<String>()

        override fun currentUser(): AuthUserSnapshot? = current

        override suspend fun signInAnonymously(): AuthUserSnapshot? {
            events += "anonymous"
            return anonymousUser
        }

        override suspend fun linkGoogleCredential(idToken: String): AuthUserSnapshot {
            events += "link"
            linkError?.let { throw it }
            return signedIn
        }

        override suspend fun signInWithGoogleCredential(idToken: String): AuthUserSnapshot {
            events += "signIn"
            return signedIn
        }

        override suspend fun updateProfile(
            displayName: String,
            photoUrl: String?,
        ) {
            events += "updateProfile"
        }
    }

    private class FakeMigration : GuestMigration {
        var result = true
        var onMigrate: (() -> Unit)? = null
        val calls = mutableListOf<Pair<String, String>>()

        override suspend fun migrateGuestToAccount(
            oldUid: String,
            newUid: String,
        ): Boolean {
            calls += oldUid to newUid
            onMigrate?.invoke()
            return result
        }
    }

    private class FakeLocalDataOwnerStore : LocalDataOwnerStore {
        var tainted: String? = null

        override fun taintedOwner(): String? = tainted

        override fun markTainted(ownerUid: String) {
            tainted = ownerUid
        }

        override fun clearTaint() {
            tainted = null
        }
    }

    companion object {
        private fun guest(uid: String = "guest-uid") =
            AuthUserSnapshot(
                uid = uid,
                isAnonymous = true,
                displayName = null,
                email = null,
                photoUrl = null,
                providerDisplayNames = emptyList(),
            )

        private fun account(uid: String = "google-uid") =
            AuthUserSnapshot(
                uid = uid,
                isAnonymous = false,
                displayName = "Existing Player",
                email = "player@gmail.com",
                photoUrl = null,
                providerDisplayNames = listOf("Existing Player"),
            )
    }

    private val identity =
        GoogleIdentity(
            idToken = "fake-id-token",
            id = "google-id",
            displayName = "Fresh Google Name",
            givenName = "Fresh",
            profilePictureUri = "https://example.com/avatar.png",
        )

    private fun repository(
        gateway: GoogleAuthGateway,
        migration: GuestMigration,
        initialState: AuthState = AuthState.Anonymous("guest-uid"),
        dataOwner: LocalDataOwnerStore = FakeLocalDataOwnerStore(),
    ): AuthRepository {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return AuthRepository(
            context = context,
            initialState = initialState,
            authGateway = gateway,
            migrationProvider = { migration },
            dataOwner = dataOwner,
            clearCredentialState = {},
        )
    }

    @Test
    fun transientLinkErrorPreservesGuestUid() =
        runTest {
            val gateway =
                FakeGateway().apply {
                    current = guest()
                    linkError = FirebaseAuthException("ERROR_NETWORK_REQUEST_FAILED", "network down")
                }
            val migration = FakeMigration()
            val repo = repository(gateway, migration)

            val result = repo.signInWithGoogleIdentity(identity)

            assertTrue(result is GoogleSignInResult.Error)
            assertEquals(AuthState.Anonymous("guest-uid"), repo.state.value)
            assertTrue(migration.calls.isEmpty())
            assertEquals(listOf("link"), gateway.events)
        }

    @Test
    fun credentialAlreadyInUseMigratesGuestBeforeSwitch() =
        runTest {
            val gateway =
                FakeGateway().apply {
                    current = guest()
                    linkError = FirebaseAuthException("ERROR_CREDENTIAL_ALREADY_IN_USE", "collision")
                }
            val migration = FakeMigration()
            lateinit var repo: AuthRepository
            migration.onMigrate = {
                // The guest session must still be the exposed state while the
                // migration runs — no orphaned progress, no premature restore.
                assertEquals(AuthState.Anonymous("guest-uid"), repo.state.value)
                gateway.events += "migrate"
            }
            repo = repository(gateway, migration)

            val result = repo.signInWithGoogleIdentity(identity)

            assertTrue(result is GoogleSignInResult.Success)
            assertEquals(listOf("link", "signIn", "migrate"), gateway.events)
            assertEquals(listOf("guest-uid" to "google-uid"), migration.calls)
            assertEquals("google-uid", (repo.state.value as AuthState.Google).uid)
        }

    @Test
    fun migrationFailureReturnsErrorWithoutSwitchingUid() =
        runTest {
            val gateway =
                FakeGateway().apply {
                    current = guest()
                    linkError = FirebaseAuthException("ERROR_CREDENTIAL_ALREADY_IN_USE", "collision")
                }
            val migration =
                FakeMigration().apply {
                    result = false
                }
            val repo = repository(gateway, migration)

            val result = repo.signInWithGoogleIdentity(identity)

            assertTrue(result is GoogleSignInResult.Error)
            assertEquals(AuthState.Anonymous("guest-uid"), repo.state.value)
            assertEquals(listOf("guest-uid" to "google-uid"), migration.calls)
        }

    @Test
    fun directSignInFallsBackToIdentityProfileFields() =
        runTest {
            val signedIn =
                account("direct-uid").copy(
                    displayName = "   ",
                    email = null,
                    providerDisplayNames = emptyList(),
                    photoUrl = null,
                )
            val gateway =
                FakeGateway().apply {
                    current = null
                    this.signedIn = signedIn
                }
            val repo = repository(gateway, FakeMigration())

            val result = repo.signInWithGoogleIdentity(identity)

            assertTrue(result is GoogleSignInResult.Success)
            assertEquals("Fresh Google Name", (result as GoogleSignInResult.Success).displayName)
            assertEquals(listOf("signIn", "updateProfile"), gateway.events)
            val state = repo.state.value as AuthState.Google
            assertEquals("direct-uid", state.uid)
            assertEquals("Fresh Google Name", state.displayName)
            assertEquals(identity.id, state.email)
            assertEquals(identity.profilePictureUri, state.photoUrl)
        }

    @Test
    fun genericSignInErrorKeepsGuestAndSurfacesOriginalMessage() =
        runTest {
            val gateway =
                FakeGateway().apply {
                    current = guest()
                    linkError = FirebaseAuthException("ERROR_NETWORK_REQUEST_FAILED", "network down")
                }
            val migration = FakeMigration()
            val repo = repository(gateway, migration)

            val result = repo.signInWithGoogleIdentity(identity)

            assertTrue(result is GoogleSignInResult.Error)
            assertEquals("network down", (result as GoogleSignInResult.Error).message)
            assertEquals(AuthState.Anonymous("guest-uid"), repo.state.value)
            assertTrue(migration.calls.isEmpty())
            assertEquals(listOf("link"), gateway.events)
        }

    // ── FX-91: sign-out must not leak the previous account's local data ──

    @Test
    fun signOutBlocksAutomaticImportIntoAnotherAccount() =
        runTest {
            val gateway =
                FakeGateway().apply {
                    current = guest("new-guest")
                    anonymousUser = guest("new-guest")
                    linkError = FirebaseAuthException("ERROR_CREDENTIAL_ALREADY_IN_USE", "collision")
                    signedIn = account("account-b")
                }
            val migration = FakeMigration()
            val dataOwner = FakeLocalDataOwnerStore()
            val repo =
                repository(
                    gateway,
                    migration,
                    initialState = AuthState.Google("account-a", "A", null, null),
                    dataOwner = dataOwner,
                )

            repo.signOut()

            assertEquals(AuthState.Anonymous("new-guest"), repo.state.value)
            assertEquals("account-a", dataOwner.taintedOwner())
            assertTrue(repo.hasUnclaimedLocalData())

            val result = repo.signInWithGoogleIdentity(identity)

            assertTrue(result is GoogleSignInResult.Success)
            assertTrue("previous account data must not be imported", migration.calls.isEmpty())
            assertTrue(repo.hasUnclaimedLocalData())
        }

    @Test
    fun explicitKeepConsentReenablesGuestImportAfterSignOut() =
        runTest {
            val gateway =
                FakeGateway().apply {
                    current = guest("new-guest")
                    anonymousUser = guest("new-guest")
                    linkError = FirebaseAuthException("ERROR_CREDENTIAL_ALREADY_IN_USE", "collision")
                    signedIn = account("account-b")
                }
            val migration = FakeMigration()
            val dataOwner = FakeLocalDataOwnerStore()
            val repo =
                repository(
                    gateway,
                    migration,
                    initialState = AuthState.Google("account-a", "A", null, null),
                    dataOwner = dataOwner,
                )

            repo.signOut()
            repo.acknowledgeLocalDataKeep()
            assertFalse(repo.hasUnclaimedLocalData())

            assertTrue(repo.signInWithGoogleIdentity(identity) is GoogleSignInResult.Success)

            assertEquals(listOf("new-guest" to "account-b"), migration.calls)
        }

    @Test
    fun returningToSameAccountClearsTaintAfterSignOut() =
        runTest {
            val gateway =
                FakeGateway().apply {
                    current = guest("new-guest")
                    anonymousUser = guest("new-guest")
                    linkError = FirebaseAuthException("ERROR_CREDENTIAL_ALREADY_IN_USE", "collision")
                    signedIn = account("account-a")
                }
            val migration = FakeMigration()
            val dataOwner = FakeLocalDataOwnerStore()
            val repo =
                repository(
                    gateway,
                    migration,
                    initialState = AuthState.Google("account-a", "A", null, null),
                    dataOwner = dataOwner,
                )

            repo.signOut()
            assertTrue(repo.hasUnclaimedLocalData())
            assertTrue(repo.signInWithGoogleIdentity(identity) is GoogleSignInResult.Success)

            // It is the same account, so importing its own local data is safe.
            assertEquals(listOf("new-guest" to "account-a"), migration.calls)
            assertFalse(repo.hasUnclaimedLocalData())
        }
}
