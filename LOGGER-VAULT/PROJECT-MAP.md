# 🗺️ Project Map — Codebase Topology & Verified Line Index

> **Tag**: `#topology` `#code-map` `#architecture`
> **Verified Against**: `v2.1.8` (`versionCode 7`, November 2026)
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[LOGGER-CONTEXT]], [[System Architecture]]

This document maps the real file layout, verified line ranges in `../index.html` (**17,457 lines**), `../sw.js` (**99 lines**), `../android/app/src/main/java/com/atomyn/logger/MainActivity.java` (**194 lines**), and `../worker/src/index.js` (**733 lines**).

---

## 1. Repository Directory Structure

```text
Project-FlickShelft/
│
├── index.html                           # Single-file SPA (17,457 lines): CSS, HTML, Firebase, UI, Splash, Capacitor bridges
├── sw.js                                # Service Worker (99 lines): SW_CACHE = 'logger-cache-v218'
├── server.js                            # Node.js local dev server & API proxy (port 8080, zero npm deps)
├── package.json                         # Capacitor 8 plugins + sync/apk:build/apk:publish scripts (version 2.1.8)
├── capacitor.config.json                # Capacitor 8 config (com.atomyn.logger, https scheme, SystemBars disable + DARK)
├── manifest.json                        # PWA web manifest (standalone display, #0d0d0f theme, 192/512 icons)
├── icon-192.png / icon-512.png          # App icons (512 used for mipmap generation & Fastlane store icon)
├── logo.png                             # Wordmark asset (header, share card, #launchSplash)
├── AGENTS.md / GEMINI.md                # AI workspace rules and vault entrypoint pointers
├── README.md                            # User guide: APK download, custom F-Droid repo, Obtainium, Web PWA
├── LICENSE                              # MIT License
│
├── scripts/
│   ├── sync-www.js                      # Copies web assets (incl. sw.js) into www/ before `npx cap sync android`
│   └── release-apk.ps1                  # Sets JDK 21 / SDK 36 env -> sync -> assembleRelease -> apksigner -> git push -> GH release -> prune
│
├── android/
│   ├── variables.gradle                 # minSdk 24, compile/target 36, rgcfaIncludeGoogle = true, Credentials 1.3.0
│   ├── keystore.properties              # GITIGNORED release keystore credentials
│   ├── logger-release.jks               # GITIGNORED release signing keystore (SHA-1: 46:78:69:C2:...)
│   └── app/
│       ├── build.gradle                 # versionCode 7, versionName "2.1.8", release signingConfig
│       ├── google-services.json         # Firebase config (`movie-logs`, SHA-1s, default_web_client_id)
│       └── src/main/
│           ├── AndroidManifest.xml      # MainActivity, FileProvider, INTERNET, hardwareAccelerated="true"
│           ├── java/com/atomyn/logger/MainActivity.java  # 194 lines: Firebase fallback, Insets, ARR, LoggerNativeBridge
│           └── res/                     # Dark #0d0d0f styles, adaptive launcher icons, splash, file_paths.xml
│
├── .github/workflows/
│   ├── pages-and-fdroid.yml             # Builds PWA (_site/) + signed F-Droid repo (_site/fdroid/repo) -> GitHub Pages
│   └── prune-releases.yml               # Prunes old GitHub Releases (keeps latest 1) & triggers pages-and-fdroid.yml
│
├── fdroid/
│   ├── index.html                       # F-Droid landing page (__FDROID_FINGERPRINT__ substituted in CI)
│   ├── metadata/com.atomyn.logger.yml   # F-Droid app metadata
│   └── repo-keystore.p12                # GITIGNORED repo signing key (mirrored in GitHub Secrets)
│
├── fastlane/metadata/android/en-US/     # Store listing + per-versionCode release notes (`changelogs/7.txt`)
├── dist/                                # GITIGNORED output directory for verified signed APKs (`Logger-v2.1.8.apk`)
│
├── worker/
│   ├── src/index.js                     # Cloudflare Worker edge proxy (733 lines)
│   ├── wrangler.jsonc                   # Cloudflare Wrangler deploy config
│   ├── package.json                     # Wrangler devDependency
│   └── .dev.vars                        # GITIGNORED local secrets (TMDB/Twitch)
│
└── LOGGER-VAULT/                        # Obsidian Second Brain knowledge base (~65+ notes)
```

