package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.util.Xml
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.InstalledIconPack
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure icon rendering & validation utilities for Android AdaptiveIconDrawable, legacy Drawables,
 * Material You monochrome layers (API 33+), and third-party icon packs (Nova / Smart Launcher).
 */
object AppIconRenderer {

    const val DEFAULT_ICON_PX = 192

    data class RenderedAppIcon(
        val fullColor: ImageBitmap,
        val monochrome: ImageBitmap?
    )

    fun renderDrawable(
        drawable: Drawable,
        sizePx: Int = DEFAULT_ICON_PX,
        extractMonochrome: Boolean = true
    ): RenderedAppIcon? {
        val fullBitmap = renderFullColorBitmap(drawable, sizePx)
        if (!hasVisiblePixels(fullBitmap)) {
            return null
        }

        val monoBitmap = if (extractMonochrome) {
            extractRealMonochromeBitmap(drawable, sizePx)
        } else {
            null
        }

        return RenderedAppIcon(
            fullColor = fullBitmap.asImageBitmap(),
            monochrome = monoBitmap?.asImageBitmap()
        )
    }

    internal fun renderFullColorBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable) {
            val bg = drawable.background
            val fg = drawable.foreground
            if (bg != null || fg != null) {
                val bleed = (sizePx * 0.25f).roundToInt()
                val fullSize = sizePx + bleed * 2

                bg?.let { drawLayerTranslated(it, canvas, bleed, fullSize) }
                fg?.let { drawLayerTranslated(it, canvas, bleed, fullSize) }

                if (hasVisiblePixels(bitmap)) {
                    return bitmap
                }
            }
            val prevBounds = Rect(drawable.bounds)
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(canvas)
            drawable.bounds = prevBounds
            return bitmap
        }

        if (drawable is BitmapDrawable) {
            val src = drawable.bitmap
            if (src != null && !src.isRecycled) {
                val isHardware = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    src.config == Bitmap.Config.HARDWARE
                if (!isHardware) {
                    drawAspectFit(drawable, canvas, sizePx)
                    return bitmap
                }
            }
        }

        drawAspectFit(drawable, canvas, sizePx)
        return bitmap
    }

    /**
     * Authentic Nova / Smart Launcher / ADW icon pack fallback compositing:
     * 1. Draws `iconback` underneath (if present)
     * 2. Scales the original app bitmap by `scaleFactor` centered
     * 3. Applies `iconmask` (supports classic opaque-center DST_OUT masks as well as cutout masks)
     * 4. Draws `iconupon` overlay on top (if present)
     */
    internal fun composePackMaskedBitmap(
        originalBitmap: Bitmap,
        iconBack: Bitmap?,
        iconMask: Bitmap?,
        iconUpon: Bitmap?,
        scaleFactor: Float,
        sizePx: Int = DEFAULT_ICON_PX
    ): Bitmap {
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val filterPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val fullRect = Rect(0, 0, sizePx, sizePx)

        // 1. Background layer
        if (iconBack != null && !iconBack.isRecycled) {
            canvas.drawBitmap(iconBack, null, fullRect, filterPaint)
        }

        // 2. Scaled foreground icon (optionally clipped with iconmask on an offscreen layer)
        val safeScale = scaleFactor.coerceIn(0.45f, 1.25f)
        val fgLayer = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val fgCanvas = Canvas(fgLayer)
        val scaledSize = (sizePx * safeScale).roundToInt().coerceAtLeast(1)
        val offset = (sizePx - scaledSize) / 2
        val dstRect = Rect(offset, offset, offset + scaledSize, offset + scaledSize)
        fgCanvas.drawBitmap(originalBitmap, null, dstRect, filterPaint)

        // 3. Apply iconmask using standard Nova/ADW convention:
        //    In standard Android icon packs, iconmask has opaque pixels where icon should be CUT OUT
        //    (DST_OUT) if corners are opaque, OR opaque center with transparent corners (DST_IN).
        if (iconMask != null && !iconMask.isRecycled) {
            val cornerAlpha = (iconMask.getPixel(0, 0) ushr 24) and 0xFF
            val centerAlpha = (iconMask.getPixel(iconMask.width / 2, iconMask.height / 2) ushr 24) and 0xFF
            val mode = if (cornerAlpha > 128 && centerAlpha < 128) {
                PorterDuff.Mode.DST_OUT
            } else {
                PorterDuff.Mode.DST_IN
            }
            val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                xfermode = PorterDuffXfermode(mode)
            }
            fgCanvas.drawBitmap(iconMask, null, fullRect, maskPaint)
        }

        canvas.drawBitmap(fgLayer, 0f, 0f, filterPaint)

        // 4. Overlay layer (gloss/frame)
        if (iconUpon != null && !iconUpon.isRecycled) {
            canvas.drawBitmap(iconUpon, null, fullRect, filterPaint)
        }

        return output
    }

    private fun drawLayerTranslated(
        layer: Drawable,
        canvas: Canvas,
        bleed: Int,
        fullSize: Int
    ) {
        val prevBounds = Rect(layer.bounds)
        val saveCount = canvas.save()
        try {
            canvas.translate(-bleed.toFloat(), -bleed.toFloat())
            layer.setBounds(0, 0, fullSize, fullSize)
            layer.draw(canvas)
        } finally {
            canvas.restoreToCount(saveCount)
            layer.bounds = prevBounds
        }
    }

    private fun drawAspectFit(drawable: Drawable, canvas: Canvas, sizePx: Int) {
        val prevBounds = Rect(drawable.bounds)
        try {
            val iw = drawable.intrinsicWidth
            val ih = drawable.intrinsicHeight
            if (iw > 0 && ih > 0 && iw != ih) {
                val scale = minOf(sizePx.toFloat() / iw.toFloat(), sizePx.toFloat() / ih.toFloat())
                val dw = (iw * scale).roundToInt().coerceAtLeast(1)
                val dh = (ih * scale).roundToInt().coerceAtLeast(1)
                val dx = (sizePx - dw) / 2
                val dy = (sizePx - dh) / 2
                drawable.setBounds(dx, dy, dx + dw, dy + dh)
            } else {
                drawable.setBounds(0, 0, sizePx, sizePx)
            }
            drawable.draw(canvas)
        } finally {
            drawable.bounds = prevBounds
        }
    }

    internal fun extractRealMonochromeBitmap(drawable: Drawable, sizePx: Int): Bitmap? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        if (drawable !is AdaptiveIconDrawable) return null

        val mono = drawable.monochrome ?: return null

        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bleed = (sizePx * 0.20f).roundToInt()
        val fullSize = sizePx + bleed * 2
        drawLayerTranslated(mono, canvas, bleed, fullSize)

        return if (isValidMonochromeGlyph(bitmap)) bitmap else null
    }

    internal fun hasVisiblePixels(bitmap: Bitmap): Boolean {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return false
        val stepX = (w / 12).coerceAtLeast(1)
        val stepY = (h / 12).coerceAtLeast(1)
        var y = stepY / 2
        while (y < h) {
            var x = stepX / 2
            while (x < w) {
                val alpha = (bitmap.getPixel(x, y) ushr 24) and 0xFF
                if (alpha > 16) return true
                x += stepX
            }
            y += stepY
        }
        return false
    }

    internal fun isValidMonochromeGlyph(bitmap: Bitmap): Boolean {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return false
        val stepX = (w / 16).coerceAtLeast(1)
        val stepY = (h / 16).coerceAtLeast(1)

        var sampled = 0
        var transparentCount = 0
        var visibleCount = 0

        var y = stepY / 2
        while (y < h) {
            var x = stepX / 2
            while (x < w) {
                val alpha = (bitmap.getPixel(x, y) ushr 24) and 0xFF
                sampled++
                if (alpha < 32) transparentCount++
                if (alpha > 100) visibleCount++
                x += stepX
            }
            y += stepY
        }

        if (sampled == 0) return false
        val transparentRatio = transparentCount.toFloat() / sampled.toFloat()
        val visibleRatio = visibleCount.toFloat() / sampled.toFloat()
        return visibleRatio >= 0.01f && transparentRatio >= 0.12f
    }
}

