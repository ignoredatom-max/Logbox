# AGENTS.md — Logbox

> [!IMPORTANT]
> **PERMANENT ARCHITECTURAL VAULT**:
> The complete architectural map, component specifications, ADRs, and second brain for Logbox reside in the Obsidian vault at:
> 👉 **`LOGGER-VAULT/AI-START-HERE.md`**
>
> All AI coding assistants starting a fresh session must first consult `LOGGER-VAULT/AI-START-HERE.md`, `LOGGER-VAULT/LOGGER-CONTEXT.md`, `LOGGER-VAULT/CURRENT-TASK.md`, `LOGGER-VAULT/CURRENT-STATE.md`, and (for mobile/release work) `LOGGER-VAULT/06 - Infrastructure and Deployment/Android APK and F-Droid.md` before modifying application code.

> Technical reference for AI agents continuing work on this project.
> Based on the verified `v2.2.28` codebase. Do not invent features.

---

## What Is This Project?

**Logbox** is a personal media diary **PWA + Native Android App** (`com.atomyn.logger`) created by **Aditya Kachare (Logbox)**.
Users log movies, TV series (with per-season tracking), and video games they have watched or played, rate them (4-tier scale or unrated), write reviews, organize watchlists & upcoming countdowns, inspect analytics, and explore a full-screen monthly calendar and poster wall.

The app runs across the **Web PWA** (GitHub Pages) and the offline-bundled **Capacitor 8 Android APK** (GitHub Releases + custom F-Droid repo + Obtainium). Signed-in users get their own private Cloud Firestore database (`users/{uid}/entries` and `users/{uid}/meta/*`). Visitors can view another user's diary via `?u=<uid>`, test in Guest mode (`?guest=1`), or inspect curated titles via in-app **Dev Mode** (`activateDevMode()`).

- **Live Web App:** https://ignoredatom-max.github.io/Logbox/
- **Custom F-Droid Repo:** https://ignoredatom-max.github.io/Logbox/fdroid/ (`repo` URL: `.../fdroid/repo`)
- **Latest APK Release:** https://github.com/ignoredatom-max/Logbox/releases/latest
- **API Worker:** https://logger-proxy.ignoredatom.workers.dev
- **Git Repo:** https://github.com/ignoredatom-max/Logbox.git (branch: `main`)
- **License:** MIT (`LICENSE`)

---

## Architecture

