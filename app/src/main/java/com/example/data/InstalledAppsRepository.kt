package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import com.example.model.AppCategory
import com.example.model.CustomIconOverride
import com.example.model.InstalledIconPack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class RawInstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val defaultCategory: AppCategory,
    val icon: ImageBitmap?,
    val monochromeIcon: ImageBitmap? = null,
    val isSystemApp: Boolean
)

class InstalledAppsRepository(private val context: Context) {

    private data class IconCacheKey(
        val packageName: String,
        val activityName: String,
        val iconPackPackage: String?,
        val shapeKey: String,
        val customKey: String
    )

    private val iconPackManager = IconPackManager(context)
    private val customIconStore = CustomIconStore(context)
    private val iconCache = ConcurrentHashMap<IconCacheKey, AppIconRenderer.RenderedAppIcon>()

    fun invalidatePackage(packageName: String) {
        iconCache.keys.removeAll { it.packageName == packageName }
        iconPackManager.invalidatePack(packageName)
    }

    fun invalidateAllIcons() {
        iconCache.clear()
        iconPackManager.invalidatePack(null)
    }

    suspend fun discoverInstalledIconPacks(): List<InstalledIconPack> = withContext(Dispatchers.IO) {
        iconPackManager.discoverInstalledPacks()
    }

    suspend fun browsePackIcons(
        packPackage: String,
        query: String = ""
    ): List<Pair<String, ImageBitmap>> = withContext(Dispatchers.IO) {
        iconPackManager.listPackDrawables(packPackage, query = query, limit = 90)
    }

    suspend fun saveCustomIconFromGallery(packageName: String, uri: Uri): String? = withContext(Dispatchers.IO) {
        customIconStore.saveIconFromUri(packageName, uri)
    }

