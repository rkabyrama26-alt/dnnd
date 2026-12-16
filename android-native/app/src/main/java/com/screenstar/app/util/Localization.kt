package com.screenstar.app.util

import java.util.Locale

object Localization {

    private val translations: Map<String, Map<String, String>> = mapOf(
        "ar" to mapOf(
            "channels" to "قنوات", "schedule" to "جدول", "news" to "أخبار", "series" to "مسلسلات",
            "settings" to "إعدادات", "all" to "الكل", "movies" to "أفلام", "favorites" to "المفضلة",
            "loading" to "جاري تحميل...", "loading_channels" to "جاري تحميل...",
            "loading_matches" to "جاري تحميل...", "loading_news" to "جاري تحميل...",
            "loading_vod" to "جاري تحميل...", "loading_episodes" to "جاري تحميل...",
            "no_content" to "لا يوجد محتوى في هذا التصنيف",
            "no_favorites" to "لا توجد قنوات في المفضلة بعد\nاضغط على ♥ بجانب أي قناة لإضافتها",
            "retry" to "🔄 إعادة المحاولة", "error_load" to "تعذّر التحميل",
            "error_retry" to "تحقق من الاتصال بالإنترنت",
            "season" to "الموسم", "episode" to "حلقة", "movie_badge" to "فيلم", "series_badge" to "مسلسل",
            "language" to "اللغة", "technical_support" to "دعم فني",
            "auto_lang" to "تلقائي (لغة الهاتف)", "search" to "بحث...",
            "telegram" to "تليجرام", "youtube" to "يوتيوب", "email" to "البريد الإلكتروني",
            "quality" to "الجودة", "auto" to "تلقائي", "back" to "رجوع",
            "theme" to "الثيم", "theme_default" to "أساسي", "theme_green" to "أخضر", "theme_gold" to "ذهبي",
            "player" to "المشغل", "player_internal" to "مشغل داخلي", "player_external" to "مشغل خارجي",
            "status_pre" to "لم تبدأ", "status_in" to "مباشر", "status_post" to "انتهت",
            "news_source" to "نجم الشاشات"
        ),
        "en" to mapOf(
            "channels" to "Channels", "schedule" to "Schedule", "news" to "News", "series" to "Movies & Series",
            "settings" to "Settings", "all" to "All", "movies" to "Movies", "favorites" to "Favorites",
            "loading" to "Loading...", "loading_channels" to "Loading...",
            "loading_matches" to "Loading...", "loading_news" to "Loading...",
            "loading_vod" to "Loading...", "loading_episodes" to "Loading...",
            "no_content" to "No content in this category",
            "no_favorites" to "No favorites yet\nTap ♥ next to any channel to add it",
            "retry" to "🔄 Retry", "error_load" to "Failed to load",
            "error_retry" to "Check your internet connection",
            "season" to "Season", "episode" to "Episode", "movie_badge" to "Movie", "series_badge" to "Series",
            "language" to "Language", "technical_support" to "Technical Support",
            "auto_lang" to "Auto (Device Language)", "search" to "Search...",
            "telegram" to "Telegram", "youtube" to "YouTube", "email" to "Email",
            "quality" to "Quality", "auto" to "Auto", "back" to "Back",
            "theme" to "Theme", "theme_default" to "Default", "theme_green" to "Green", "theme_gold" to "Gold",
            "player" to "Player", "player_internal" to "Internal Player", "player_external" to "External Player",
            "status_pre" to "Upcoming", "status_in" to "Live", "status_post" to "Final",
            "news_source" to "Screen Star"
        ),
        "fa" to mapOf(
            "channels" to "کانال‌ها", "schedule" to "برنامه", "news" to "اخبار", "series" to "سریال‌ها",
            "settings" to "تنظیمات", "all" to "همه", "movies" to "فیلم‌ها", "favorites" to "مورد علاقه",
            "loading" to "در حال بارگذاری...", "loading_channels" to "در حال بارگذاری...",
            "loading_matches" to "در حال بارگذاری...", "loading_news" to "در حال بارگذاری...",
            "loading_vod" to "در حال بارگذاری...", "loading_episodes" to "در حال بارگذاری...",
            "no_content" to "محتوایی در این دسته وجود ندارد",
            "no_favorites" to "هنوز مورد علاقه‌ای وجود ندارد\nبرای افزودن روی ♥ کنار هر کانال ضربه بزنید",
            "retry" to "🔄 تلاش مجدد", "error_load" to "بارگیری ناموفق بود",
            "error_retry" to "اتصال اینترنت خود را بررسی کنید",
            "season" to "فصل", "episode" to "قسمت", "movie_badge" to "فیلم", "series_badge" to "سریال",
            "language" to "زبان", "technical_support" to "پشتیبانی فنی",
            "auto_lang" to "خودکار (زبان دستگاه)", "search" to "جستجو...",
            "telegram" to "تلگرام", "youtube" to "یوتیوب", "email" to "ایمیل",
            "quality" to "کیفیت", "auto" to "خودکار", "back" to "بازگشت",
            "theme" to "تم", "theme_default" to "پیش‌فرض", "theme_green" to "سبز", "theme_gold" to "طلایی",
            "player" to "پخش‌کننده", "player_internal" to "پخش‌کننده داخلی", "player_external" to "پخش‌کننده خارجی",
            "status_pre" to "شروع نشده", "status_in" to "زنده", "status_post" to "پایان یافت",
            "news_source" to "ستاره صفحه"
        ),
        "ku" to mapOf(
            "channels" to "کەناڵەکان", "schedule" to "خشتە", "news" to "هەواڵ", "series" to "زنجیرەکان",
            "settings" to "ڕێکخستن", "all" to "هەموو", "movies" to "فیلمەکان", "favorites" to "دڵخوازەکان",
            "loading" to "بارکردن...", "loading_channels" to "بارکردن...",
            "loading_matches" to "بارکردن...", "loading_news" to "بارکردن...",
            "loading_vod" to "بارکردن...", "loading_episodes" to "بارکردن...",
            "no_content" to "هیچ ناوەڕۆکێک نییە لەم پۆلێنەدا",
            "no_favorites" to "هێشتا هیچ دڵخوازێک نییە\nکلیک لە ♥ لەتەنیشت هەر کەناڵێک بکە بۆ زیادکردنی",
            "retry" to "🔄 دووبارە هەوڵدانەوە", "error_load" to "بارکردن سەرکەوتوو نەبوو",
            "error_retry" to "پەیوەندی ئینتەرنێتەکەت بپشکنە",
            "season" to "وەرز", "episode" to "ئەڵقە", "movie_badge" to "فیلم", "series_badge" to "زنجیرە",
            "language" to "زمان", "technical_support" to "پشتگیری تەکنیکی",
            "auto_lang" to "خۆکار (زمانی ئامێر)", "search" to "گەڕان...",
            "telegram" to "تێلێگرام", "youtube" to "یوتیوب", "email" to "ئیمەیڵ",
            "quality" to "کوالیتی", "auto" to "خۆکار", "back" to "گەڕانەوە",
            "theme" to "ڕووکار", "theme_default" to "بنەڕەتی", "theme_green" to "سەوز", "theme_gold" to "زەرد",
            "player" to "پەخشەر", "player_internal" to "پەخشەری ناوەکی", "player_external" to "پەخشەری دەرەکی",
            "status_pre" to "دەستپێنەکردووە", "status_in" to "ڕاستەوخۆ", "status_post" to "کۆتاییهات",
            "news_source" to "ئەستێرەی شاشە"
        )
    )