```
Logbox/
├── index.html                  ← Entire frontend (28,242 lines): CSS, HTML overlays/pages, Firebase SDK, app state & Capacitor bridges
├── sw.js                       ← Service Worker (116 lines, SW_CACHE = 'logbox-cache-v2228'): CDN + fonts + PWA shell caching
├── server.js                   ← Node.js local dev server & API proxy (port 8080, LAN IP preview)
├── package.json                ← Capacitor 8 plugins and APK sync/build/publish scripts (v2.2.28)
├── capacitor.config.json       ← Capacitor config (com.atomyn.logger, backgroundColor #111318, SystemBars dark/disable, Google auth)
├── manifest.json               ← PWA manifest (icons, standalone display, theme_color #111318, background_color #191C20)
├── icon-192.png / icon-512.png ← App icons (512 used for Android mipmaps & Fastlane icon)
├── logo.png                    ← Wordmark graphic asset
├── Patchnotes.txt              ← Complete chronological user-facing changelog (v1.0.0 -> v2.2.28)
├── README.md                   ← User overview & install methods (Direct APK, F-Droid, Obtainium, Web PWA)
├── .gitignore                  ← Excludes secrets, keystores (*.jks, *.p12, keystore.properties), dist/, www/, worker/.dev.vars
├── .github/workflows/
│   ├── pages-and-fdroid.yml    ← Deploys Web PWA (_site/) + signed F-Droid repo (/fdroid/repo) to GitHub Pages on main push
│   └── prune-releases.yml      ← Keeps latest 1 GitHub Release on release publish & triggers F-Droid Pages refresh
├── scripts/
│   ├── sync-www.js             ← Copies index.html, manifest.json, sw.js, icon-192.png, icon-512.png, logo.png -> www/
│   └── release-apk.ps1         ← End-to-end signed APK build, apksigner verify, git commit/tag/push, GH Release & prune
├── android/                    ← Capacitor 8 Android Gradle project (com.atomyn.logger)
│   ├── variables.gradle        ← minSdk 24, compile/target 36, rgcfaIncludeGoogle = true, Credentials 1.3.0
│   ├── keystore.properties     ← GITIGNORED release keystore credentials (MUST back up for machine moves)
│   ├── logger-release.jks      ← GITIGNORED APK release signing keystore (MUST back up for machine moves)
│   └── app/
│       ├── build.gradle        ← versionCode 37 / versionName "2.2.28", release signingConfig, google-services plugin
│       ├── google-services.json← Tracked Firebase Android config (OAuth SHA-1s & default_web_client_id)
│       └── src/main/
│           ├── AndroidManifest.xml ← MainActivity, PosterWidgetProvider, PosterRotateJobService, PosterContentProvider, LogboxReminderReceiver, <queries>
│           ├── java/com/atomyn/logger/
│           │   ├── MainActivity.java           ← Insets/edge-to-edge bleed, 90-144Hz ARR, PixelCopy resume veil, LoggerNativeBridge
│           │   ├── PosterWidgetProvider.java   ← 2:3 Android home-screen poster widget provider & tap handlers
│           │   ├── PosterWidgetManager.java    ← Non-repeating shuffled cyclic poster deck + full-deck cache prewarm
│           │   ├── PosterRotateJobService.java ← Periodic background widget rotation job
│           │   ├── PosterContentProvider.java  ← High-res JPEG ContentProvider for Android launcher widget
│           │   ├── LogboxReminderManager.java  ← AlarmManager scheduler (10:00 AM planned watches, 3-slot release alerts)
│           │   └── LogboxReminderReceiver.java ← Native notification dispatch & persistent Dismiss action receiver
│           └── res/            ← Dark #111318/#191C20 styles, adaptive icons, widget XML layout, splash drawables
├── fdroid/
│   ├── index.html              ← F-Droid repo landing page (__FDROID_FINGERPRINT__ replaced at CI build time)
│   ├── metadata/com.atomyn.logger.yml ← App metadata for fdroidserver
│   └── repo-keystore.p12       ← GITIGNORED persistent F-Droid index signing keystore (mirrored in GitHub Secrets)
├── fastlane/metadata/android/en-US/ ← Store listing & changelogs/<versionCode>.txt (through 37.txt)
├── worker/
│   ├── src/index.js            ← Cloudflare Worker production API router (926 lines)
│   ├── src/search-engine.js    ← Daily KV index, acronym/trigram/Jaro-Winkler & Indian phonetic fuzzy search (1,351 lines)
│   ├── wrangler.jsonc          ← Wrangler config (SEARCH_INDEX KV namespace + daily 04:00 UTC reindex cron)
│   └── .dev.vars               ← GITIGNORED local TMDB/Twitch secrets (MUST back up for local Worker dev)
└── LOGGER-VAULT/               ← Permanent Obsidian Second Brain (architecture, ADRs, component specs, handoffs)
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | Vanilla HTML/CSS/JS — single `index.html` (`28,242` lines), no bundler, no framework |
| Typography & Palette | Permanent classic editorial serif pairing: **Playfair Display** (`--font-brand` / `--font-display`) + **Source Serif 4** (`--font-sans` & `--font-mono`); dark slate canvas `#191C20` & chrome `#111318` |
| Mobile Wrapper | Capacitor 8 (`@capacitor/core`, `@capacitor/android`, `@capacitor-firebase/authentication`, `@capacitor/app`, `@capacitor/clipboard`, `@capacitor/filesystem`, `@capacitor/share`) |
| Android Toolchain | JDK 21 (Eclipse Temurin), Android SDK (`platforms;android-36`, `build-tools;36.0.0`), Gradle `8.14.3` |
| Auth & Database | Firebase `10.12.0`: Authentication (`signInWithPopup` on Web; native Google Credential Manager -> `signInWithCredential` in APK) + Firestore (`persistentLocalCache` IndexedDB) + `localStorage` (`lgr_last_uid`, `lgr_cache_<uid>`) |
| API Proxy & Search | Cloudflare Worker (`worker/src/index.js` + `worker/src/search-engine.js` + `SEARCH_INDEX` KV + daily cron) routing TMDB API v3 & IGDB API v4 (Twitch OAuth) |
| Native Extras | Android `2:3` cyclic Poster Widget (`PosterWidget*`), daytime Planned Watch & 3-slot Release Notifications (`LogboxReminder*`), translucent frosted-glass dock, GPU spring solver (`animateBoundSpringPill()`), 4:00 AM diary day cutoff, FLIP transitions & Undo delete toast |
| Hosting & Updates | GitHub Pages (`_site/` = Web PWA + `/fdroid/repo` via `fdroidserver`), GitHub Releases (latest 1 auto-pruned), Obtainium, In-App Updater |
| Local Dev | `server.js` (Node.js, port `8080`, static files + `/api/*` fallback/proxy) |