/**
 * Persists custom gallery icons chosen via zero-permission Android Photo Picker (`PickVisualMedia`)
 * inside Kroma's private `filesDir/custom_icons/` directory.
 */
class CustomIconStore(private val context: Context) {
    private val dir: File
        get() = File(context.filesDir, "custom_icons").apply { if (!exists()) mkdirs() }

    fun saveIconFromUri(packageName: String, uri: Uri): String? {
        return runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val size = AppIconRenderer.DEFAULT_ICON_PX
            val minSide = minOf(raw.width, raw.height).coerceAtLeast(1)
            val cropX = (raw.width - minSide) / 2
            val cropY = (raw.height - minSide) / 2
            val squared = Bitmap.createBitmap(raw, cropX, cropY, minSide, minSide)
            val scaled = if (minSide != size) {
                Bitmap.createScaledBitmap(squared, size, size, true)
            } else {
                squared
            }

            val safeFile = File(dir, "${packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_")}.png")
            FileOutputStream(safeFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            safeFile.absolutePath
        }.getOrNull()
    }

    fun loadIconFromPath(path: String): ImageBitmap? {
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        }.getOrNull()
    }
}

/**
 * Full Nova / Smart Launcher / ADW third-party icon pack engine:
 * - Discovers installed packs via standard theme intents.
 * - Parses `appfilter.xml` including `<item>`, `<iconback>`, `<iconmask>`, `<iconupon>`, `<scale>`.
 * - Composites unthemed apps using the pack's mask/back/upon/scale so every icon matches seamlessly.
 * - Supports browsing and applying individual drawables from an installed pack to any specific app.
 */
