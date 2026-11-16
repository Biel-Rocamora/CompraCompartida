import { readFile, access } from 'node:fs/promises';
import assert from 'node:assert/strict';
import { resolve } from 'node:path';

const root = resolve(import.meta.dirname, '..');
const read = path => readFile(resolve(root, path), 'utf8');
const required = ['gradlew', 'gradlew.bat', 'gradle/wrapper/gradle-wrapper.jar', 'firestore.rules',
  'firebase.json', '.firebaserc', 'app/src/main/AndroidManifest.xml', 'docs/PASSOS_PENDENTS_BIEL.md'];
for (const file of required) await access(resolve(root, file));
const config = JSON.parse(await read('firebase.json'));
assert.equal(config.firestore.rules, 'firestore.rules');
assert.equal(config.emulators.firestore.host, '127.0.0.1');
assert.equal(JSON.parse(await read('.firebaserc')).projects.default, 'demo-compracompartida');
const gradle = await read('app/build.gradle.kts');
assert.match(gradle, /applicationId = "cat\.bielmatias\.compracompartida"/);
assert.match(gradle, /withFlavor\("backend" to "emulator"\)\.withBuildType\("release"\)/);
assert.match(gradle, /it\.enable = false/);
const manifest = await read('app/src/main/AndroidManifest.xml');
assert.match(manifest, /android:allowBackup="false"/);
assert.match(manifest, /android:usesCleartextTraffic="false"/);
assert.match(manifest, /android.permission.INTERNET/);
JSON.parse(await read('firestore.indexes.json'));
JSON.parse(await read('package.json'));
console.log('Estructura, JSON i separació dels entorns comprovats. No substitueix la compilació ni les proves de Firebase.');

