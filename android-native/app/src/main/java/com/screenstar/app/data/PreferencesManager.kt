package com.screenstar.app.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.screenstar.app.data.model.LiveChannel
import com.screenstar.app.data.model.SeriesInfoCacheEntry
import com.screenstar.app.data.model.VodCacheEnvelope

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("screenstar_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    var langSetting: String
        get() = prefs.getString("app_lang", "auto") ?: "auto"
        set(value) = prefs.edit().putString("app_lang", value).apply()

    var theme: String
        get() = prefs.getString("app_theme", "default") ?: "default"
        set(value) = prefs.edit().putString("app_theme", value).apply()

    var playerMode: String
        get() = prefs.getString("app_player_mode", "internal") ?: "internal"
        set(value) = prefs.edit().putString("app_player_mode", value).apply()

    var chStretch: Boolean
        get() = prefs.getBoolean("ch_stretch", false)
        set(value) = prefs.edit().putBoolean("ch_stretch", value).apply()

    var vodStretch: Boolean
        get() = prefs.getBoolean("vod_stretch", false)
        set(value) = prefs.edit().putBoolean("vod_stretch", value).apply()

    fun getFavorites(): MutableMap<String, LiveChannel> {
        val raw = prefs.getString("channels_favorites_v1", null) ?: return linkedMapOf()
        return try {
            val type = object : TypeToken<LinkedHashMap<String, LiveChannel>>() {}.type
            gson.fromJson(raw, type) ?: linkedMapOf()
        } catch (_: Exception) {
            linkedMapOf()
        }
    }

    fun saveFavorites(map: Map<String, LiveChannel>) {
        prefs.edit().putString("channels_favorites_v1", gson.toJson(map)).apply()
    }

    fun readVodCache(): VodCacheEnvelope? {
        val raw = prefs.getString("vod_cache_v3", null) ?: return null
        return try {
            val env = gson.fromJson(raw, VodCacheEnvelope::class.java)
            if (env == null || System.currentTimeMillis() - env.t > AppConfig.VOD_CACHE_TTL_MS) {
                null
            } else {
                env
            }
        } catch (_: Exception) {
            null
        }
    }

    fun writeVodCache(movies: List<com.screenstar.app.data.model.VodItem>, series: List<com.screenstar.app.data.model.VodItem>) {
        val env = VodCacheEnvelope(
            t = System.currentTimeMillis(),
            movies = movies.take(AppConfig.VOD_CACHE_MAX_PER_TYPE),
            series = series.take(AppConfig.VOD_CACHE_MAX_PER_TYPE)
        )
        prefs.edit().putString("vod_cache_v3", gson.toJson(env)).apply()
    }

    fun clearVodCache() {
        prefs.edit().remove("vod_cache_v3").apply()
    }

    fun readSeriesInfoCache(): MutableMap<String, SeriesInfoCacheEntry> {
        val raw = prefs.getString("series_info_cache_v1", null) ?: return mutableMapOf()
        return try {
            val type = object : TypeToken<MutableMap<String, SeriesInfoCacheEntry>>() {}.type
            gson.fromJson(raw, type) ?: mutableMapOf()
        } catch (_: Exception) {
            mutableMapOf()
        }
    }

    fun saveSeriesInfoCache(cache: Map<String, SeriesInfoCacheEntry>) {
        val trimmed = cache.entries
            .sortedByDescending { it.value.t }
            .take(100)
            .associate { it.key to it.value }
        prefs.edit().putString("series_info_cache_v1", gson.toJson(trimmed)).apply()
    }
}
