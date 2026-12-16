package com.screenstar.app.data

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.screenstar.app.data.model.EpisodeItem
import com.screenstar.app.data.model.LiveCategory
import com.screenstar.app.data.model.LiveChannel
import com.screenstar.app.data.model.MatchUiItem
import com.screenstar.app.data.model.NewsUiItem
import com.screenstar.app.data.model.SeriesInfoCacheEntry
import com.screenstar.app.data.model.SeriesInfoResponse
import com.screenstar.app.data.model.SeriesRaw
import com.screenstar.app.data.model.VodItem
import com.screenstar.app.data.model.VodStreamRaw
import com.screenstar.app.util.Localization
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

class StreamRepository(
    private val client: OkHttpClient,
    private val prefs: PreferencesManager
) {
    private val gson = Gson()
    private val seriesInfoCache: MutableMap<String, SeriesInfoCacheEntry> =
        ConcurrentHashMap(prefs.readSeriesInfoCache())

    private suspend fun getString(url: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            response.body?.string() ?: ""
        }
    }

    suspend fun fetchLiveCategoriesAndStreams(): Pair<List<LiveCategory>, List<LiveChannel>> = coroutineScope {
        val base = AppConfig.xtreamApiBase()
        val catsDeferred = async {
            val json = getString("$base&action=get_live_categories")
            val type = object : TypeToken<List<LiveCategory>>() {}.type
            gson.fromJson<List<LiveCategory>>(json, type) ?: emptyList()
        }
        val chDeferred = async {
            val json = getString("$base&action=get_live_streams")
            val type = object : TypeToken<List<LiveChannel>>() {}.type
            (gson.fromJson<List<LiveChannel>>(json, type) ?: emptyList()).take(AppConfig.MAX_CHANNELS)
        }
        catsDeferred.await() to chDeferred.await()
    }

    suspend fun fetchCategoryStreams(categoryId: String): List<LiveChannel> {
        val encoded = URLEncoder.encode(categoryId, "UTF-8")
        val json = getString("${AppConfig.xtreamApiBase()}&action=get_live_streams&category_id=$encoded")
        val type = object : TypeToken<List<LiveChannel>>() {}.type
        return gson.fromJson<List<LiveChannel>>(json, type) ?: emptyList()
    }

    suspend fun fetchVodData(forceRefresh: Boolean = false): Pair<List<VodItem>, List<VodItem>> = coroutineScope {
        if (!forceRefresh) {
            prefs.readVodCache()?.let { cached ->
                if (cached.movies.isNotEmpty() || cached.series.isNotEmpty()) {
                    return@coroutineScope cached.movies to cached.series
                }
            }
        }

        val base = AppConfig.xtreamApiBase()
        val moviesDeferred = async {
            runCatching {
                val json = getString("$base&action=get_vod_streams")
                val type = object : TypeToken<List<VodStreamRaw>>() {}.type
                val raw = gson.fromJson<List<VodStreamRaw>>(json, type) ?: emptyList()
                raw.map {
                    VodItem(
                        type = "movie",
                        id = it.streamId,
                        title = it.name?.ifBlank { "---" } ?: "---",
                        poster = it.streamIcon ?: "",
                        rating = it.rating ?: "",
                        ext = it.containerExtension?.ifBlank { "mp4" } ?: "mp4"
                    )
                }
            }.getOrDefault(emptyList())
        }

        val seriesDeferred = async {
            runCatching {
                val json = getString("$base&action=get_series")
                val type = object : TypeToken<List<SeriesRaw>>() {}.type
                val raw = gson.fromJson<List<SeriesRaw>>(json, type) ?: emptyList()
                raw.map {
                    VodItem(
                        type = "series",
                        id = it.seriesId,
                        title = it.name?.ifBlank { "---" } ?: "---",
                        poster = it.cover ?: "",
                        rating = it.rating ?: ""
                    )
                }
            }.getOrDefault(emptyList())
        }

        val movies = moviesDeferred.await()
        val series = seriesDeferred.await()
        if (movies.isNotEmpty() || series.isNotEmpty()) {
            prefs.writeVodCache(movies, series)
        }
        movies to series
    }

    fun getCachedSeriesEpisodes(seriesId: String): Map<String, List<EpisodeItem>>? {
        val entry = seriesInfoCache[seriesId] ?: return null
        return if (System.currentTimeMillis() - entry.t < AppConfig.SERIES_INFO_TTL_MS && entry.episodes.isNotEmpty()) {
            entry.episodes
        } else null
    }

    suspend fun fetchSeriesInfo(seriesId: String): Map<String, List<EpisodeItem>> {
        getCachedSeriesEpisodes(seriesId)?.let { return it }
        val encodedId = URLEncoder.encode(seriesId, "UTF-8")
        val json = getString("${AppConfig.xtreamApiBase()}&action=get_series_info&series_id=$encodedId")
        val parsed = gson.fromJson(json, SeriesInfoResponse::class.java)
        val episodes = parsed?.episodes ?: emptyMap()
        seriesInfoCache[seriesId] = SeriesInfoCacheEntry(System.currentTimeMillis(), episodes)
        prefs.saveSeriesInfoCache(seriesInfoCache)
        return episodes
    }

    suspend fun preloadTopSeries(seriesList: List<VodItem>) = coroutineScope {
        val semaphore = Semaphore(5)
        seriesList.take(60)
            .filter { getCachedSeriesEpisodes(it.id) == null }
            .map { item ->
                async {
                    semaphore.withPermit {
                        runCatching { fetchSeriesInfo(item.id) }
                    }
                }
            }.awaitAll()
    }

    suspend fun fetchScheduleMatches(): List<MatchUiItem> {
        val json = getString(AppConfig.SCHEDULE_API)
        val root = JsonParser.parseString(json).asJsonObject
        val events = root.getAsJsonArray("events") ?: return emptyList()
        val result = mutableListOf<MatchUiItem>()

        for (evEl in events) {
            val ev = evEl.asJsonObject
            val comps = ev.getAsJsonArray("competitions") ?: continue
            if (comps.size() == 0) continue
            val comp = comps[0].asJsonObject
            val competitors = comp.getAsJsonArray("competitors") ?: continue
            if (competitors.size() < 2) continue

            val homeObj = competitors.firstOrNull {
                it.asJsonObject.get("homeAway")?.asString == "home"
            }?.asJsonObject ?: competitors[0].asJsonObject
            val awayObj = competitors.firstOrNull {
                it.asJsonObject.get("homeAway")?.asString == "away"
            }?.asJsonObject ?: competitors[1].asJsonObject

            val homeTeam = homeObj.getAsJsonObject("team")
            val awayTeam = awayObj.getAsJsonObject("team")
            val homeRawName = homeTeam?.get("displayName")?.asString
                ?: homeTeam?.get("shortDisplayName")?.asString
            val awayRawName = awayTeam?.get("displayName")?.asString
                ?: awayTeam?.get("shortDisplayName")?.asString

            val statusState = ev.getAsJsonObject("status")
                ?.getAsJsonObject("type")
                ?.get("state")?.asString ?: "pre"

            result.add(
                MatchUiItem(
                    statusState = statusState,
                    homeName = Localization.getArabicTeamName(homeRawName),
                    awayName = Localization.getArabicTeamName(awayRawName),
                    homeLogo = homeTeam?.get("logo")?.asString ?: AppConfig.DEFAULT_TEAM_LOGO,
                    awayLogo = awayTeam?.get("logo")?.asString ?: AppConfig.DEFAULT_TEAM_LOGO,
                    homeScore = homeObj.get("score")?.asString ?: "-",
                    awayScore = awayObj.get("score")?.asString ?: "-",
                    homeWinner = homeObj.get("winner")?.asBoolean == true,
                    awayWinner = awayObj.get("winner")?.asBoolean == true,
                    dateIso = ev.get("date")?.asString ?: ""
                )
            )
        }
        return result
    }

    suspend fun fetchNews(): List<NewsUiItem> = coroutineScope {
        val json = getString(AppConfig.NEWS_API)
        val root = JsonParser.parseString(json).asJsonObject
        val articles = root.getAsJsonArray("articles") ?: return@coroutineScope emptyList()

        articles.map { articleEl ->
            async {
                val obj = articleEl.asJsonObject
                val headline = obj.get("headline")?.asString ?: "No Title"
                val description = obj.get("description")?.asString ?: ""
                val images = obj.getAsJsonArray("images")
                val imageUrl = if (images != null && images.size() > 0) {
                    images[0].asJsonObject.get("url")?.asString ?: ""
                } else ""
                val published = obj.get("published")?.asString ?: ""

                val translatedTitleDeferred = async { translateToArabic(headline) }
                val translatedDescDeferred = async {
                    if (description.isNotBlank()) translateToArabic(description) else ""
                }

                NewsUiItem(
                    title = translatedTitleDeferred.await(),
                    description = translatedDescDeferred.await(),
                    imageUrl = imageUrl,
                    publishedIso = published
                )
            }
        }.awaitAll()
    }

    private suspend fun translateToArabic(text: String): String {
        if (text.isBlank()) return ""
        return runCatching {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=ar&dt=t&q=$encoded"
            val json = getString(url)
            val arr = JsonParser.parseString(json).asJsonArray
            val chunks: JsonArray = arr[0].asJsonArray
            val sb = StringBuilder()
            for (chunk in chunks) {
                sb.append(chunk.asJsonArray[0].asString)
            }
            sb.toString().ifBlank { text }
        }.getOrDefault(text)
    }
}
