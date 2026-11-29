package com.littlebridge.turn.data.community

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.Timestamp
import com.google.firebase.database.collection.ImmutableSortedSet
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.core.QueryOrPipeline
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
import org.junit.Assert.assertTrue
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

        override suspend fun signInAnonymously(): AuthUserSnapshot? = null

        override suspend fun linkGoogleCredential(idToken: String): AuthUserSnapshot = error("unused")

        override suspend fun signInWithGoogleCredential(idToken: String): AuthUserSnapshot = error("unused")

        override suspend fun updateProfile(
            displayName: String,
            photoUrl: String?,
        ) = Unit
    }

    private fun protoValue(value: Any): Value =
        when (value) {
            is String -> {
                Value.newBuilder().setStringValue(value).build()
            }

            is Long -> {
                Value.newBuilder().setIntegerValue(value).build()
            }

            is Double -> {
                Value.newBuilder().setDoubleValue(value).build()
            }

            is Timestamp -> {
                Value
                    .newBuilder()
                    .setTimestampValue(
                        com.google.protobuf.Timestamp
                            .newBuilder()
                            .setSeconds(value.seconds)
                            .setNanos(value.nanoseconds),
                    ).build()
            }

            else -> {
                error("Unsupported snapshot value: $value")
            }
        }

    @Test
    fun browseReturnsLevelWithServerTimestampUploadedAt() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val firestore = dummyFirestore()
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
                com.google.firebase.firestore.core.Query
                    .atPath(ResourcePath.fromString("community_levels"))
            val view =
                ViewSnapshot.fromInitialDocuments(
                    queryWrapper(coreQuery),
                    documents,
                    mutatedKeys,
                    false,
                    false,
                    false,
                )
            val snapshotCtor: Constructor<QuerySnapshot> =
                QuerySnapshot::class.java.getDeclaredConstructor(
                    com.google.firebase.firestore.Query::class.java,
                    ViewSnapshot::class.java,
                    FirebaseFirestore::class.java,
                )
            snapshotCtor.isAccessible = true
            val querySnapshot =
                snapshotCtor.newInstance(publicQuery(coreQuery, firestore), view, firestore)

            val levels =
                CommunityRepository(
                    auth,
                    Analytics(context),
                    { firestore },
                    { _, _, _, _ -> querySnapshot },
                    { _, _, _ -> emptyMap() },
                ).browse()

            assertEquals(1, levels.size)
            assertEquals("L1", levels.single().id)
            assertEquals(expected, levels.single().uploadedAt)
        }

    @Test
    fun missingBackendIsATypedUnavailableFailure() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val repo =
                CommunityRepository(
                    AuthRepository(
                        context = context,
                        initialState = AuthState.SignedOut,
                        authGateway = NoOpGateway(),
                        migrationProvider = { null },
                    ),
                    Analytics(context),
                    { null },
                    { _, _, _, _ -> null },
                    { _, _, _ -> emptyMap() },
                )

            val result = repo.browsePage()

            assertTrue(result is CommunityResult.Failure)
            assertEquals(CommunityError.BackendUnavailable, (result as CommunityResult.Failure).error)
        }

    @Test
    fun browseFailureIsATypedErrorInsteadOfAnEmptyFeed() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val firestore = dummyFirestore()
            val auth =
                AuthRepository(
                    context = context,
                    initialState = AuthState.SignedOut,
                    authGateway = NoOpGateway(),
                    migrationProvider = { null },
                )
            val repo =
                CommunityRepository(
                    auth,
                    Analytics(context),
                    { firestore },
                    { _, _, _, _ -> error("firestore unavailable") },
                    { _, _, _ -> emptyMap() },
                )

            val result = repo.browsePage()

            assertTrue(result is CommunityResult.Failure)
            val error = (result as CommunityResult.Failure).error
            assertTrue(error is CommunityError.Backend)
            assertEquals("firestore unavailable", (error as CommunityError.Backend).message)
        }

    @Test
    fun browseBatchesLikeLookupsAndHonorsCursor() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val firestore = dummyFirestore()
            val querySnapshot = snapshotOf(firestore, "L1", "L2")
            val auth =
                AuthRepository(
                    context = context,
                    initialState = AuthState.Anonymous("bob"),
                    authGateway = NoOpGateway(),
                    migrationProvider = { null },
                )
            var likeCalls = 0
            var likedIds = emptyList<String>()
            var receivedCursor: DocumentSnapshot? = null
            val cursor = snapshotOf(firestore, "L0").documents.single()
            val repo =
                CommunityRepository(
                    auth,
                    Analytics(context),
                    { firestore },
                    { _, _, _, c ->
                        receivedCursor = c
                        querySnapshot
                    },
                    { _, _, ids ->
                        likeCalls++
                        likedIds = ids
                        mapOf("L1" to true)
                    },
                )

            val result = repo.browsePage(limit = 2, cursor = cursor)

            assertTrue(result is CommunityResult.Success)
            val page = (result as CommunityResult.Success).value
            assertEquals(listOf("L1", "L2"), page.levels.map { it.id })
            assertTrue(page.levels.first().likedByYou)
            assertEquals(1, likeCalls)
            assertEquals(listOf("L1", "L2"), likedIds)
            assertEquals(cursor, receivedCursor)
        }

    /** Builds a real QuerySnapshot through the SDK's own document model. */
    private fun snapshotOf(
        firestore: FirebaseFirestore,
        vararg ids: String,
    ): QuerySnapshot {
        val documents =
            ids.fold(DocumentSet.emptySet(Document.KEY_COMPARATOR)) { set, id ->
                val stored =
                    MutableDocument.newFoundDocument(
                        DocumentKey.fromPathString("community_levels/$id"),
                        SnapshotVersion.NONE,
                        ObjectValue.fromMap(
                            mapOf<String, Any>(
                                "name" to "Level $id",
                                "authorName" to "Author",
                                "authorUid" to "alice",
                                "levelJson" to "{}",
                                "likes" to 1L,
                                "difficulty" to 2.0,
                                "uploadedAt" to Timestamp(Date(1_700_000_000_000L)),
                            ).mapValues { protoValue(it.value) },
                        ),
                    )
                set.add(stored)
            }
        val mutatedKeys = ImmutableSortedSet(emptyList<DocumentKey>(), DocumentKey.comparator())
        val coreQuery =
            com.google.firebase.firestore.core.Query
                .atPath(ResourcePath.fromString("community_levels"))
        val view =
            ViewSnapshot.fromInitialDocuments(
                queryWrapper(coreQuery),
                documents,
                mutatedKeys,
                false,
                false,
                false,
            )
        val ctor: Constructor<QuerySnapshot> =
            QuerySnapshot::class.java.getDeclaredConstructor(
                com.google.firebase.firestore.Query::class.java,
                ViewSnapshot::class.java,
                FirebaseFirestore::class.java,
            )
        ctor.isAccessible = true
        return ctor.newInstance(publicQuery(coreQuery, firestore), view, firestore)
    }

    /** Builds the public Query facade from a core query without a live Firestore. */
    private fun publicQuery(
        coreQuery: com.google.firebase.firestore.core.Query,
        firestore: FirebaseFirestore,
    ): com.google.firebase.firestore.Query {
        val ctor =
            com.google.firebase.firestore.Query::class.java.getDeclaredConstructor(
                com.google.firebase.firestore.core.Query::class.java,
                FirebaseFirestore::class.java,
            )
        ctor.isAccessible = true
        return ctor.newInstance(coreQuery, firestore) as com.google.firebase.firestore.Query
    }

    /**
     * Allocates a Firestore reference without booting Firebase. The repository
     * and the reflection-built QuerySnapshot only store/pass this reference;
     * no methods are ever invoked on it, and initialising Firebase here would
     * start Play Services measurement (its bytecode fails JVM verification).
     */
    private fun dummyFirestore(): FirebaseFirestore {
        val unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe")
        unsafeField.isAccessible = true
        val unsafe = unsafeField.get(null)
        val allocate = unsafe.javaClass.getMethod("allocateInstance", Class::class.java)
        return allocate.invoke(unsafe, FirebaseFirestore::class.java) as FirebaseFirestore
    }

    /**
     * `QueryOrPipeline.QueryWrapper` is `internal` to the Firestore module, so
     * Kotlin blocks direct construction from this test. Build it reflectively;
     * the constructor is public at the JVM level and the result is a public
     * [QueryOrPipeline] that `ViewSnapshot.fromInitialDocuments` accepts.
     */
    private fun queryWrapper(coreQuery: com.google.firebase.firestore.core.Query): QueryOrPipeline {
        val wrapperClass = Class.forName("com.google.firebase.firestore.core.QueryOrPipeline\$QueryWrapper")
        val ctor =
            wrapperClass.getDeclaredConstructor(com.google.firebase.firestore.core.Query::class.java)
        ctor.isAccessible = true
        return ctor.newInstance(coreQuery) as QueryOrPipeline
    }
}
