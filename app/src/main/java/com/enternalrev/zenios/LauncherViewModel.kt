package com.enternalrev.zenios

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.enternalrev.zenios.data.AppRepository
import com.enternalrev.zenios.data.PrefsStore
import com.enternalrev.zenios.data.sharedAppRepository
import com.enternalrev.zenios.data.WeatherRepository
import com.enternalrev.zenios.model.AppEntry
import com.enternalrev.zenios.model.LauncherScreen
import com.enternalrev.zenios.model.LibraryMode
import com.enternalrev.zenios.model.Notice
import com.enternalrev.zenios.model.PrefsState
import com.enternalrev.zenios.model.VolumeAction
import com.enternalrev.zenios.model.WallpaperStyle
import com.enternalrev.zenios.model.WeatherState
import com.enternalrev.zenios.util.DeviceControls
import com.enternalrev.zenios.util.SilentResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

class LauncherViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = sharedAppRepository(app)
    private val store = PrefsStore(app)
    private val weatherSp = app.getSharedPreferences("zenios_weather_cache", Context.MODE_PRIVATE)

    // ---------- Core state ----------
    var prefs by mutableStateOf(store.load())
        private set
    var rawApps by mutableStateOf<List<AppEntry>>(emptyList())
        private set
    var appsLoading by mutableStateOf(true)
        private set

    var screen by mutableStateOf(LauncherScreen.HOME)
    var libraryMode by mutableStateOf(LibraryMode.CATEGORIES)
    var libraryCategory by mutableStateOf<String?>(null) // null = all smart folders
    var selectedApp by mutableStateOf<AppEntry?>(null)
    var customizeApp by mutableStateOf<AppEntry?>(null)
    var pendingIconUri by mutableStateOf<String?>(null)
        private set
    var pendingIconBitmap by mutableStateOf<ImageBitmap?>(null)
        private set
    var showSearch by mutableStateOf(false)
    var showZen by mutableStateOf(false)
    var showOnboarding by mutableStateOf(false)
    var notice by mutableStateOf<Notice?>(null)
        private set

    // ---------- System + widget state ----------
    var systemTick by mutableIntStateOf(0)
        private set
    var isDefaultLauncher by mutableStateOf(false)
        private set
    var isSilent by mutableStateOf(false)
        private set
    var torchOn by mutableStateOf(false)
        private set
    var brightness by mutableFloatStateOf(0.7f)
        private set
    var mediaVolume by mutableIntStateOf(7)
        private set
    var maxMediaVolume by mutableIntStateOf(15)
        private set
    var weather by mutableStateOf<WeatherState>(
        when {
            !prefs.weatherEnabled -> WeatherState.Disabled
            WeatherRepository.decode(weatherSp.getString("cache", null)) != null ->
                WeatherRepository.decode(weatherSp.getString("cache", null))!!
            DeviceControls.hasLocationPermission(app) -> WeatherState.Loading
            else -> WeatherState.NeedsPermission
        }
    )
        private set
    var customWallpaper by mutableStateOf<ImageBitmap?>(null)
        private set

    private var noticeJob: Job? = null
    private var reloadJob: Job? = null
    private var weatherJob: Job? = null
    private var noticeSeq = 0L

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            reloadAppsDebounced()
        }
    }

    init {
        loadCustomWallpaper()
        loadApps()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        runCatching {
            ContextCompat.registerReceiver(app, packageReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        }
        val cachedReady = weather is WeatherState.Ready
        if (prefs.weatherEnabled && DeviceControls.hasLocationPermission(app) && !cachedReady) {
            refreshWeather(silent = false)
        }
    }

    // ---------- Derived lists ----------
    val visibleApps: List<AppEntry>
        get() {
            val hidden = prefs.hidden
            return rawApps.filter { it.key !in hidden }
        }

    val homeApps: List<AppEntry>
        get() {
            val off = prefs.offHome
            return visibleApps.filter { it.key !in off }
        }

    val hiddenApps: List<AppEntry>
        get() {
            val hidden = prefs.hidden
            return rawApps.filter { it.key in hidden }
        }

    val dockApps: List<AppEntry>
        get() {
            val visible = visibleApps
            if (visible.isEmpty()) return emptyList()
            val p = prefs
            if (p.dock.isNotEmpty()) {
                val picked = p.dock.mapNotNull { key -> visible.firstOrNull { it.key == key } }
                if (picked.isNotEmpty()) return picked.take(4)
            }
            val chosen = ArrayList<AppEntry>(4)
            for (pkg in PREFERRED_DOCK) {
                val app = visible.firstOrNull { it.packageName == pkg } ?: continue
                if (chosen.none { it.key == app.key }) chosen.add(app)
                if (chosen.size == 4) break
            }
            for (app in visible) {
                if (chosen.size == 4) break
                if (chosen.none { it.key == app.key }) chosen.add(app)
            }
            return chosen
        }

    fun labelFor(app: AppEntry): String = prefs.labels[app.key] ?: app.label
    fun customIconFor(app: AppEntry): String? = prefs.icons[app.key]
    fun isHidden(app: AppEntry): Boolean = app.key in prefs.hidden
    fun isOffHome(app: AppEntry): Boolean = app.key in prefs.offHome
    fun isInDock(app: AppEntry): Boolean = dockApps.any { it.key == app.key }
    fun categoryCount(categoryTitle: String): Int = visibleApps.count { it.category.title == categoryTitle }

    // ---------- Preferences ----------
    private fun updatePrefs(transform: (PrefsState) -> PrefsState) {
        val next = transform(prefs)
        prefs = next
        store.save(next)
    }

    fun setTheme(id: String) = updatePrefs { it.copy(theme = id) }
    fun setAccent(id: String) = updatePrefs { it.copy(accent = id) }
    fun setIconShape(id: String) = updatePrefs { it.copy(iconShape = id) }
    fun setIconScale(value: Float) = updatePrefs { it.copy(iconScale = value.coerceIn(0.85f, 1.15f)) }
    fun setGridColumns(columns: Int) = updatePrefs { it.copy(gridColumns = if (columns == 5) 5 else 4) }
    fun setShowLabels(show: Boolean) = updatePrefs { it.copy(showLabels = show) }
    fun setWallpaper(id: String) {
        if (id == WallpaperStyle.CUSTOM.id && prefs.customWallpaper.isNullOrBlank()) {
            showNotice("Pick a photo to use as your wallpaper")
            return
        }
        updatePrefs { it.copy(wallpaper = id) }
    }

    fun setCustomWallpaper(uri: String) {
        updatePrefs { it.copy(wallpaper = WallpaperStyle.CUSTOM.id, customWallpaper = uri) }
        customWallpaper = null
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) { repo.loadUriBitmap(uri, 1600) }
            customWallpaper = bmp
            if (bmp == null) showNotice("Couldn't load that photo. Try another one.")
        }
    }

    private fun loadCustomWallpaper() {
        val uri = prefs.customWallpaper ?: return
        viewModelScope.launch {
            customWallpaper = withContext(Dispatchers.IO) { repo.loadUriBitmap(uri, 1600) }
        }
    }

    // ---------- Volume button actions ----------
    fun setVolumeShortcuts(enabled: Boolean) = updatePrefs { it.copy(volumeShortcuts = enabled) }
    fun setVolumeAction(slot: VolumeSlot, action: VolumeAction) {
        updatePrefs {
            when (slot) {
                VolumeSlot.UP_SHORT -> it.copy(volumeUpShort = action.id)
                VolumeSlot.UP_LONG -> it.copy(volumeUpLong = action.id)
                VolumeSlot.DOWN_SHORT -> it.copy(volumeDownShort = action.id)
                VolumeSlot.DOWN_LONG -> it.copy(volumeDownLong = action.id)
            }
        }
    }
    fun volumeAction(slot: VolumeSlot): VolumeAction = when (slot) {
        VolumeSlot.UP_SHORT -> VolumeAction.from(prefs.volumeUpShort)
        VolumeSlot.UP_LONG -> VolumeAction.from(prefs.volumeUpLong)
        VolumeSlot.DOWN_SHORT -> VolumeAction.from(prefs.volumeDownShort)
        VolumeSlot.DOWN_LONG -> VolumeAction.from(prefs.volumeDownLong)
    }

    fun runVolumeAction(action: VolumeAction) {
        when (action) {
            VolumeAction.LIBRARY -> openLibrary()
            VolumeAction.ZEN -> openZen()
            VolumeAction.SEARCH -> { if (screen != LauncherScreen.HOME) screen = LauncherScreen.HOME; openSearch() }
            VolumeAction.SILENT -> toggleSilent()
            VolumeAction.NONE -> Unit
        }
    }

    // ---------- Navigation / overlays ----------
    fun openLibrary() {
        selectedApp = null
        customizeApp = null
        showSearch = false
        showZen = false
        libraryCategory = null
        screen = LauncherScreen.LIBRARY
    }

    fun openSettings() {
        selectedApp = null
        customizeApp = null
        showSearch = false
        showZen = false
        screen = LauncherScreen.SETTINGS
    }

    fun openZen() {
        selectedApp = null
        customizeApp = null
        showSearch = false
        refreshZenState()
        showZen = true
    }

    fun openSearch() {
        selectedApp = null
        customizeApp = null
        showZen = false
        showSearch = true
    }

    fun goHome() {
        selectedApp = null
        customizeApp = null
        showSearch = false
        showZen = false
        screen = LauncherScreen.HOME
    }

    val canHandleBack: Boolean
        get() = customizeApp != null || selectedApp != null || showSearch || showZen ||
            showOnboarding || screen != LauncherScreen.HOME

    /** Returns true when the back press was consumed by an overlay or a non-home screen. */
    fun handleBack(): Boolean {
        return when {
            showOnboarding -> { dismissOnboarding(); true }
            customizeApp != null -> { cancelCustomize(); true }
            selectedApp != null -> { selectedApp = null; true }
            showSearch -> { showSearch = false; true }
            showZen -> { showZen = false; true }
            screen != LauncherScreen.HOME -> { screen = LauncherScreen.HOME; true }
            else -> false
        }
    }

    /** A fresh HOME intent (Home button or Home role launch) dismisses transient layers. */
    fun onNewHomeIntent() {
        selectedApp = null
        customizeApp = null
        pendingIconUri = null
        pendingIconBitmap = null
        showSearch = false
        showZen = false
        if (!showOnboarding) screen = LauncherScreen.HOME
    }

    // ---------- App actions ----------
    fun openApp(app: AppEntry) {
        selectedApp = null
        val ok = repo.launch(app)
        if (!ok) showNotice("Couldn't open ${labelFor(app)}")
    }

    fun openAppInfo(app: AppEntry) {
        selectedApp = null
        if (!repo.openAppInfo(app)) showNotice("App info isn't available")
    }

    fun toggleHidden(app: AppEntry) {
        val hiding = app.key !in prefs.hidden
        updatePrefs {
            it.copy(hidden = if (hiding) it.hidden + app.key else it.hidden - app.key)
        }
        selectedApp = null
        customizeApp = null
        showNotice(if (hiding) "${labelFor(app)} hidden · Settings › Hidden apps" else "${labelFor(app)} is back")
    }

    fun unhideApp(app: AppEntry) {
        updatePrefs { it.copy(hidden = it.hidden - app.key) }
        showNotice("${labelFor(app)} is visible again")
    }

    fun toggleOffHome(app: AppEntry) {
        val currentlyOff = app.key in prefs.offHome
        updatePrefs {
            it.copy(offHome = if (currentlyOff) it.offHome - app.key else it.offHome + app.key)
        }
        selectedApp = null
        showNotice(if (currentlyOff) "${labelFor(app)} added to Home" else "${labelFor(app)} kept in App Library only")
    }

    fun toggleDock(app: AppEntry) {
        val current = dockApps.map { it.key }.toMutableList()
        if (current.contains(app.key)) {
            current.remove(app.key)
            updatePrefs { it.copy(dock = current) }
            selectedApp = null
            showNotice("${labelFor(app)} removed from dock")
        } else {
            if (current.size >= 4) current.removeAt(0)
            current.add(app.key)
            updatePrefs { it.copy(dock = current) }
            selectedApp = null
            showNotice("${labelFor(app)} pinned to dock")
        }
    }

    fun restoreAllToHome() {
        updatePrefs { it.copy(offHome = emptySet()) }
        showNotice("All apps are back on Home")
    }

    fun resetDock() {
        updatePrefs { it.copy(dock = emptyList()) }
        showNotice("Dock reset to suggested apps")
    }

    fun clearCustomizations() {
        updatePrefs { it.copy(labels = emptyMap(), icons = emptyMap()) }
        showNotice("Names and icons reset")
    }

    // ---------- Rename + custom icon ----------
    fun openCustomize(app: AppEntry) {
        selectedApp = null
        pendingIconUri = null
        pendingIconBitmap = null
        customizeApp = app
    }

    fun cancelCustomize() {
        customizeApp = null
        pendingIconUri = null
        pendingIconBitmap = null
    }

    fun onPickedIcon(uri: String) {
        pendingIconUri = uri
        viewModelScope.launch {
            pendingIconBitmap = withContext(Dispatchers.IO) { repo.loadUriBitmap(uri, 256) }
            if (pendingIconBitmap == null) showNotice("Couldn't read that image. Try another one.")
        }
    }

    fun clearPendingIcon() {
        pendingIconUri = ""
        pendingIconBitmap = null
    }

    fun saveCustomization(app: AppEntry, rawLabel: String) {
        val trimmed = rawLabel.trim().take(28)
        val labelValue = if (trimmed.isBlank() || trimmed == app.label) null else trimmed
        val iconChange = pendingIconUri
        updatePrefs { p ->
            val labels = p.labels.toMutableMap()
            if (labelValue == null) labels.remove(app.key) else labels[app.key] = labelValue
            val icons = p.icons.toMutableMap()
            when {
                iconChange == null -> Unit
                iconChange.isBlank() -> icons.remove(app.key)
                else -> icons[app.key] = iconChange
            }
            p.copy(labels = labels, icons = icons)
        }
        val name = labelValue ?: app.label
        customizeApp = null
        pendingIconUri = null
        pendingIconBitmap = null
        showNotice("$name updated")
    }

    // ---------- System controls (Zen Center) ----------
    fun refreshSystemState() {
        systemTick += 1
        val ctx = getApplication<Application>()
        isDefaultLauncher = DeviceControls.isDefaultLauncher(ctx)
        refreshZenState()
        val w = weather
        if (prefs.weatherEnabled && DeviceControls.hasLocationPermission(ctx) &&
            (w !is WeatherState.Ready || System.currentTimeMillis() - w.updatedAt > 45 * 60_000L)
        ) {
            refreshWeather(silent = w is WeatherState.Ready)
        } else if (!prefs.weatherEnabled) {
            weather = WeatherState.Disabled
        } else if (prefs.weatherEnabled && !DeviceControls.hasLocationPermission(ctx) && w is WeatherState.Loading) {
            weather = WeatherState.NeedsPermission
        }
    }

    private fun refreshZenState() {
        val ctx = getApplication<Application>()
        isSilent = DeviceControls.isSilent(ctx)
        brightness = DeviceControls.systemBrightness(ctx)
        val (cur, max) = DeviceControls.mediaVolume(ctx)
        mediaVolume = cur
        maxMediaVolume = max
    }

    fun toggleSilent() {
        val ctx = getApplication<Application>()
        when (DeviceControls.toggleSilent(ctx)) {
            SilentResult.CHANGED -> {
                isSilent = DeviceControls.isSilent(ctx)
                showNotice(if (isSilent) "Silent mode on" else "Ring mode on")
            }
            SilentResult.NEEDS_ACCESS -> {
                showNotice("Allow Do Not Disturb access to flip Ring / Silent")
                DeviceControls.openSilentAccess(ctx)
            }
            SilentResult.FAILED -> showNotice("Couldn't change the ringer mode")
        }
    }

    fun toggleTorch() {
        val next = !torchOn
        if (DeviceControls.setTorch(getApplication(), next)) {
            torchOn = next
            showNotice(if (next) "Flashlight on" else "Flashlight off")
        } else {
            showNotice("Flashlight isn't available right now")
        }
    }

    fun onTorchCleared() {
        if (torchOn) DeviceControls.setTorch(getApplication(), false)
        torchOn = false
    }

    fun onMediaVolumeChange(fraction: Float) {
        val next = (fraction.coerceIn(0f, 1f) * maxMediaVolume).roundToInt()
        mediaVolume = next
        DeviceControls.setMediaVolume(getApplication(), next)
    }

    fun mediaVolumeFraction(): Float = if (maxMediaVolume <= 0) 0f else mediaVolume.toFloat() / maxMediaVolume

    fun onBrightnessChanging(value: Float) {
        brightness = value.coerceIn(0.04f, 1f)
    }

    fun onBrightnessChangeFinished() {
        val ctx = getApplication<Application>()
        if (DeviceControls.writeSystemBrightness(ctx, brightness)) {
            showNotice("Brightness saved")
        } else {
            showNotice("Preview only · Allow system settings for brightness to stick")
        }
    }

    fun canWriteSettings(): Boolean = DeviceControls.canWriteSettings(getApplication())
    fun openWriteSettings() = DeviceControls.openWriteSettings(getApplication())

    // ---------- Weather ----------
    fun setWeatherEnabled(enabled: Boolean) {
        updatePrefs { it.copy(weatherEnabled = enabled) }
        val ctx = getApplication<Application>()
        if (!enabled) {
            weather = WeatherState.Disabled
            return
        }
        val cached = WeatherRepository.decode(weatherSp.getString("cache", null))
        weather = cached ?: if (DeviceControls.hasLocationPermission(ctx)) WeatherState.Loading else WeatherState.NeedsPermission
        if (DeviceControls.hasLocationPermission(ctx)) refreshWeather(silent = cached != null)
    }

    fun onLocationPermissionResult(granted: Boolean) {
        val ctx = getApplication<Application>()
        if (!prefs.weatherEnabled) return
        if (granted) {
            refreshWeather(silent = weather is WeatherState.Ready)
        } else {
            weather = WeatherState.NeedsPermission
            showNotice("Location permission is needed for local weather")
        }
    }

    fun refreshWeather(silent: Boolean = false) {
        val ctx = getApplication<Application>()
        if (!prefs.weatherEnabled) {
            weather = WeatherState.Disabled
            return
        }
        if (!DeviceControls.hasLocationPermission(ctx)) {
            weather = WeatherState.NeedsPermission
            return
        }
        if (weatherJob?.isActive == true) return
        weatherJob = viewModelScope.launch {
            val previous = weather
            if (!silent || previous !is WeatherState.Ready) weather = WeatherState.Loading
            val location = withContext(Dispatchers.IO) { DeviceControls.bestLastLocation(ctx) }
            if (location == null) {
                if (previous !is WeatherState.Ready) {
                    weather = WeatherState.Error("Location is off. Turn it on and tap to retry.")
                }
                return@launch
            }
            val result = WeatherRepository.fetch(ctx, location.latitude, location.longitude, null)
            if (!prefs.weatherEnabled) {
                weather = WeatherState.Disabled
                return@launch
            }
            if (result is WeatherState.Error && previous is WeatherState.Ready) return@launch
            weather = result
            if (result is WeatherState.Ready) {
                weatherSp.edit().putString("cache", WeatherRepository.encode(result)).apply()
            }
        }
    }

    // ---------- Onboarding / notices ----------
    fun maybeShowOnboarding() {
        if (!prefs.onboardingSeen) showOnboarding = true
    }

    fun dismissOnboarding() {
        showOnboarding = false
        if (!prefs.onboardingSeen) updatePrefs { it.copy(onboardingSeen = true) }
    }

    fun showNotice(text: String) {
        noticeSeq += 1
        val current = noticeSeq
        notice = Notice(current, text)
        noticeJob?.cancel()
        noticeJob = viewModelScope.launch {
            delay(2600)
            if (notice?.id == current) notice = null
        }
    }

    fun dismissNotice() {
        notice = null
    }

    // ---------- Packages ----------
    private fun reloadAppsDebounced() {
        reloadJob?.cancel()
        reloadJob = viewModelScope.launch {
            delay(350)
            loadAppsInternal()
        }
    }

    private fun loadApps() {
        reloadJob?.cancel()
        reloadJob = viewModelScope.launch { loadAppsInternal() }
    }

    private suspend fun loadAppsInternal() {
        val loaded = withContext(Dispatchers.IO) { repo.loadApps() }
        rawApps = loaded
        appsLoading = false
    }

    fun onResume() {
        refreshSystemState()
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { getApplication<Application>().unregisterReceiver(packageReceiver) }
        noticeJob?.cancel()
        reloadJob?.cancel()
        weatherJob?.cancel()
        if (torchOn) DeviceControls.setTorch(getApplication(), false)
    }

    companion object {
        private val PREFERRED_DOCK = listOf(
            "com.android.dialer", "com.google.android.dialer", "com.samsung.android.dialer",
            "com.android.mms", "com.google.android.apps.messaging", "com.samsung.android.messaging",
            "com.android.messaging", "com.android.chrome", "com.google.android.apps.photos",
            "com.android.camera2", "com.google.android.apps.camera", "com.samsung.android.camera",
            "com.google.android.apps.maps", "com.android.deskclock", "com.spotify.music",
            "com.whatsapp", "org.telegram.messenger", "com.instagram.android",
        )
    }
}

enum class VolumeSlot(val title: String) {
    UP_SHORT("Volume Up · press"),
    UP_LONG("Volume Up · long-press"),
    DOWN_SHORT("Volume Down · press"),
    DOWN_LONG("Volume Down · long-press"),
}
