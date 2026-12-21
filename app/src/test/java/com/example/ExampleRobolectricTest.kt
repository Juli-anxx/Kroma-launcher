package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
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
import com.example.data.LauncherPreferencesRepository
import com.example.model.PlacedWidget
import com.example.widget.KromaAppWidgetManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
    fun `expressive home, drawer flick, search bar, widget menu, settings and live capsule flow`() {
        composeRule.waitForIdle()

        // Home renders pure Google Sans Flex clock without bottom nav tabs or resting capsule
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

        // Swipe DOWN opens ExpandedFullScreenContainedSearchBar with instant math calculation
        composeRule.onNodeWithTag("home_screen").performTouchInput { swipeDown() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("universal_search_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("search_text_field").performTextInput("25 * 4")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("100").assertIsDisplayed()
        composeRule.onNodeWithTag("search_back_button").performClick()
        composeRule.waitForIdle()

        // Long-press empty Home opens ModalBottomSheet (Widgets, Fondo, Ajustes)
        composeRule.onNodeWithTag("home_empty_canvas").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_customize_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("home_menu_widgets").assertIsDisplayed()
        composeRule.onNodeWithTag("home_menu_wallpaper").assertIsDisplayed()
        composeRule.onNodeWithTag("home_menu_settings").assertIsDisplayed()

        // Open real Widget Picker and close cleanly
        composeRule.onNodeWithTag("home_menu_widgets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_picker_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_picker_close").performClick()
        composeRule.waitForIdle()

        // Re-open customize sheet -> Ajustes -> Focus Sheet -> start timer -> live capsule on Home
        composeRule.onNodeWithTag("home_empty_canvas").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_menu_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("kroma_studio_overlay").assertIsDisplayed()

        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_advanced_toggle"))
        composeRule.onNodeWithTag("studio_advanced_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_open_focus_button"))
        composeRule.onNodeWithTag("studio_open_focus_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("focus_hub_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_timer_card").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_preset_45").performClick()
        composeRule.onNodeWithTag("focus_play_pause_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("focus_close_button").performClick()
        composeRule.waitForIdle()

        // Now that Focus timer is running, the live Kroma Capsule morphs into view on Home
        composeRule.onNodeWithTag("kroma_live_capsule").assertIsDisplayed()
    }

    @Test
    fun `placed widgets persist across repository reads and orphan pruning never crashes`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)
        val manager = KromaAppWidgetManager(context)

        val sample = PlacedWidget(
            appWidgetId = 9901,
            providerPackage = "com.deleted.app",
            providerClass = "com.deleted.app.MissingWidgetProvider",
            colSpan = 4,
            rowSpan = 2,
            orderIndex = 0
        )

        repo.savePlacedWidgets(listOf(sample))
        val loaded = repo.launcherDataFlow.first().placedWidgets
        assertEquals(1, loaded.size)
        assertEquals(9901, loaded.first().appWidgetId)
        assertEquals(4, loaded.first().colSpan)
        assertEquals(2, loaded.first().rowSpan)

        // When a provider app is uninstalled, pruneOrphanedWidgets removes it safely without throwing
        val surviving = manager.pruneOrphanedWidgets(loaded)
        assertTrue("Orphaned widget from uninstalled app must be pruned cleanly", surviving.isEmpty())

        // Clean up DataStore state
        repo.savePlacedWidgets(emptyList())
    }
}
