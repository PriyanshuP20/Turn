package com.littlebridge.turn.data.sync

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.littlebridge.turn.data.progress.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Device-local settings must never roam to (or back from) another device. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class SettingsSyncExclusionTest {
    private fun repository() = SettingsRepository(ApplicationProvider.getApplicationContext<Context>())

    @Test
    fun deviceLocalSettingsExcludedFromSync() =
        runTest {
            val repo = repository()
            repo.setRotateHintSeen(true)
            repo.setSignInPromptShown(true)
            repo.setCloudSyncedUid("google-uid")
            repo.setTheme("aurora")

            val snapshot = repo.syncSnapshot()
            assertTrue(snapshot.containsKey("theme"))
            assertFalse(snapshot.containsKey("rotate_hint_seen"))
            assertFalse(snapshot.containsKey("sign_in_prompt_shown"))
            assertFalse(snapshot.containsKey("cloud_synced_uid"))

            repo.applySyncEntries(
                mapOf(
                    "theme" to SyncEntry.ofString("sunset"),
                    "rotate_hint_seen" to SyncEntry.ofBoolean(false),
                    "sign_in_prompt_shown" to SyncEntry.ofBoolean(false),
                    "cloud_synced_uid" to SyncEntry.ofString("other-uid"),
                ),
            )

            assertEquals("sunset", repo.syncSnapshot()["theme"]!!.asString())
            assertTrue(repo.syncSnapshot().keys.none { it in SettingsRepository.DEVICE_LOCAL_SETTINGS_KEYS })
            assertTrue(repo.rotateHintSeen.first())
            assertTrue(repo.signInPromptShown.first())
            assertEquals("google-uid", repo.cloudSyncedUid.first())
        }

    @Test
    fun deviceLocalSettingsSurviveTombstoneReplace() =
        runTest {
            val repo = repository()
            repo.setRotateHintSeen(true)
            repo.setSignInPromptShown(true)
            repo.setCloudSyncedUid("google-uid")
            repo.setTheme("aurora")

            repo.applySyncEntries(
                mapOf(
                    "theme" to SyncEntry.ofString("sunset"),
                    "cloud_synced_uid" to SyncEntry.ofString("other-uid"),
                    "rotate_hint_seen" to SyncEntry.ofBoolean(false),
                ),
                replaceAll = true,
            )

            assertEquals("sunset", repo.syncSnapshot()["theme"]!!.asString())
            assertTrue(repo.rotateHintSeen.first())
            assertTrue(repo.signInPromptShown.first())
            assertEquals("google-uid", repo.cloudSyncedUid.first())
        }
}
