package com.littlebridge.turn.data.ads.remoteconfig

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Parity test for the ads Remote Config template.
 *
 * Parses `remoteconfig.json` and verifies every expected ads parameter exists
 * with the correct type and default value. This catches drift between the
 * in-code defaults and the published template without needing Firebase access.
 */
internal class RemoteConfigTemplateTest {
    @Test
    fun adsParametersMatchExpectedTemplate() {
        val json = Json.parseToJsonElement(File("../remoteconfig.json").readText()).jsonObject
        val parameters = json["parameters"]!!.jsonObject

        val expected =
            buildList {
                addAll(GLOBAL_EXPECTATIONS)
                addAll(PLACEMENT_EXPECTATIONS)
                addAll(NON_ADS_EXPECTATIONS)
            }
        // Every published key must be asserted explicitly — not merely
        // present while an unchecked sibling drifts.
        assertEquals(93, expected.size)
        assertEquals(expected.map { it.key }.toSet().size, expected.size)

        for ((key, expectedValue, expectedType) in expected) {
            assertTrue("Missing parameter: $key", key in parameters)

            val parameter = parameters[key]!!.jsonObject
            val actualType = parameter["valueType"]!!.jsonPrimitive.content
            val actualValue = parameter["defaultValue"]!!.jsonObject["value"]!!.jsonPrimitive.content

            assertEquals("Wrong valueType for $key", expectedType, actualType)
            assertEquals("Wrong default value for $key", expectedValue, actualValue)
        }

        // Sanity check: the template should contain the existing
        // update/payment/notification parameters plus the 75 ads parameters.
        // The existing file contains 18 non-ads parameters, so the total is 93.
        assertEquals(93, parameters.size)
    }

    private data class ExpectedParam(
        val key: String,
        val value: String,
        val type: String,
    )

    companion object {
        private val GLOBAL_EXPECTATIONS =
            listOf(
                ExpectedParam("ads_enabled", "true", "BOOLEAN"),
                ExpectedParam("banner_enabled", "true", "BOOLEAN"),
                ExpectedParam("interstitial_enabled", "true", "BOOLEAN"),
                ExpectedParam("rewarded_enabled", "true", "BOOLEAN"),
                ExpectedParam("native_enabled", "false", "BOOLEAN"),
                ExpectedParam("app_open_enabled", "false", "BOOLEAN"),
                ExpectedParam("premium_reward_auto_grant", "true", "BOOLEAN"),
                ExpectedParam("tag_for_child_directed_treatment", "false", "BOOLEAN"),
                ExpectedParam("tag_for_under_age_of_consent", "false", "BOOLEAN"),
                ExpectedParam("provider_admob_enabled", "true", "BOOLEAN"),
                ExpectedParam("provider_unity_enabled", "false", "BOOLEAN"),
                ExpectedParam("provider_meta_enabled", "false", "BOOLEAN"),
                ExpectedParam("provider_applovin_enabled", "false", "BOOLEAN"),
                ExpectedParam("interstitial_cooldown", "120", "NUMBER"),
                ExpectedParam("interstitial_session_limit", "4", "NUMBER"),
                ExpectedParam("interstitial_daily_limit", "12", "NUMBER"),
                ExpectedParam("rewarded_cooldown", "60", "NUMBER"),
                ExpectedParam("first_session_grace_minutes", "5", "NUMBER"),
                ExpectedParam("min_actions_before_first", "3", "NUMBER"),
                ExpectedParam("provider_admob_priority", "1", "NUMBER"),
                ExpectedParam("provider_unity_priority", "2", "NUMBER"),
                ExpectedParam("provider_meta_priority", "3", "NUMBER"),
                ExpectedParam("provider_applovin_priority", "4", "NUMBER"),
            )

        /** Update, monetization and nudge keys also published in the template. */
        private val NON_ADS_EXPECTATIONS =
            listOf(
                ExpectedParam("force_update_version", "1", "NUMBER"),
                ExpectedParam("soft_update_version", "2", "NUMBER"),
                ExpectedParam("payments_enabled", "true", "BOOLEAN"),
                ExpectedParam("premium_enabled", "true", "BOOLEAN"),
                ExpectedParam("subscriptions_enabled", "true", "BOOLEAN"),
                ExpectedParam("premium_monthly_product_id", "premium_monthly", "STRING"),
                ExpectedParam("premium_yearly_product_id", "premium_yearly", "STRING"),
                ExpectedParam("lifetime_enabled", "true", "BOOLEAN"),
                ExpectedParam("lifetime_product_id", "premium_lifetime", "STRING"),
                ExpectedParam("remove_ads_enabled", "true", "BOOLEAN"),
                ExpectedParam("remove_ads_product_id", "remove_ads", "STRING"),
                ExpectedParam("local_notification_enabled", "true", "BOOLEAN"),
                ExpectedParam("local_notification_interval_minutes", "120", "NUMBER"),
                ExpectedParam("noti_1_text", "Come back and see what's new.", "STRING"),
                ExpectedParam("noti_2_text", "Ready to continue where you left off?", "STRING"),
                ExpectedParam("noti_3_text", "There's more waiting for you.", "STRING"),
                ExpectedParam("noti_4_text", "Take a moment to check out what's new.", "STRING"),
                ExpectedParam("noti_5_text", "Your next puzzle is waiting.", "STRING"),
            )

        private val PLACEMENT_EXPECTATIONS: List<ExpectedParam> =
            buildList {
                fun placement(
                    name: String,
                    enabled: Boolean,
                    cooldown: Long,
                    maxSession: Int,
                    maxDay: Int,
                ) {
                    val prefix = "placement_${name.lowercase()}_"
                    add(ExpectedParam("${prefix}enabled", enabled.toString(), "BOOLEAN"))
                    add(ExpectedParam("${prefix}cooldown", cooldown.toString(), "NUMBER"))
                    add(ExpectedParam("${prefix}max_session", maxSession.toString(), "NUMBER"))
                    add(ExpectedParam("${prefix}max_day", maxDay.toString(), "NUMBER"))
                }

                placement("HOME_BOTTOM", true, 0, 2147483647, 2147483647)
                placement("LEVEL_SELECT_BOTTOM", true, 0, 2147483647, 2147483647)
                placement("SETTINGS_BOTTOM", true, 0, 2147483647, 2147483647)
                placement("STATS_BOTTOM", true, 0, 2147483647, 2147483647)
                placement("GAME_BOTTOM", true, 0, 2147483647, 2147483647)
                placement("LEVEL_COMPLETE", true, 120, 4, 12)
                placement("DAILY_COMPLETE", true, 180, 1, 3)
                placement("ENDLESS_RUN_END", true, 120, 3, 10)
                placement("EXTRA_LIFE", true, 60, 2, 6)
                placement("DOUBLE_REWARD", true, 0, 5, 20)
                placement("HINT_REFRESH", false, 0, 0, 0)
                placement("CHARACTER_UNLOCK", true, 0, 3, 10)
                placement("APP_FOREGROUND", false, 600, 1, 4)
            }
    }
}