    suspend fun loadRawInstalledApps(
        iconPackPackage: String? = null,
        shapeKey: String = "SQUIRCLE",
        customIconOverrides: Map<String, CustomIconOverride> = emptyMap()
    ): List<RawInstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }
        }.getOrDefault(emptyList())

        val seenPackages = HashSet<String>()
        val result = ArrayList<RawInstalledApp>(resolved.size)

        for (ri in resolved) {
            val activityInfo = ri.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            if (pkg == context.packageName) continue
            if (!seenPackages.add(pkg)) continue

            val activityName = activityInfo.name ?: ""
            val label = runCatching { ri.loadLabel(pm).toString().trim() }
                .getOrDefault(pkg)
                .ifBlank { pkg }

            val appInfo = activityInfo.applicationInfo
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val defaultCategory = classifyApp(pkg, label, appInfo)

            val override = customIconOverrides[pkg]
            val customKey = override?.let { "${it.sourceType}:${it.packPackage.orEmpty()}:${it.value}" }.orEmpty()
            val cacheKey = IconCacheKey(
                packageName = pkg,
                activityName = activityName,
                iconPackPackage = iconPackPackage,
                shapeKey = shapeKey,
                customKey = customKey
            )
            val renderedIcon = iconCache[cacheKey] ?: resolveIconWithFallbacks(
                pm = pm,
                resolveInfo = ri,
                packageName = pkg,
                activityName = activityName,
                iconPackPackage = iconPackPackage,
                customOverride = override
            )?.also { iconCache[cacheKey] = it }

            result.add(
                RawInstalledApp(
                    packageName = pkg,
                    activityName = activityName,
                    label = label,
                    defaultCategory = defaultCategory,
                    icon = renderedIcon?.fullColor,
                    monochromeIcon = renderedIcon?.monochrome,
                    isSystemApp = isSystem
                )
            )
        }

        result.sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    /**
     * Multi-tier icon resolution guaranteeing zero blank slots:
     * 1. Explicit per-app custom override (gallery Photo Picker file OR specific pack drawable).
     * 2. Active third-party icon pack explicit `<item>` drawable.
     * 3. Active third-party icon pack fallback mask (`iconback` + scaled app icon + `iconmask` + `iconupon`).
     * 4. Real system icon (`ResolveInfo` -> `getApplicationIcon` -> `getActivityIcon` -> `defaultActivityIcon`).
     */
    private fun resolveIconWithFallbacks(
        pm: PackageManager,
        resolveInfo: ResolveInfo,
        packageName: String,
        activityName: String,
        iconPackPackage: String?,
        customOverride: CustomIconOverride?
    ): AppIconRenderer.RenderedAppIcon? {
        val rawSystemDrawable = runCatching { resolveInfo.loadIcon(pm) }.getOrNull()
            ?: runCatching { pm.getApplicationIcon(packageName) }.getOrNull()
            ?: runCatching {
                if (activityName.isNotBlank()) {
                    pm.getActivityIcon(ComponentName(packageName, activityName))
                } else {
                    null
                }
            }.getOrNull()

        val systemRendered = rawSystemDrawable?.let {
            AppIconRenderer.renderDrawable(it, extractMonochrome = true)
        }

        // 1. Per-app custom override (Gallery image or explicit Icon Pack icon)
        if (customOverride != null) {
            val customBitmap: ImageBitmap? = when (customOverride.sourceType) {
                "FILE" -> customIconStore.loadIconFromPath(customOverride.value)
                "PACK" -> {
                    val packPkg = customOverride.packPackage
                    if (!packPkg.isNullOrBlank()) {
                        iconPackManager.loadNamedDrawable(packPkg, customOverride.value)?.let { d ->
                            AppIconRenderer.renderDrawable(d, extractMonochrome = false)?.fullColor
                        }
                    } else {
                        null
                    }
                }
                else -> null
            }
            if (customBitmap != null) {
                return AppIconRenderer.RenderedAppIcon(
                    fullColor = customBitmap,
                    monochrome = systemRendered?.monochrome
                )
            }
        }

        // 2 & 3. Third-party Icon Pack (explicit item OR iconback/iconmask/iconupon/scale fallback)
        if (!iconPackPackage.isNullOrBlank()) {
            val packRendered = runCatching {
                val packDrawable = iconPackManager.loadIconFromPack(
                    packPackage = iconPackPackage,
                    targetPackage = packageName,
                    targetActivity = activityName
                )
                packDrawable?.let {
                    AppIconRenderer.renderDrawable(it, extractMonochrome = false)
                }
            }.getOrNull()
            if (packRendered != null) {
                return packRendered.copy(monochrome = systemRendered?.monochrome)
            }

            if (rawSystemDrawable != null) {
                val masked = runCatching {
                    iconPackManager.applyPackMaskToOriginal(
                        packPackage = iconPackPackage,
                        targetPackage = packageName,
                        originalDrawable = rawSystemDrawable
                    )
                }.getOrNull()
                if (masked != null) {
                    return AppIconRenderer.RenderedAppIcon(
                        fullColor = masked,
                        monochrome = systemRendered?.monochrome
                    )
                }
            }
        }

        if (systemRendered != null) {
            return systemRendered
        }

        return runCatching {
            AppIconRenderer.renderDrawable(pm.defaultActivityIcon, extractMonochrome = false)
        }.getOrNull()
    }

    fun launchApp(
        packageName: String,
        sourceView: android.view.View? = null,
        sourceBounds: android.graphics.Rect? = null
    ): Boolean {
        return runCatching {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val bundle = if (sourceView != null && sourceBounds != null) {
                runCatching {
                    android.app.ActivityOptions.makeClipRevealAnimation(
                        sourceView,
                        sourceBounds.left,
                        sourceBounds.top,
                        sourceBounds.width().coerceAtLeast(1),
                        sourceBounds.height().coerceAtLeast(1)
                    ).toBundle()
                }.getOrNull()
            } else {
                null
            }
            if (bundle != null) {
                context.startActivity(intent, bundle)
            } else {
                context.startActivity(intent)
            }
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun requestUninstall(packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openDefaultHomeSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            openSystemSettings(Settings.ACTION_SETTINGS)
        }
    }

    fun openSystemSettings(action: String) {
        runCatching {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openDialer(phoneNumber: String? = null) {
        runCatching {
            val clean = phoneNumber?.trim().orEmpty()
            val intent = Intent(Intent.ACTION_DIAL).apply {
                if (clean.isNotEmpty()) data = Uri.parse("tel:${Uri.encode(clean)}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openSmsComposer(phoneNumber: String? = null) {
        runCatching {
            val clean = phoneNumber?.trim().orEmpty()
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(clean)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openCalendarApp() {
        runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_CALENDAR)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openWebSearch(query: String) {
        runCatching {
            val encoded = Uri.encode(query)
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=$encoded")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    companion object {
        internal fun classifyApp(
            pkg: String,
            label: String,
            appInfo: ApplicationInfo?
        ): AppCategory {
            val p = pkg.lowercase(Locale.ROOT)
            val l = label.lowercase(Locale.ROOT)

            // Finance detection takes precedence so banking/wallets group cleanly into Finanzas
            val financeKeywords = listOf(
                "bank", "banco", "wallet", "billetera", "paypal", "mercadopago", "bbva",
                "santander", "banorte", "citibanamex", "hsbc", "scotiabank", "nubank", "nu.",
                "revolut", "wise", "stripe", "venmo", "cashapp", "klar", "stori", "binance",
                "coinbase", "finanz", "money", "pagos", "credit", "credito", "crédito", "sat"
            )
            if (financeKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.FINANCE

            if (appInfo != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                when (appInfo.category) {
                    ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                    ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.COMMUNICATION
                    ApplicationInfo.CATEGORY_AUDIO,
                    ApplicationInfo.CATEGORY_VIDEO,
                    ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
                    ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
                    ApplicationInfo.CATEGORY_MAPS,
                    ApplicationInfo.CATEGORY_NEWS -> return AppCategory.INTERNET
                }
            }

            val commKeywords = listOf(
                "dialer", "phone", "teléfono", "telefono", "contacts", "contactos",
                "messaging", "messages", "mensajes", "mms", "whatsapp", "telegram",
                "signal", "discord", "slack", "messenger", "instagram", "facebook",
                "twitter", "x.com", "threads", "snapchat", "meet", "duo", "zoom", "gmail", "mail", "correo"
            )
            if (commKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.COMMUNICATION

            val mediaKeywords = listOf(
                "camera", "cámara", "camara", "gallery", "galería", "galeria", "photos", "fotos",
                "youtube", "music", "música", "musica", "spotify", "bitchord", "netflix", "disney",
                "twitch", "tiktok", "video", "vídeo", "podcast", "recorder", "grabadora", "radio", "vlc", "media"
            )
            if (mediaKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.MEDIA

            val productivityKeywords = listOf(
                "calendar", "calendario", "docs", "sheets", "slides", "drive", "keep", "notes", "notas",
                "office", "word", "excel", "notion", "todo", "tasks", "tareas", "trello", "evernote",
                "pdf", "scan", "translate", "traductor", "teams", "outlook", "github", "linear", "jira"
            )
            if (productivityKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.PRODUCTIVITY

            val gameKeywords = listOf(
                "game", "juego", "playgames", "supercell", "minecraft", "roblox", "chess", "puzzle", "unity"
            )
            if (gameKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.GAMES

            val internetKeywords = listOf(
                "browser", "chrome", "firefox", "opera", "brave", "edge", "webview",
                "maps", "mapa", "waze", "uber", "search", "googlequicksearchbox",
                "weather", "clima", "tiempo", "news", "noticias", "reddit", "pinterest", "amazon", "mercado"
            )
            if (internetKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.INTERNET

            val utilKeywords = listOf(
                "clock", "reloj", "deskclock", "calculator", "calculadora", "files", "archivos",
                "documentsui", "downloads", "descargas", "compass", "brújula", "flashlight", "linterna",
                "playstore", "vending", "store", "tienda", "backup", "security", "seguridad", "wellbeing"
            )
            if (utilKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.UTILITIES

            val sysKeywords = listOf(
                "settings", "ajustes", "configuración", "configuracion", "stk", "sim", "system",
                "android.setup", "devicehealth", "diagnostics"
            )
            if (sysKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.SYSTEM

            return if (appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) {
                AppCategory.UTILITIES
            } else {
                AppCategory.PRODUCTIVITY
            }
        }
    }
}
