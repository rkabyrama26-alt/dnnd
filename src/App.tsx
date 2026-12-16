/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import React, { useMemo, useState } from 'react';
import { Download } from 'lucide-react';
import { NativeScreenPreview } from './components/NativeScreenPreview';
import { ProjectExplorer } from './components/ProjectExplorer';
import {
  loadAndroidProjectFiles,
  summarizeProjectStats,
} from './utils/androidProjectFiles';
import { triggerZipDownload } from './utils/zipBuilder';

type WorkspaceTab = 'preview' | 'code';

export default function App() {
  const files = useMemo(() => loadAndroidProjectFiles(), []);
  const stats = useMemo(() => summarizeProjectStats(files), [files]);

  const [activeTab, setActiveTab] = useState<WorkspaceTab>('preview');
  const [selectedPath, setSelectedPath] = useState<string>(
    'app/src/main/java/com/screenstar/app/ui/MainActivity.kt'
  );
  const [downloadedNotice, setDownloadedNotice] = useState(false);

  const handleOpenFile = (relativePath: string) => {
    setSelectedPath(relativePath);
    setActiveTab('code');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleDownloadZip = () => {
    const zipInputs = files.map((f) => ({
      path: `ScreenStar-Android-Native/${f.path}`,
      content: f.content,
    }));
    triggerZipDownload('ScreenStar-Android-Native.zip', zipInputs);
    setDownloadedNotice(true);
    window.setTimeout(() => setDownloadedNotice(false), 3000);
  };

  return (
    <div className="min-h-screen bg-[#050507] text-[#F4F4F5]">
      {/* Top Bar Contract: Zone 1 Brand Wordmark | Zone 2 Nav Links | Zone 3 Primary CTA */}
      <header className="sticky top-0 z-40 border-b border-white/10 bg-[#050507]/90 backdrop-blur-md">
        <div className="mx-auto flex max-w-[1440px] items-center justify-between gap-8 px-4 py-3.5 sm:px-6 lg:px-8">
          {/* Zone 1: Single text brand wordmark */}
          <a
            href="#top"
            onClick={(e) => {
              e.preventDefault();
              setActiveTab('preview');
              window.scrollTo({ top: 0, behavior: 'smooth' });
            }}
            className="whitespace-nowrap shrink-0 text-lg font-black tracking-tight text-white"
          >
            نجم الشاشات
          </a>

          {/* Zone 2: Single-line navigation links */}
          <nav className="hidden items-center gap-6 text-sm font-bold text-zinc-400 md:flex">
            <button
              type="button"
              onClick={() => setActiveTab('preview')}
              className={`whitespace-nowrap shrink-0 py-1 transition-colors hover:text-white ${
                activeTab === 'preview' ? 'text-white underline underline-offset-8' : ''
              }`}
            >
              معاينة الشاشات
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('code')}
              className={`whitespace-nowrap shrink-0 py-1 transition-colors hover:text-white ${
                activeTab === 'code' ? 'text-white underline underline-offset-8' : ''
              }`}
            >
              الكود المصدري
            </button>
            <button
              type="button"
              onClick={() =>
                handleOpenFile(
                  'app/src/main/java/com/screenstar/app/player/StreamPlayerManager.kt'
                )
              }
              className="whitespace-nowrap shrink-0 py-1 transition-colors hover:text-white"
            >
              مشغل Media3
            </button>
            <button
              type="button"
              onClick={() =>
                handleOpenFile(
                  'app/src/main/java/com/screenstar/app/data/AppConfig.kt'
                )
              }
              className="whitespace-nowrap shrink-0 py-1 transition-colors hover:text-white"
            >
              البيانات والسيرفرات
            </button>
          </nav>

          {/* Zone 3: Single primary action button */}
          <div className="shrink-0">
            <button
              type="button"
              onClick={handleDownloadZip}
              className="flex items-center gap-2 whitespace-nowrap shrink-0 rounded-xl bg-gradient-to-r from-[#ff3b3b] to-[#ff9a3d] px-4 py-2 text-xs font-extrabold text-white transition-opacity hover:opacity-95"
            >
              <Download className="h-4 w-4" />
              <span>
                {downloadedNotice ? 'تم تجهيز الحزمة' : 'تحميل مشروع Android (.zip)'}
              </span>
            </button>
          </div>
        </div>
      </header>

      {/* Hero Summary & Workspace Switcher below the header */}
      <main id="top">
        <div className="border-b border-white/10 bg-[#08080c]">
          <div className="mx-auto flex max-w-[1440px] flex-col gap-5 px-4 py-6 sm:px-6 lg:flex-row lg:items-end lg:justify-between lg:px-8">
            <div className="max-w-2xl">
              <h1 className="text-balance text-2xl font-black text-white sm:text-3xl">
                مشروع Android Native كامل لتطبيق نجم الشاشات
              </h1>
              <p className="mt-2 text-sm leading-relaxed text-zinc-400">
                تحويل شامل إلى Kotlin وتخطيطات XML ومشغل AndroidX Media3 ExoPlayer بدون WebView، مع الحفاظ التام على جميع الواجهات والألوان والأيقونات والسيرفرات.
              </p>
              <div className="mt-3 flex flex-wrap items-center gap-2 text-xs font-bold text-zinc-400 tabular-nums">
                <span>{stats.totalFiles} ملف مشروع</span>
                <span aria-hidden="true">·</span>
                <span>{stats.byCategory['kotlin-media3']} ملف Kotlin و Media3</span>
                <span aria-hidden="true">·</span>
                <span>{stats.byCategory['layouts-xml']} تخطيط XML</span>
                <span aria-hidden="true">·</span>
                <span>minSdk 24 / targetSdk 35</span>
              </div>
            </div>

            {/* Segmented Mode Control (mobile & desktop quick switch) */}
            <div className="flex items-center gap-1 self-start rounded-xl bg-white/[0.05] p-1 lg:self-auto">
              <button
                type="button"
                onClick={() => setActiveTab('preview')}
                className={`whitespace-nowrap shrink-0 rounded-lg px-4 py-2 text-xs font-extrabold transition-colors ${
                  activeTab === 'preview'
                    ? 'bg-white text-black'
                    : 'text-zinc-300 hover:text-white'
                }`}
              >
                معاينة الشاشات 1:1
              </button>
              <button
                type="button"
                onClick={() => setActiveTab('code')}
                className={`whitespace-nowrap shrink-0 rounded-lg px-4 py-2 text-xs font-extrabold transition-colors ${
                  activeTab === 'code'
                    ? 'bg-white text-black'
                    : 'text-zinc-300 hover:text-white'
                }`}
              >
                استعراض الكود المصدري
              </button>
            </div>
          </div>
        </div>

        {activeTab === 'preview' ? (
          <NativeScreenPreview onOpenFile={handleOpenFile} />
        ) : (
          <ProjectExplorer
            files={files}
            selectedPath={selectedPath}
            onSelectPath={setSelectedPath}
          />
        )}
      </main>
    </div>
  );
}
