package com.screenstar.app.data

object AppConfig {
    const val HOST = "http://305bo.xgek.codes"
    const val USERNAME = "99483920294"
    const val PASSWORD = "9439488449"

    const val MAX_CHANNELS = 700
    const val MAX_VOD_ITEMS = 700
    const val VOD_CACHE_MAX_PER_TYPE = 500
    const val VOD_CACHE_TTL_MS = 30L * 60L * 1000L
    const val SERIES_INFO_TTL_MS = 12L * 60L * 60L * 1000L

    const val LOGO_URL = "https://i.ibb.co/pBcfbJNp/Picsart-26-12-12-13-31-07-238.webp"
    const val SCHEDULE_API = "https://site.api.espn.com/apis/site/v2/sports/soccer/all/scoreboard"
    const val NEWS_API = "https://site.api.espn.com/apis/site/v2/sports/soccer/all/news?limit=30"
    const val DEFAULT_TEAM_LOGO = "https://a.espncdn.com/i/teamlogos/soccer/500/default-team-logo-500.png"

    const val TELEGRAM_URL = "https://t.me/azcajfaj"
    const val YOUTUBE_URL = "https://youtube.com/@screen.star123?si=0VzNlElGEvNDe2mY"
    const val SUPPORT_EMAIL = "mailto:zjffjxvh8885@gmail.com"
    const val EXTERNAL_PLAYER_PACKAGE = "com.xpola.player"

    fun xtreamApiBase(): String =
        "$HOST/player_api.php?username=$USERNAME&password=$PASSWORD"

    fun liveStreamUrl(streamId: String): String =
        "$HOST/live/$USERNAME/$PASSWORD/$streamId.m3u8"

    fun movieStreamUrl(streamId: String, ext: String): String =
        "$HOST/movie/$USERNAME/$PASSWORD/$streamId.${ext.ifBlank { "mp4" }}"

    fun seriesStreamUrl(episodeId: String, ext: String): String =
        "$HOST/series/$USERNAME/$PASSWORD/$episodeId.${ext.ifBlank { "mp4" }}"
}
