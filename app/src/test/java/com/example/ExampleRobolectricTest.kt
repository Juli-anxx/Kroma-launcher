package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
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
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Kroma", context.getString(R.string.app_name))
    }

    @Test
    fun `home screen responds to touches for island stack edge panel studio search and navigation`() {
        composeRule.waitForIdle()

        // Verify Smart Stack widget is displayed on Home
        composeRule.onNodeWithTag("smart_stack_widget").assertIsDisplayed()

        // Expand Isla Kroma Dynamic Island and verify One-Handed & Routine toggles
        composeRule.onNodeWithTag("home_status_pill").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dynamic_island_expanded").assertIsDisplayed()
        composeRule.onNodeWithTag("island_one_hand_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("island_profile_cycle").assertIsDisplayed()

        // Collapse Isla Kroma so Home remains clean
        composeRule.onNodeWithTag("home_status_pill").performClick()
        composeRule.waitForIdle()

        // Open and close One UI Edge Panel
        composeRule.onNodeWithTag("edge_panel_handle").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("edge_panel_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("edge_panel_close").performClick()
        composeRule.waitForIdle()

        // Open Kroma Studio from Home
        composeRule.onNodeWithTag("home_studio_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("kroma_studio_overlay").assertIsDisplayed()

        // Close Studio
        composeRule.onNodeWithTag("studio_close_button").performClick()
        composeRule.waitForIdle()

        // Open Universal Search and verify instant calculator
        composeRule.onNodeWithTag("home_search_pill").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("universal_search_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("search_text_field").performTextInput("25 * 4")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("100").assertIsDisplayed()

        // Close Search
        composeRule.onNodeWithTag("search_back_button").performClick()
        composeRule.waitForIdle()

        // Navigate to App Drawer and Focus Hub
        composeRule.onNodeWithTag("nav_drawer").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("app_drawer_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_focus").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("focus_hub_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_timer_card").assertIsDisplayed()
    }
}