---

## 2. Anatomy of `../index.html` (`17,457` Lines — Verified Anchors)

### 2A. `<head>` & CSS (`L1 – L6225`)

| Section | Exact Line Range | Key Symbols / Responsibilities | Related Note |
|---|---|---|---|
| **HTML `<head>` & Meta/PWA** | `L1 – L46` | Viewport (`interactive-widget=resizes-content`), OpenGraph/Twitter tags, favicons, deferred `html2canvas` `1.4.1`, early `sw.js` registration (`L33`), synchronous `?u=` `is-public-profile` gate (`L38–L45`) | [[Application Shell]] |
| **`:root` Tokens & Body Reset** | `L48 – L105` | Early `.is-public-profile` gate (hides `.nav`, `#page-log`, `#launchSplash`), `:root` colors (`--bg: #0d0d0f` to `--mint`), `body { overflow-x: hidden; overflow-x: clip; }` (`L93`), top RGB hairline accent | [[Design System]] |
| **Bottom Navigation Dock & FAB** | `L106 – L311` | `.nav` (`will-change: transform, opacity`), `.nav-dock` (`overflow: hidden`), `.nav-indicator` white pill (`#ffffff`), `.nav-add-btn` **`64×64` `border-radius: 20px` squircle** (`L275–L310`) | [[Navigation System]] |
| **Calendar (Month, Year Heatmap, All-Time)** | `L312 – L785` | `.cal-toolbar`, `.cal-year-grid` (`3 cols` mobile / `4 cols` desktop `L588–L598`), `.cal-year-tile`, `.cal-mini-days`, `.cal-mini-dot` (`.is-empty`, `.heavy`), `.cal-all-year-card`, `.cal-all-ratio-bar`, `.cal-all-months-strip` | [[Calendar Page]] |
| **Pages & Sticky Headers** | `L786 – L835` | `.page` (`padding-bottom: 110px`), `.sticky-header` (`z-index: 860`, frosted blur, `.is-scrolled`), `.deep-poster`/`.info-poster` fade-in | [[Application Shell]] |
| **Month Headers & Diary Rows** | `L1215 – L1652` | `.month-header` (`top: calc(var(--sticky-top, 96px) - 1px); z-index: 50`, `.month-count`), `.row` Letterboxd row geometry, status pills, `.row-fav-inline` | [[Diary Log Page]] |
| **Add/Edit Modal, Search & Rating Bar** | `L1653 – L2145` | `.overlay` modal container, floating card layout, dropdowns, `.rating-bar` (`46px` height) & `.rating-indicator` (`overflow: hidden`) | [[Add and Edit Entry Modal]] |
| **Watchlist & Settings Sheet UI** | `L2146 – L2373` | `.wl-card` swipe/drag styles, `#settingsSheet` compact UI (`.sheet-card-row`, `2×2` `.sheet-action-grid`, `.sheet-tile`, `.sheet-attr-grid`, white-link `.sheet-attr-card` `L2350–L2362`), zero-delay `.page.on` (`L2371`) | [[Settings and About Modal]] |
| **Share Card & Profile & Public Profile** | `L2374 – L3877` | `#shareOverlay`, canvas backdrop card styling, `#page-profile` stats/activity/picks, `#page-public-profile` | [[Profile Page]] |
| **Deep Info Card & Collection & Search** | `L3878 – L5789` | `#deepOverlay` parallax hero, cast carousel, regional certifications, `#collOverlay` timeline, `#diarySearchOverlay` | [[Deep Media Info Card]] |
| **Movie Wall CSS** | `L5790 – L6145` | `.wall-overlay`, `.wall-stage`, dynamic `--wall-radius` / `--wall-hover-scale`, `.wall-item-ph` & `.wall-item-ph-icon svg` sizing | [[Movie Wall Overlay]] |
| **Launch Splash CSS + Boot Gate Script** | `L6146 – L6261` | `.launch-splash` (`z-index: 99999`), `.launch-splash-glow`, `.launch-accent-bar`, `@media (prefers-reduced-motion: reduce)`, `#launchSplash` markup (`L6227`), inline controller defining `window.__notifyLoggerBootReady` (`MIN_MS=820, MAX_MS=1600`) | [[Application Shell]] |