---

## Important Key Code Contracts (`index.html`, Android & Worker)

- **`API_BASE` Dual Routing (`index.html`)**: Checks `!IS_NATIVE_APP` before mapping `localhost`/`127.0.0.1`/LAN IPs to `''`, guaranteeing Capacitor (`https://localhost`) always hits `https://logger-proxy.ignoredatom.workers.dev`.
- **Google Auth & Share Bridges (`index.html`)**: `performGoogleSignIn()` / `signOutUnified()`, `nativeSaveOrShareFile()`, `copyTextUnified()` (`https://ignoredatom-max.github.io/Logbox/` in APK), and `initNativeBackHandler()` (`@capacitor/app` `backButton` z-order close stack).
- **Sticky Headers & GPU Motion (`index.html`)**:
  - `body { overflow-x: hidden; overflow-x: clip; }`: preserves `position: sticky` on `.month-header` (`z-index: 50`, `-1px` tuck beneath `#logStickyHeader` + `syncStickyTopNow()`).
  - `activateAppPage()` + `playPageSwitchAnim()` (`195ms` WAAPI `fill: 'none'`) separate DOM re-render from GPU page transitions.
  - `animateBoundSpringPill()` uses GPU `scaleX` + `translate3d` inside `overflow: hidden` tracks across `#navIndicator`, `.seg-indicator`, `#ratingIndicator`, `.stats-filter-indicator`, and `.act-range-indicator` (zero per-frame width reflows inside frosted `backdrop-filter`).
- **Media Rules & Counters (`index.html`)**:
  - **4-tier Rating Scale + Optional Unrated**: `RATINGS = ['skip', 'decent', 'excellent', 'peak']`, or `-1` (`Unrated`).
  - **Single-Rating Rewatch Rule**: `isRewatchedEntry()`, `getEntryRatingKey()`, editing existing entries (`editId != null`) never locks behind `#dupBanner` unless explicitly marked `rewatched` / `started`.
  - **Unified Counters**: `getUniqueMediaCounts()`, `countUniquePeakMedia()`, and `shouldDisplayInLog()` keep main header `#ct`, Stats, Activity, and Public Profiles identical (`no duplicates`).
  - **4:00 AM Diary Day Boundary**: `toDiaryDate()` / `getDiaryNow()` / `dateToMidnightTs()`.
  - **Per-Season Series, TBA Upcoming & Planning**: Per-season watchlists/upcoming countdowns (`season`/`lastSeason`, `${tmdbId}_sN`), undated `TBA` titles sorted last, planned watch dates & calendar future releases, and 5s `"Removed from Diary [Undo]"` delete toast.
  - **Version Constants**: Keep `NATIVE_APP_VERSION` (`L11812`), `#checkUpdateSub` (`L11311`), `package.json`, `android/app/build.gradle` (`versionCode` + `versionName`), `sw.js` `SW_CACHE`, `fastlane/metadata/android/en-US/changelogs/<vc>.txt`, `Patchnotes.txt`, and `LOGGER-VAULT/` synchronized on every release.
