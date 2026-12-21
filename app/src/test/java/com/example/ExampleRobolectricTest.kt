package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name is Kroma and declares HOME launcher intent filter`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Kroma", context.getString(R.string.app_name))

        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            `package` = context.packageName
        }
        val resolved = context.packageManager.queryIntentActivities(homeIntent, 0)
        assertTrue("MainActivity must declare CATEGORY_HOME", resolved.isNotEmpty())
    }

    @Test
    fun `minimalist 2026 home has editorial clock, no tabs, no idle capsule, and full gesture navigation`() {
        composeRule.waitForIdle()

        // Home renders pure editorial clock without bottom nav tabs or resting capsule
        composeRule.onNodeWithTag("home_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("home_editorial_clock").assertIsDisplayed()
        composeRule.onNodeWithTag("kroma_live_capsule").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_home").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_drawer").assertDoesNotExist()
        composeRule.onNodeWithTag("nav_focus").assertDoesNotExist()

        // Swipe UP opens finger-tracking App Drawer with top pill search
        composeRule.onNodeWithTag("home_screen").performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("app_drawer_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_search_field").assertIsDisplayed().performTextInput("zzzz")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer_search_clear").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drawer_close_handle").performClick()
        composeRule.waitForIdle()

        // Swipe DOWN opens Universal Search with instant math calculation
        composeRule.onNodeWithTag("home_screen").performTouchInput { swipeDown() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("universal_search_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("search_text_field").performTextInput("25 * 4")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("100").assertIsDisplayed()
        composeRule.onNodeWithTag("search_back_button").performClick()
        composeRule.waitForIdle()

        // Long-press empty Home wallpaper opens streamlined Kroma Settings
        composeRule.onNodeWithTag("home_empty_canvas").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("kroma_studio_overlay").assertIsDisplayed()

        // Open Focus Sheet from Advanced section, start Focus timer -> Live Capsule appears on Home
        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("studio_advanced_toggle"))
        composeRule.onNodeWithTag("studio_advanced_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("studio_open_focus_button"))
        composeRule.onNodeWithTag("studio_open_focus_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("focus_hub_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_timer_card").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_play_pause_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("focus_close_button").performClick()
        composeRule.waitForIdle()

        // Now that Focus timer is running, the live Kroma Capsule morphs into view on Home
        composeRule.onNodeWithTag("kroma_live_capsule").assertIsDisplayed()
    }
}
