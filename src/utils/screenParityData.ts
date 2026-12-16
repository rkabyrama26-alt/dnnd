export type PreviewScreenId =
  | 'main'
  | 'channels'
  | 'schedule'
  | 'news'
  | 'vod'
  | 'episodes'
  | 'vod-player'
  | 'settings';

export type ThemeId = 'default' | 'green' | 'gold';
export type LangId = 'ar' | 'en' | 'fa' | 'ku';

export interface ThemeSpec {
  id: ThemeId;
  accent1: string;
  accent2: string;
  glowRgba: string;
  tileBg: string;
}

export const THEME_SPECS: Record<ThemeId, ThemeSpec> = {
  default: {
    id: 'default',
    accent1: '#ff3b3b',
    accent2: '#ff9a3d',
    glowRgba: 'rgba(255, 59, 59, 0.22)',
    tileBg: 'linear-gradient(155deg, rgba(255, 65, 50, 0.14) 0%, rgba(16, 16, 22, 0.92) 70%)',
  },
  green: {
    id: 'green',
    accent1: '#00c853',
    accent2: '#69f0ae',
    glowRgba: 'rgba(0, 200, 83, 0.22)',
    tileBg: 'linear-gradient(155deg, rgba(0, 200, 83, 0.14) 0%, rgba(16, 16, 22, 0.92) 70%)',
  },
  gold: {
    id: 'gold',
    accent1: '#ffd700',
    accent2: '#ffb300',
    glowRgba: 'rgba(255, 215, 0, 0.22)',
    tileBg: 'linear-gradient(155deg, rgba(255, 215, 0, 0.14) 0%, rgba(16, 16, 22, 0.92) 70%)',
  },
};

export interface ScreenMapping {
  id: PreviewScreenId;
  titleAr: string;
  titleEn: string;
  summaryAr: string;
  kotlinFiles: string[];
  xmlFiles: string[];
  preservedDetails: string[];
}

