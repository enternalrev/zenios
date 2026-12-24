package com.enternalrev.zenios

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import com.enternalrev.zenios.model.LauncherScreen
import com.enternalrev.zenios.util.DeviceControls

class MainActivity : ComponentActivity() {

    private val vm: LauncherViewModel by viewModels()
    private val handler = Handler(Looper.getMainLooper())

    // Volume key state
    private var pressedKey: Int = -1
    private var longFired: Boolean = false

    private val locationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result.values.any { it } || DeviceControls.hasLocationPermission(this)
        vm.onLocationPermissionResult(granted)
    }

    private val wallpaperLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            persistReadPermission(uri)
            vm.setCustomWallpaper(uri.toString())
        }
    }

    private val iconLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            persistReadPermission(uri)
            vm.onPickedIcon(uri.toString())
        }
    }

    private val roleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        vm.onResume()
    }

    private val longPressAction = Runnable {
        val key = pressedKey
        if (key == -1 || longFired) return@Runnable
        longFired = true
        if (key == KeyEvent.KEYCODE_VOLUME_UP) {
            val action = vm.volumeAction(VolumeSlot.UP_LONG)
            if (action.id != "none") vm.runVolumeAction(action)
        } else if (key == KeyEvent.KEYCODE_VOLUME_DOWN) {
            val action = vm.volumeAction(VolumeSlot.DOWN_LONG)
            if (action.id != "none") vm.runVolumeAction(action)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        setContent {
            ZeniosRoot(
                vm = vm,
                onRequestLocation = { requestLocation() },
                onPickWallpaper = { launchImagePicker(wallpaperLauncher) },
                onPickIcon = { launchImagePicker(iconLauncher) },
                onSetDefault = { requestDefaultLauncher() },
            )
        }
    }

    override fun onResume() {
        super.onResume()
        vm.onResume()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        vm.onNewHomeIntent()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun launchImagePicker(launcher: androidx.activity.result.ActivityResultLauncher<Array<String>>) {
        runCatching { launcher.launch(arrayOf("image/*")) }
    }

    private fun persistReadPermission(uri: Uri) {
        runCatching {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun requestLocation() {
        if (DeviceControls.hasLocationPermission(this)) {
            vm.refreshWeather()
        } else {
            runCatching {
                locationLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    )
                )
            }
        }
    }

    private fun requestDefaultLauncher() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                val launched = runCatching {
                    roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
                }.isSuccess
                if (launched) return
            }
        }
        DeviceControls.openHomeSettings(this)
    }

    /**
     * Volume Up / Down shortcuts on Home. Press = short action, hold ~420 ms = long action.
     * When shortcuts are off, or a slot is mapped to "Nothing" on both press types, the event
     * falls through to Android's normal volume handling.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return super.dispatchKeyEvent(event)
        }
        val shortcutsOn = vm.prefs.volumeShortcuts &&
            vm.screen == LauncherScreen.HOME &&
            !vm.showSearch &&
            !vm.showZen &&
            !vm.showOnboarding &&
            vm.selectedApp == null &&
            vm.customizeApp == null
        if (!shortcutsOn) return super.dispatchKeyEvent(event)

        val isUp = code == KeyEvent.KEYCODE_VOLUME_UP
        val shortAction = vm.volumeAction(if (isUp) VolumeSlot.UP_SHORT else VolumeSlot.DOWN_SHORT)
        val longAction = vm.volumeAction(if (isUp) VolumeSlot.UP_LONG else VolumeSlot.DOWN_LONG)
        if (shortAction.id == "none" && longAction.id == "none") {
            return super.dispatchKeyEvent(event)
        }

        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) {
                    pressedKey = code
                    longFired = false
                    handler.removeCallbacks(longPressAction)
                    if (longAction.id != "none") handler.postDelayed(longPressAction, 420L)
                }
                return true
            }
            KeyEvent.ACTION_UP -> {
                if (pressedKey == code) {
                    handler.removeCallbacks(longPressAction)
                    if (!longFired && shortAction.id != "none") {
                        vm.runVolumeAction(shortAction)
                    }
                    pressedKey = -1
                    longFired = false
                    return true
                }
                return super.dispatchKeyEvent(event)
            }
            KeyEvent.ACTION_MULTIPLE -> return true
            else -> return super.dispatchKeyEvent(event)
        }
    }
}
