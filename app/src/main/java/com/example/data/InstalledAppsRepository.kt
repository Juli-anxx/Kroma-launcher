package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppCategory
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
    val isSystemApp: Boolean
)

class InstalledAppsRepository(private val context: Context) {

    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    suspend fun loadRawInstalledApps(): List<RawInstalledApp> = withContext(Dispatchers.IO) {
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

            val label = runCatching { ri.loadLabel(pm).toString().trim() }
                .getOrDefault(pkg)
                .ifBlank { pkg }

            val appInfo = activityInfo.applicationInfo
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val defaultCategory = classifyApp(pkg, label, appInfo)

            val icon = iconCache[pkg] ?: runCatching {
                val drawable = ri.loadIcon(pm)
                drawableToImageBitmap(drawable, sizePx = 96)
            }.getOrNull()?.also { iconCache[pkg] = it }

            result.add(
                RawInstalledApp(
                    packageName = pkg,
                    activityName = activityInfo.name ?: "",
                    label = label,
                    defaultCategory = defaultCategory,
                    icon = icon,
                    isSystemApp = isSystem
                )
            )
        }

        result.sortedBy { it.label.lowercase(Locale.getDefault()) }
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

    private fun classifyApp(
        pkg: String,
        label: String,
        appInfo: ApplicationInfo
    ): AppCategory {
        val p = pkg.lowercase(Locale.ROOT)
        val l = label.lowercase(Locale.ROOT)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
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

        val internetKeywords = listOf(
            "browser", "chrome", "firefox", "opera", "brave", "edge", "webview",
            "maps", "mapa", "waze", "uber", "search", "googlequicksearchbox",
            "weather", "clima", "tiempo", "news", "noticias", "reddit", "pinterest", "amazon", "mercado"
        )
        if (internetKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.INTERNET

        val mediaKeywords = listOf(
            "camera", "cámara", "camara", "gallery", "galería", "galeria", "photos", "fotos",
            "youtube", "music", "música", "musica", "spotify", "netflix", "disney", "twitch",
            "tiktok", "video", "vídeo", "podcast", "recorder", "grabadora", "radio", "vlc", "media"
        )
        if (mediaKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.MEDIA

        val productivityKeywords = listOf(
            "calendar", "calendario", "docs", "sheets", "slides", "drive", "keep", "notes", "notas",
            "office", "word", "excel", "notion", "todo", "tasks", "tareas", "trello", "evernote",
            "pdf", "scan", "translate", "traductor", "wallet", "bank", "banco"
        )
        if (productivityKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.PRODUCTIVITY

        val gameKeywords = listOf(
            "game", "juego", "playgames", "supercell", "minecraft", "roblox", "chess", "puzzle", "unity"
        )
        if (gameKeywords.any { p.contains(it) || l.contains(it) }) return AppCategory.GAMES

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

        return if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) {
            AppCategory.UTILITIES
        } else {
            AppCategory.PRODUCTIVITY
        }
    }

    private fun drawableToImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
            val bmp = drawable.bitmap
            if (bmp.width in 32..192 && bmp.height in 32..192) {
                return bmp.asImageBitmap()
            }
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}
