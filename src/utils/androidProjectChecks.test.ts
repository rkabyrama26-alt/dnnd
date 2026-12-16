import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import test from 'node:test';

const ANDROID_ROOT = path.resolve(process.cwd(), 'android-native');

function collectFiles(dir: string): string[] {
  const out: string[] = [];
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      out.push(...collectFiles(full));
    } else {
      out.push(full);
    }
  }
  return out;
}

function extractXmlIds(xml: string): Set<string> {
  const ids = new Set<string>();
  const re = /android:id="@\+id\/([A-Za-z0-9_]+)"/g;
  let m: RegExpExecArray | null;
  while ((m = re.exec(xml)) !== null) {
    ids.add(m[1]);
  }
  return ids;
}

test('android-native project has complete Kotlin, XML, Drawable, Gradle, and GitHub CI structure', () => {
  const allFiles = collectFiles(ANDROID_ROOT);
  assert.ok(allFiles.length >= 100, `Expected >= 100 native files, got ${allFiles.length}`);

  for (const required of [
    '.gitignore',
    'README.md',
    'gradle/wrapper/gradle-wrapper.properties',
    '.github/workflows/build-apk.yml',
  ]) {
    assert.ok(fs.existsSync(path.join(ANDROID_ROOT, required)), `Missing ${required}`);
  }

  const ktFiles = allFiles.filter((f) => f.endsWith('.kt'));
  const layoutFiles = allFiles.filter((f) => f.includes(`${path.sep}layout${path.sep}`));
  assert.ok(ktFiles.length >= 15);
  assert.equal(layoutFiles.length, 21);

  // Ensure zero WebView usage in native Kotlin source
  for (const file of ktFiles) {
    const text = fs.readFileSync(file, 'utf8');
    assert.ok(!text.includes('android.webkit.WebView'), `Found WebView in ${file}`);
  }
});

test('AppConfig and AndroidManifest preserve exact Xtream, ESPN, Xpola, and Support data', () => {
  const appConfig = fs.readFileSync(
    path.join(ANDROID_ROOT, 'app/src/main/java/com/screenstar/app/data/AppConfig.kt'),
    'utf8'
  );
  assert.ok(appConfig.includes('http://305bo.xgek.codes'));
  assert.ok(appConfig.includes('99483920294'));
  assert.ok(appConfig.includes('9439488449'));
  assert.ok(appConfig.includes('com.xpola.player'));
  assert.ok(appConfig.includes('site.api.espn.com/apis/site/v2/sports/soccer/all/scoreboard'));
  assert.ok(appConfig.includes('site.api.espn.com/apis/site/v2/sports/soccer/all/news?limit=30'));
  assert.ok(appConfig.includes('https://t.me/azcajfaj'));
  assert.ok(appConfig.includes('https://youtube.com/@screen.star123'));
  assert.ok(appConfig.includes('mailto:zjffjxvh8885@gmail.com'));

  const repoSrc = fs.readFileSync(
    path.join(ANDROID_ROOT, 'app/src/main/java/com/screenstar/app/data/StreamRepository.kt'),
    'utf8'
  );
  assert.ok(repoSrc.includes('translate.googleapis.com/translate_a/single'));

  const manifest = fs.readFileSync(
    path.join(ANDROID_ROOT, 'app/src/main/AndroidManifest.xml'),
    'utf8'
  );
  assert.ok(manifest.includes('android.permission.INTERNET'));
  assert.ok(manifest.includes('android:usesCleartextTraffic="true"'));
  assert.ok(manifest.includes('android:supportsRtl="true"'));
  assert.ok(manifest.includes('com.xpola.player'));
});

