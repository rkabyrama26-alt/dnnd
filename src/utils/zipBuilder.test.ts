import assert from 'node:assert/strict';
import test from 'node:test';
import { buildZipArchive, crc32 } from './zipBuilder.ts';

test('crc32 matches standard IEEE 802.3 vector', () => {
  const bytes = new TextEncoder().encode('123456789');
  assert.equal(crc32(bytes), 0xcbf43926);
});

test('buildZipArchive writes valid local headers, central directory, and UTF-8 content', () => {
  const sampleFiles = [
    { path: 'app/build.gradle.kts', content: 'android { compileSdk = 35 }' },
    { path: 'app/نجم_الشاشات.txt', content: 'مرحبا نجم الشاشات 123' },
  ];

  const archive = buildZipArchive(sampleFiles, new Date('2026-01-01T12:00:00Z'));
  const view = new DataView(archive.buffer, archive.byteOffset, archive.byteLength);

  // First local file header signature PK\x03\x04
  assert.equal(view.getUint32(0, true), 0x04034b50);

  // End of Central Directory signature PK\x05\x06 sits at last 22 bytes (comment len = 0)
  const eocdOffset = archive.length - 22;
  assert.equal(view.getUint32(eocdOffset, true), 0x06054b50);
  assert.equal(view.getUint16(eocdOffset + 8, true), 2);
  assert.equal(view.getUint16(eocdOffset + 10, true), 2);

  // Central directory starts at offset recorded in EOCD
  const cdOffset = view.getUint32(eocdOffset + 16, true);
  assert.equal(view.getUint32(cdOffset, true), 0x02014b50);

  // Verify UTF-8 content is embedded verbatim in STORE archive
  const decoded = new TextDecoder().decode(archive);
  assert.ok(decoded.includes('مرحبا نجم الشاشات 123'));
  assert.ok(decoded.includes('android { compileSdk = 35 }'));
});