### 2B. HTML Views, Overlays & Modals (`L6263 – L7437`)

| DOM Container | Line Anchor | Purpose |
|---|---|---|
| `#page-log` | `L6264` | Diary log + `#logStickyHeader` + filter/sort controls |
| `#page-watchlist` | `L6360+` | Watchlist + upcoming release carousel + segmented filter |
| `#page-favs` | `L6380+` | Favourites filtered list |
| `#page-calendar` | `L6408` | Header + `#calViewSeg` (`Month \| Year \| All Time`) + `#calToolbar` + `#calMonthCard` / `#calYearCard` / `#calAllCard` + `#calendarDayEntries` |
| `#page-profile` & `#page-public-profile` | `L6463`, `L6530+` | Personal profile stats/Top Picks + `?u=<uid>` read-only view + `#pubNotFound` |
| `#infoOverlay`, `#diarySearchOverlay`, `#movieWallOverlay`, `#deepOverlay`, `#collOverlay` | `L6630`, `L6700`, `L6720`, `L6776`, `L6965` | Quick info sheet, Universal Search, edge-to-edge Movie Wall, Encyclopedia Deep Card, Franchise Collection timeline |
| `.nav` (`#navAddBtn`) | `L7035` | Floating bottom capsule dock + `#navIndicator` + squircle `#navAddBtn` |
| `#settingsSheet` | `L7094 – L7190` | Auth row, `2×2` SVG tile grid (`Refresh Data`, `Support`, `Download Backup`, `Restore Backup`), APK `#checkUpdateBtn`, TMDB/IGDB `.sheet-attr-card` footer |
| `#overlay` & `#aboutOverlay` | `L7191`, `L7340` | Add/Edit Entry modal + ATOMYN Support/About sheet |

### 2C. Main `<script type="module">` Logic (`L7439 – L17457`)

| Section / Functions | Line Anchors | Responsibilities |
|---|---|---|
| **Firebase Init & Offline Persistence** | `L7439 – L7471` | Imports Firebase `10.12.0`, initializes Firestore `persistentLocalCache` (`persistentMultipleTabManager` -> `persistentSingleTabManager` -> fallback) |
| **Capacitor Native Bridges & In-App Updater** | `L7472 – L7779` | `IS_NATIVE_APP`, `performGoogleSignIn()`, `signOutUnified()`, `copyTextUnified()`, `nativeSaveOrShareFile()`, `initNativeBackHandler()`, `NATIVE_APP_VERSION = '2.1.8'`, `checkNativeAppUpdate()` |
| **Local Cache, `_tabDirty`, `fsLoad()`, Auth** | `L7780 – L8087` | `LAST_UID_KEY`, `_tabDirty`, `renderAllTabs()`, `fsLoad()` diff-check + `Promise.all()`, `fsLoadPublic()`, `onAuthStateChanged` |
| **Routing Constants, Ratings & Poster Errors** | `L8088 – L8370` | `API_BASE` (`!IS_NATIVE_APP`), `RATINGS = ['skip','decent','excellent','peak']`, `isRewatchedEntry()`, `migrateRatings()`, `renderPosterHtml()`, `window.onPosterError` |
| **Diary Log, Watchlist & Calendar Engines** | `L8520 – L9927` | `renderLog()`, `renderWL()`, `renderCalendar()`, **`setCalViewMode()`, `renderCalendarYearView()`, `renderCalendarAllTimeView()`, `computeLongestStreakDays()`, `switchAppPage()` (`210ms` WAAPI)** |
| **Bounded Spring Pill Solver & Seg Indicators** | `L9929 – L10425` | `animateBoundSpringPill()` (`k=240, c=16.2`), `updateNavIndicator()`, `updateSegIndicator()`, `openSheet()`, `window.closeSheet` |
| **Keyboard Dismissal, Modal & Boot Sequence** | `L10945 – L11790` | `dismissKeyboardUnified()`, `_searchFocusTimer`, `openModal()`, `closeModal()`, `syncStickyTopNow()` (`ResizeObserver`), `bootCacheRead()` |
| **Profile, Public Profile, Search & Deep Card** | `L11900 – L16763` | `loadUserProfile()`, `renderProfile()`, `renderPublicProfile()`, `openDiarySearch()`, `closeDiarySearch()`, `openDeepCard()`, `closeDeepCard()`, `pickBestMediaMatch()`, `window.*` exports |
| **Movie Wall Engine & Asset Warm-Up** | `L16764 – L17457` | `getWallProxyUrl()`, `getOptimizedPosterUrl()`, `onWallPosterError()`, `openMovieWall()`, `renderMovieWall()`, `shareMovieWall()` (`notaint=1`), `warmAppAssetsInBackground()` (`48` posters) & `__notifyLoggerBootReady()` call |