export const SCREEN_MAPPINGS: Record<PreviewScreenId, ScreenMapping> = {
  main: {
    id: 'main',
    titleAr: 'القائمة الرئيسية',
    titleEn: 'Main Bento Menu',
    summaryAr:
      'شبكة بينتو مطابقة بنسب 1.05fr / 1.55fr مع خلفية التوهج الشعاعي GlowBackgroundView وأيقونات المتجهات SVG الدقيقة.',
    kotlinFiles: [
      'app/src/main/java/com/screenstar/app/ui/MainActivity.kt',
      'app/src/main/java/com/screenstar/app/ui/view/GlowBackgroundView.kt',
      'app/src/main/java/com/screenstar/app/util/ThemeManager.kt',
    ],
    xmlFiles: [
      'app/src/main/res/layout/activity_main.xml',
      'app/src/main/res/drawable/bg_mm_card.xml',
      'app/src/main/res/drawable/ic_menu_channels.xml',
    ],
    preservedDetails: [
      'خلفية #050507 مع خطوط الشبكة العمودية والتوهج العلوي المتغير مع الثيم',
      'شعار التطبيق الرسمي بالأبعاد والحواف الدائرية والظل',
      'ترتيب البطاقات الخمس الثابت LTR مع تعريب النصوص والأيقونات التدرجية',
    ],
  },
  channels: {
    id: 'channels',
    titleAr: 'القنوات المباشرة ومشغل Media3',
    titleEn: 'Live Channels & Media3 ExoPlayer',
    summaryAr:
      'مشغل AndroidX Media3 ExoPlayer بنسبة 16:9 بالاعلى مع قائمة القنوات والبحث والشريط الجانبي للتصنيفات والمفضلة.',
    kotlinFiles: [
      'app/src/main/java/com/screenstar/app/player/StreamPlayerManager.kt',
      'app/src/main/java/com/screenstar/app/player/PlayerOverlayController.kt',
      'app/src/main/java/com/screenstar/app/ui/adapter/Adapters.kt',
    ],
    xmlFiles: [
      'app/src/main/res/layout/view_channels.xml',
      'app/src/main/res/layout/view_native_player.xml',
      'app/src/main/res/layout/item_channel.xml',
    ],
    preservedDetails: [
      'دعم HLS وOkHttp واختيار الجودة التلقائي أو اليدوي عبر DefaultTrackSelector',
      'إخفاء أزرار التقديم والترجيع في البث المباشر وإظهار شارة LIVE ونقطة البث',
      'حفظ المفضلة محلياً في SharedPreferences + ترجمة 42 كلمة مفتاحية للقنوات',
    ],
  },
  schedule: {
    id: 'schedule',
    titleAr: 'جدول المباريات',
    titleEn: 'Match Schedule',
    summaryAr:
      'جلب مباشر من ESPN Scoreboard API مع ترجمة أسماء الأندية والبطولات وعرض الحالة والنتيجة أو وقت الانطلاق.',
    kotlinFiles: [
      'app/src/main/java/com/screenstar/app/data/StreamRepository.kt',
      'app/src/main/java/com/screenstar/app/util/Localization.kt',
      'app/src/main/java/com/screenstar/app/ui/adapter/Adapters.kt',
    ],
    xmlFiles: [
      'app/src/main/res/layout/view_schedule.xml',
      'app/src/main/res/layout/item_match.xml',
    ],
    preservedDetails: [
      'نفس رابط ESPN Scoreboard ورابط الشعار الافتراضي للأندية',
      'ترجمة 47 نادياً شهيراً مع إمكانية إضافة ترجمات مستقبلية بسهولة',
      'تلوين النتيجة الفائزة بلون الثيم وعرض شارات مباشر / قريباً / انتهت',
    ],
  },
  news: {
    id: 'news',
    titleAr: 'الأخبار الرياضية',
    titleEn: 'Sports News',
    summaryAr:
      'جلب 30 خبراً من ESPN News API مع ترجمة العناوين والوصف تلقائياً عبر خدمة GTX عند اختيار العربية أو الفارسية أو الكردية.',
    kotlinFiles: [
      'app/src/main/java/com/screenstar/app/data/StreamRepository.kt',
      'app/src/main/java/com/screenstar/app/ui/adapter/Adapters.kt',
    ],
    xmlFiles: [
      'app/src/main/res/layout/view_news.xml',
      'app/src/main/res/layout/item_news.xml',
    ],
    preservedDetails: [
      'جلب وترجمة العنوان والوصف في خيوط خلفية باستخدام Kotlin Coroutines',
      'إخفاء الصورة تلقائياً في حال فشل التحميل أو عدم توفر صورة',
      'تنسيق التاريخ والوقت ومصدر الخبر بنفس التباين والألوان',
    ],
  },
  vod: {
    id: 'vod',
    titleAr: 'المسلسلات والأفلام (VOD)',
    titleEn: 'Movies & Series Grid',
    summaryAr:
      'شبكة عرض ثلاثية أو رباعية الأعمدة مع التبديل بين المسلسلات والأفلام والبحث الفوري والتخزين المؤقت لمدة ساعة.',
    kotlinFiles: [
      'app/src/main/java/com/screenstar/app/data/StreamRepository.kt',
      'app/src/main/java/com/screenstar/app/data/PreferencesManager.kt',
      'app/src/main/java/com/screenstar/app/ui/MainActivity.kt',
    ],
    xmlFiles: [
      'app/src/main/res/layout/view_vod.xml',
      'app/src/main/res/layout/item_vod.xml',
      'app/src/main/res/drawable/bg_vod_tabs_container.xml',
    ],
    preservedDetails: [
      'حفظ حتى 700 عنصر مع تداخل المسلسلات والأفلام وتصفية البحث الفوري',
      'تحميل مسبق ذكي لحلقات أشهر 20 مسلسلاً في الخلفية',
      'شارة التقييم ★ ونوع العمل بنفس التدرجات اللونية',
    ],
  },
  episodes: {
    id: 'episodes',
    titleAr: 'تفاصيل وحلقات المسلسل',
    titleEn: 'Series Episodes',
    summaryAr:
      'عرض المواسم مرتبة رقمياً مع خط فاصل متدرج وقائمة الحلقات المرقمة مع التشغيل الفوري الداخلي أو الخارجي.',
    kotlinFiles: [
      'app/src/main/java/com/screenstar/app/ui/MainActivity.kt',
      'app/src/main/java/com/screenstar/app/ui/adapter/Adapters.kt',
    ],
    xmlFiles: [
      'app/src/main/res/layout/view_episodes.xml',
      'app/src/main/res/layout/item_season_header.xml',
      'app/src/main/res/layout/item_episode.xml',
    ],
    preservedDetails: [
      'تنظيم الحلقات حسب الموسم مع تخزين مؤقت فوري للعرض السريع',
      'زر إعادة المحاولة عند تعذر الاتصال بالسيرفر',
      'تمرير مباشر إلى المشغل الداخلي Media3 أو مشغل Xpola الخارجي',
    ],
  },
  'vod-player': {
    id: 'vod-player',
    titleAr: 'مشغل الأفلام والحلقات',
    titleEn: 'VOD Media3 Player',
    summaryAr:
      'مشغل Media3 مخصص للفيديو عند الطلب مع شريط التمرير الزمني وأزرار التقديم والترجيع 10 ثوانٍ وملء الشاشة.',
    kotlinFiles: [
      'app/src/main/java/com/screenstar/app/player/StreamPlayerManager.kt',
      'app/src/main/java/com/screenstar/app/player/PlayerOverlayController.kt',
    ],
    xmlFiles: [
      'app/src/main/res/layout/view_vod_player.xml',
      'app/src/main/res/layout/view_native_player.xml',
    ],
    preservedDetails: [
      'التبديل لوضع ملء الشاشة الأفقي SENSOR_LANDSCAPE مع الحفاظ على قيود 16:9 عند العودة',
      'دعم التمدد Fill/Fit وحفظ التفضيل تلقائياً',
      'إخفاء أزرار التحكم تلقائياً بعد 3 ثوانٍ أثناء التشغيل',
    ],
  },
  settings: {
    id: 'settings',
    titleAr: 'الإعدادات والنوافذ المنبثقة',
    titleEn: 'Settings & Native Dialogs',
    summaryAr:
      'جميع خيارات التخصيص الأربعة (الثيم، المشغل، اللغة، الدعم الفني) مع نوافذ حوار Native مطابقة تماماً.',
    kotlinFiles: [
      'app/src/main/java/com/screenstar/app/ui/dialog/SettingsDialogs.kt',
      'app/src/main/java/com/screenstar/app/ui/view/ThemeCircleView.kt',
      'app/src/main/java/com/screenstar/app/player/ExternalPlayerHelper.kt',
    ],
    xmlFiles: [
      'app/src/main/res/layout/view_settings.xml',
      'app/src/main/res/layout/dialog_theme.xml',
      'app/src/main/res/layout/dialog_player_mode.xml',
      'app/src/main/res/layout/dialog_language.xml',
      'app/src/main/res/layout/dialog_support.xml',
    ],
    preservedDetails: [
      'الثيمات الثلاثة: الافتراضي والأخضر والذهبي مع حفظ دائم وتحديث فوري',
      'المشغل الخارجي com.xpola.player مع فك تشفير Double-Base64 والانتقال الآمن',
      'تبديل اللغة (تلقائي، العربية، English، فارسی، کوردی) واتجاه RTL/LTR الفوري',
    ],
  },
};

