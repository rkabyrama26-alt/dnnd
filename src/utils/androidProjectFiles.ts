export type ProjectCategory =
  | 'kotlin-media3'
  | 'layouts-xml'
  | 'drawables-res'
  | 'gradle-manifest'
  | 'unit-tests';

export interface AndroidProjectFile {
  path: string;
  name: string;
  category: ProjectCategory;
  language: 'kotlin' | 'xml' | 'gradle' | 'properties' | 'yaml' | 'markdown';
  content: string;
  lines: number;
}

const rawModules = import.meta.glob<string>(
  ['/android-native/**/*', '/android-native/.gitignore', '/android-native/.github/**/*'],
  {
    query: '?raw',
    import: 'default',
    eager: true,
  }
);

export function categorizeAndroidFile(relativePath: string): {
  category: ProjectCategory;
  language: 'kotlin' | 'xml' | 'gradle' | 'properties' | 'yaml' | 'markdown';
} {
  if (relativePath.includes('/src/test/')) {
    return { category: 'unit-tests', language: 'kotlin' };
  }
  if (relativePath.endsWith('.kt')) {
    return { category: 'kotlin-media3', language: 'kotlin' };
  }
  if (relativePath.includes('/res/layout/')) {
    return { category: 'layouts-xml', language: 'xml' };
  }
  if (
    relativePath.includes('/res/drawable/') ||
    relativePath.includes('/res/values/') ||
    relativePath.includes('/res/mipmap') ||
    relativePath.includes('/res/xml/')
  ) {
    return { category: 'drawables-res', language: 'xml' };
  }
  if (relativePath.endsWith('.kts')) {
    return { category: 'gradle-manifest', language: 'gradle' };
  }
  if (relativePath.endsWith('.yml') || relativePath.endsWith('.yaml')) {
    return { category: 'gradle-manifest', language: 'yaml' };
  }
  if (relativePath.endsWith('.md')) {
    return { category: 'gradle-manifest', language: 'markdown' };
  }
  if (relativePath.endsWith('.xml')) {
    return { category: 'gradle-manifest', language: 'xml' };
  }
  return { category: 'gradle-manifest', language: 'properties' };
}

export function loadAndroidProjectFiles(
  modules: Record<string, string> = rawModules
): AndroidProjectFile[] {
  return Object.entries(modules)
    .map(([fullPath, content]) => {
      const path = fullPath.replace(/^\/android-native\//, '');
      const parts = path.split('/');
      const name = parts[parts.length - 1] || path;
      const { category, language } = categorizeAndroidFile(path);
      return {
        path,
        name,
        category,
        language,
        content,
        lines: content.split('\n').length,
      };
    })
    .sort((a, b) => a.path.localeCompare(b.path));
}

export function filterAndroidFiles(
  files: AndroidProjectFile[],
  category: ProjectCategory | 'all',
  query: string
): AndroidProjectFile[] {
  const q = query.trim().toLowerCase();
  return files.filter((f) => {
    if (category !== 'all' && f.category !== category) return false;
    if (!q) return true;
    return f.path.toLowerCase().includes(q) || f.name.toLowerCase().includes(q);
  });
}

export function summarizeProjectStats(files: AndroidProjectFile[]) {
  const byCategory: Record<ProjectCategory, number> = {
    'kotlin-media3': 0,
    'layouts-xml': 0,
    'drawables-res': 0,
    'gradle-manifest': 0,
    'unit-tests': 0,
  };
  let totalLines = 0;
  for (const f of files) {
    byCategory[f.category] += 1;
    totalLines += f.lines;
  }
  return {
    totalFiles: files.length,
    totalLines,
    byCategory,
  };
}
