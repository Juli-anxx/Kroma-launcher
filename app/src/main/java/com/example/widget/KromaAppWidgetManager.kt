package com.example.widget

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.PlacedWidget
import com.example.model.WidgetProviderGroup
import com.example.model.WidgetProviderItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Real Android AppWidgetHost for Kroma Launcher.
 * Handles allocation, binding, configuration intents, host view creation, resizing,
 * and defensive pruning of widgets whose host apps have been uninstalled.
 */
class KromaAppWidgetHost(
    context: Context,
    hostId: Int = APPWIDGET_HOST_ID
) : AppWidgetHost(context.applicationContext, hostId) {

    override fun onCreateView(
        context: Context,
        appWidgetId: Int,
        appWidget: AppWidgetProviderInfo?
    ): AppWidgetHostView {
        return super.onCreateView(context, appWidgetId, appWidget)
    }

    companion object {
        const val APPWIDGET_HOST_ID = 0x4B524F4D // "KROM"
    }
}

class KromaAppWidgetManager(private val context: Context) {

    private val appContext = context.applicationContext
    val appWidgetManager: AppWidgetManager? = runCatching {
        AppWidgetManager.getInstance(appContext)
    }.getOrNull()

    val appWidgetHost: KromaAppWidgetHost = KromaAppWidgetHost(appContext)

    @Volatile
    private var isListening = false

    fun startListeningSafe() {
        if (isListening) return
        runCatching {
            appWidgetHost.startListening()
            isListening = true
        }
    }

    fun stopListeningSafe() {
        if (!isListening) return
        runCatching {
            appWidgetHost.stopListening()
        }
        isListening = false
    }