    private val channelTranslations: LinkedHashMap<String, String> = linkedMapOf(
        "shasha sports" to "شاشة الرياضية",
        "starzplay sports" to "ستارزبلاي الرياضية",
        "abu dhabi sports" to "أبوظبي الرياضية",
        "shahid sports" to "شاهد الرياضية",
        "dubai sports" to "دبي الرياضية",
        "bein sports" to "بي إن سبورت",
        "bein sport" to "بي إن سبورت",
        "ad sports" to "أبوظبي الرياضية",
        "ad sport" to "أبوظبي الرياضية",
        "documentary" to "وثائقي",
        "starzplay" to "ستارزبلاي",
        "abu dhabi" to "أبوظبي",
        "al kass" to "الكأس",
        "updates" to "تحديثات",
        "channel" to "قناة",
        "shasha" to "شاشة",
        "shahid" to "شاهد",
        "rotana" to "روتانا",
        "sports" to "الرياضية",
        "series" to "مسلسلات",
        "movies" to "أفلام",
        "family" to "عائلي",
        "update" to "تحديث",
        "dubai" to "دبي",
        "sport" to "الرياضية",
        "movie" to "فيلم",
        "music" to "موسيقى",
        "ultra" to "ألترا",
        "bein" to "بي إن",
        "kass" to "الكأس",
        "news" to "أخبار",
        "kids" to "أطفال",
        "live" to "مباشر",
        "hevc" to "HEVC",
        "h265" to "H265",
        "ssc" to "السعودية الرياضية",
        "mbc" to "إم بي سي",
        "low" to "منخفضة",
        "fhd" to "FHD",
        "hd" to "HD",
        "sd" to "SD",
        "4k" to "4K"
    )

