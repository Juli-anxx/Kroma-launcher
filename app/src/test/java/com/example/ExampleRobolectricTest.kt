package com.example

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import androidx.compose.ui.graphics.asAndroidBitmap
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
import android.media.MediaMetadata
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppIconRenderer
import com.example.data.IconPackManager
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.MediaPlaybackBridge
import com.example.data.SmartFolderNamer
import com.example.data.TimeOfDayIntelligence
import com.example.model.AppCategory
import com.example.model.AppInfo
import com.example.model.AppMaterialStyle
import com.example.model.ClockStyle
import com.example.model.CustomIconOverride
import com.example.model.DevicePulse
import com.example.model.DrawerSurfaceStyle
import com.example.model.HomeProfile
import com.example.model.LauncherFolder
import com.example.model.LauncherSettings
import com.example.model.MediaIslandState
import com.example.model.PlacedWidget
import com.example.model.SearchBarPosition
import com.example.model.SearchPillIntensity
import com.example.model.WidgetStack
import com.example.ui.theme.GoogleSansFlexVariablePool
import com.example.ui.theme.KromaTypography
import com.example.viewmodel.LauncherViewModel
import com.example.widget.KromaAppWidgetManager
import android.app.Application
import androidx.compose.ui.test.doubleClick
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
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
    fun `adaptive icon renders full-color background and foreground and never turns into blank green circle`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Create a real AdaptiveIconDrawable: green background + centered red foreground glyph
        val bg = ColorDrawable(Color.rgb(34, 160, 88))
        val fgBitmap = Bitmap.createBitmap(108, 108, Bitmap.Config.ARGB_8888)
        val fgCanvas = Canvas(fgBitmap)
        val paint = Paint().apply {
            color = Color.rgb(220, 40, 40)
            style = Paint.Style.FILL
        }
        fgCanvas.drawCircle(54f, 54f, 22f, paint)
        val fg = BitmapDrawable(context.resources, fgBitmap)

        // AdaptiveIconDrawable WITHOUT monochrome layer
        val adaptiveNoMono = AdaptiveIconDrawable(bg, fg)
        val rendered = AppIconRenderer.renderDrawable(adaptiveNoMono, sizePx = 128, extractMonochrome = true)
        assertNotNull("Rendered icon must never be null", rendered)

        val fullBmp = rendered!!.fullColor.asAndroidBitmap()
        val centerPixel = fullBmp.getPixel(64, 64)
        val cornerPixel = fullBmp.getPixel(8, 8)
        val fgSrcPixel = fgBitmap.getPixel(54, 54)
        // Center must be red foreground, outer area must be green background — never a blank green circle!
        assertTrue(
            "Center pixel must show red foreground artwork (center=${Integer.toHexString(centerPixel)}, corner=${Integer.toHexString(cornerPixel)}, fgSrc=${Integer.toHexString(fgSrcPixel)})",
            Color.red(centerPixel) > 180 && Color.green(centerPixel) < 80
        )
        assertTrue(
            "Outer pixel must show green background layer (corner=${Integer.toHexString(cornerPixel)})",
            Color.green(cornerPixel) > 120 && Color.red(cornerPixel) < 80
        )
        assertNotEquals("Foreground and background must remain distinct", centerPixel, cornerPixel)
        // App has NO monochrome layer -> monochrome MUST be null so themed mode falls back to full color
        assertNull("App without monochrome layer must not invent or tint a monochrome icon", rendered.monochrome)
    }

    @Test
    fun `adaptive icon extracts real transparent monochrome glyph and rejects broken opaque monochrome`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bg = ColorDrawable(Color.BLUE)
        val fg = ColorDrawable(Color.YELLOW)

        // Valid transparent monochrome glyph (small white circle centered on transparent background)
        val monoBmp = Bitmap.createBitmap(108, 108, Bitmap.Config.ARGB_8888)
        val monoCanvas = Canvas(monoBmp)
        val monoPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        monoCanvas.drawCircle(54f, 54f, 20f, monoPaint)
        val validMono = BitmapDrawable(context.resources, monoBmp)

        val adaptiveWithValidMono = AdaptiveIconDrawable(bg, fg, validMono)
        val renderedValid = AppIconRenderer.renderDrawable(adaptiveWithValidMono, sizePx = 128, extractMonochrome = true)
        assertNotNull(renderedValid)
        assertNotNull(
            "Genuine transparent monochrome layer must be extracted (monoSrcCenter=${Integer.toHexString(monoBmp.getPixel(54, 54))}, hasMonoLayer=${adaptiveWithValidMono.monochrome != null})",
            renderedValid!!.monochrome
        )
        val extractedMonoBmp = renderedValid.monochrome!!.asAndroidBitmap()
        assertTrue("Monochrome center must have visible glyph alpha", Color.alpha(extractedMonoBmp.getPixel(64, 64)) > 200)
        assertTrue("Monochrome corner must remain transparent", Color.alpha(extractedMonoBmp.getPixel(4, 4)) < 16)

        // Broken 100%-opaque monochrome layer must be REJECTED so it never renders as a solid blank circle
        val opaqueMono = ColorDrawable(Color.WHITE)
        val adaptiveWithOpaqueMono = AdaptiveIconDrawable(bg, fg, opaqueMono)
        val renderedOpaque = AppIconRenderer.renderDrawable(adaptiveWithOpaqueMono, sizePx = 128, extractMonochrome = true)
        assertNotNull(renderedOpaque)
        assertNull("Opaque monochrome drawable must be rejected to prevent solid blank circles", renderedOpaque!!.monochrome)
    }

    @Test
    fun `appfilter xml parser resolves full and shorthand third-party icon pack components`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <item component="ComponentInfo{com.whatsapp/com.whatsapp.Main}" drawable="ic_whatsapp" />
                <item component="ComponentInfo{com.demo.notes/.MainActivity}" drawable="ic_notes_custom" />
            </resources>
        """.trimIndent()

        val parsed = IconPackManager.parseAppFilterStream(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
        assertEquals(
            "ic_whatsapp",
            IconPackManager.resolveDrawableName(parsed, "com.whatsapp", "com.whatsapp.Main")
        )
        assertEquals(
            "ic_notes_custom",
            IconPackManager.resolveDrawableName(parsed, "com.demo.notes", "com.demo.notes.MainActivity")
        )
        assertEquals(
            "ic_notes_custom",
            IconPackManager.resolveDrawableName(parsed, "com.demo.notes", ".MainActivity")
        )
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

        // Long-press empty Home opens Pixel-style floating menu (Fondo y estilo, Widgets, Configuración)
        composeRule.onNodeWithTag("home_empty_canvas").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pixel_home_long_press_menu").assertIsDisplayed()
        composeRule.onNodeWithTag("home_menu_widgets").assertIsDisplayed()
        composeRule.onNodeWithTag("home_menu_wallpaper").assertIsDisplayed()
        composeRule.onNodeWithTag("home_menu_settings").assertIsDisplayed()

        // Open real Widget Picker and close cleanly
        composeRule.onNodeWithTag("home_menu_widgets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_picker_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_picker_close").performClick()
        composeRule.waitForIdle()

        // Re-open customize sheet -> Ajustes -> verify Icon Pack carousel -> Focus Sheet -> start timer -> live capsule
        composeRule.onNodeWithTag("home_empty_canvas").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_menu_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("kroma_studio_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_icon_pack_carousel"))
        composeRule.onNodeWithTag("studio_icon_pack_carousel").assertIsDisplayed()

        // Verify default launcher settings card renders cleanly (no restricted permission dialogs)
        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_default_launcher_button"))
        composeRule.onNodeWithTag("studio_default_launcher_button").assertIsDisplayed()

        // Jump straight to Centro de Enfoque in the Isla section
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

    @Test
    fun `media playback bridge activates on playback, stays briefly on pause, and auto-hides after prolonged pause`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bridge = MediaPlaybackBridge(context)

        // Initially hidden with no fabricated metadata
        assertFalse(bridge.mediaState.value.isVisible)
        assertFalse(bridge.mediaState.value.hasRealMetadata)
        assertNull(bridge.mediaState.value.title)

        // Active playback makes Isla Kroma visible without inventing generic placeholder text
        bridge.onPlaybackActiveChanged(isPlaying = true, nowMs = 1_000L)
        val playing = bridge.mediaState.value
        assertTrue(playing.isVisible)
        assertTrue(playing.isPlaying)
        assertFalse(playing.hasRealMetadata)
        assertNull(playing.title)

        // Short pause keeps Isla visible with still wave (isPlaying = false)
        bridge.onPlaybackActiveChanged(isPlaying = false, nowMs = 5_000L)
        val pausedShortly = bridge.mediaState.value
        assertTrue(pausedShortly.isVisible)
        assertFalse(pausedShortly.isPlaying)
        assertEquals(5_000L, pausedShortly.pausedSinceMs)

        // Prolonged pause past PAUSE_AUTO_HIDE_MS retires Isla Kroma automatically
        bridge.onPlaybackActiveChanged(
            isPlaying = false,
            nowMs = 5_000L + MediaPlaybackBridge.PAUSE_AUTO_HIDE_MS
        )
        val retired = bridge.mediaState.value
        assertFalse("Isla Kroma must auto-hide after prolonged pause", retired.isVisible)
        assertFalse(retired.isPlaying)
    }

    @Test
    fun `media island state distinguishes real track metadata and timeline cleanly`() {
        val noMeta = MediaIslandState(isVisible = true, isPlaying = true)
        assertFalse(noMeta.hasRealMetadata)
        assertFalse(noMeta.hasTimeline)

        val realMeta = MediaIslandState(
            isVisible = true,
            isPlaying = true,
            title = "Midnight City",
            artist = "M83",
            positionMs = 45_000L,
            durationMs = 243_000L
        )
        assertTrue(realMeta.hasRealMetadata)
        assertTrue(realMeta.hasTimeline)
    }

    @Test
    fun `no notification listener service is registered and media metadata parser works cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val listenerIntent = Intent("android.service.notification.NotificationListenerService").apply {
            setPackage(context.packageName)
        }
        val services = context.packageManager.queryIntentServices(listenerIntent, 0)
        assertTrue(
            "NotificationListenerService must not be declared for Google Play Creator compliance",
            services.isEmpty()
        )

        val artBitmap = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(90, 40, 180))
        }
        val metadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, "Starlight")
            .putString(MediaMetadata.METADATA_KEY_ARTIST, "Muse")
            .putString(MediaMetadata.METADATA_KEY_ALBUM, "Black Holes and Revelations")
            .putLong(MediaMetadata.METADATA_KEY_DURATION, 240_000L)
            .putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artBitmap)
            .build()

        val extracted = MediaPlaybackBridge.extractMetadataFields(metadata)
        assertEquals("Starlight", extracted.title)
        assertEquals("Muse", extracted.artist)
        assertEquals("Black Holes and Revelations", extracted.album)
        assertEquals(240_000L, extracted.durationMs)
        assertNotNull(extracted.inlineBitmap)

        val scaled = MediaPlaybackBridge.scaleToImageBitmap(extracted.inlineBitmap!!)
        assertNotNull(scaled)
        assertTrue("Scaled artwork must stay <= 256px for smooth 120Hz rendering", scaled!!.width <= 256 && scaled.height <= 256)

        // Verify live timeline interpolation while playing vs frozen on pause
        val livePos = MediaPlaybackBridge.computeInterpolatedPositionMs(
            basePositionMs = 30_000L,
            playbackSpeed = 1.0f,
            lastUpdateElapsedMs = 10_000L,
            nowElapsedMs = 15_000L,
            durationMs = 240_000L,
            isPlaying = true
        )
        assertEquals(35_000L, livePos)

        val pausedPos = MediaPlaybackBridge.computeInterpolatedPositionMs(
            basePositionMs = 30_000L,
            playbackSpeed = 1.0f,
            lastUpdateElapsedMs = 10_000L,
            nowElapsedMs = 25_000L,
            durationMs = 240_000L,
            isPlaying = false
        )
        assertEquals(30_000L, pausedPos)
    }

    @Test
    fun `widget stacks persist multiple widgets, active index, and mode scope across restarts`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        val stack = WidgetStack(
            id = "stack_demo",
            widgets = listOf(
                PlacedWidget(101, "com.a.pkg", "com.a.W1", 4, 2, 0),
                PlacedWidget(102, "com.b.pkg", "com.b.W2", 4, 2, 1),
                PlacedWidget(103, "com.c.pkg", "com.c.W3", 4, 2, 2)
            ),
            activeIndex = 2,
            colSpan = 4,
            rowSpan = 2,
            orderIndex = 0,
            profileScope = HomeProfile.TRABAJO
        )

        repo.saveWidgetStacks(listOf(stack))
        val reloaded = repo.launcherDataFlow.first().widgetStacks
        assertEquals(1, reloaded.size)
        assertEquals("stack_demo", reloaded.first().id)
        assertEquals(3, reloaded.first().widgets.size)
        assertEquals(2, reloaded.first().activeIndex)
        assertEquals(103, reloaded.first().activeWidget?.appWidgetId)
        assertEquals(HomeProfile.TRABAJO, reloaded.first().profileScope)

        repo.saveWidgetStacks(emptyList())
    }

    @Test
    fun `full nova and smart launcher appfilter parses iconback, iconmask, iconupon, scale and composes bitmap`() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <iconback img1="pack_back_1" img2="pack_back_2" />
                <iconmask img1="pack_mask" />
                <iconupon img1="pack_upon" />
                <scale factor="0.78" />
                <item component="ComponentInfo{com.demo.bank/.BankActivity}" drawable="ic_demo_bank" />
            </resources>
        """.trimIndent()

        val parsed = IconPackManager.parseFullAppFilterStream(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
        assertEquals(listOf("pack_back_1", "pack_back_2"), parsed.iconBacks)
        assertEquals("pack_mask", parsed.iconMask)
        assertEquals("pack_upon", parsed.iconUpon)
        assertEquals(0.78f, parsed.scaleFactor, 0.001f)
        assertEquals("ic_demo_bank", IconPackManager.resolveDrawableName(parsed.componentToDrawable, "com.demo.bank", ".BankActivity"))

        // Compose iconback + scaled original icon and verify both back border and centered foreground survive
        val original = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        val back = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLUE) }
        val composed = AppIconRenderer.composePackMaskedBitmap(
            originalBitmap = original,
            iconBack = back,
            iconMask = null,
            iconUpon = null,
            scaleFactor = 0.72f,
            sizePx = 128
        )
        assertTrue("Center should keep original red icon", Color.red(composed.getPixel(64, 64)) > 200)
        assertTrue("Outer edge should show blue iconback", Color.blue(composed.getPixel(4, 4)) > 200)
    }

    @Test
    fun `on-device time intelligence, finance classification, and smart folder auto-naming work without cloud`() {
        assertEquals(
            AppCategory.FINANCE,
            InstalledAppsRepository.classifyApp("com.bbva.mobile", "BBVA", null)
        )
        assertEquals(
            AppCategory.FINANCE,
            InstalledAppsRepository.classifyApp("com.mercadopago.wallet", "Mercado Pago", null)
        )

        val mailApp = AppInfo("com.work.mail", ".Main", "Correo", AppCategory.PRODUCTIVITY, null, launchCount = 10)
        val bankApp = AppInfo("com.bank.app", ".Main", "Banco", AppCategory.FINANCE, null, launchCount = 2)
        val musicApp = AppInfo("com.music.night", ".Main", "Música", AppCategory.MEDIA, null, launchCount = 10)
        val chatApp = AppInfo("com.chat.app", ".Main", "Chat", AppCategory.COMMUNICATION, null, launchCount = 4)

        val hourly = mapOf(
            mailApp.packageName to listOf(12, 3, 0, 0),   // heavy morning usage
            musicApp.packageName to listOf(0, 1, 15, 2)   // heavy evening usage
        )

        val morningTop = TimeOfDayIntelligence.suggestAppsForHour(
            apps = listOf(mailApp, bankApp, musicApp, chatApp),
            hourlyLaunchCounts = hourly,
            hourOfDay = 8,
            limit = 4
        )
        assertEquals(mailApp.packageName, morningTop.first().packageName)

        val eveningTop = TimeOfDayIntelligence.suggestAppsForHour(
            apps = listOf(mailApp, bankApp, musicApp, chatApp),
            hourlyLaunchCounts = hourly,
            hourOfDay = 21,
            limit = 4
        )
        assertEquals(musicApp.packageName, eveningTop.first().packageName)

        assertEquals("Finanzas", SmartFolderNamer.suggestName(listOf(bankApp)))
        assertEquals("Trabajo", SmartFolderNamer.suggestName(listOf(mailApp)))
        assertEquals("Social", SmartFolderNamer.suggestName(listOf(chatApp)))
    }

    @Test
    fun `full json backup export and import round-trips settings, modes, folders, custom icons and widget stacks`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        repo.updateSettings { it.copy(activeProfile = HomeProfile.TRABAJO, showNotificationBadges = false) }
        repo.saveFolders(listOf(LauncherFolder("f1", "Finanzas", listOf("com.bank.app"), isAutoNamed = true)))
        repo.setCustomIconOverride("com.bank.app", CustomIconOverride("PACK", "ic_bank_gold", "com.pack.gold"))
        repo.saveWidgetStacks(
            listOf(
                WidgetStack(
                    id = "st_backup",
                    widgets = listOf(PlacedWidget(505, "com.w.pkg", "com.w.Cls", 4, 2, 0)),
                    activeIndex = 0,
                    profileScope = HomeProfile.NOCHE
                )
            )
        )

        val exportedJson = repo.exportBackupJson()
        assertTrue(exportedJson.contains("st_backup"))
        assertTrue(exportedJson.contains("ic_bank_gold"))

        // Mutate state to something else, then restore from JSON
        repo.updateSettings { it.copy(activeProfile = HomeProfile.LIBRE, showNotificationBadges = true) }
        repo.saveFolders(emptyList())
        repo.setCustomIconOverride("com.bank.app", null)
        repo.saveWidgetStacks(emptyList())

        val imported = repo.importBackupJson(exportedJson)
        assertTrue("Valid backup JSON must import cleanly", imported)

        val restored = repo.launcherDataFlow.first()
        assertEquals(HomeProfile.TRABAJO, restored.settings.activeProfile)
        assertFalse(restored.settings.showNotificationBadges)
        assertEquals("Finanzas", restored.folders.firstOrNull()?.name)
        assertEquals("ic_bank_gold", restored.customIconOverrides["com.bank.app"]?.value)
        assertEquals(HomeProfile.NOCHE, restored.widgetStacks.firstOrNull()?.profileScope)

        // Reset clean
        repo.updateSettings { it.copy(activeProfile = HomeProfile.LIBRE, showNotificationBadges = true) }
        repo.saveFolders(emptyList())
        repo.setCustomIconOverride("com.bank.app", null)
        repo.saveWidgetStacks(emptyList())
    }

    @Test
    fun `no accessibility service is registered and edge panel plus mode overview open cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val accIntent = Intent("android.accessibilityservice.AccessibilityService").apply {
            setPackage(context.packageName)
        }
        val services = context.packageManager.queryIntentServices(accIntent, 0)
        assertTrue(
            "AccessibilityService must not be declared for Google Play Creator compliance",
            services.isEmpty()
        )

        composeRule.waitForIdle()

        // Tap Edge Panel handle -> opens morphing Edge Panel -> close via back button
        composeRule.onNodeWithTag("edge_panel_handle").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("edge_panel_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("edge_panel_close").performClick()
        composeRule.waitForIdle()

        // Double-tap empty Home -> open Modos overview sheet -> select Trabajo -> verify live line updates
        composeRule.onNodeWithTag("home_empty_canvas").performTouchInput { doubleClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_overview_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("overview_mode_trabajo").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_live_line").assertIsDisplayed()

        // Universal search quick command: "temporizador 10" shows instant action card
        composeRule.onNodeWithTag("home_screen").performTouchInput { swipeDown() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("search_text_field").performTextInput("temporizador 10")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("search_quick_command_card").assertIsDisplayed()
        composeRule.onNodeWithTag("search_back_button").performClick()
        composeRule.waitForIdle()

        // Restore default Casa profile so subsequent tests start clean
        runBlocking {
            LauncherPreferencesRepository(context).updateSettings { it.copy(activeProfile = HomeProfile.LIBRE) }
        }
    }

    @Test
    fun `bottom search pill morphs into universal search and opens translucent app drawer`() {
        composeRule.waitForIdle()

        // Thumb-reachable Bottom Search Pill is displayed on Home by default
        composeRule.onNodeWithTag("home_bottom_search_pill").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("universal_search_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("search_back_button").performClick()
        composeRule.waitForIdle()

        // Quick-drawer trailing button on the bottom search pill opens the translucent App Drawer
        composeRule.onNodeWithTag("home_search_pill_drawer_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("app_drawer_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_translucent_backdrop").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_close_handle").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `five settings sections render live and persist drawer, search pill, clock and island options`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        composeRule.waitForIdle()

        // Open Settings via long-press Home menu
        composeRule.onNodeWithTag("home_empty_canvas").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_menu_settings").performClick()
        composeRule.waitForIdle()

        // Verify 5-section pill strip and all 5 sections exist in studio_list
        composeRule.onNodeWithTag("studio_section_tabs").assertIsDisplayed()
        composeRule.onNodeWithTag("studio_section_inicio").assertIsDisplayed()

        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_search_pos_above_dock"))
        composeRule.onNodeWithTag("studio_search_pos_above_dock").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_search_intensity_vivid"))
        composeRule.onNodeWithTag("studio_search_intensity_vivid").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_section_cajon"))
        composeRule.onNodeWithTag("studio_section_cajon").assertIsDisplayed()
        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_drawer_surface_solid"))
        composeRule.onNodeWithTag("studio_drawer_surface_solid").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_section_isla"))
        composeRule.onNodeWithTag("studio_section_isla").assertIsDisplayed()

        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_section_gestos"))
        composeRule.onNodeWithTag("studio_section_gestos").assertIsDisplayed()

        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_section_sistema"))
        composeRule.onNodeWithTag("studio_section_sistema").assertIsDisplayed()

        // Verify live changes persisted in DataStore and survive JSON backup round-trip
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            val s = runBlocking { repo.launcherDataFlow.first().settings }
            s.searchBarPosition == SearchBarPosition.ABOVE_DOCK &&
                s.searchPillIntensity == SearchPillIntensity.VIVID &&
                s.drawerSurfaceStyle == DrawerSurfaceStyle.SOLID
        }
        val saved = repo.launcherDataFlow.first().settings
        assertEquals(SearchBarPosition.ABOVE_DOCK, saved.searchBarPosition)
        assertEquals(SearchPillIntensity.VIVID, saved.searchPillIntensity)
        assertEquals(DrawerSurfaceStyle.SOLID, saved.drawerSurfaceStyle)

        val backupJson = repo.exportBackupJson()
        repo.updateSettings {
            it.copy(
                searchBarPosition = SearchBarPosition.BELOW_DOCK,
                searchPillIntensity = SearchPillIntensity.BALANCED,
                drawerSurfaceStyle = DrawerSurfaceStyle.TRANSLUCENT,
                clockStyle = ClockStyle.EDITORIAL
            )
        }
        assertTrue(repo.importBackupJson(backupJson))
        val restored = repo.launcherDataFlow.first().settings
        assertEquals(SearchBarPosition.ABOVE_DOCK, restored.searchBarPosition)
        assertEquals(SearchPillIntensity.VIVID, restored.searchPillIntensity)
        assertEquals(DrawerSurfaceStyle.SOLID, restored.drawerSurfaceStyle)

        // Reset clean defaults
        repo.updateSettings {
            it.copy(
                searchBarPosition = SearchBarPosition.BELOW_DOCK,
                searchPillIntensity = SearchPillIntensity.BALANCED,
                drawerSurfaceStyle = DrawerSurfaceStyle.TRANSLUCENT
            )
        }
    }

    @Test
    fun `google sans flex variable pool provides distinct weight families and dual base-emphasized scales`() {
        val regularFamily = GoogleSansFlexVariablePool.familyForAnimatedWeight(440f)
        val midFamily = GoogleSansFlexVariablePool.familyForAnimatedWeight(580f)
        val boldFamily = GoogleSansFlexVariablePool.familyForAnimatedWeight(720f)
        assertNotEquals("Variable pool must return distinct FontFamily for active vs inactive weight", regularFamily, boldFamily)
        assertNotEquals("Intermediate weight step must animate smoothly", regularFamily, midFamily)

        // Base and Emphasized scales must remain distinct
        assertNotEquals(KromaTypography.displayLarge.fontSize, KromaTypography.displayLargeEmphasized.fontSize)
        assertNotEquals(KromaTypography.labelLarge.fontWeight, KromaTypography.labelLargeEmphasized.fontWeight)
        assertEquals(KromaTypography.labelLarge.fontSize, KromaTypography.labelLargeEmphasized.fontSize)
    }

    @Test
    fun `app-wide material selector switches Frosted Translucid Glass live, persists and round-trips backup`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        composeRule.waitForIdle()

        // Open Settings via Pixel floating menu -> "Fondo de pantalla y estilo"
        composeRule.onNodeWithTag("home_empty_canvas").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pixel_home_long_press_menu").assertIsDisplayed()
        composeRule.onNodeWithTag("home_menu_wallpaper").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("studio_list")
            .performScrollToNode(hasTestTag("studio_material_glass"))
        composeRule.onNodeWithTag("studio_material_preview").assertIsDisplayed()

        // Switch live to TRANSLUCID and then to GLASS via UI toggles
        composeRule.onNodeWithTag("studio_material_translucid").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            runBlocking { repo.launcherDataFlow.first().settings.materialStyle == AppMaterialStyle.TRANSLUCID }
        }
        assertEquals(
            AppMaterialStyle.TRANSLUCID,
            runBlocking { repo.launcherDataFlow.first().settings.materialStyle }
        )

        composeRule.onNodeWithTag("studio_material_glass").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            runBlocking { repo.launcherDataFlow.first().settings.materialStyle == AppMaterialStyle.GLASS }
        }

        // Verify JSON backup/restore round-trips materialStyle cleanly
        runBlocking {
            assertEquals(AppMaterialStyle.GLASS, repo.launcherDataFlow.first().settings.materialStyle)
            val backupJson = repo.exportBackupJson()
            repo.updateSettings { it.copy(materialStyle = AppMaterialStyle.TRANSLUCID) }
            assertEquals(AppMaterialStyle.TRANSLUCID, repo.launcherDataFlow.first().settings.materialStyle)
            assertTrue(repo.importBackupJson(backupJson))
            assertEquals(AppMaterialStyle.GLASS, repo.launcherDataFlow.first().settings.materialStyle)
            // Reset clean default
            repo.updateSettings { it.copy(materialStyle = AppMaterialStyle.FROSTED) }
        }
    }

    @Test
    fun `120hz decoupled flows, drawer-to-home pinning, and zero prohibited services are enforced`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = LauncherPreferencesRepository(app)

        // Verify neither NotificationListenerService nor AccessibilityService is registered
        val notifIntent = Intent("android.service.notification.NotificationListenerService").apply {
            setPackage(app.packageName)
        }
        val accIntent = Intent("android.accessibilityservice.AccessibilityService").apply {
            setPackage(app.packageName)
        }
        assertTrue(app.packageManager.queryIntentServices(notifIntent, 0).isEmpty())
        assertTrue(app.packageManager.queryIntentServices(accIntent, 0).isEmpty())

        // Verify decoupled high-frequency StateFlows on the hosted LauncherViewModel
        composeRule.waitForIdle()
        val vm = androidx.lifecycle.ViewModelProvider(composeRule.activity)[LauncherViewModel::class.java]
        assertNotNull(vm.devicePulse.value)
        assertTrue(vm.notificationBadges.value.isEmpty())

        // Verify drawer-to-home pinning adds without duplicates and persists
        val demoApp = AppInfo(
            packageName = "com.demo.drawerpin",
            activityName = ".Main",
            label = "DemoPin",
            category = AppCategory.UTILITIES,
            icon = null
        )
        composeRule.runOnIdle {
            vm.addAppFromDrawerToHome(demoApp)
        }
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            runBlocking {
                val data = repo.launcherDataFlow.first()
                val activePins = data.profilePinnedPackages[data.settings.activeProfile] ?: data.pinnedPackages
                "com.demo.drawerpin" in activePins
            }
        }
        val pinsFirst = runBlocking {
            val data = repo.launcherDataFlow.first()
            data.profilePinnedPackages[data.settings.activeProfile] ?: data.pinnedPackages
        }
        assertEquals(1, pinsFirst.count { it == "com.demo.drawerpin" })

        // Adding the same app again must not duplicate it
        composeRule.runOnIdle {
            vm.addAppFromDrawerToHome(demoApp)
        }
        composeRule.waitForIdle()
        val dataAfterSecond = runBlocking { repo.launcherDataFlow.first() }
        val pinsSecond = dataAfterSecond.profilePinnedPackages[dataAfterSecond.settings.activeProfile]
            ?: dataAfterSecond.pinnedPackages
        assertEquals(1, pinsSecond.count { it == "com.demo.drawerpin" })

        // Clean up pinned test package
        runBlocking {
            val cleaned = pinsSecond.filterNot { it == "com.demo.drawerpin" }
            repo.saveProfilePinnedPackages(dataAfterSecond.settings.activeProfile, cleaned)
        }
    }
}