- **Android Native Layer (`MainActivity.java` & `capacitor.config.json`)**:
  - `SystemBars`: `{ insetsHandling: "disable", style: "DARK" }` alongside transparent edge-to-edge status bar cover bleed (hero backdrops extend behind status icons while collapsing dark `.deep-sticky-hdr` covers scrolled content cleanly) + synchronous `--native-safe-top` CSS variable.
  - `PixelCopy` resume snapshot veil (`captureResumeSnapshot()`, `showResumeSnapshotOverlay()`) eliminates black/blank flashes after long background pauses.
  - Native IME bridge (`setupNativeImeBridge()`, `__onNativeImeVisibility`, `__onNativeImeHidden`) hides the bottom navbar behind the soft keyboard and supports single-back dismissal.
  - `enableHighRefreshRate()` locks highest native `Display.Mode` + Android 15+ `REQUESTED_FRAME_RATE_CATEGORY_HIGH`.
- **Cloudflare Worker (`worker/src/index.js` & `worker/src/search-engine.js`)**:
  - Serves `/api/health`, `/api/search/universal`, `/api/search/{movie,tv,collection,game}`, `/api/search/{event,metrics,reindex}`, `/api/{movie,tv,person,game}/:id`, `/api/movie/collection/:id` *(matched before `/api/movie/:id`)*, and `/api/image` (supporting TMDB paths, allowlisted `?url=` proxy, and `notaint=1`).

---

## Development, Build & Release Workflows

### Dual-Platform Release Rule (CRITICAL)
Whenever the user asks to apply or publish **"the update"** (or requests a production fix/feature release), **ALWAYS ship updates to BOTH platforms**:
1. **Web PWA** (`origin/main` -> GitHub Pages via `.github/workflows/pages-and-fdroid.yml`), including `index.html` & `sw.js`.
2. **Android APK (`com.atomyn.logger`)** — bump `versionCode` + `versionName`, sync `www/`, build & verify the signed APK, publish GitHub Release, and verify `/fdroid/repo/index-v2.json`.

> **Windows PowerShell 5.1 Rules**: PowerShell execution policy blocks `npm.ps1`, and PS 5.1 has no `&&`. Always invoke `& 'C:\Program Files\nodejs\npm.cmd'` / `& 'C:\Program Files\nodejs\npx.cmd'` and separate steps with `; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }`.

### Local Development & Verification
```powershell
node server.js            # Local Web + API dev server at http://localhost:8080 (prints LAN URLs)
node -c sw.js             # Check Service Worker syntax
```
For `index.html`, verify all 4 `<script>` blocks (including `<script type="module">`) with:
```powershell
node --experimental-vm-modules -e "const fs=require('fs'), vm=require('vm'); const html=fs.readFileSync('index.html','utf8'); const re=/<script\b([^>]*)>([\s\S]*?)<\/script>/gi; let m, idx=0, count=0; while((m=re.exec(html))){ idx++; const attrs=m[1], code=m[2]; if(/src\s*=/.test(attrs) || !code.trim()) continue; count++; if(/type\s*=\s*.?module/i.test(attrs)){ new vm.SourceTextModule(code, {identifier:'script-'+idx}); } else { new vm.Script(code, {filename:'script-'+idx+'.js'}); } } console.log('Syntax OK scripts:', count);"
```