    private val channelRegexes: List<Pair<Regex, String>> = channelTranslations.entries
        .sortedByDescending { it.key.length }
        .map { Regex(Regex.escape(it.key), RegexOption.IGNORE_CASE) to it.value }

    private val teamTranslations: Map<String, String> = mapOf(
        "Real Madrid" to "ريال مدريد", "Barcelona" to "برشلونة", "Liverpool" to "ليفربول",
        "Manchester City" to "مانشستر سيتي", "Manchester United" to "مانشستر يونايتد",
        "Arsenal" to "أرسنال", "Chelsea" to "تشيلسي", "Tottenham Hotspur" to "توتنهام هوتسبير",
        "Bayern Munich" to "بايرن ميونخ", "Borussia Dortmund" to "بوروسيا دورتموند",
        "Juventus" to "يوفنتوس", "AC Milan" to "ميلان", "Inter Milan" to "إنتر ميلان",
        "Paris Saint-Germain" to "باريس سان جيرمان", "PSG" to "باريس سان جيرمان",
        "Atletico Madrid" to "أتلتيكو مدريد", "Sevilla" to "إشبيلية", "Real Betis" to "ريال بيتيس",
        "Napoli" to "نابولي", "Roma" to "روما", "Lazio" to "لاتسيو", "FC Porto" to "بورتو",
        "Benfica" to "بنفيكا", "Ajax" to "أياكس", "Fenerbahce" to "فنربخشة", "Galatasaray" to "غلطة سراي",
        "AEK Athens" to "أيك أثينا", "Al Hilal" to "الهلال", "Al Nassr" to "النصر",
        "Al Ittihad" to "الاتحاد", "Al Ahly" to "الأهلي", "Zamalek" to "الزمالك",
        "Leicester City" to "ليستر سيتي", "West Ham United" to "وست هام يونايتد",
        "Newcastle United" to "نيوكاسل يونايتد", "Aston Villa" to "أستون فيلا",
        "Everton" to "إيفرتون", "Bayer Leverkusen" to "باير ليفركوزن", "RB Leipzig" to "لايبزيغ",
        "Atalanta" to "أتالانتا", "Fiorentina" to "فيورنتينا", "Lyon" to "ليون",
        "Marseille" to "مارسيليا", "Monaco" to "موناكو", "Lille" to "ليل", "Sporting CP" to "سبورتينغ لشبونة"
    )

    fun detectLanguage(userSetting: String): String {
        if (userSetting != "auto") return userSetting
        val lang = Locale.getDefault().language.lowercase(Locale.ROOT)
        return when {
            lang.startsWith("ar") -> "ar"
            lang.startsWith("fa") -> "fa"
            lang.startsWith("ku") || lang.startsWith("ckb") -> "ku"
            else -> "en"
        }
    }

    fun isRtl(lang: String): Boolean = lang == "ar" || lang == "fa" || lang == "ku"

    fun t(lang: String, key: String): String {
        return translations[lang]?.get(key) ?: translations["ar"]?.get(key) ?: key
    }

    fun getArabicChannelName(engName: String?): String {
        if (engName.isNullOrBlank()) return "---"
        var out = engName
        for ((regex, replacement) in channelRegexes) {
            out = regex.replace(out, replacement)
        }
        return out
    }

    fun getArabicTeamName(engName: String?): String {
        if (engName.isNullOrBlank()) return "فريق"
        teamTranslations[engName]?.let { return it }
        val lower = engName.lowercase(Locale.ROOT)
        for ((key, value) in teamTranslations) {
            if (lower.contains(key.lowercase(Locale.ROOT))) return value
        }
        return engName
    }
}
