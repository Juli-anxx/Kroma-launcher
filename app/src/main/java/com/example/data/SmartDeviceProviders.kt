package com.example.data

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.example.model.AppCategory
import com.example.model.AppInfo
import com.example.model.ContactSearchResult
import com.example.model.UpcomingCalendarEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pure on-device intelligence & local system data providers (zero cloud, zero tracking):
 * - Time-of-day usage ranking (learned locally from launch histograms across 4 day periods).
 * - Smart folder auto-naming from dominant app categories.
 * - Real device Contacts search (strictly gated on runtime READ_CONTACTS permission).
 * - Real upcoming Calendar event query (strictly gated on runtime READ_CALENDAR permission).
 * - Real system Clipboard read/write for the Edge Panel.
 */
object TimeOfDayIntelligence {
    /**
     * 0 = Mañana (05:00..11:59)
     * 1 = Tarde (12:00..17:59)
     * 2 = Noche (18:00..22:59)
     * 3 = Madrugada (23:00..04:59)
     */
    fun bucketForHour(hourOfDay: Int): Int = when (hourOfDay) {
        in 5..11 -> 0
        in 12..17 -> 1
        in 18..22 -> 2
        else -> 3
    }

    fun bucketLabel(bucket: Int): String = when (bucket) {
        0 -> "Para tu mañana"
        1 -> "Para esta tarde"
        2 -> "Para esta noche"
        else -> "Para ahora"
    }

    fun suggestAppsForHour(
        apps: List<AppInfo>,
        hourlyLaunchCounts: Map<String, List<Int>>,
        hourOfDay: Int,
        limit: Int = 5
    ): List<AppInfo> {
        if (apps.isEmpty()) return emptyList()
        val bucket = bucketForHour(hourOfDay)
        val scored = apps.mapNotNull { app ->
            val buckets = hourlyLaunchCounts[app.packageName]
            val hourCount = buckets?.getOrNull(bucket) ?: 0
            val totalCount = app.launchCount
            if (hourCount == 0 && totalCount == 0) {
                null
            } else {
                // Strongly weight launches during this exact time-of-day bucket
                val score = (hourCount * 6.0) + (totalCount * 1.2) +
                    if (app.lastLaunchedAt > 0L) 1.0 else 0.0
                app to score
            }
        }
            .sortedWith(
                compareByDescending<Pair<AppInfo, Double>> { it.second }
                    .thenByDescending { it.first.lastLaunchedAt }
            )
            .map { it.first }
            .take(limit)

        return if (scored.size >= 3) {
            scored
        } else {
            val extras = apps.filter { it !in scored }.take(limit - scored.size)
            scored + extras
        }
    }
}

object SmartFolderNamer {
    fun suggestName(apps: List<AppInfo>): String {
        if (apps.isEmpty()) return "Carpeta"
        val counts = apps.groupingBy { it.category }.eachCount()
        val topEntry = counts.maxByOrNull { it.value } ?: return "Esenciales"
        val dominant = topEntry.key
        return when (dominant) {
            AppCategory.COMMUNICATION -> "Social"
            AppCategory.MEDIA -> "Multimedia"
            AppCategory.PRODUCTIVITY -> "Trabajo"
            AppCategory.FINANCE -> "Finanzas"
            AppCategory.GAMES -> "Juegos"
            AppCategory.INTERNET -> "Internet"
            AppCategory.UTILITIES -> "Utilidades"
            AppCategory.SYSTEM -> "Sistema"
            else -> "Esenciales"
        }
    }
}

object LocalDeviceQueries {

    fun hasContactsPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    fun hasCalendarPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    fun searchContacts(context: Context, query: String, limit: Int = 5): List<ContactSearchResult> {
        val trimmed = query.trim()
        if (trimmed.length < 2 || !hasContactsPermission(context)) return emptyList()

        return runCatching {
            val results = LinkedHashMap<String, ContactSearchResult>()
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone._ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            val selection =
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} LIKE ? OR " +
                    "${ContactsContract.CommonDataKinds.Phone.NUMBER} LIKE ?"
            val arg = "%$trimmed%"
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                arrayOf(arg, arg),
                "${ContactsContract.CommonDataKinds.Phone.TIMES_CONTACTED} DESC, ${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} ASC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone._ID)
                val nameCol = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                val numCol = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (cursor.moveToNext() && results.size < limit) {
                    val id = cursor.getString(idCol) ?: continue
                    val name = cursor.getString(nameCol)?.trim().orEmpty()
                    val num = cursor.getString(numCol)?.trim().orEmpty()
                    if (name.isEmpty() || num.isEmpty()) continue
                    val dedupeKey = "${name.lowercase(Locale.getDefault())}|${num.filter { it.isDigit() }}"
                    if (dedupeKey !in results) {
                        results[dedupeKey] = ContactSearchResult(
                            id = id,
                            displayName = name,
                            phoneNumber = num
                        )
                    }
                }
            }
            results.values.toList()
        }.getOrDefault(emptyList())
    }

    fun queryNextUpcomingEvent(context: Context, nowMillis: Long = System.currentTimeMillis()): UpcomingCalendarEvent? {
        if (!hasCalendarPermission(context)) return null
        return runCatching {
            val windowEnd = nowMillis + 18L * 60L * 60L * 1000L
            val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(uriBuilder, nowMillis)
            ContentUris.appendId(uriBuilder, windowEnd)
            val projection = arrayOf(
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.ALL_DAY
            )
            context.contentResolver.query(
                uriBuilder.build(),
                projection,
                "${CalendarContract.Instances.BEGIN} >= ?",
                arrayOf(nowMillis.toString()),
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                val titleCol = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
                val beginCol = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
                val allDayCol = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
                while (cursor.moveToNext()) {
                    val title = cursor.getString(titleCol)?.trim().orEmpty()
                    val begin = cursor.getLong(beginCol)
                    val allDay = cursor.getInt(allDayCol) == 1
                    if (title.isBlank() || allDay) continue
                    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(begin))
                    return@use UpcomingCalendarEvent(
                        title = title,
                        startTimeMillis = begin,
                        formattedTime = timeStr
                    )
                }
                null
            }
        }.getOrNull()
    }

    fun readPrimaryClipboardText(context: Context): String? {
        return runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
            val clip = cm.primaryClip ?: return null
            if (clip.itemCount <= 0) return null
            clip.getItemAt(0)?.coerceToText(context)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    fun copyToClipboard(context: Context, text: String) {
        runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
            cm.setPrimaryClip(ClipData.newPlainText("Kroma", text))
        }
    }
}