test('PlayerOverlayController, SettingsDialogs, Adapters, and MainActivity IDs match XML layouts', () => {
  const readLayoutIds = (name: string) =>
    extractXmlIds(fs.readFileSync(path.join(ANDROID_ROOT, 'app/src/main/res/layout', name), 'utf8'));

  const playerIds = readLayoutIds('view_native_player.xml');
  const overlaySrc = fs.readFileSync(
    path.join(ANDROID_ROOT, 'app/src/main/java/com/screenstar/app/player/PlayerOverlayController.kt'),
    'utf8'
  );
  for (const id of [
    'exoPlayerView',
    'rvQualityList',
    'seekProgress',
    'btnRew10',
    'btnFwd10',
    'liveBadge',
    'liveDot',
    'tvPlayerTime',
    'playerContainer',
    'qualityMenu',
    'btnPlayerBack',
    'btnPlayPause',
    'btnBigPlay',
    'btnMute',
    'seekVolume',
    'btnStretch',
    'btnFullscreen',
    'btnQuality',
    'playerSpinner',
    'playerUiOverlay',
    'tvPlayerTitle',
    'tvQualityMenuHeader',
  ]) {
    assert.ok(overlaySrc.includes(id), `Controller missing ${id}`);
    assert.ok(playerIds.has(id), `view_native_player.xml missing @+id/${id}`);
  }

  const itemQualityIds = readLayoutIds('item_quality.xml');
  for (const id of ['qualityItemRoot', 'tvQualityLabel', 'ivQualityCheck']) {
    assert.ok(itemQualityIds.has(id), `item_quality.xml missing @+id/${id}`);
  }

  const mainIds = readLayoutIds('activity_main.xml');
  for (const id of [
    'rootContainer',
    'glowBackground',
    'mainMenuContainer',
    'appLogoImage',
    'bentoGrid',
    'cardChannels',
    'cardSeries',
    'cardSchedule',
    'cardNews',
    'cardSettings',
    'channelsView',
    'scheduleView',
    'newsView',
    'vodView',
    'episodesView',
    'vodPlayerView',
    'settingsView',
    'fullscreenPlayerHost',
  ]) {
    assert.ok(mainIds.has(id), `activity_main.xml missing @+id/${id}`);
  }

  const dialogThemeIds = readLayoutIds('dialog_theme.xml');
  for (const id of ['circleThemeDefault', 'circleThemeGreen', 'circleThemeGold', 'optThemeDefault', 'optThemeGreen', 'optThemeGold']) {
    assert.ok(dialogThemeIds.has(id), `dialog_theme.xml missing @+id/${id}`);
  }
});

test('repository root is configured for GitHub Pages subpath and root Android APK CI', () => {
  const repoRoot = path.resolve(ANDROID_ROOT, '..');
  const viteCfg = fs.readFileSync(path.join(repoRoot, 'vite.config.ts'), 'utf8');
  assert.ok(viteCfg.includes("base: './'"), "vite.config.ts must use base: './' for GitHub Pages");
  assert.ok(fs.existsSync(path.join(repoRoot, '.nojekyll')), 'Missing .nojekyll at repo root');

  const pagesWorkflow = fs.readFileSync(path.join(repoRoot, '.github/workflows/deploy-pages.yml'), 'utf8');
  assert.ok(pagesWorkflow.includes('--legacy-peer-deps'), 'deploy-pages.yml must pass --legacy-peer-deps');
  assert.ok(pagesWorkflow.includes('npm run build'));
  assert.ok(pagesWorkflow.includes('actions/deploy-pages@v4'));
  assert.ok(!pagesWorkflow.includes('npm ci'), 'Avoid npm ci since repository uses bun.lock without package-lock.json');

  for (const wfPath of [
    path.join(repoRoot, '.github/workflows/build-android-apk.yml'),
    path.join(ANDROID_ROOT, '.github/workflows/build-apk.yml'),
  ]) {
    const wf = fs.readFileSync(wfPath, 'utf8');
    assert.ok(wf.includes('android-actions/setup-android@v3'), `${wfPath} must setup Android SDK`);
    assert.ok(wf.includes('platforms;android-35'), `${wfPath} must install android-35 platform`);
    assert.ok(wf.includes('assembleDebug'), `${wfPath} must run assembleDebug`);
  }

  const baseThemes = fs.readFileSync(
    path.join(ANDROID_ROOT, 'app/src/main/res/values/themes.xml'),
    'utf8'
  );
  assert.ok(
    !baseThemes.includes('windowLayoutInDisplayCutoutMode'),
    'values/themes.xml must not use API 28+ windowLayoutInDisplayCutoutMode directly'
  );

  const v28Themes = fs.readFileSync(
    path.join(ANDROID_ROOT, 'app/src/main/res/values-v28/themes.xml'),
    'utf8'
  );
  assert.ok(
    v28Themes.includes('windowLayoutInDisplayCutoutMode'),
    'values-v28/themes.xml must define windowLayoutInDisplayCutoutMode'
  );

  assert.ok(
    fs.existsSync(path.join(ANDROID_ROOT, 'app/src/main/res/mipmap-anydpi/ic_launcher.xml')),
    'Missing pre-API 26 fallback mipmap-anydpi/ic_launcher.xml'
  );

  for (const layoutName of ['item_vod.xml', 'item_news.xml']) {
    const xml = fs.readFileSync(
      path.join(ANDROID_ROOT, 'app/src/main/res/layout', layoutName),
      'utf8'
    );
    assert.ok(
      !xml.includes('android:clipToOutline'),
      `${layoutName} must not use API 31+ android:clipToOutline XML attribute`
    );
  }
});

