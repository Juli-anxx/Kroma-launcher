package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import com.example.model.DevicePulse
import kotlin.math.roundToInt

class DeviceTelemetryHelper(private val context: Context) {

    fun readDevicePulse(currentTorchOn: Boolean): DevicePulse {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) {
            ((level * 100f) / scale).roundToInt().coerceIn(0, 100)
        } else {
            100
        }
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val (freeGb, totalGb) = runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes / (1024f * 1024f * 1024f)
            val avail = stat.availableBytes / (1024f * 1024f * 1024f)
            avail to total
        }.getOrDefault(0f to 0f)

        val ramPct = runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(memInfo)
            if (memInfo.totalMem > 0L) {
                (((memInfo.totalMem - memInfo.availMem).toFloat() / memInfo.totalMem.toFloat()) * 100f)
                    .roundToInt()
                    .coerceIn(0, 100)
            } else {
                0
            }
        }.getOrDefault(0)

        val audio = runCatching {
            context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        }.getOrNull()

        val mediaVolPct = runCatching {
            if (audio != null) {
                val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                val cur = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
                ((cur.toFloat() / max.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
            } else {
                50
            }
        }.getOrDefault(50)

        val musicActive = runCatching { audio?.isMusicActive == true }.getOrDefault(false)

        return DevicePulse(
            batteryPercent = batteryPct,
            isCharging = isCharging,
            freeStorageGb = freeGb,
            totalStorageGb = totalGb,
            usedRamPercent = ramPct,
            mediaVolumePercent = mediaVolPct,
            torchOn = currentTorchOn,
            isMusicActive = musicActive
        )
    }

    fun setMediaVolumePercent(percent: Int) {
        runCatching {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = ((percent.coerceIn(0, 100) / 100f) * max).roundToInt().coerceIn(0, max)
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun setTorchEnabled(enabled: Boolean): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
            val backFlashId = cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return false
            cm.setTorchMode(backFlashId, enabled)
            enabled
        }.getOrDefault(false)
    }
}
