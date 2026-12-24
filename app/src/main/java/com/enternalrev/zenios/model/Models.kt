package com.enternalrev.zenios.model

import androidx.compose.ui.graphics.ImageBitmap

enum class AppCategory(val title: String) {
    Social("Social"),
    Games("Games"),
    Entertainment("Entertainment"),
    Productivity("Productivity"),
    Finance("Finance"),
    Shopping("Shopping"),
    Travel("Travel"),
    Wellness("Wellness"),
    Learning("Learning"),
    Utilities("Utilities"),
    Other("Other"),
}

data class AppEntry(
    val key: String,
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val stamp: Long = 0L,
)

enum class VolumeAction(val id: String, val title: String, val blurb: String) {
    LIBRARY("library", "App Library", "Open the smart app library"),
    ZEN("zen", "Zen Center", "Volume, brightness, silent & torch"),
    SEARCH("search", "Search", "Jump straight to app search"),
    SILENT("silent", "Ring / Silent", "Flip the ringer mode"),
    NONE("none", "Nothing", "Leave the key untouched");

    companion object {
        fun from(id: String?): VolumeAction = entries.firstOrNull { it.id == id } ?: NONE
        val options: List<VolumeAction> = listOf(LIBRARY, ZEN, SEARCH, SILENT, NONE)
    }
}

enum class ZenTheme(val id: String, val title: String) {
    GLASS("glass", "Glass"),
    CLEAR("clear", "Clear"),
    MIDNIGHT("midnight", "Midnight");

    companion object {
        fun from(id: String?): ZenTheme = entries.firstOrNull { it.id == id } ?: GLASS
    }
}

enum class Accent(
    val id: String,
    val title: String,
    val c1: Long,
    val c2: Long,
    val c3: Long,
) {
    ZEN("zen", "Zen", 0xFFFFB454, 0xFFFF7A45, 0xFFFFD98A),
    AURORA("aurora", "Aurora", 0xFF67E8F9, 0xFF8B5CF6, 0xFFC4B5FD),
    SAKURA("sakura", "Sakura", 0xFFFF9EC7, 0xFFC084FC, 0xFFFFD1E3),
    MATCHA("matcha", "Matcha", 0xFF5EEAD4, 0xFF86EFAC, 0xFFD9F99D);

    companion object {
        fun from(id: String?): Accent = entries.firstOrNull { it.id == id } ?: ZEN
    }
}

enum class WallpaperStyle(val id: String, val title: String) {
    AURORA("aurora", "Aurora"),
    EMBER("ember", "Ember"),
    DUSK("dusk", "Dusk"),
    LAGOON("lagoon", "Lagoon"),
    CUSTOM("custom", "Your photo");

    companion object {
        fun from(id: String?): WallpaperStyle = entries.firstOrNull { it.id == id } ?: AURORA
    }
}

enum class LibraryMode { CATEGORIES, ALPHABETICAL }

enum class LauncherScreen { HOME, LIBRARY, SETTINGS }

data class PrefsState(
    val theme: String = ZenTheme.GLASS.id,
    val accent: String = Accent.ZEN.id,
    val wallpaper: String = WallpaperStyle.AURORA.id,
    val customWallpaper: String? = null,
    val iconShape: String = "squircle",
    val iconScale: Float = 1f,
    val gridColumns: Int = 4,
    val showLabels: Boolean = true,
    val weatherEnabled: Boolean = true,
    val volumeShortcuts: Boolean = true,
    val volumeUpShort: String = VolumeAction.LIBRARY.id,
    val volumeUpLong: String = VolumeAction.SEARCH.id,
    val volumeDownShort: String = VolumeAction.ZEN.id,
    val volumeDownLong: String = VolumeAction.SILENT.id,
    val hidden: Set<String> = emptySet(),
    val offHome: Set<String> = emptySet(),
    val dock: List<String> = emptyList(),
    val labels: Map<String, String> = emptyMap(),
    val icons: Map<String, String> = emptyMap(),
    val onboardingSeen: Boolean = false,
)

data class Notice(val id: Long, val text: String)

sealed interface WeatherState {
    data object Disabled : WeatherState
    data object NeedsPermission : WeatherState
    data object Loading : WeatherState
    data class Ready(
        val tempC: Int,
        val code: Int,
        val isDay: Boolean,
        val city: String,
        val updatedAt: Long,
    ) : WeatherState
    data class Error(val message: String) : WeatherState
}

data class WallpaperVisual(
    val style: String,
    val custom: ImageBitmap?,
)
