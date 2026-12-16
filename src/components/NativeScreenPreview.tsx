import React, { useState } from 'react';
import {
  ChevronLeft,
  ChevronRight,
  Code2,
  ExternalLink,
  Heart,
  Maximize2,
  Pause,
  Play,
  RotateCcw,
  RotateCw,
  Search,
  Settings2,
  StretchHorizontal,
  Tv,
  Volume2,
  VolumeX,
  X,
} from 'lucide-react';
import {
  LangId,
  PreviewScreenId,
  PREVIEW_TEXTS,
  SCREEN_MAPPINGS,
  ThemeId,
  THEME_SPECS,
} from '../utils/screenParityData';

interface NativeScreenPreviewProps {
  onOpenFile: (path: string) => void;
}

const SAMPLE_CATEGORIES = [
  { id: '__favorites__', label: 'المفضلة', fav: true },
  { id: 'all', label: 'الكل', fav: false },
  { id: 'bein', label: 'beIN SPORTS 4K', fav: false },
  { id: 'ssc', label: 'قنوات SSC الرياضية', fav: false },
  { id: 'arabic', label: 'القنوات العربية', fav: false },
  { id: 'news', label: 'الأخبار', fav: false },
];

const SAMPLE_CHANNELS = [
  { id: '101', name: 'بي إن سبورت 1 HD', cat: 'bein' },
  { id: '102', name: 'بي إن سبورت 2 HD', cat: 'bein' },
  { id: '103', name: 'بي إن سبورت 4K', cat: 'bein' },
  { id: '201', name: 'SSC الرياضية 1', cat: 'ssc' },
  { id: '301', name: 'إم بي سي 1', cat: 'arabic' },
  { id: '302', name: 'الجزيرة الإخبارية', cat: 'news' },
];

const SAMPLE_VOD = [
  { id: 's1', title: 'قيامة عثمان', type: 'series' as const, rating: '8.9' },
  { id: 's2', title: 'المؤسس أورهان', type: 'series' as const, rating: '8.4' },
  { id: 's3', title: 'المدينة البعيدة', type: 'series' as const, rating: '8.6' },
  { id: 'm1', title: 'صلاح الدين الأيوبي', type: 'movie' as const, rating: '8.2' },
  { id: 'm2', title: 'فجر الساحل', type: 'movie' as const, rating: '7.8' },
  { id: 'm3', title: 'الرحلة الأخيرة', type: 'movie' as const, rating: '8.1' },
];

