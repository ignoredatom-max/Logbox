# AGENTS.md — Logger (Project-FlickShelft)

> [!IMPORTANT]
> **PERMANENT ARCHITECTURAL VAULT**:
> The complete architectural map, component specifications, ADRs, and second brain for Logger reside in the Obsidian vault at:
> 👉 **`LOGGER-VAULT/AI-START-HERE.md`**
>
> All AI coding assistants starting a fresh session must first consult `LOGGER-VAULT/AI-START-HERE.md`, `LOGGER-VAULT/LOGGER-CONTEXT.md`, `LOGGER-VAULT/CURRENT-TASK.md`, and (for mobile/release work) `LOGGER-VAULT/06 - Infrastructure and Deployment/Android APK and F-Droid.md` before modifying application code.

> Technical reference for AI agents continuing work on this project.
> Based on the actual codebase. Do not invent features.

---

## What Is This Project?

**Logger** is a personal media diary **PWA + Native Android App** (`com.atomyn.logger`) built by **ATOMYN** (creator: Aditya Kachare).
Users log movies, TV series, and video games they have watched/played, rate them, add notes, and track a watchlist.

The app runs identically across the Web PWA (GitHub Pages) and the offline-bundled **Capacitor 8 Android APK**. Signed-in users get their own private Firestore database. Visitors can view another user's diary via a `?u=<uid>` URL query parameter. Guest mode allows in-app browsing without signing in.

**Live Web App:** https://ignoredatom-max.github.io/Project-FlickShelft/
**Custom F-Droid Repo:** https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/ (`repo` URL: `.../fdroid/repo`)
**Latest APK Release:** https://github.com/ignoredatom-max/Project-FlickShelft/releases/latest
**API Worker:** https://logger-proxy.ignoredatom.workers.dev
**Git Repo:** https://github.com/ignoredatom-max/Project-FlickShelft.git (branch: `main`)
**License:** MIT (`LICENSE`)

---

## Architecture

```
Project-FlickShelft/
├── index.html                  ← Entire frontend: all HTML, CSS, JavaScript & Capacitor bridges in one file
├── manifest.json               ← PWA manifest (icons, display mode, theme color)
├── icon-192.png                ← App icon 192x192 (used by manifest and favicon)
├── icon-512.png                ← App icon 512x512 (source for Android mipmap/splash & Fastlane icon)
├── logo.png                    ← Logo asset (used in header & share card)
├── server.js                   ← Node.js local dev server (static files + API proxy)
├── package.json                ← Capacitor 8 CLI/plugins and APK sync/build/publish scripts
├── capacitor.config.json       ← Capacitor config (com.atomyn.logger, SystemBars dark/disable, Google auth)
├── LICENSE                     ← MIT License
├── README.md                   ← Compact user overview & install methods (APK, F-Droid, Obtainium, PWA)
├── .gitignore                  ← Excludes secrets, keystores (*.jks, *.p12, keystore.properties), dist/, www/, build/
├── .github/workflows/
│   ├── pages-and-fdroid.yml    ← Deploys Web PWA + signed F-Droid repo (/fdroid/repo) to GitHub Pages on main push
│   └── prune-releases.yml      ← Keeps latest 1 GitHub Release on release publish & refreshes F-Droid Pages
├── scripts/
│   ├── sync-www.js             ← Copies index.html, manifest.json, icon-192.png, icon-512.png, logo.png -> www/
│   └── release-apk.ps1         ← End-to-end signed APK build, verify, git commit/tag/push, GitHub Release & prune
├── android/                    ← Capacitor-generated Android Gradle project (com.atomyn.logger)
│   ├── variables.gradle        ← SDK versions (min 24, compile/target 36) + rgcfaIncludeGoogle = true
│   ├── keystore.properties     ← GITIGNORED release keystore credentials
│   ├── logger-release.jks      ← GITIGNORED persistent APK release signing keystore
│   └── app/
│       ├── build.gradle        ← versionCode / versionName, release signingConfig, google-services plugin
│       ├── google-services.json← Firebase Android config (OAuth SHA-1s & default_web_client_id)
│       └── src/main/
│           ├── AndroidManifest.xml ← MainActivity, FileProvider, INTERNET, hardwareAccelerated="true"
│           ├── java/com/atomyn/logger/MainActivity.java ← Firebase init fallback, WindowInsets, 90-144Hz ARR
│           └── res/            ← Dark #0d0d0f styles, adaptive launcher icons, splash screens, file_paths.xml
├── fdroid/
│   ├── index.html              ← F-Droid repo landing page (__FDROID_FINGERPRINT__ replaced at CI build time)
│   ├── metadata/com.atomyn.logger.yml ← App metadata for fdroidserver
│   └── repo-keystore.p12       ← GITIGNORED persistent F-Droid index signing keystore (also in GitHub Secrets)
├── fastlane/metadata/android/en-US/ ← Store listing (title, short/full description, icon.png, changelogs/<vc>.txt)
├── worker/                     ← Cloudflare Worker (production API proxy, all routes)
└── LOGGER-VAULT/               ← Permanent Obsidian Second Brain (all docs & ADRs)
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | Vanilla HTML/CSS/JS — single `index.html`, no bundler, no framework |
| Mobile Wrapper | Capacitor 8 (`@capacitor/core`, `@capacitor/android`, `@capacitor-firebase/authentication`, `@capacitor/app`, `@capacitor/clipboard`, `@capacitor/filesystem`, `@capacitor/share`) |
| Android Toolchain | JDK 21 (Eclipse Temurin), Android SDK (`platforms;android-36`, `build-tools;36.0.0`), Gradle `8.14.3` |
| Auth | Firebase Authentication (`signInWithPopup` on Web; native Google Credential Manager / Play Auth + `signInWithCredential` in APK) |
| Database | Firebase Firestore (NoSQL, per-user collections) |
| Local cache | `localStorage` keyed by `lgr_cache_<uid>` |
| API proxy | Cloudflare Worker (`worker/src/index.js`) |
| Movie/TV data | TMDB API v3 |
| Game data | IGDB API v4 via Twitch OAuth |
| Share card | `html2canvas` v1.4.1 + Canvas 2D |
| Fonts | Google Fonts: Inter + Playfair Display |
| Hosting & Updates | GitHub Pages (`_site/` = Web PWA + `/fdroid/repo` via `fdroidserver`), GitHub Releases (latest 1 auto-pruned), Obtainium, In-App Updater |
| Local dev | `server.js` (Node.js, port `8080`) |

---

## Important Files

### `index.html` (~16,200 lines)
Contains all CSS, HTML pages/modals/overlays, Firebase SDK imports, app state/rendering, and Capacitor native bridges.

**Page sections:** `#page-log`, `#page-watchlist`, `#page-favs`, `#page-calendar`, `#page-profile`, `#page-public-profile`.

