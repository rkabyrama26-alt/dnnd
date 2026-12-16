package com.screenstar.app.data.model

import com.google.gson.annotations.SerializedName

data class LiveCategory(
    @SerializedName("category_id") val categoryId: String? = "",
    @SerializedName("category_name") val categoryName: String? = ""
)

data class LiveChannel(
    @SerializedName("stream_id") val streamId: String = "",
    @SerializedName("name") val name: String? = "",
    @SerializedName("stream_icon") val streamIcon: String? = "",
    @SerializedName("category_id") val categoryId: String? = ""
)

data class VodStreamRaw(
    @SerializedName("stream_id") val streamId: String = "",
    @SerializedName("name") val name: String? = "",
    @SerializedName("stream_icon") val streamIcon: String? = "",
    @SerializedName("rating") val rating: String? = "",
    @SerializedName("container_extension") val containerExtension: String? = "mp4"
)

data class SeriesRaw(
    @SerializedName("series_id") val seriesId: String = "",
    @SerializedName("name") val name: String? = "",
    @SerializedName("cover") val cover: String? = "",
    @SerializedName("rating") val rating: String? = ""
)

data class VodItem(
    val type: String, // "movie" or "series"
    val id: String,
    val title: String,
    val poster: String,
    val rating: String,
    val ext: String = "mp4"
)

data class EpisodeItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("episode_num") val episodeNum: String? = "",
    @SerializedName("title") val title: String? = "",
    @SerializedName("container_extension") val containerExtension: String? = "mp4"
)

data class SeriesInfoResponse(
    @SerializedName("episodes") val episodes: Map<String, List<EpisodeItem>>? = null
)

data class VodCacheEnvelope(
    val t: Long,
    val movies: List<VodItem>,
    val series: List<VodItem>
)

data class SeriesInfoCacheEntry(
    val t: Long,
    val episodes: Map<String, List<EpisodeItem>>
)

data class MatchUiItem(
    val statusState: String, // "pre", "in", "post"
    val homeName: String,
    val awayName: String,
    val homeLogo: String,
    val awayLogo: String,
    val homeScore: String,
    val awayScore: String,
    val homeWinner: Boolean,
    val awayWinner: Boolean,
    val dateIso: String
)

data class NewsUiItem(
    val title: String,
    val description: String,
    val imageUrl: String,
    val publishedIso: String
)