export const NativeScreenPreview: React.FC<NativeScreenPreviewProps> = ({ onOpenFile }) => {
  const [screen, setScreen] = useState<PreviewScreenId>('main');
  const [theme, setTheme] = useState<ThemeId>('default');
  const [lang, setLang] = useState<LangId>('ar');
  const [playerMode, setPlayerMode] = useState<'internal' | 'external'>('internal');

  // Channels & Player interactive preview state
  const [selectedCat, setSelectedCat] = useState('all');
  const [activeChId, setActiveChId] = useState('101');
  const [favIds, setFavIds] = useState<string[]>(['101', '201']);
  const [chQuery, setChQuery] = useState('');
  const [playerPlaying, setPlayerPlaying] = useState(true);
  const [playerMuted, setPlayerMuted] = useState(false);
  const [playerStretched, setPlayerStretched] = useState(false);
  const [showQualityMenu, setShowQualityMenu] = useState(false);
  const [selectedQuality, setSelectedQuality] = useState('Auto');

  // VOD interactive state
  const [vodFilter, setVodFilter] = useState<'series' | 'movie'>('series');
  const [vodQuery, setVodQuery] = useState('');
  const [selectedSeriesTitle, setSelectedSeriesTitle] = useState('قيامة عثمان');

  // Settings modal state inside preview
  const [activeModal, setActiveModal] = useState<
    null | 'theme' | 'player' | 'language' | 'support'
  >(null);

  // Logo load state (show crisp brand crest fallback until remote WebP finishes loading)
  const [logoLoaded, setLogoLoaded] = useState(false);
  const [logoError, setLogoError] = useState(false);

  const t = PREVIEW_TEXTS[lang];
  const palette = THEME_SPECS[theme];
  const isRtl = lang !== 'en';
  const mapping = SCREEN_MAPPINGS[screen];

  const activeChannel =
    SAMPLE_CHANNELS.find((c) => c.id === activeChId) ?? SAMPLE_CHANNELS[0];

  const filteredChannels = SAMPLE_CHANNELS.filter((ch) => {
    if (selectedCat === '__favorites__' && !favIds.includes(ch.id)) return false;
    if (selectedCat !== 'all' && selectedCat !== '__favorites__' && ch.cat !== selectedCat) {
      return false;
    }
    if (chQuery.trim()) {
      return ch.name.toLowerCase().includes(chQuery.trim().toLowerCase());
    }
    return true;
  });

  const filteredVod = SAMPLE_VOD.filter((item) => {
    if (item.type !== vodFilter) return false;
    if (vodQuery.trim()) {
      return item.title.toLowerCase().includes(vodQuery.trim().toLowerCase());
    }
    return true;
  });

  const screenList: { id: PreviewScreenId; label: string }[] = [
    { id: 'main', label: 'الرئيسية' },
    { id: 'channels', label: 'القنوات + Media3' },
    { id: 'schedule', label: 'الجدول' },
    { id: 'news', label: 'الأخبار' },
    { id: 'vod', label: 'المسلسلات والأفلام' },
    { id: 'episodes', label: 'الحلقات' },
    { id: 'vod-player', label: 'مشغل VOD' },
    { id: 'settings', label: 'الإعدادات' },
  ];

  return (
    <section
      id="preview-section"
      className="mx-auto max-w-[1440px] px-4 py-8 sm:px-6 lg:px-8"
    >
      {/* Interactive Screen & Theme Switcher Bar */}
      <div className="mb-6 flex flex-wrap items-center justify-between gap-3 border-b border-white/10 pb-4">
        <div className="flex max-w-full items-center gap-1 overflow-x-auto rounded-xl bg-white/[0.04] p-1">
          {screenList.map((s) => (
            <button
              key={s.id}
              type="button"
              onClick={() => {
                setScreen(s.id);
                setActiveModal(null);
              }}
              className={`whitespace-nowrap shrink-0 rounded-lg px-3 py-2 text-xs font-bold transition-colors ${
                screen === s.id
                  ? 'bg-white/15 text-white'
                  : 'text-zinc-400 hover:text-white'
              }`}
            >
              {s.label}
            </button>
          ))}
        </div>

        <div className="flex flex-wrap items-center gap-3">
          {/* Theme selector */}
          <div className="flex items-center gap-1.5 rounded-xl bg-white/[0.04] p-1">
            {(['default', 'green', 'gold'] as ThemeId[]).map((th) => {
              const spec = THEME_SPECS[th];
              const label =
                th === 'default' ? 'الافتراضي' : th === 'green' ? 'أخضر' : 'ذهبي';
              return (
                <button
                  key={th}
                  type="button"
                  onClick={() => setTheme(th)}
                  className={`flex items-center gap-2 whitespace-nowrap shrink-0 rounded-lg px-3 py-1.5 text-xs font-bold transition-colors ${
                    theme === th
                      ? 'bg-white/15 text-white'
                      : 'text-zinc-400 hover:text-white'
                  }`}
                >
                  <span
                    className="h-3 w-3 rounded-full"
                    style={{
                      background: `linear-gradient(135deg, ${spec.accent1}, ${spec.accent2})`,
                    }}
                  />
                  <span>{label}</span>
                </button>
              );
            })}
          </div>

          {/* Language selector */}
          <div className="flex items-center gap-1 rounded-xl bg-white/[0.04] p-1">
            {(['ar', 'en', 'fa', 'ku'] as LangId[]).map((l) => (
              <button
                key={l}
                type="button"
                onClick={() => setLang(l)}
                className={`whitespace-nowrap shrink-0 rounded-lg px-2.5 py-1.5 text-xs font-bold uppercase transition-colors ${
                  lang === l
                    ? 'bg-white/15 text-white'
                    : 'text-zinc-400 hover:text-white'
                }`}
              >
                {l}
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Main 2-column Desktop Split: 1:1 Android Device Preview + Native Architecture Inspector */}
      <div className="grid grid-cols-1 items-start gap-8 lg:grid-cols-12">
        {/* Column 1: Faithful Android Native Screen Frame */}
        <div className="flex justify-center lg:col-span-5">
          <div
            dir={isRtl ? 'rtl' : 'ltr'}
            className="relative flex h-[620px] w-full max-w-[390px] flex-col overflow-hidden rounded-[34px] border border-white/15 bg-[#050507] shadow-[0_28px_80px_rgba(0,0,0,0.75)]"
          >
            {/* Simulated Android Status Bar */}
            <div className="flex h-8 shrink-0 items-center justify-between bg-[#050507]/90 px-6 text-[11px] font-bold text-zinc-300 tabular-nums">
              <span>9:41</span>
              <span className="text-[10px] tracking-wider text-zinc-500">
                Android Native · Media3
              </span>
            </div>

            {/* Radial Glow + Vertical Grid Background matching GlowBackgroundView */}
            <div className="relative flex-1 overflow-hidden">
              <div
                aria-hidden="true"
                className="pointer-events-none absolute inset-0"
                style={{
                  background: `radial-gradient(circle at 18% 12%, ${palette.glowRgba}, transparent 52%), repeating-linear-gradient(90deg, rgba(255,255,255,0.025) 0px, rgba(255,255,255,0.025) 1px, transparent 1px, transparent 58px)`,
                }}
              />

              {/* SCREEN: MAIN MENU */}
              {screen === 'main' && (
                <div className="relative z-10 flex h-full flex-col items-center justify-center p-4">
                  {/* App Logo with instant vector crest fallback */}
                  <div className="relative mb-5 flex h-[108px] w-[108px] items-center justify-center overflow-hidden rounded-3xl">
                    {(!logoLoaded || logoError) && (
                      <div
                        className="flex h-full w-full flex-col items-center justify-center rounded-3xl border border-white/15"
                        style={{ background: palette.tileBg }}
                      >
                        <Tv className="h-11 w-11" style={{ color: palette.accent2 }} />
                        <span className="mt-1 text-[10px] font-extrabold text-zinc-200">
                          نجم الشاشات
                        </span>
                      </div>
                    )}
                    {!logoError && (
                      <img
                        src="https://i.ibb.co/pBcfbJNp/Picsart-26-12-12-13-31-07-238.webp"
                        alt="شعار نجم الشاشات"
                        referrerPolicy="no-referrer"
                        onLoad={() => setLogoLoaded(true)}
                        onError={() => setLogoError(true)}
                        className={`h-full w-full object-contain transition-opacity duration-200 ${
                          logoLoaded ? 'opacity-100' : 'pointer-events-none absolute inset-0 opacity-0'
                        }`}
                      />
                    )}
                  </div>

                  {/* Exact Bento Grid (always LTR columns matching activity_main.xml) */}
                  <div dir="ltr" className="grid w-full grid-cols-[1.05fr_1.55fr] gap-3.5">
                    {/* Big Left Card: Channels */}
                    <button
                      type="button"
                      onClick={() => setScreen('channels')}
                      className="flex h-[228px] flex-col items-center justify-center rounded-[24px] border border-white/10 px-3 py-5 text-center transition-transform active:scale-[0.98]"
                      style={{ background: palette.tileBg }}
                    >
                      <svg
                        viewBox="0 0 24 24"
                        className="mb-3 h-16 w-16"
                        fill="none"
                        stroke={`url(#grad-${theme})`}
                        strokeWidth="1.9"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                      >
                        <defs>
                          <linearGradient id={`grad-${theme}`} x1="0" y1="0" x2="1" y2="1">
                            <stop offset="0%" stopColor={palette.accent1} />
                            <stop offset="100%" stopColor={palette.accent2} />
                          </linearGradient>
                        </defs>
                        <rect x="2" y="7" width="20" height="14" rx="2.5" />
                        <polyline points="17 2 12 7 7 2" />
                      </svg>
                      <span className="text-xl font-extrabold text-white">{t.channels}</span>
                    </button>

                    {/* Right Column */}
                    <div className="flex flex-col gap-3.5">
                      <div className="grid grid-cols-2 gap-3.5">
                        <button
                          type="button"
                          onClick={() => setScreen('vod')}
                          className="flex h-[118px] flex-col items-center justify-center rounded-[22px] border border-white/10 p-2 transition-transform active:scale-[0.98]"
                          style={{ background: palette.tileBg }}
                        >
                          <svg
                            viewBox="0 0 24 24"
                            className="mb-2 h-10 w-10"
                            fill="none"
                            stroke={`url(#grad-${theme})`}
                            strokeWidth="1.9"
                            strokeLinecap="round"
                            strokeLinejoin="round"
                          >
                            <rect x="2" y="4" width="20" height="16" rx="2" />
                            <line x1="7" y1="4" x2="7" y2="20" />
                            <line x1="17" y1="4" x2="17" y2="20" />
                            <line x1="2" y1="12" x2="22" y2="12" />
                          </svg>
                          <span className="text-sm font-bold text-white">{t.series}</span>
                        </button>

                        <button
                          type="button"
                          onClick={() => setScreen('schedule')}
                          className="flex h-[118px] flex-col items-center justify-center rounded-[22px] border border-white/10 p-2 transition-transform active:scale-[0.98]"
                          style={{ background: palette.tileBg }}
                        >
                          <svg
                            viewBox="0 0 24 24"
                            className="mb-2 h-10 w-10"
                            fill="none"
                            stroke={`url(#grad-${theme})`}
                            strokeWidth="1.9"
                            strokeLinecap="round"
                            strokeLinejoin="round"
                          >
                            <rect x="3" y="4" width="18" height="18" rx="2" />
                            <line x1="16" y1="2" x2="16" y2="6" />
                            <line x1="8" y1="2" x2="8" y2="6" />
                            <line x1="3" y1="10" x2="21" y2="10" />
                          </svg>
                          <span className="text-sm font-bold text-white">{t.schedule}</span>
                        </button>
                      </div>

                      <div className="grid grid-cols-2 gap-3.5">
                        <button
                          type="button"
                          onClick={() => setScreen('news')}
                          className="flex h-[96px] flex-col items-center justify-center rounded-[20px] border border-white/10 p-2 transition-transform active:scale-[0.98]"
                          style={{ background: palette.tileBg }}
                        >
                          <svg
                            viewBox="0 0 24 24"
                            className="mb-1.5 h-7 w-7"
                            fill="none"
                            stroke={`url(#grad-${theme})`}
                            strokeWidth="1.9"
                            strokeLinecap="round"
                            strokeLinejoin="round"
                          >
                            <path d="M4 22h16a2 2 0 0 0 2-2V4a2 2 0 0 0-2-2H8a2 2 0 0 0-2 2v16a2 2 0 0 1-2 2Zm0 0a2 2 0 0 1-2-2v-9c0-1.1.9-2 2-2h2" />
                            <path d="M10 6h8" />
                            <path d="M10 10h8" />
                            <path d="M10 14h4" />
                          </svg>
                          <span className="text-xs font-bold text-white">{t.news}</span>
                        </button>

                        <button
                          type="button"
                          onClick={() => setScreen('settings')}
                          className="flex h-[96px] flex-col items-center justify-center rounded-[20px] border border-white/10 p-2 transition-transform active:scale-[0.98]"
                          style={{ background: palette.tileBg }}
                        >
                          <svg
                            viewBox="0 0 24 24"
                            className="mb-1.5 h-7 w-7"
                            fill="none"
                            stroke={`url(#grad-${theme})`}
                            strokeWidth="1.9"
                            strokeLinecap="round"
                            strokeLinejoin="round"
                          >
                            <circle cx="12" cy="12" r="3" />
                            <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1Z" />
                          </svg>
                          <span className="text-xs font-bold text-white">{t.settings}</span>
                        </button>
                      </div>
                    </div>
                  </div>
                </div>
              )}

              {/* SCREEN: CHANNELS + MEDIA3 PLAYER */}
              {screen === 'channels' && (
                <div className="relative z-10 flex h-full flex-col bg-[#08080c]">
                  {/* 16:9 Media3 PlayerView */}
                  <div className="relative aspect-video w-full shrink-0 overflow-hidden bg-black">
                    <div
                      className="flex h-full w-full items-center justify-center transition-transform"
                      style={{
                        background:
                          'radial-gradient(circle at center, rgba(28,28,42,0.95) 0%, #000 100%)',
                        transform: playerStretched ? 'scaleX(1.16)' : 'scaleX(1)',
                      }}
                    >
                      <div className="text-center">
                        <Tv
                          className="mx-auto mb-1 h-9 w-9 opacity-60"
                          style={{ color: palette.accent2 }}
                        />
                        <p className="text-xs font-bold text-zinc-400">
                          Media3 ExoPlayer · HLS
                        </p>
                      </div>
                    </div>

                    {/* Top scrim + bar */}
                    <div className="absolute inset-x-0 top-0 flex items-center justify-between bg-gradient-to-b from-black/80 to-transparent p-2.5">
                      <button
                        type="button"
                        onClick={() => setScreen('main')}
                        aria-label="رجوع"
                        className="flex h-8 w-8 items-center justify-center rounded-xl bg-white/10 text-white"
                      >
                        <ChevronRight className="h-4 w-4" />
                      </button>

                      <span className="mx-2 flex-1 truncate text-xs font-bold text-white">
                        {activeChannel.name}
                      </span>

                      <div className="flex items-center gap-1.5">
                        <span
                          className="rounded-full px-2 py-0.5 text-[10px] font-bold text-white"
                          style={{
                            backgroundColor: `${palette.accent1}33`,
                            border: `1px solid ${palette.accent1}88`,
                          }}
                        >
                          ● LIVE
                        </span>
                        <button
                          type="button"
                          onClick={() => setShowQualityMenu((v) => !v)}
                          aria-label="Quality"
                          className="flex h-7 w-7 items-center justify-center rounded-lg bg-white/10 text-white"
                        >
                          <Settings2 className="h-3.5 w-3.5" />
                        </button>
                      </div>
                    </div>

                    {/* Quality menu popup matching .nplayer-menu */}
                    {showQualityMenu && (
                      <div className="absolute left-3 top-12 z-20 w-36 rounded-xl border border-white/15 bg-[#121218]/95 p-1.5 shadow-xl">
                        <div className="px-2 py-1 text-[10px] font-bold text-zinc-400">
                          {t.quality}
                        </div>
                        {['Auto', '1080p', '720p', '480p'].map((q) => (
                          <button
                            key={q}
                            type="button"
                            onClick={() => {
                              setSelectedQuality(q);
                              setShowQualityMenu(false);
                            }}
                            className="flex w-full items-center justify-between rounded-lg px-2.5 py-1.5 text-left text-xs font-bold text-white hover:bg-white/10"
                            style={
                              selectedQuality === q
                                ? {
                                    background: `linear-gradient(135deg, ${palette.accent1}55, ${palette.accent2}33)`,
                                  }
                                : undefined
                            }
                          >
                            <span>{q === 'Auto' ? t.auto : q}</span>
                            {selectedQuality === q && (
                              <span style={{ color: palette.accent2 }}>✓</span>
                            )}
                          </button>
                        ))}
                      </div>
                    )}

                    {/* Bottom Controls Pill matching bg_player_controls_pill */}
                    <div
                      dir="ltr"
                      className="absolute inset-x-2.5 bottom-2 flex h-9 items-center justify-between rounded-2xl border border-white/10 bg-black/75 px-3 backdrop-blur-md"
                    >
                      <div className="flex items-center gap-2">
                        <button
                          type="button"
                          onClick={() => setPlayerPlaying((p) => !p)}
                          aria-label="Play/Pause"
                          className="text-white"
                        >
                          {playerPlaying ? (
                            <Pause className="h-3.5 w-3.5" />
                          ) : (
                            <Play className="h-3.5 w-3.5" />
                          )}
                        </button>
                        <span
                          className="text-[11px] font-bold tabular-nums"
                          style={{ color: palette.accent1 }}
                        >
                          ● LIVE
                        </span>
                      </div>
                      <div className="flex items-center gap-2.5">
                        <button
                          type="button"
                          onClick={() => setPlayerMuted((m) => !m)}
                          aria-label="Mute"
                          className="text-white"
                        >
                          {playerMuted ? (
                            <VolumeX className="h-3.5 w-3.5" />
                          ) : (
                            <Volume2 className="h-3.5 w-3.5" />
                          )}
                        </button>
                        <button
                          type="button"
                          onClick={() => setPlayerStretched((s) => !s)}
                          aria-label="Stretch"
                          style={{ color: playerStretched ? palette.accent1 : '#ffffff' }}
                        >
                          <StretchHorizontal className="h-3.5 w-3.5" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setScreen('vod-player')}
                          aria-label="Fullscreen"
                          className="text-white"
                        >
                          <Maximize2 className="h-3.5 w-3.5" />
                        </button>
                      </div>
                    </div>
                  </div>

                  {/* Search Bar */}
                  <div className="mx-3 my-2.5 flex items-center gap-2 rounded-xl border border-white/10 bg-white/[0.06] px-3 py-2">
                    <Search className="h-4 w-4 text-zinc-400" />
                    <input
                      type="text"
                      value={chQuery}
                      onChange={(e) => setChQuery(e.target.value)}
                      placeholder={t.search}
                      className="w-full bg-transparent text-xs font-bold text-white outline-none placeholder:text-zinc-500"
                    />
                  </div>

                  {/* Split Channels + Category Sidebar */}
                  <div className="flex min-h-0 flex-1 border-t border-white/10">
                    <div className="flex-1 overflow-y-auto divide-y divide-white/[0.05]">
                      {filteredChannels.map((ch, idx) => {
                        const active = ch.id === activeChId;
                        const fav = favIds.includes(ch.id);
                        return (
                          <div
                            key={ch.id}
                            onClick={() => setActiveChId(ch.id)}
                            className="flex cursor-pointer items-center gap-2 px-3 py-2.5"
                            style={
                              active
                                ? {
                                    background: `linear-gradient(90deg, ${palette.accent1}2e, ${palette.accent2}14)`,
                                  }
                                : undefined
                            }
                          >
                            <span className="w-5 text-center text-[11px] font-bold text-zinc-500 tabular-nums">
                              {idx + 1}
                            </span>
                            <div className="flex h-7 w-7 shrink-0 items-center justify-center rounded-lg bg-white/10">
                              <Tv
                                className="h-3.5 w-3.5"
                                style={{ color: palette.accent1 }}
                              />
                            </div>
                            <span className="min-w-0 flex-1 truncate text-xs font-bold text-zinc-100">
                              {ch.name}
                            </span>
                            <button
                              type="button"
                              aria-label="Favorite"
                              onClick={(e) => {
                                e.stopPropagation();
                                setFavIds((prev) =>
                                  prev.includes(ch.id)
                                    ? prev.filter((x) => x !== ch.id)
                                    : [...prev, ch.id]
                                );
                              }}
                              className="p-1"
                            >
                              <Heart
                                className="h-3.5 w-3.5"
                                fill={fav ? palette.accent1 : 'none'}
                                stroke={fav ? palette.accent1 : '#71717a'}
                              />
                            </button>
                          </div>
                        );
                      })}
                    </div>

                    <div className="w-[104px] shrink-0 overflow-y-auto border-s border-white/10 bg-[#0d0d13]">
                      {SAMPLE_CATEGORIES.map((cat) => {
                        const active = selectedCat === cat.id;
                        return (
                          <button
                            key={cat.id}
                            type="button"
                            onClick={() => setSelectedCat(cat.id)}
                            className="block w-full border-b border-white/[0.05] px-2 py-3 text-center text-[11px] font-bold transition-colors"
                            style={
                              active
                                ? {
                                    background: `linear-gradient(135deg, ${palette.accent1}58, ${palette.accent2}38)`,
                                    color: '#ffffff',
                                  }
                                : { color: cat.fav ? palette.accent1 : '#9ca3af' }
                            }
                          >
                            {cat.fav ? `♥ ${t.favorites}` : cat.id === 'all' ? t.all : cat.label}
                          </button>
                        );
                      })}
                    </div>
                  </div>
                </div>
              )}

              {/* SCREEN: SCHEDULE */}
              {screen === 'schedule' && (
                <div className="relative z-10 flex h-full flex-col bg-[#08080c]">
                  <div className="flex items-center justify-between px-4 py-3">
                    <span className="text-sm font-bold text-white">{t.schedule}</span>
                    <button
                      type="button"
                      onClick={() => setScreen('main')}
                      className="flex h-8 w-8 items-center justify-center rounded-xl bg-white/10 text-white"
                    >
                      <ChevronRight className="h-4 w-4" />
                    </button>
                  </div>
                  <div className="flex-1 space-y-3 overflow-y-auto px-4 pb-6">
                    {[
                      {
                        home: 'ريال مدريد',
                        away: 'برشلونة',
                        live: true,
                        hs: '2',
                        as: '1',
                      },
                      {
                        home: 'ليفربول',
                        away: 'مانشستر سيتي',
                        live: false,
                        time: '10:30 م',
                      },
                      {
                        home: 'الهلال',
                        away: 'النصر',
                        live: false,
                        time: '08:00 م',
                      },
                    ].map((m, idx) => (
                      <div
                        key={idx}
                        className="rounded-2xl border border-white/10 bg-white/[0.04] p-3.5"
                      >
                        <div className="mb-2 flex justify-center">
                          <span
                            className="rounded-full px-3 py-0.5 text-[10px] font-bold"
                            style={
                              m.live
                                ? {
                                    backgroundColor: `${palette.accent1}33`,
                                    color: palette.accent1,
                                  }
                                : {
                                    backgroundColor: `${palette.accent2}28`,
                                    color: palette.accent2,
                                  }
                            }
                          >
                            {m.live ? t.liveStatus : t.upcomingStatus}
                          </span>
                        </div>
                        <div className="flex items-center justify-between gap-2 text-xs font-bold text-white">
                          <span className="flex-1 text-center">{m.home}</span>
                          {m.live ? (
                            <span
                              className="text-base font-black tabular-nums"
                              style={{ color: palette.accent2 }}
                            >
                              {m.hs} - {m.as}
                            </span>
                          ) : (
                            <span className="text-xs text-zinc-300 tabular-nums">
                              {m.time}
                            </span>
                          )}
                          <span className="flex-1 text-center">{m.away}</span>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* SCREEN: NEWS */}
              {screen === 'news' && (
                <div className="relative z-10 flex h-full flex-col bg-[#08080c]">
                  <div className="flex items-center justify-between px-4 py-3">
                    <span className="text-sm font-bold text-white">{t.news}</span>
                    <button
                      type="button"
                      onClick={() => setScreen('main')}
                      className="flex h-8 w-8 items-center justify-center rounded-xl bg-white/10 text-white"
                    >
                      <ChevronRight className="h-4 w-4" />
                    </button>
                  </div>
                  <div className="flex-1 space-y-3 overflow-y-auto px-4 pb-6">
                    {[
                      {
                        title: 'دوري أبطال أوروبا: قمة كروية منتظرة في ربع النهائي',
                        desc: 'ترجمة تلقائية فورية من ESPN عبر خدمة GTX المدمجة في التطبيق.',
                        date: 'ESPN · اليوم',
                      },
                      {
                        title: 'تحضيرات مكثفة للأندية العربية قبل جولة التصفيات',
                        desc: 'تغطية محدثة لجميع الأخبار والانتقالات الرسمية لحظة بلحظة.',
                        date: 'ESPN · منذ ساعتين',
                      },
                    ].map((n, i) => (
                      <div
                        key={i}
                        className="overflow-hidden rounded-2xl border border-white/10 bg-white/[0.04] p-3.5"
                      >
                        <h4 className="mb-1.5 text-xs font-extrabold leading-relaxed text-white">
                          {n.title}
                        </h4>
                        <p className="mb-2 text-[11px] leading-relaxed text-zinc-400">
                          {n.desc}
                        </p>
                        <div
                          className="text-[10px] font-bold"
                          style={{ color: palette.accent2 }}
                        >
                          {n.date}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* SCREEN: VOD */}
              {screen === 'vod' && (
                <div className="relative z-10 flex h-full flex-col bg-[#08080c]">
                  <div className="flex items-center justify-between gap-2 px-3 py-3">
                    <div className="flex flex-1 rounded-full bg-white/[0.06] p-1">
                      <button
                        type="button"
                        onClick={() => setVodFilter('series')}
                        className="flex-1 rounded-full py-1.5 text-xs font-bold text-white transition-colors"
                        style={
                          vodFilter === 'series'
                            ? {
                                background: `linear-gradient(135deg, ${palette.accent1}, ${palette.accent2})`,
                              }
                            : { color: '#9ca3af' }
                        }
                      >
                        {t.series}
                      </button>
                      <button
                        type="button"
                        onClick={() => setVodFilter('movie')}
                        className="flex-1 rounded-full py-1.5 text-xs font-bold text-white transition-colors"
                        style={
                          vodFilter === 'movie'
                            ? {
                                background: `linear-gradient(135deg, ${palette.accent1}, ${palette.accent2})`,
                              }
                            : { color: '#9ca3af' }
                        }
                      >
                        {t.movies}
                      </button>
                    </div>
                    <button
                      type="button"
                      onClick={() => setScreen('main')}
                      className="flex h-8 w-8 items-center justify-center rounded-xl bg-white/10 text-white"
                    >
                      <ChevronRight className="h-4 w-4" />
                    </button>
                  </div>

                  <div className="mx-3 mb-3 flex items-center gap-2 rounded-xl border border-white/10 bg-white/[0.06] px-3 py-2">
                    <Search className="h-4 w-4 text-zinc-400" />
                    <input
                      type="text"
                      value={vodQuery}
                      onChange={(e) => setVodQuery(e.target.value)}
                      placeholder={t.search}
                      className="w-full bg-transparent text-xs font-bold text-white outline-none placeholder:text-zinc-500"
                    />
                  </div>

                  <div className="grid grid-cols-3 gap-2.5 overflow-y-auto px-3 pb-6">
                    {filteredVod.map((item) => (
                      <button
                        key={item.id}
                        type="button"
                        onClick={() => {
                          if (item.type === 'series') {
                            setSelectedSeriesTitle(item.title);
                            setScreen('episodes');
                          } else {
                            setScreen('vod-player');
                          }
                        }}
                        className="relative aspect-[2/3] overflow-hidden rounded-xl border border-white/10 bg-gradient-to-b from-white/10 to-black/90 p-2 text-right"
                      >
                        <span className="absolute left-1.5 top-1.5 rounded bg-black/70 px-1.5 py-0.5 text-[9px] font-bold text-amber-300 tabular-nums">
                          ★ {item.rating}
                        </span>
                        <div className="flex h-full flex-col justify-end">
                          <span
                            className="mb-1 self-start rounded px-1.5 py-0.5 text-[9px] font-bold text-white"
                            style={{
                              background: `linear-gradient(135deg, ${palette.accent1}, ${palette.accent2})`,
                            }}
                          >
                            {item.type === 'series' ? 'مسلسل' : 'فيلم'}
                          </span>
                          <span className="line-clamp-2 text-[11px] font-bold text-white">
                            {item.title}
                          </span>
                        </div>
                      </button>
                    ))}
                  </div>
                </div>
              )}

              {/* SCREEN: EPISODES */}
              {screen === 'episodes' && (
                <div className="relative z-10 flex h-full flex-col bg-[#08080c]">
                  <div className="flex items-center justify-between px-4 py-3">
                    <span className="text-sm font-bold text-white">
                      {selectedSeriesTitle}
                    </span>
                    <button
                      type="button"
                      onClick={() => setScreen('vod')}
                      className="flex h-8 w-8 items-center justify-center rounded-xl bg-white/10 text-white"
                    >
                      <ChevronRight className="h-4 w-4" />
                    </button>
                  </div>
                  <div className="flex-1 space-y-2.5 overflow-y-auto px-4 pb-6">
                    <div className="pb-1">
                      <span className="text-xs font-extrabold text-white">
                        {t.season} 1
                      </span>
                      <div
                        className="mt-1 h-0.5 w-24 rounded-full"
                        style={{
                          background: `linear-gradient(90deg, ${palette.accent1}, transparent)`,
                        }}
                      />
                    </div>
                    {[1, 2, 3, 4].map((num) => (
                      <button
                        key={num}
                        type="button"
                        onClick={() => setScreen('vod-player')}
                        className="flex w-full items-center justify-between rounded-xl border border-white/10 bg-white/[0.04] p-3"
                      >
                        <div className="flex items-center gap-3">
                          <span
                            className="flex h-7 w-7 items-center justify-center rounded-lg text-xs font-extrabold text-white tabular-nums"
                            style={{
                              background: `linear-gradient(135deg, ${palette.accent1}, ${palette.accent2})`,
                            }}
                          >
                            {num}
                          </span>
                          <span className="text-xs font-bold text-white">
                            الحلقة {num}
                          </span>
                        </div>
                        <Play
                          className="h-4 w-4"
                          style={{ color: palette.accent2 }}
                        />
                      </button>
                    ))}
                  </div>
                </div>
              )}

              {/* SCREEN: VOD PLAYER */}
              {screen === 'vod-player' && (
                <div className="relative z-10 flex h-full flex-col bg-[#08080c]">
                  <div className="relative aspect-video w-full bg-black">
                    <div className="flex h-full items-center justify-center bg-gradient-to-b from-zinc-900 to-black">
                      <Play
                        className="h-12 w-12 opacity-75"
                        style={{ color: palette.accent1 }}
                      />
                    </div>
                    <div className="absolute inset-x-0 top-0 flex items-center justify-between p-2.5">
                      <button
                        type="button"
                        onClick={() => setScreen('episodes')}
                        className="flex h-8 w-8 items-center justify-center rounded-xl bg-white/10 text-white"
                      >
                        <ChevronRight className="h-4 w-4" />
                      </button>
                      <span className="text-xs font-bold text-white">
                        {selectedSeriesTitle}
                      </span>
                    </div>
                    <div className="absolute inset-x-2.5 bottom-2 space-y-1.5">
                      <div className="h-1 w-full overflow-hidden rounded-full bg-white/20">
                        <div
                          className="h-full w-2/5 rounded-full"
                          style={{ backgroundColor: palette.accent1 }}
                        />
                      </div>
                      <div
                        dir="ltr"
                        className="flex h-9 items-center justify-between rounded-2xl border border-white/10 bg-black/75 px-3"
                      >
                        <div className="flex items-center gap-2 text-white">
                          <Pause className="h-3.5 w-3.5" />
                          <RotateCcw className="h-3.5 w-3.5" />
                          <RotateCw className="h-3.5 w-3.5" />
                          <span className="text-[10px] font-bold tabular-nums">
                            14:32 / 46:18
                          </span>
                        </div>
                        <div className="flex items-center gap-2 text-white">
                          <StretchHorizontal className="h-3.5 w-3.5" />
                          <Maximize2 className="h-3.5 w-3.5" />
                        </div>
                      </div>
                    </div>
                  </div>
                  <div className="border-b border-white/10 bg-white/[0.04] p-4">
                    <h4 className="text-sm font-extrabold text-white">
                      {selectedSeriesTitle}
                    </h4>
                    <p className="mt-1 text-xs font-bold text-zinc-400">
                      الموسم 1 · الحلقة 1
                    </p>
                  </div>
                </div>
              )}

              {/* SCREEN: SETTINGS + DIALOGS */}
              {screen === 'settings' && (
                <div className="relative z-10 flex h-full flex-col bg-[#08080c]">
                  <div className="flex items-center justify-between px-4 py-3">
                    <span className="text-sm font-bold text-white">{t.settings}</span>
                    <button
                      type="button"
                      onClick={() => setScreen('main')}
                      className="flex h-8 w-8 items-center justify-center rounded-xl bg-white/10 text-white"
                    >
                      <ChevronRight className="h-4 w-4" />
                    </button>
                  </div>
                  <div className="space-y-3 p-4">
                    {(
                      [
                        { id: 'theme', label: t.theme },
                        { id: 'player', label: t.player },
                        { id: 'language', label: t.language },
                        { id: 'support', label: t.technicalSupport },
                      ] as const
                    ).map((row) => (
                      <button
                        key={row.id}
                        type="button"
                        onClick={() => setActiveModal(row.id)}
                        className="flex w-full items-center justify-between rounded-2xl border border-white/10 bg-white/[0.04] px-4 py-4 transition-colors hover:bg-white/[0.07]"
                      >
                        <span className="text-sm font-bold text-white">{row.label}</span>
                        <ChevronLeft className="h-4 w-4 text-zinc-400" />
                      </button>
                    ))}
                  </div>

                  {/* Native Modal Preview Overlay */}
                  {activeModal && (
                    <div className="absolute inset-0 z-30 flex items-center justify-center bg-black/70 p-4 backdrop-blur-sm">
                      <div className="w-full rounded-3xl border border-white/15 bg-[#121218] p-5 shadow-2xl">
                        <div className="mb-4 flex items-center justify-between border-b border-white/10 pb-3">
                          <span className="text-sm font-extrabold text-white">
                            {activeModal === 'theme'
                              ? t.theme
                              : activeModal === 'player'
                                ? t.player
                                : activeModal === 'language'
                                  ? t.language
                                  : t.technicalSupport}
                          </span>
                          <button
                            type="button"
                            onClick={() => setActiveModal(null)}
                            className="flex h-7 w-7 items-center justify-center rounded-lg bg-white/10 text-white"
                          >
                            <X className="h-3.5 w-3.5" />
                          </button>
                        </div>

                        {activeModal === 'theme' && (
                          <div className="grid grid-cols-3 gap-2.5">
                            {(['default', 'green', 'gold'] as ThemeId[]).map((th) => {
                              const sp = THEME_SPECS[th];
                              const active = theme === th;
                              return (
                                <button
                                  key={th}
                                  type="button"
                                  onClick={() => {
                                    setTheme(th);
                                    setActiveModal(null);
                                  }}
                                  className="flex flex-col items-center gap-2 rounded-2xl border p-3"
                                  style={{
                                    borderColor: active
                                      ? sp.accent1
                                      : 'rgba(255,255,255,0.1)',
                                    backgroundColor: active
                                      ? `${sp.accent1}22`
                                      : 'rgba(255,255,255,0.03)',
                                  }}
                                >
                                  <span
                                    className="h-9 w-9 rounded-full"
                                    style={{
                                      background: `linear-gradient(135deg, ${sp.accent1}, ${sp.accent2})`,
                                    }}
                                  />
                                  <span className="text-[11px] font-bold text-white">
                                    {th === 'default'
                                      ? t.themeDefault
                                      : th === 'green'
                                        ? t.themeGreen
                                        : t.themeGold}
                                  </span>
                                </button>
                              );
                            })}
                          </div>
                        )}

                        {activeModal === 'player' && (
                          <div className="space-y-2.5">
                            {(['internal', 'external'] as const).map((m) => (
                              <button
                                key={m}
                                type="button"
                                onClick={() => {
                                  setPlayerMode(m);
                                  setActiveModal(null);
                                }}
                                className="flex w-full items-center justify-between rounded-xl border px-4 py-3 text-xs font-bold text-white"
                                style={{
                                  borderColor:
                                    playerMode === m
                                      ? palette.accent1
                                      : 'rgba(255,255,255,0.1)',
                                  backgroundColor:
                                    playerMode === m
                                      ? `${palette.accent1}28`
                                      : 'rgba(255,255,255,0.04)',
                                }}
                              >
                                <span>
                                  {m === 'internal'
                                    ? `${t.playerInternal} (Media3)`
                                    : `${t.playerExternal} (Xpola)`}
                                </span>
                                {playerMode === m && (
                                  <span style={{ color: palette.accent2 }}>✓</span>
                                )}
                              </button>
                            ))}
                          </div>
                        )}

                        {activeModal === 'language' && (
                          <div className="space-y-2">
                            {(
                              [
                                { id: 'ar', label: 'العربية' },
                                { id: 'en', label: 'English' },
                                { id: 'fa', label: 'فارسی' },
                                { id: 'ku', label: 'کوردی' },
                              ] as const
                            ).map((item) => (
                              <button
                                key={item.id}
                                type="button"
                                onClick={() => {
                                  setLang(item.id);
                                  setActiveModal(null);
                                }}
                                className="flex w-full items-center justify-between rounded-xl border px-4 py-2.5 text-xs font-bold text-white"
                                style={{
                                  borderColor:
                                    lang === item.id
                                      ? palette.accent1
                                      : 'rgba(255,255,255,0.1)',
                                  backgroundColor:
                                    lang === item.id
                                      ? `${palette.accent1}28`
                                      : 'rgba(255,255,255,0.04)',
                                }}
                              >
                                <span>{item.label}</span>
                                {lang === item.id && (
                                  <span style={{ color: palette.accent2 }}>✓</span>
                                )}
                              </button>
                            ))}
                          </div>
                        )}

                        {activeModal === 'support' && (
                          <div className="space-y-2.5 text-xs font-bold text-white">
                            <a
                              href="https://t.me/azcajfaj"
                              target="_blank"
                              rel="noreferrer"
                              className="flex items-center justify-between rounded-xl border border-white/10 bg-white/[0.04] px-4 py-3 hover:bg-white/[0.08]"
                            >
                              <span>تيليجرام · @azcajfaj</span>
                              <ExternalLink className="h-3.5 w-3.5 text-zinc-400" />
                            </a>
                            <a
                              href="https://youtube.com/@screen.star123?si=0VzNlElGEvNDe2mY"
                              target="_blank"
                              rel="noreferrer"
                              className="flex items-center justify-between rounded-xl border border-white/10 bg-white/[0.04] px-4 py-3 hover:bg-white/[0.08]"
                            >
                              <span>يوتيوب · @screen.star123</span>
                              <ExternalLink className="h-3.5 w-3.5 text-zinc-400" />
                            </a>
                            <a
                              href="mailto:zjffjxvh8885@gmail.com"
                              className="flex items-center justify-between rounded-xl border border-white/10 bg-white/[0.04] px-4 py-3 hover:bg-white/[0.08]"
                            >
                              <span>البريد الإلكتروني · zjffjxvh8885@gmail.com</span>
                              <ExternalLink className="h-3.5 w-3.5 text-zinc-400" />
                            </a>
                          </div>
                        )}
                      </div>
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Column 2: Native Implementation Mapping & Media3 Architecture */}
        <div className="space-y-8 lg:col-span-7">
          <div>
            <div className="mb-2 flex items-center gap-2 text-xs text-zinc-400">
              <span>تطابق التصميم 1:1</span>
              <span aria-hidden="true">·</span>
              <span>{mapping.titleEn}</span>
            </div>
            <h2 className="text-2xl font-extrabold text-white">{mapping.titleAr}</h2>
            <p className="mt-2 max-w-2xl text-sm leading-relaxed text-zinc-300">
              {mapping.summaryAr}
            </p>
          </div>

          <div className="border-t border-white/10 pt-6">
            <h3 className="mb-4 text-sm font-bold text-white">
              العناصر والتفاصيل المحفوظة في الكود الأصلي
            </h3>
            <ul className="space-y-2.5 text-sm text-zinc-300">
              {mapping.preservedDetails.map((detail, idx) => (
                <li key={idx} className="flex items-start gap-2.5">
                  <span aria-hidden="true" className="text-zinc-500">—</span>
                  <span>{detail}</span>
                </li>
              ))}
            </ul>
          </div>

          {/* Kotlin & XML File Mapping */}
          <div className="grid grid-cols-1 gap-6 border-t border-white/10 pt-6 md:grid-cols-2">
            <div>
              <h3 className="mb-3 text-sm font-bold text-white">ملفات Kotlin و Media3</h3>
              <div className="overflow-hidden rounded-xl border border-white/10 divide-y divide-white/10">
                {mapping.kotlinFiles.map((filePath) => (
                  <button
                    key={filePath}
                    type="button"
                    onClick={() => onOpenFile(filePath)}
                    className="flex w-full items-center justify-between gap-2 bg-white/[0.02] px-3.5 py-3 transition-colors hover:bg-white/[0.06]"
                  >
                    <span
                      dir="ltr"
                      className="truncate text-left font-mono text-xs text-zinc-200"
                    >
                      {filePath.split('/').pop()}
                    </span>
                    <Code2 className="h-4 w-4 shrink-0 text-zinc-400" />
                  </button>
                ))}
              </div>
            </div>

            <div>
              <h3 className="mb-3 text-sm font-bold text-white">
                تخطيطات XML وموارد المتجهات
              </h3>
              <div className="overflow-hidden rounded-xl border border-white/10 divide-y divide-white/10">
                {mapping.xmlFiles.map((filePath) => (
                  <button
                    key={filePath}
                    type="button"
                    onClick={() => onOpenFile(filePath)}
                    className="flex w-full items-center justify-between gap-2 bg-white/[0.02] px-3.5 py-3 transition-colors hover:bg-white/[0.06]"
                  >
                    <span
                      dir="ltr"
                      className="truncate text-left font-mono text-xs text-zinc-200"
                    >
                      {filePath.split('/').pop()}
                    </span>
                    <Code2 className="h-4 w-4 shrink-0 text-zinc-400" />
                  </button>
                ))}
              </div>
            </div>
          </div>

          {/* Data & Endpoints Preservation Table */}
          <div
            id="endpoints-section"
            className="border-t border-white/10 pt-6"
          >
            <h3 className="mb-3 text-sm font-bold text-white">
              السيرفرات والبيانات المدمجة في AppConfig و AndroidManifest
            </h3>
            <div className="overflow-hidden rounded-xl border border-white/10 bg-[#0a0a0f]">
              <table className="w-full text-right text-xs">
                <tbody className="divide-y divide-white/10">
                  <tr>
                    <td className="px-4 py-3 font-bold text-zinc-400">سيرفر Xtream</td>
                    <td dir="ltr" className="px-4 py-3 font-mono text-zinc-200">
                      http://305bo.xgek.codes (99483920294)
                    </td>
                  </tr>
                  <tr>
                    <td className="px-4 py-3 font-bold text-zinc-400">مشغل البث الداخلي</td>
                    <td dir="ltr" className="px-4 py-3 font-mono text-zinc-200">
                      androidx.media3:media3-exoplayer-hls:1.5.0
                    </td>
                  </tr>
                  <tr>
                    <td className="px-4 py-3 font-bold text-zinc-400">المشغل الخارجي</td>
                    <td dir="ltr" className="px-4 py-3 font-mono text-zinc-200">
                      com.xpola.player (Double-Base64 id=)
                    </td>
                  </tr>
                  <tr>
                    <td className="px-4 py-3 font-bold text-zinc-400">جدول المباريات والأخبار</td>
                    <td dir="ltr" className="px-4 py-3 font-mono text-zinc-200">
                      site.api.espn.com · Google Translate GTX
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
};