export const PREVIEW_TEXTS: Record<
  LangId,
  {
    channels: string;
    series: string;
    movies: string;
    schedule: string;
    news: string;
    settings: string;
    search: string;
    favorites: string;
    all: string;
    theme: string;
    player: string;
    language: string;
    technicalSupport: string;
    themeDefault: string;
    themeGreen: string;
    themeGold: string;
    playerInternal: string;
    playerExternal: string;
    autoLang: string;
    season: string;
    quality: string;
    auto: string;
    liveStatus: string;
    upcomingStatus: string;
  }
> = {
  ar: {
    channels: 'القنوات',
    series: 'المسلسلات',
    movies: 'الأفلام',
    schedule: 'الجدول',
    news: 'الأخبار',
    settings: 'الإعدادات',
    search: 'ابحث عن قناة...',
    favorites: 'المفضلة',
    all: 'الكل',
    theme: 'الثيم',
    player: 'المشغل',
    language: 'اللغة',
    technicalSupport: 'الدعم الفني',
    themeDefault: 'الافتراضي',
    themeGreen: 'أخضر',
    themeGold: 'ذهبي',
    playerInternal: 'المشغل الداخلي',
    playerExternal: 'المشغل الخارجي',
    autoLang: 'التلقائي',
    season: 'الموسم',
    quality: 'الجودة',
    auto: 'تلقائي',
    liveStatus: 'مباشر الآن',
    upcomingStatus: 'لم تبدأ',
  },
  en: {
    channels: 'Channels',
    series: 'Series',
    movies: 'Movies',
    schedule: 'Schedule',
    news: 'News',
    settings: 'Settings',
    search: 'Search channels...',
    favorites: 'Favorites',
    all: 'All',
    theme: 'Theme',
    player: 'Player',
    language: 'Language',
    technicalSupport: 'Technical Support',
    themeDefault: 'Default',
    themeGreen: 'Green',
    themeGold: 'Gold',
    playerInternal: 'Internal Player',
    playerExternal: 'External Player',
    autoLang: 'Auto',
    season: 'Season',
    quality: 'Quality',
    auto: 'Auto',
    liveStatus: 'LIVE',
    upcomingStatus: 'Upcoming',
  },
  fa: {
    channels: 'کانال‌ها',
    series: 'سریال‌ها',
    movies: 'فیلم‌ها',
    schedule: 'جدول مسابقات',
    news: 'اخبار',
    settings: 'تنظیمات',
    search: 'جستجوی کانال...',
    favorites: 'علاقه‌مندی‌ها',
    all: 'همه',
    theme: 'پوسته',
    player: 'پخش‌کننده',
    language: 'زبان',
    technicalSupport: 'پشتیبانی فنی',
    themeDefault: 'پیش‌فرض',
    themeGreen: 'سبز',
    themeGold: 'طلایی',
    playerInternal: 'پخش‌کننده داخلی',
    playerExternal: 'پخش‌کننده خارجی',
    autoLang: 'خودکار',
    season: 'فصل',
    quality: 'کیفیت',
    auto: 'خودکار',
    liveStatus: 'پخش زنده',
    upcomingStatus: 'شروع نشده',
  },
  ku: {
    channels: 'کەناڵەکان',
    series: 'زنجیرەکان',
    movies: 'فیلمەکان',
    schedule: 'خشتەی یارییەکان',
    news: 'هەواڵەکان',
    settings: 'ڕێکخستنەکان',
    search: 'گەڕان بۆ کەناڵ...',
    favorites: 'دڵخوازەکان',
    all: 'هەموو',
    theme: 'ڕووکار',
    player: 'لێدەر',
    language: 'زمان',
    technicalSupport: 'پشتگیری تەکنیکی',
    themeDefault: 'بنەڕەتی',
    themeGreen: 'سەوز',
    themeGold: 'زێڕین',
    playerInternal: 'لێدەری ناوخۆیی',
    playerExternal: 'لێدەری دەرەکی',
    autoLang: 'خۆکار',
    season: 'وەرز',
    quality: 'کوالێتی',
    auto: 'خۆکار',
    liveStatus: 'ڕاستەوخۆ',
    upcomingStatus: 'دەستی پێنەکردووە',
  },
};
