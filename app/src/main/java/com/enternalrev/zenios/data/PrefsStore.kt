package com.enternalrev.zenios.data

import android.content.Context
import com.enternalrev.zenios.model.PrefsState
import org.json.JSONObject

/** Small, dependency-free preference store. No telemetry, no network sync. */
class PrefsStore(context: Context) {
    private val sp = context.getSharedPreferences("zenios_prefs", Context.MODE_PRIVATE)

    fun load(): PrefsState {
        val d = PrefsState()
        return PrefsState(
            theme = sp.getString("theme", d.theme) ?: d.theme,
            accent = sp.getString("accent", d.accent) ?: d.accent,
            wallpaper = sp.getString("wallpaper", d.wallpaper) ?: d.wallpaper,
            customWallpaper = sp.getString("custom_wallpaper", null),
            iconShape = sp.getString("icon_shape", d.iconShape) ?: d.iconShape,
            iconScale = sp.getFloat("icon_scale", d.iconScale).coerceIn(0.85f, 1.15f),
            gridColumns = sp.getInt("grid_columns", d.gridColumns).let { if (it == 5) 5 else 4 },
            showLabels = sp.getBoolean("show_labels", d.showLabels),
            weatherEnabled = sp.getBoolean("weather_enabled", d.weatherEnabled),
            volumeShortcuts = sp.getBoolean("volume_shortcuts", d.volumeShortcuts),
            volumeUpShort = sp.getString("vol_up_short", d.volumeUpShort) ?: d.volumeUpShort,
            volumeUpLong = sp.getString("vol_up_long", d.volumeUpLong) ?: d.volumeUpLong,
            volumeDownShort = sp.getString("vol_down_short", d.volumeDownShort) ?: d.volumeDownShort,
            volumeDownLong = sp.getString("vol_down_long", d.volumeDownLong) ?: d.volumeDownLong,
            hidden = sp.getStringSet("hidden", emptySet())?.toSet() ?: emptySet(),
            offHome = sp.getStringSet("off_home", emptySet())?.toSet() ?: emptySet(),
            dock = sp.getString("dock", "")?.split("|")?.filter { it.isNotBlank() } ?: emptyList(),
            labels = readMap(sp.getString("labels", null)),
            icons = readMap(sp.getString("icons", null)),
            onboardingSeen = sp.getBoolean("onboarding_seen", false),
        )
    }

    fun save(p: PrefsState) {
        sp.edit()
            .putString("theme", p.theme)
            .putString("accent", p.accent)
            .putString("wallpaper", p.wallpaper)
            .putString("custom_wallpaper", p.customWallpaper)
            .putString("icon_shape", p.iconShape)
            .putFloat("icon_scale", p.iconScale)
            .putInt("grid_columns", p.gridColumns)
            .putBoolean("show_labels", p.showLabels)
            .putBoolean("weather_enabled", p.weatherEnabled)
            .putBoolean("volume_shortcuts", p.volumeShortcuts)
            .putString("vol_up_short", p.volumeUpShort)
            .putString("vol_up_long", p.volumeUpLong)
            .putString("vol_down_short", p.volumeDownShort)
            .putString("vol_down_long", p.volumeDownLong)
            .putStringSet("hidden", p.hidden)
            .putStringSet("off_home", p.offHome)
            .putString("dock", p.dock.joinToString("|"))
            .putString("labels", writeMap(p.labels))
            .putString("icons", writeMap(p.icons))
            .putBoolean("onboarding_seen", p.onboardingSeen)
            .apply()
    }

    private fun readMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, obj.optString(k, ""))
                }
            }.filterValues { it.isNotBlank() }
        }.getOrDefault(emptyMap())
    }

    private fun writeMap(map: Map<String, String>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }
}