    fun allocateWidgetId(): Int = runCatching {
        appWidgetHost.allocateAppWidgetId()
    }.getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)

    fun deleteWidgetId(appWidgetId: Int) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        runCatching {
            appWidgetHost.deleteAppWidgetId(appWidgetId)
        }
    }

    fun getProviderInfo(appWidgetId: Int): AppWidgetProviderInfo? = runCatching {
        appWidgetManager?.getAppWidgetInfo(appWidgetId)
    }.getOrNull()

    fun tryBindWidget(appWidgetId: Int, provider: ComponentName): Boolean {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return false
        return runCatching {
            appWidgetManager?.bindAppWidgetIdIfAllowed(appWidgetId, provider) == true
        }.getOrDefault(false)
    }

    fun buildBindIntent(appWidgetId: Int, provider: ComponentName): Intent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
        }

    fun buildConfigureIntent(appWidgetId: Int, providerInfo: AppWidgetProviderInfo): Intent? {
        val configureComponent = providerInfo.configure ?: return null
        return Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
            component = configureComponent
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
    }

    fun requiresConfiguration(providerInfo: AppWidgetProviderInfo): Boolean {
        if (providerInfo.configure == null) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val isOptional = (providerInfo.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL) != 0
            !isOptional
        } else {
            true
        }
    }

    /**
     * Validates persisted widgets against AppWidgetManager and the installed PackageManager.
     * Any widget whose host app was uninstalled or whose provider disappeared is safely pruned
     * and cleaned up with deleteAppWidgetId() so restoring never crashes.
     */
    fun pruneOrphanedWidgets(placed: List<PlacedWidget>): List<PlacedWidget> {
        val manager = appWidgetManager ?: return emptyList()
        val pm = appContext.packageManager
        val valid = mutableListOf<PlacedWidget>()
        for (widget in placed) {
            val info = runCatching { manager.getAppWidgetInfo(widget.appWidgetId) }.getOrNull()
            val pkgInstalled = runCatching {
                pm.getApplicationInfo(widget.providerPackage, 0)
                true
            }.getOrDefault(false)
            if (info != null && pkgInstalled) {
                valid += widget
            } else {
                deleteWidgetId(widget.appWidgetId)
            }
        }
        return valid
    }

    /**
     * Creates an AppWidgetHostView safely wrapped against provider crashes,
     * and updates its size options for real Android widget responsiveness.
     */
    fun createHostView(
        hostContext: Context,
        placedWidget: PlacedWidget,
        widthDp: Int,
        heightDp: Int
    ): AppWidgetHostView? {
        val info = getProviderInfo(placedWidget.appWidgetId) ?: return null
        return runCatching {
            val view = appWidgetHost.createView(hostContext, placedWidget.appWidgetId, info)
            view.setAppWidget(placedWidget.appWidgetId, info)
            applyWidgetSize(view, widthDp, heightDp)
            view
        }.getOrNull()
    }

    fun applyWidgetSize(view: AppWidgetHostView, widthDp: Int, heightDp: Int) {
        val safeW = widthDp.coerceAtLeast(64)
        val safeH = heightDp.coerceAtLeast(64)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                view.updateAppWidgetSize(
                    Bundle(),
                    listOf(SizeF(safeW.toFloat(), safeH.toFloat()))
                )
            } else {
                @Suppress("DEPRECATION")
                view.updateAppWidgetSize(Bundle(), safeW, safeH, safeW, safeH)
            }
        }
    }

    /**
     * Loads all installed AppWidgetProviderInfos from Android grouped by host app,
     * with real widget previews and calculated grid cell spans.
     */
    suspend fun loadInstalledProviderGroups(): List<WidgetProviderGroup> = withContext(Dispatchers.IO) {
        val manager = appWidgetManager ?: return@withContext emptyList()
        val pm = appContext.packageManager
        val densityDpi = appContext.resources.displayMetrics.densityDpi

        val providers = runCatching { manager.installedProviders }.getOrDefault(emptyList())
        if (providers.isEmpty()) return@withContext emptyList()

        val grouped = LinkedHashMap<String, MutableList<WidgetProviderItem>>()
        val appLabels = HashMap<String, String>()
        val appIcons = HashMap<String, ImageBitmap?>()

        for (info in providers) {
            val pkg = info.provider?.packageName ?: continue
            if (pkg == appContext.packageName) continue

            if (pkg !in appLabels) {
                val appInfo = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull()
                appLabels[pkg] = appInfo?.let { runCatching { pm.getApplicationLabel(it).toString() }.getOrNull() }
                    ?: pkg.substringAfterLast('.')
                appIcons[pkg] = appInfo?.let {
                    runCatching { drawableToBitmap(pm.getApplicationIcon(it), 96) }.getOrNull()
                }
            }

            val label = runCatching { info.loadLabel(pm) }.getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: appLabels[pkg].orEmpty()

            val previewDrawable = runCatching {
                info.loadPreviewImage(appContext, densityDpi)
            }.getOrNull() ?: runCatching {
                info.loadIcon(appContext, densityDpi)
            }.getOrNull()

            val previewBitmap = previewDrawable?.let {
                runCatching { drawableToBitmap(it, 260) }.getOrNull()
            } ?: appIcons[pkg]

            val colSpan = computeCellSpan(info.minWidth, maxSpan = 4)
            val rowSpan = computeCellSpan(info.minHeight, maxSpan = 3)

            grouped.getOrPut(pkg) { mutableListOf() }.add(
                WidgetProviderItem(
                    providerInfo = info,
                    label = label,
                    preview = previewBitmap,
                    defaultColSpan = colSpan,
                    defaultRowSpan = rowSpan
                )
            )
        }

        grouped.entries
            .map { (pkg, items) ->
                WidgetProviderGroup(
                    appLabel = appLabels[pkg] ?: pkg,
                    packageName = pkg,
                    appIcon = appIcons[pkg],
                    widgets = items.sortedBy { it.label.lowercase(Locale.getDefault()) }
                )
            }
            .sortedBy { it.appLabel.lowercase(Locale.getDefault()) }
    }

    companion object {
        fun computeCellSpan(minDimensionDp: Int, maxSpan: Int): Int {
            // Standard Android launcher cell formula: cells = ceil((minDp + 30) / 70)
            val cells = ((minDimensionDp + 30) / 70).coerceAtLeast(1)
            return cells.coerceIn(1, maxSpan)
        }

        private fun drawableToBitmap(drawable: Drawable, maxPx: Int): ImageBitmap {
            if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
                val bmp = drawable.bitmap
                if (bmp.width <= maxPx && bmp.height <= maxPx) {
                    return bmp.asImageBitmap()
                }
            }
            val intrinsicW = drawable.intrinsicWidth.takeIf { it > 0 } ?: maxPx
            val intrinsicH = drawable.intrinsicHeight.takeIf { it > 0 } ?: maxPx
            val scale = minOf(maxPx.toFloat() / intrinsicW, maxPx.toFloat() / intrinsicH, 1f)
            val width = (intrinsicW * scale).toInt().coerceAtLeast(24)
            val height = (intrinsicH * scale).toInt().coerceAtLeast(24)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, width, height)
            drawable.draw(canvas)
            return bitmap.asImageBitmap()
        }
    }
}