class IconPackManager(private val context: Context) {

    internal data class ParsedAppFilter(
        val componentToDrawable: Map<String, String> = emptyMap(),
        val iconBacks: List<String> = emptyList(),
        val iconMask: String? = null,
        val iconUpon: String? = null,
        val scaleFactor: Float = 1.0f
    )

    private data class LoadedPack(
        val packageName: String,
        val resources: Resources,
        val filter: ParsedAppFilter,
        val backBitmaps: List<Bitmap>,
        val maskBitmap: Bitmap?,
        val uponBitmap: Bitmap?
    )

    private val parsedPacksCache = ConcurrentHashMap<String, LoadedPack>()

    private val iconPackActions = listOf(
        "org.adw.launcher.THEMES",
        "com.novalauncher.THEME",
        "com.anddoes.launcher.THEME",
        "com.gau.go.launcherex.theme",
        "com.teslacoilsw.launcher.THEME",
        "ginlemon.smartlauncher.THEMES"
    )

    fun discoverInstalledPacks(): List<InstalledIconPack> {
        val pm = context.packageManager
        val found = LinkedHashMap<String, InstalledIconPack>()

        for (action in iconPackActions) {
            val intent = Intent(action)
            val resolved = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(intent, 0)
                }
            }.getOrDefault(emptyList())

