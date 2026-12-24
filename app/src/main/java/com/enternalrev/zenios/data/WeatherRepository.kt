package com.enternalrev.zenios.data

import android.content.Context
import android.location.Geocoder
import android.os.Build
import com.enternalrev.zenios.model.WeatherState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/** Minimal Open-Meteo client. No API key, no ads, no tracking. */
object WeatherRepository {
    suspend fun fetch(context: Context, lat: Double, lon: Double, cityHint: String?): WeatherState {
        return withContext(Dispatchers.IO) {
            val url = URL(
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                    "&current=temperature_2m,weather_code,is_day&timezone=auto&forecast_days=1"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 9_000
                readTimeout = 9_000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Zenios-Launcher/1.0 (Android)")
            }
            try {
                if (conn.responseCode !in 200..299) {
                    return@withContext WeatherState.Error("Weather is taking a nap. Tap to retry.")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val current = JSONObject(body).optJSONObject("current") ?: return@withContext WeatherState.Error("Weather data was incomplete")
                val temp = current.optDouble("temperature_2m", Double.NaN)
                if (temp.isNaN()) return@withContext WeatherState.Error("Weather data was incomplete")
                val code = current.optInt("weather_code", 0)
                val isDay = current.optInt("is_day", 1) == 1
                val city = cityHint?.takeIf { it.isNotBlank() } ?: cityName(context, lat, lon) ?: "Your area"
                WeatherState.Ready(
                    tempC = Math.round(temp).toInt(),
                    code = code,
                    isDay = isDay,
                    city = city,
                    updatedAt = System.currentTimeMillis(),
                )
            } catch (e: Exception) {
                WeatherState.Error("Couldn't reach the weather. Tap to retry.")
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun cityName(context: Context, lat: Double, lon: Double): String? {
        if (!Geocoder.isPresent()) return null
        return runCatching {
            @Suppress("DEPRECATION")
            val list = Geocoder(context, Locale.getDefault()).getFromLocation(lat, lon, 1)
            list?.firstOrNull()?.let { it.locality ?: it.subAdminArea ?: it.adminArea ?: it.countryName }
        }.getOrNull()
    }

    fun encode(w: WeatherState.Ready): String = JSONObject().apply {
        put("tempC", w.tempC)
        put("code", w.code)
        put("isDay", w.isDay)
        put("city", w.city)
        put("updatedAt", w.updatedAt)
    }.toString()

    fun decode(raw: String?): WeatherState.Ready? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val o = JSONObject(raw)
            WeatherState.Ready(
                tempC = o.getInt("tempC"),
                code = o.getInt("code"),
                isDay = o.getBoolean("isDay"),
                city = o.getString("city"),
                updatedAt = o.getLong("updatedAt"),
            )
        }.getOrNull()
    }
}