**Capacitor Native Detection & Bridges (`index.html`):**
- `IS_NATIVE_APP`: `!!(window.Capacitor && typeof window.Capacitor.isNativePlatform === 'function' && window.Capacitor.isNativePlatform())`
- `API_BASE`:
  ```js
  const API_BASE = (!IS_NATIVE_APP && (
    window.location.hostname === 'localhost' ||
    window.location.hostname === '127.0.0.1' ||
    window.location.hostname.startsWith('192.168.') ||
    window.location.hostname.startsWith('10.') ||
    window.location.hostname.startsWith('172.')
  )) ? '' : 'https://logger-proxy.ignoredatom.workers.dev';
  ```
  IMPORTANT: Inside Capacitor WebView (`https://localhost`), `!IS_NATIVE_APP` guarantees `API_BASE` routes to the Cloudflare Worker instead of `''`.
- `performGoogleSignIn()` & `signOutUnified()`: On `IS_NATIVE_APP`, uses `Capacitor.Plugins.FirebaseAuthentication.signInWithGoogle()` (with `{ useCredentialManager: false }` fallback) -> `GoogleAuthProvider.credential(idToken)` -> `signInWithCredential(auth, credential)`. All 3 UI sign-in buttons (`authBtn`, `guestSignInInstead`, `tutorialSignInBtn`) call `performGoogleSignIn()`.
- `nativeSaveOrShareFile()`: On `IS_NATIVE_APP`, used by `exportBtn` (JSON backup), `shareDlBtn` (Share Card JPEG), and `shareMovieWall()` (Movie Wall PNG) via `Filesystem` (`Cache` + best-effort `Documents/Logger/`) and `Share`.
- `copyTextUnified()` + `profileShareBtn`: Always uses `PUBLIC_APP_BASE` (`https://ignoredatom-max.github.io/Project-FlickShelft/`) in native builds rather than `https://localhost`, copying via `@capacitor/clipboard` or sharing via `@capacitor/share`.
- `initNativeBackHandler()`: Listens to `@capacitor/app` `backButton`, dismisses open overlays in strict z-order before returning to Diary tab or exiting.
- `NATIVE_APP_VERSION` & `checkNativeAppUpdate()`: Compares against GitHub `releases/latest` every 6h on launch (or manually via `#checkUpdateBtn` in Settings) on `IS_NATIVE_APP` only. **Keep `NATIVE_APP_VERSION` and `#checkUpdateSub` synced with `package.json` & `android/app/build.gradle` on every APK release.**

