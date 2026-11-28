package com.littlebridge.turn.data.community

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.Timestamp
import com.google.firebase.database.collection.ImmutableSortedSet
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.core.ViewSnapshot
import com.google.firebase.firestore.model.Document
import com.google.firebase.firestore.model.DocumentKey
import com.google.firebase.firestore.model.DocumentSet
import com.google.firebase.firestore.model.MutableDocument
import com.google.firebase.firestore.model.ObjectValue
import com.google.firebase.firestore.model.ResourcePath
import com.google.firebase.firestore.model.SnapshotVersion
import com.google.firestore.v1.Value
import com.littlebridge.turn.data.analytics.Analytics
import com.littlebridge.turn.data.auth.AuthRepository
import com.littlebridge.turn.data.auth.AuthState
import com.littlebridge.turn.data.auth.AuthUserSnapshot
import com.littlebridge.turn.data.auth.GoogleAuthGateway
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.lang.reflect.Constructor
import java.util.Date

/**
 * A level uploaded with FieldValue.serverTimestamp() has a Timestamp-backed
 * uploadedAt. getLong() throws on it; browse() must still return the level.
 *
 * Real Firestore snapshot objects are built through the SDK's own document
 * model (reflection only for package-private factories) so no mocking library
 * is needed.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class CommunityRepositoryBrowseTest {
    private class NoOpGateway : GoogleAuthGateway {
        override fun currentUser(): AuthUserSnapshot? = null

        override suspend fun linkGoogleCredential(idToken: String): AuthUserSnapshot = error("unused")

        override suspend fun signInWithGoogleCredential(idToken: String): AuthUserSnapshot = error("unused")

        override suspend fun updateProfile(
            displayName: String,
            photoUrl: String?,
        ) = Unit
    }

    private fun protoValue(value: Any): Value =
        when (value) {
            is String -> Value.newBuilder().setStringValue(value).build()
            is Long -> Value.newBuilder().setIntegerValue(value).build()
            is Double -> Value.newBuilder().setDoubleValue(value).build()
            is Timestamp ->
                Value.newBuilder()
                    .setTimestampValue(
                        com.google.protobuf.Timestamp.newBuilder()
                            .setSeconds(value.seconds)
                            .setNanos(value.nanoseconds),
                    ).build()
            else -> error("Unsupported snapshot value: $value")
        }

    @Test
    fun browseReturnsLevelWithServerTimestampUploadedAt() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(
                    context,
                    FirebaseOptions.Builder()
                        .setApplicationId("1:000000000000:android:0000000000000000000000")
                        .setApiKey("test-api-key")
                        .setProjectId("demo-turn")
                        .build(),
                )
            }
            val firestore = FirebaseFirestore.getInstance()
            val auth =
                AuthRepository(
                    context = context,
                    initialState = AuthState.SignedOut,
                    authGateway = NoOpGateway(),
                    migrationProvider = { null },
                )
            val expected = 1_700_000_000_000L
            val fields =
                mapOf<String, Any>(
                    "name" to "Level",
                    "authorName" to "Author",
                    "authorUid" to "alice",
                    "levelJson" to "{}",
                    "likes" to 2L,
                    "difficulty" to 3.5,
                    "uploadedAt" to Timestamp(Date(expected)),
                )

            val stored =
                MutableDocument.newFoundDocument(
                    DocumentKey.fromPathString("community_levels/L1"),
                    SnapshotVersion.NONE,
                    ObjectValue.fromMap(fields.mapValues { protoValue(it.value) }),
                )
            val documents = DocumentSet.emptySet(Document.KEY_COMPARATOR).add(stored)
            val mutatedKeys = ImmutableSortedSet(emptyList<DocumentKey>(), DocumentKey.comparator())
            val coreQuery =
                com.google.firebase.firestore.core.Query.atPath(ResourcePath.fromString("community_levels"))
            val view =
                ViewSnapshot.fromInitialDocuments(coreQuery, documents, mutatedKeys, false, false, false)
            val snapshotCtor: Constructor<QuerySnapshot> =
                QuerySnapshot::class.java.getDeclaredConstructor(
                    com.google.firebase.firestore.Query::class.java,
                    ViewSnapshot::class.java,
                    FirebaseFirestore::class.java,
                )
            snapshotCtor.isAccessible = true
            val querySnapshot =
                snapshotCtor.newInstance(firestore.collection("community_levels"), view, firestore)

            val levels =
                CommunityRepository(
                    auth,
                    Analytics(context),
                    { null },
                    { _, _, _ -> querySnapshot },
                ).browse()

            assertEquals(1, levels.size)
            assertEquals("L1", levels.single().id)
            assertEquals(expected, levels.single().uploadedAt)
        }
}
