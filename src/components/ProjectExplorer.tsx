import React, { useMemo, useState } from 'react';
import { Check, Copy, FileCode2, FolderOpen, Search } from 'lucide-react';
import {
  AndroidProjectFile,
  filterAndroidFiles,
  ProjectCategory,
  summarizeProjectStats,
} from '../utils/androidProjectFiles';

interface ProjectExplorerProps {
  files: AndroidProjectFile[];
  selectedPath: string;
  onSelectPath: (path: string) => void;
}

const CATEGORY_LABELS: { id: ProjectCategory | 'all'; label: string }[] = [
  { id: 'all', label: 'جميع الملفات' },
  { id: 'kotlin-media3', label: 'Kotlin & Media3' },
  { id: 'layouts-xml', label: 'تخطيطات XML' },
  { id: 'drawables-res', label: 'الموارد والأيقونات' },
  { id: 'gradle-manifest', label: 'Gradle & Manifest' },
  { id: 'unit-tests', label: 'الاختبارات' },
];

export const ProjectExplorer: React.FC<ProjectExplorerProps> = ({
  files,
  selectedPath,
  onSelectPath,
}) => {
  const [category, setCategory] = useState<ProjectCategory | 'all'>('all');
  const [query, setQuery] = useState('');
  const [copied, setCopied] = useState(false);

  const stats = useMemo(() => summarizeProjectStats(files), [files]);
  const visibleFiles = useMemo(
    () => filterAndroidFiles(files, category, query),
    [files, category, query]
  );

  const activeFile =
    files.find((f) => f.path === selectedPath) ?? visibleFiles[0] ?? files[0];

  const handleCopy = async () => {
    if (!activeFile) return;
    try {
      await navigator.clipboard.writeText(activeFile.content);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    } catch {
      // Fallback ignored safely
    }
  };

  return (
    <section
      id="code-explorer-section"
      className="mx-auto max-w-[1440px] px-4 py-8 sm:px-6 lg:px-8"
    >
      {/* Clean unboxed summary & category segmented bar */}
      <div className="mb-6 flex flex-wrap items-center justify-between gap-4 border-b border-white/10 pb-5">
        <div className="flex flex-wrap items-center gap-2 text-xs text-zinc-400 tabular-nums">
          <span>{stats.totalFiles} ملفاً أصلياً</span>
          <span aria-hidden="true">·</span>
          <span>{stats.totalLines.toLocaleString('en-US')} سطر برمجي</span>
          <span aria-hidden="true">·</span>
          <span>Kotlin + XML + Media3 ExoPlayer 1.5.0</span>
        </div>

        <div className="flex flex-wrap items-center gap-1 rounded-xl bg-white/[0.04] p-1">
          {CATEGORY_LABELS.map((cat) => (
            <button
              key={cat.id}
              type="button"
              onClick={() => setCategory(cat.id)}
              className={`whitespace-nowrap shrink-0 rounded-lg px-3 py-1.5 text-xs font-bold transition-colors ${
                category === cat.id
                  ? 'bg-white/15 text-white'
                  : 'text-zinc-400 hover:text-white'
              }`}
            >
              {cat.label}
            </button>
          ))}
        </div>
      </div>

      {/* 2-Column Developer Console: Sidebar File List + Code Pane */}
      <div className="grid grid-cols-1 overflow-hidden rounded-2xl border border-white/10 bg-[#0a0a0f] lg:grid-cols-[290px_1fr]">
        {/* Sidebar */}
        <aside className="flex max-h-[680px] flex-col border-b border-white/10 lg:border-b-0 lg:border-e lg:border-white/10">
          <div className="border-b border-white/10 p-3">
            <div className="flex items-center gap-2 rounded-xl border border-white/10 bg-white/[0.04] px-3 py-2">
              <Search className="h-4 w-4 text-zinc-400" />
              <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="ابحث عن اسم الملف أو المسار..."
                className="w-full bg-transparent text-xs font-medium text-white outline-none placeholder:text-zinc-500"
              />
            </div>
          </div>

          <div className="flex-1 overflow-y-auto divide-y divide-white/[0.04]">
            {visibleFiles.length === 0 ? (
              <div className="p-6 text-center text-xs text-zinc-400">
                لا توجد ملفات مطابقة للبحث الحالي.
              </div>
            ) : (
              visibleFiles.map((file) => {
                const isSelected = activeFile?.path === file.path;
                return (
                  <button
                    key={file.path}
                    type="button"
                    onClick={() => onSelectPath(file.path)}
                    className={`flex w-full items-center justify-between gap-2 px-3.5 py-2.5 text-left transition-colors ${
                      isSelected
                        ? 'bg-white/10 text-white'
                        : 'text-zinc-400 hover:bg-white/[0.04] hover:text-zinc-200'
                    }`}
                  >
                    <div className="flex min-w-0 items-center gap-2">
                      <FileCode2 className="h-3.5 w-3.5 shrink-0 text-zinc-500" />
                      <span
                        dir="ltr"
                        className="truncate font-mono text-xs font-medium"
                      >
                        {file.name}
                      </span>
                    </div>
                    <span className="shrink-0 font-mono text-[11px] text-zinc-500 tabular-nums">
                      {file.lines}L
                    </span>
                  </button>
                );
              })
            )}
          </div>
        </aside>

        {/* Code Viewer */}
        <div className="flex max-h-[680px] flex-col">
          {activeFile ? (
            <>
              <div className="flex flex-wrap items-center justify-between gap-3 border-b border-white/10 bg-white/[0.02] px-4 py-3">
                <div className="flex min-w-0 items-center gap-2">
                  <FolderOpen className="h-4 w-4 shrink-0 text-zinc-400" />
                  <span
                    dir="ltr"
                    className="truncate font-mono text-xs text-zinc-200"
                  >
                    android-native/{activeFile.path}
                  </span>
                </div>

                <div className="flex items-center gap-3">
                  <span className="text-xs text-zinc-400 tabular-nums">
                    {activeFile.lines} سطر · {activeFile.language}
                  </span>
                  <button
                    type="button"
                    onClick={handleCopy}
                    className="flex items-center gap-1.5 whitespace-nowrap shrink-0 rounded-lg border border-white/10 bg-white/[0.05] px-3 py-1.5 text-xs font-bold text-white transition-colors hover:bg-white/10"
                  >
                    {copied ? (
                      <>
                        <Check className="h-3.5 w-3.5 text-emerald-400" />
                        <span>تم النسخ</span>
                      </>
                    ) : (
                      <>
                        <Copy className="h-3.5 w-3.5" />
                        <span>نسخ الكود</span>
                      </>
                    )}
                  </button>
                </div>
              </div>

              <div
                dir="ltr"
                className="flex-1 overflow-auto bg-[#060609] p-4 font-mono text-xs leading-relaxed text-zinc-200"
              >
                <table className="w-full border-collapse">
                  <tbody>
                    {activeFile.content.split('\n').map((line, i) => (
                      <tr key={i} className="hover:bg-white/[0.03]">
                        <td className="w-10 select-none pr-4 text-right text-zinc-600 tabular-nums">
                          {i + 1}
                        </td>
                        <td className="whitespace-pre text-zinc-200">
                          {line || ' '}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </>
          ) : (
            <div className="flex flex-1 items-center justify-center p-12 text-sm text-zinc-400">
              اختر ملفاً من القائمة لعرض محتواه.
            </div>
          )}
        </div>
      </div>

      {/* Honest Android Studio Build Notice */}
      <div className="mt-6 flex flex-wrap items-center justify-between gap-4 rounded-xl border border-white/10 bg-[#0a0a0f] px-5 py-4 text-xs text-zinc-300">
        <div>
          <span className="font-bold text-white">تعليمات البناء في Android Studio: </span>
          <span>
            بعد تحميل حزمة ZIP، افتح مجلد <code dir="ltr" className="text-zinc-100">android-native</code> في Android Studio أو شغّل{' '}
            <code dir="ltr" className="text-zinc-100">./gradlew assembleDebug</code> على جهاز يحتوي Android SDK 35 لبناء ملف APK وتشغيل ExoPlayer فعلياً.
          </span>
        </div>
      </div>
    </section>
  );
};