**Constants & Data Model:**
- `OWNER_UID = 'kFMRmHi4hzakOaQFx7ccanUsIbl1'`
- `PUBLIC_UID` — from `?u=<uid>` URL param
- `TMDB_IMG = 'https://image.tmdb.org/t/p/w200'`
- `RATINGS = ['skip', 'decent', 'excellent', 'peak']` (4-tier scale; legacy `mediocre` migrated to `decent`)
- `isRewatchedEntry()`, `getEntryRatingKey()`, single-rating rewatch enforcement, `pickBestMediaMatch()`, `validMediaId()`

---

### Android Native Layer (`android/` & `capacitor.config.json`)
- **`capacitor.config.json`**:
  - `appId: "com.atomyn.logger"`, `appName: "Logger"`, `webDir: "www"`, `server.androidScheme: "https"`
  - `plugins.FirebaseAuthentication`: `{ skipNativeAuth: false, providers: ["google.com"] }`
  - `plugins.SystemBars`: `{ insetsHandling: "disable", style: "DARK" }` — prevents Capacitor 8 `SystemBars` CSS passthrough from letting the top logo overlap the Android status bar on API 35/36 or flipping bar icons black in phone Light Mode.
- **`MainActivity.java`**:
  1. `ensureFirebaseInitialized()`: Safely initializes default `FirebaseApp` before `super.onCreate()` if `FirebaseApp.getApps(this).isEmpty()` (so `google-services`-free builds still boot without crashing).
  2. `configureSystemWindow()`: Applies `#0d0d0f` window/status/navigation bars, `SOFT_INPUT_ADJUST_RESIZE`, and `ViewCompat.setOnApplyWindowInsetsListener` on `android.R.id.content` for `systemBars() | displayCutout()` and `ime()` returning `WindowInsetsCompat.CONSUMED`.
  3. `enableHighRefreshRate()`: Called on `onCreate()`, `onAttachedToWindow()`, and `onResume()`; selects the highest `Display.Mode` refresh rate matching native resolution (`preferredDisplayModeId`) and sets `View.REQUESTED_FRAME_RATE_CATEGORY_HIGH` on Android 15+ (`API 35+`) for `WebView` + `DecorView`.
- **`android/variables.gradle`**: Sets `rgcfaIncludeGoogle = true`, `androidxCredentialsVersion = '1.3.0'`, `androidxCredentialsPlayServicesAuthVersion = '1.3.0'`.

---

### `server.js` (Local Dev Only) & `worker/src/index.js` (Production API)
- `server.js` serves static files + proxies `/api/*` on `http://localhost:8080`.
- `worker/src/index.js` serves `/api/health`, `/api/search/{movie,tv,collection,game}`, `/api/{movie,tv,game}/:id`, `/api/movie/collection/:id`, `/api/image`.
- `/api/movie/collection/:id` MUST remain matched before `/api/movie/:id`.

---

## Development, Build & Release Workflows

### Dual-Platform Release Rule (CRITICAL)
Whenever the user asks to apply or publish **"the update"** (or requests a production fix/feature release), **ALWAYS ship updates to BOTH platforms**:
1. **Web PWA** (`origin/main` -> GitHub Pages via `.github/workflows/pages-and-fdroid.yml`), including `sw.js` / `index.html`.
2. **Android APK (`com.atomyn.logger`)** — bump `versionCode` + `versionName`, sync `www/`, build & verify the signed APK, publish the GitHub Release, and verify the custom F-Droid repo (`/fdroid/repo/index-v2.json`).

### Local Development
```powershell
node server.js            # Local Web + API dev server at http://localhost:8080
```

> **Windows PowerShell Note**: Execution policy blocks `.ps1` npm wrappers (`npm.ps1`). Always invoke `C:\Program Files\nodejs\npm.cmd` and `C:\Program Files\nodejs\npx.cmd`.

### Deploying Frontend Web Changes Only (Emergency / Explicit Web-Only Request)
1. Verify JS syntax in `index.html` via Node `vm.Script`.
2. Push changes to `origin/main` — `.github/workflows/pages-and-fdroid.yml` automatically deploys Web PWA + preserves `/fdroid/repo`.

### Deploying Cloudflare Worker Changes
```powershell
cd worker
C:\Program Files\nodejs\npm.cmd run deploy    # runs wrangler deploy
```