---

## 3. Anatomy of `../sw.js` (`99` Lines)

| Rule / Listener | Lines | Behavior |
|---|---|---|
| `SW_CACHE = 'logger-cache-v218'` | `L1 – L15` | Pre-caches shell (`./`, `./index.html`, `./manifest.json`, `./icon-192.png`, `./icon-512.png`, `./logo.png`) + immutable CDN libs (Firebase `10.12.0` + `html2canvas` `1.4.1`) |
| `install` & `activate` | `L24 – L41` | `skipWaiting()`, `clients.claim()`, purges any older `SW_CACHE` keys |
| Immutable CDN Handler | `L50 – L62` | **Cache-First** for Firebase `10.12.0` & `html2canvas 1.4.1` -> eliminates CDN roundtrips on Web PWA cold boot |
| Capacitor Bypass | `L64 – L65` | Immediately skips interception when `url.hostname === 'localhost' && !url.port` (Capacitor APK serves files directly from APK assets) |
| Cross-Origin / API / F-Droid Exclusions | `L68 – L70` | Never intercepts external origins (`worker`, Firestore, TMDB, IGDB), `/api/*`, or `/fdroid/*` |
| Static Assets vs App HTML Shell | `L73 – L98` | Images/manifest use Cache-First + silent revalidate; HTML navigation uses **Network-First** online with Cache fallback offline |

---

## 4. Anatomy of `../android/app/src/main/java/com/atomyn/logger/MainActivity.java` (`194` Lines)

| Method | Lines | Responsibility |
|---|---|---|
| `onCreate()` / `onAttachedToWindow()` / `onResume()` | `L24 – L42` | Calls `ensureFirebaseInitialized()` before `super.onCreate()`, then `configureSystemWindow()`, `enableHighRefreshRate()`, `setupNativeImeBridge()` |
| `enableHighRefreshRate()` | `L49 – L91` | Picks highest `Display.Mode` matching physical resolution (`preferredDisplayModeId`) + API 35+ `REQUESTED_FRAME_RATE_CATEGORY_HIGH` on `DecorView` & `WebView` |
| `ensureFirebaseInitialized()` | `L98 – L118` | Safely initializes default `FirebaseApp` programmatically if `google-services.json` is absent |
| `configureSystemWindow()` | `L121 – L151` | Dark `#0d0d0f` bars, `SOFT_INPUT_ADJUST_RESIZE`, dark icon appearance (`setAppearanceLightStatusBars(false)`), and `WindowInsetsCompat` padding (`systemBars() \| displayCutout() \| ime()`) returning `WindowInsetsCompat.CONSUMED` |
| `setupNativeImeBridge()` & `hideSoftKeyboardNative()` | `L157 – L193` | Exposes `window.LoggerNativeBridge.hideKeyboard()` to JS; dismisses IME via `InputMethodManager` (focused view, `WebView`, `DecorView`) AND `WindowInsetsControllerCompat.hide(ime())` |

---

## 5. Anatomy of `../worker/src/index.js` (`733` Lines) & `../server.js`

- **Cloudflare Worker Routes**: `/api/health`, `/api/search/movie`, `/api/search/tv`, `/api/search/collection`, `/api/search/game`, `/api/movie/collection/:id` *(must precede `/api/movie/:id`)*, `/api/movie/:id`, `/api/tv/:id`, `/api/game/:id`, and `/api/image` (supports `notaint=1` for Canvas CORS + TMDB `image.tmdb.org` proxy).
- **`server.js` (`port 8080`)**: Serves static root files, forwards `/api/*` to local mock fallbacks or `logger-proxy.ignoredatom.workers.dev`, and prints LAN IP URLs for device testing.