### Deploying Cloudflare Worker Changes
```powershell
cd worker
& 'C:\Program Files\nodejs\npm.cmd' run deploy    # runs wrangler deploy
```

### Publishing an Android APK + Web Update (`vX.Y.Z`)
1. **Bump versions & notes**:
   - `android/app/build.gradle`: `versionCode` (+1), `versionName "X.Y.Z"`
   - `package.json`: `"version": "X.Y.Z"`
   - `sw.js`: `SW_CACHE = 'logbox-cache-vXXXX'`
   - `index.html`: `NATIVE_APP_VERSION = 'X.Y.Z'` & `#checkUpdateSub` (`Installed vX.Y.Z · check GitHub Releases`)
   - `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`: concise release notes
   - `Patchnotes.txt`: prepend user-facing release entry
   - Vault docs: `LOGGER-VAULT/CURRENT-TASK.md`, `LOGGER-VAULT/CHANGELOG.md`, `LOGGER-VAULT/CURRENT-STATE.md`
2. **Run release script**:
   ```powershell
   & 'C:\Program Files\nodejs\npm.cmd' run apk:publish
   ```
   (`scripts/release-apk.ps1` updates `www/`, syncs Capacitor, builds `assembleRelease`, verifies via `apksigner`, commits, tags `vX.Y.Z`, pushes `main` + tag, creates `--latest` GitHub Release, and prunes superseded releases.)
3. **Verify Live CI**: Watch `Deploy Pages & F-Droid Repo` & `Prune Old Releases & Refresh F-Droid Repo` finish `success`, confirm PWA `sw.js`, and verify `https://ignoredatom-max.github.io/Logbox/fdroid/repo/index-v2.json` serves the new `versionCode`.

---

## Signing Fingerprints, Secrets & Machine Migration Checklist

- **Gitignored Files Required When Moving to a New Machine (Back Up Manually!)**:
  1. `android/logger-release.jks` + `android/keystore.properties` (Release APK keystore; SHA-1 registered in Firebase: `46:78:69:C2:4B:F7:D3:57:E0:0C:C5:3C:6C:D4:16:6B:49:0C:F9:AB`)
  2. `fdroid/repo-keystore.p12` (F-Droid repo keystore; SHA-256 fingerprint: `A645081C216FB21B849AD6F3FFE66E638C536DFD74842C9B81B046E211796916`, also stored in GitHub Secrets `FDROID_KEYSTORE_B64`, `FDROID_KEYSTORE_PASS`, `FDROID_KEY_PASS`, `FDROID_KEY_ALIAS`)
  3. `worker/.dev.vars` (`TMDB_API_KEY`, `TWITCH_CLIENT_ID`, `TWITCH_CLIENT_SECRET`, `RAWG_API_KEY` legacy)
- **Tracked Firebase Config**: `android/app/google-services.json` (`default_web_client_id`: `966109923364-u5ae4ol7ui8uqqbo94vo76q4ug68rl2p.apps.googleusercontent.com`; Debug SHA-1: `44:50:D7:20:14:A1:32:7F:DF:B4:DD:E2:9C:E6:11:D9:F0:96:BB:BA`)
- **Required Toolchain on Any Dev Machine**: JDK 21 (update `scripts/release-apk.ps1` if install path changes), Android SDK (`platforms;android-36`, `build-tools;36.0.0`), Node.js, GitHub CLI (`gh auth login`), Cloudflare Wrangler (`npx wrangler login`).
- **Never Change `OWNER_UID`** (`'kFMRmHi4hzakOaQFx7ccanUsIbl1'`) and **never commit** `*.jks`, `*.p12`, `keystore.properties`, `fdroid/config.yml`, `worker/.dev.vars`, or `dist/*.apk`.

---

Logbox v2.2.28 (`com.atomyn.logger`)