            for (ri in resolved) {
                val pkg = ri.activityInfo?.packageName ?: continue
                if (pkg == context.packageName || pkg in found) continue
                val label = runCatching { ri.loadLabel(pm).toString().trim() }
                    .getOrDefault(pkg)
                    .ifBlank { pkg }
                val icon = runCatching {
                    val d = ri.loadIcon(pm)
                    AppIconRenderer.renderDrawable(d, sizePx = 128, extractMonochrome = false)?.fullColor
                }.getOrNull()
                found[pkg] = InstalledIconPack(
                    packageName = pkg,
                    label = label,
                    icon = icon
                )
            }
        }

        return found.values.sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    fun loadIconFromPack(
        packPackage: String,
        targetPackage: String,
        targetActivity: String
    ): Drawable? {
        val pack = getOrLoadPack(packPackage) ?: return null
        val drawableName = resolveDrawableName(pack.filter.componentToDrawable, targetPackage, targetActivity)
            ?: return null
        return loadNamedDrawableFromLoadedPack(pack, drawableName)
    }

    fun loadNamedDrawable(packPackage: String, drawableName: String): Drawable? {
        val pack = getOrLoadPack(packPackage) ?: return null
        return loadNamedDrawableFromLoadedPack(pack, drawableName)
    }

    fun listPackDrawables(packPackage: String, query: String = "", limit: Int = 80): List<Pair<String, ImageBitmap>> {
        val pack = getOrLoadPack(packPackage) ?: return emptyList()
        val q = query.trim().lowercase(Locale.ROOT)
        val uniqueNames = pack.filter.componentToDrawable.values
            .distinct()
            .filter { q.isEmpty() || it.lowercase(Locale.ROOT).contains(q) }
            .take(limit)

        return uniqueNames.mapNotNull { name ->
            val drawable = loadNamedDrawableFromLoadedPack(pack, name) ?: return@mapNotNull null
            val bmp = AppIconRenderer.renderDrawable(drawable, sizePx = 96, extractMonochrome = false)?.fullColor
                ?: return@mapNotNull null
            name to bmp
        }
    }

    /**
     * Applies the pack's standard `iconback`, `iconmask`, `iconupon`, and `scale` to an unthemed app icon.
     * Returns null if the pack does not define any fallback masking layers.
     */
    fun applyPackMaskToOriginal(
        packPackage: String,
        targetPackage: String,
        originalDrawable: Drawable
    ): ImageBitmap? {
        val pack = getOrLoadPack(packPackage) ?: return null
        val hasMaskLayers = pack.backBitmaps.isNotEmpty() || pack.maskBitmap != null || pack.uponBitmap != null
        if (!hasMaskLayers) return null

        val originalBitmap = AppIconRenderer.renderFullColorBitmap(originalDrawable, AppIconRenderer.DEFAULT_ICON_PX)
        val backBitmap = if (pack.backBitmaps.isNotEmpty()) {
            pack.backBitmaps[abs(targetPackage.hashCode()) % pack.backBitmaps.size]
        } else {
            null
        }
        val composed = AppIconRenderer.composePackMaskedBitmap(
            originalBitmap = originalBitmap,
            iconBack = backBitmap,
            iconMask = pack.maskBitmap,
            iconUpon = pack.uponBitmap,
            scaleFactor = pack.filter.scaleFactor,
            sizePx = AppIconRenderer.DEFAULT_ICON_PX
        )
        return if (AppIconRenderer.hasVisiblePixels(composed)) composed.asImageBitmap() else null
    }

    fun invalidatePack(packPackage: String? = null) {
        if (packPackage == null) {
            parsedPacksCache.clear()
        } else {
            parsedPacksCache.remove(packPackage)
        }
    }

    private fun loadNamedDrawableFromLoadedPack(pack: LoadedPack, drawableName: String): Drawable? {
        return runCatching {
            val resId = pack.resources.getIdentifier(drawableName, "drawable", pack.packageName)
            if (resId != 0) pack.resources.getDrawable(resId, null) else null
        }.getOrNull()
    }

    private fun loadBitmapFromRes(resources: Resources, packPackage: String, drawableName: String?): Bitmap? {
        if (drawableName.isNullOrBlank()) return null
        return runCatching {
            val resId = resources.getIdentifier(drawableName, "drawable", packPackage)
            if (resId == 0) return null
            val d = resources.getDrawable(resId, null) ?: return null
            AppIconRenderer.renderFullColorBitmap(d, AppIconRenderer.DEFAULT_ICON_PX)
        }.getOrNull()
    }

    private fun getOrLoadPack(packPackage: String): LoadedPack? {
        parsedPacksCache[packPackage]?.let { return it }
        val pm = context.packageManager
        val resources = runCatching { pm.getResourcesForApplication(packPackage) }.getOrNull()
            ?: return null

        val filter = loadAppFilter(resources, packPackage)
        val backs = filter.iconBacks.mapNotNull { loadBitmapFromRes(resources, packPackage, it) }
        val mask = loadBitmapFromRes(resources, packPackage, filter.iconMask)
        val upon = loadBitmapFromRes(resources, packPackage, filter.iconUpon)

        val loaded = LoadedPack(
            packageName = packPackage,
            resources = resources,
            filter = filter,
            backBitmaps = backs,
            maskBitmap = mask,
            uponBitmap = upon
        )
        parsedPacksCache[packPackage] = loaded
        return loaded
    }

    private fun loadAppFilter(resources: Resources, packPackage: String): ParsedAppFilter {
        val xmlResId = resources.getIdentifier("appfilter", "xml", packPackage)
        if (xmlResId != 0) {
            runCatching {
                resources.getXml(xmlResId).use { parser ->
                    val parsed = parseFullAppFilterXml(parser)
                    if (parsed.componentToDrawable.isNotEmpty() || parsed.iconBacks.isNotEmpty()) {
                        return parsed
                    }
                }
            }
        }
        return runCatching {
            resources.assets.open("appfilter.xml").use { stream ->
                parseFullAppFilterStream(stream)
            }
        }.getOrDefault(ParsedAppFilter())
    }

    companion object {
        internal fun parseAppFilterStream(stream: InputStream): Map<String, String> =
            parseFullAppFilterStream(stream).componentToDrawable

        internal fun parseFullAppFilterStream(stream: InputStream): ParsedAppFilter {
            val parser = Xml.newPullParser()
            parser.setInput(stream, "UTF-8")
            return parseFullAppFilterXml(parser)
        }

        internal fun parseFullAppFilterXml(parser: XmlPullParser): ParsedAppFilter {
            val mapping = LinkedHashMap<String, String>()
            val backs = mutableListOf<String>()
            var mask: String? = null
            var upon: String? = null
            var scale = 1.0f

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    when (parser.name.lowercase(Locale.ROOT)) {
                        "item" -> {
                            val component = parser.getAttributeValue(null, "component")
                            val drawable = parser.getAttributeValue(null, "drawable")
                            if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                                val normalized = normalizeComponentKey(component)
                                if (normalized != null) {
                                    mapping[normalized] = drawable.trim()
                                }
                            }
                        }
                        "iconback" -> {
                            for (i in 0 until parser.attributeCount) {
                                val v = parser.getAttributeValue(i)?.trim()
                                if (!v.isNullOrBlank()) backs.add(v)
                            }
                        }
                        "iconmask" -> {
                            val v = parser.getAttributeValue(null, "img1")
                                ?: (0 until parser.attributeCount).firstNotNullOfOrNull { idx ->
                                    parser.getAttributeValue(idx)?.takeIf { it.isNotBlank() }
                                }
                            if (!v.isNullOrBlank()) mask = v.trim()
                        }
                        "iconupon" -> {
                            val v = parser.getAttributeValue(null, "img1")
                                ?: (0 until parser.attributeCount).firstNotNullOfOrNull { idx ->
                                    parser.getAttributeValue(idx)?.takeIf { it.isNotBlank() }
                                }
                            if (!v.isNullOrBlank()) upon = v.trim()
                        }
                        "scale" -> {
                            val raw = parser.getAttributeValue(null, "factor")
                            raw?.toFloatOrNull()?.let { f ->
                                if (f in 0.35f..1.4f) scale = f
                            }
                        }
                    }
                }
                eventType = parser.next()
            }

            return ParsedAppFilter(
                componentToDrawable = mapping,
                iconBacks = backs,
                iconMask = mask,
                iconUpon = upon,
                scaleFactor = scale
            )
        }

        internal fun normalizeComponentKey(rawComponent: String): String? {
            val trimmed = rawComponent.trim()
            val inner = if (trimmed.startsWith("ComponentInfo{") && trimmed.endsWith("}")) {
                trimmed.substring("ComponentInfo{".length, trimmed.length - 1)
            } else {
                trimmed
            }
            val slashIdx = inner.indexOf('/')
            if (slashIdx <= 0 || slashIdx >= inner.lastIndex) return null
            val pkg = inner.substring(0, slashIdx).trim()
            val rawCls = inner.substring(slashIdx + 1).trim()
            val fullCls = if (rawCls.startsWith(".")) "$pkg$rawCls" else rawCls
            return "$pkg/$fullCls"
        }

        internal fun resolveDrawableName(
            mapping: Map<String, String>,
            targetPackage: String,
            targetActivity: String
        ): String? {
            val fullActivity = if (targetActivity.startsWith(".")) {
                "$targetPackage$targetActivity"
            } else {
                targetActivity
            }
            val exactKey = "$targetPackage/$fullActivity"
            mapping[exactKey]?.let { return it }

            val prefix = "$targetPackage/"
            return mapping.entries.firstOrNull { it.key.startsWith(prefix) }?.value
        }
    }
}