### Publishing an Android APK + Web Update (`vX.Y.Z`)
Whenever `index.html`, `sw.js`, or `android/` changes (and on every **"the update"** request):
1. **Bump version numbers in 5 places**:
   - `android/app/build.gradle`: increment `versionCode` (+1) and `versionName` (`"X.Y.Z"`)
   - `package.json`: `"version": "X.Y.Z"`
   - `index.html`: `NATIVE_APP_VERSION = 'X.Y.Z'` and `#checkUpdateSub` text
   - `README.md`: latest APK version reference (if referenced)
   - `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`: concise release notes
2. **Update Vault docs**: `LOGGER-VAULT/CURRENT-TASK.md`, `LOGGER-VAULT/CHANGELOG.md`, `LOGGER-VAULT/CURRENT-STATE.md`.
3. **Run the automated release publisher**:
   ```powershell
   C:\Program Files\nodejs\npm.cmd run apk:publish
   ```
   (`scripts/release-apk.ps1` sets `JAVA_HOME`/`ANDROID_HOME`, runs `sync-www.js` + `npx cap sync android` + `gradlew.bat assembleRelease`, cleans old `dist/*.apk`, verifies signature via `apksigner`, commits, tags `vX.Y.Z`, pushes `main` + tag, creates GitHub Release `vX.Y.Z` `--latest`, and prunes superseded GitHub Releases).
4. **Verify Live CI**: Confirm `.github/workflows/pages-and-fdroid.yml` succeeds (deploying BOTH Web PWA and `/fdroid/repo`), and verify `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json` serves the new `versionCode`.

---

## Signing Fingerprints, Secrets & Endpoints

- **APK Release Keystore (`android/logger-release.jks` + `android/keystore.properties`, GITIGNORED — keep local backup!)**:
  - Package: `com.atomyn.logger`
  - **Release SHA-1** (registered in Firebase Console `movie-logs`): `46:78:69:C2:4B:F7:D3:57:E0:0C:C5:3C:6C:D4:16:6B:49:0C:F9:AB`
  - **Debug SHA-1** (also registered in Firebase Console): `44:50:D7:20:14:A1:32:7F:DF:B4:DD:E2:9C:E6:11:D9:F0:96:BB:BA`
  - Web OAuth Client ID (`default_web_client_id` from `google-services.json`): `966109923364-u5ae4ol7ui8uqqbo94vo76q4ug68rl2p.apps.googleusercontent.com`
- **Custom F-Droid Repo Keystore (`fdroid/repo-keystore.p12`, GITIGNORED, stored in GitHub Secrets `FDROID_KEYSTORE_B64`, `FDROID_KEYSTORE_PASS`, `FDROID_KEY_PASS`, `FDROID_KEY_ALIAS`)**:
  - **SHA-256 Repo Fingerprint**: `A645081C216FB21B849AD6F3FFE66E638C536DFD74842C9B81B046E211796916`
- **Cloudflare Worker Secrets** (via `wrangler secret put` / gitignored `worker/.dev.vars`):
  - `TMDB_API_KEY`, `TWITCH_CLIENT_ID`, `TWITCH_CLIENT_SECRET`, `RAWG_API_KEY` (legacy)

---

## Things That Must Not Be Broken

- `API_BASE` `!IS_NATIVE_APP` auto-switch logic (`https://logger-proxy.ignoredatom.workers.dev` in APK & GitHub Pages; `''` on local browser dev)
- Native Google Sign-In (`performGoogleSignIn()` + `MainActivity.ensureFirebaseInitialized()`) & Firebase `onAuthStateChanged` / Firestore sync
- `SystemBars` (`insetsHandling: "disable"`, `style: "DARK"`) + `MainActivity` `WindowInsetsCompat` padding (prevents top logo status-bar overlap)
- `MainActivity.enableHighRefreshRate()` (peak refresh rate selection + Android 15+ `REQUESTED_FRAME_RATE_CATEGORY_HIGH`)
- `openModal()`, Info/Deep Card exact identity resolution (`pickBestMediaMatch()`, `validMediaId()`), Single-rating rewatch rule, Collection timeline, Universal search
- Native file/share/clipboard bridges (`nativeSaveOrShareFile`, `copyTextUnified`) and hardware Back handler (`initNativeBackHandler`)
- `NATIVE_APP_VERSION` sync with `build.gradle` `versionName` + `versionCode` (required for In-App Updater, Obtainium, and F-Droid `index-v2.json`)
- GitHub Pages dual workflow (`pages-and-fdroid.yml` + `prune-releases.yml` keeping Web PWA + `/fdroid/repo` live together)
- Never commit `android/logger-release.jks`, `android/keystore.properties`, `fdroid/repo-keystore.p12`, `fdroid/config.yml`, `worker/.dev.vars`, or `dist/*.apk`
- Never change `OWNER_UID`

---

ATOMYN — Logger v2.1.8 (`com.atomyn.logger`)
