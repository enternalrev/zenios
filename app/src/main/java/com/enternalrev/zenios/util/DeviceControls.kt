package com.enternalrev.zenios.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.Location
import android.location.LocationManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

enum class SilentResult { CHANGED, NEEDS_ACCESS, FAILED }

object DeviceControls {

    // ---------- Ring / Silent ----------

    fun isSilent(context: Context): Boolean {
        val am = context.getSystemService(AudioManager::class.java)
        return am.ringerMode != AudioManager.RINGER_MODE_NORMAL
    }

    fun canToggleSilent(context: Context): Boolean {
        val nm = context.getSystemService(NotificationManager::class.java)
        return nm.isNotificationPolicyAccessGranted
    }

    @SuppressLint("MissingPermission")
    fun toggleSilent(context: Context): SilentResult {
        if (!canToggleSilent(context)) return SilentResult.NEEDS_ACCESS
        val am = context.getSystemService(AudioManager::class.java)
        val target = if (am.ringerMode == AudioManager.RINGER_MODE_NORMAL) {
            AudioManager.RINGER_MODE_SILENT
        } else {
            AudioManager.RINGER_MODE_NORMAL
        }
        return try {
            am.ringerMode = target
            SilentResult.CHANGED
        } catch (e: SecurityException) {
            SilentResult.NEEDS_ACCESS
        } catch (e: Exception) {
            SilentResult.FAILED
        }
    }

    fun openSilentAccess(context: Context) {
        launch(context, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
    }

    // ---------- Flashlight ----------

    private fun torchCameraId(context: Context): String? {
        return runCatching {
            val cm = context.getSystemService(CameraManager::class.java)
            cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun setTorch(context: Context, on: Boolean): Boolean {
        val id = torchCameraId(context) ?: return false
        return runCatching {
            context.getSystemService(CameraManager::class.java).setTorchMode(id, on)
            true
        }.getOrDefault(false)
    }

    // ---------- Volume / Brightness ----------

    fun mediaVolume(context: Context): Pair<Int, Int> {
        val am = context.getSystemService(AudioManager::class.java)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return cur to max
    }

    fun setMediaVolume(context: Context, value: Int) {
        val am = context.getSystemService(AudioManager::class.java)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        runCatching {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, value.coerceIn(0, max), 0)
        }
    }

    fun systemBrightness(context: Context): Float {
        val raw = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 180)
        }.getOrDefault(180)
        return (raw / 255f).coerceIn(0.04f, 1f)
    }

    fun canWriteSettings(context: Context): Boolean = Settings.System.canWrite(context)

    fun writeSystemBrightness(context: Context, value: Float): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                (value.coerceIn(0.02f, 1f) * 255f).roundToInt().coerceIn(5, 255),
            )
            true
        }.getOrDefault(false)
    }

    fun openWriteSettings(context: Context) {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        launch(context, intent, Intent(Settings.ACTION_SETTINGS))
    }

    // ---------- Connectivity shortcuts ----------

    fun openWifi(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val panel = Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (launch(context, panel)) return
        }
        launch(context, Intent(Settings.ACTION_WIFI_SETTINGS))
    }

    fun openBluetooth(context: Context) {
        launch(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    fun openUrl(context: Context, url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        launch(context, intent)
    }

    // ---------- Weather / location ----------

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun bestLastLocation(context: Context): Location? {
        if (!hasLocationPermission(context)) return null
        return runCatching {
            val lm = context.getSystemService(LocationManager::class.java)
            val providers = lm.getProviders(true)
            val locations = providers.mapNotNull { provider ->
                runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
            }
            locations.maxByOrNull { it.time }
        }.getOrNull()
    }

    // ---------- Default launcher ----------

    fun isDefaultLauncher(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm.isRoleAvailable(RoleManager.ROLE_HOME)) return rm.isRoleHeld(RoleManager.ROLE_HOME)
        }
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName == context.packageName
    }

    fun openHomeSettings(context: Context) {
        launch(context, Intent(Settings.ACTION_HOME_SETTINGS))
    }

    private fun launch(context: Context, intent: Intent, fallback: Intent? = null): Boolean {
        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (e: Exception) {
            if (fallback != null) runCatching { context.startActivity(fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess else false
        }
    }
}
