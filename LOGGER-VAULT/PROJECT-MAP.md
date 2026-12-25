# 🗺️ Project Map — Codebase Topology & Verified Line Index

> **Tag**: `#topology` `#code-map` `#architecture`
> **Verified Against**: `v2.2.25` (`versionCode 34`, December 2026)
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[LOGGER-CONTEXT]], [[CURRENT-STATE]], [[System Architecture]]

This document maps the real file layout and verified line anchors in `../index.html` (**28,168 lines**), `../sw.js` (**116 lines**), the 7 Java classes under `../android/app/src/main/java/com/atomyn/logger/`, `../worker/src/index.js` (**926 lines**), `../worker/src/search-engine.js` (**1,351 lines**), and `../server.js` (**745 lines**).

---

## 1. Repository Directory Structure

```text
Logbox/
│
├── index.html                           # Single-file SPA (28,168 lines): CSS, HTML, Firebase, UI, Splash, Capacitor bridges
├── sw.js                                # Service Worker (116 lines): SW_CACHE = 'logbox-cache-v2225'
├── server.js                            # Node.js local dev server & API proxy (745 lines, port 8080, LAN IP preview)
├── package.json                         # Capacitor 8 plugins + sync/apk:build/apk:publish scripts (version 2.2.25)
├── capacitor.config.json                # Capacitor 8 config (com.atomyn.logger, https scheme, backgroundColor #111318, SystemBars disable + DARK)
├── manifest.json                        # PWA web manifest (standalone display, #111318 theme / #191C20 background, 192/512 icons)
├── icon-192.png / icon-512.png          # App icons (512 used for Android mipmaps & Fastlane store icon)
├── logo.png                             # Wordmark graphic asset
├── AGENTS.md / GEMINI.md / .antigravityrules # Root AI entry points & rules
├── Patchnotes.txt                       # User-facing release history (637 lines, v1.0.0 -> v2.2.25)
├── README.md                            # Public README: APK download, custom F-Droid repo, Obtainium, Web PWA
├── LICENSE                              # MIT License
│
├── scripts/
│   ├── sync-www.js                      # Copies index.html, manifest.json, sw.js, icon-192.png, icon-512.png, logo.png -> www/
│   └── release-apk.ps1                  # Sets JDK 21 / SDK 36 env -> sync -> assembleRelease -> apksigner -> git push -> GH Release -> prune
│
├── android/
│   ├── variables.gradle                 # minSdk 24, compile/target 36, rgcfaIncludeGoogle = true, Credentials 1.3.0
│   ├── keystore.properties              # GITIGNORED release keystore credentials
│   ├── logger-release.jks               # GITIGNORED release signing keystore (SHA-1: 46:78:69:C2:...)
│   └── app/
│       ├── build.gradle                 # versionCode 34, versionName "2.2.25", release signingConfig
│       ├── google-services.json         # Tracked Firebase config (movie-logs, SHA-1s, default_web_client_id)
│       └── src/main/
│           ├── AndroidManifest.xml      # MainActivity, widget/job/content providers, reminder receiver, OTT <queries>
│           ├── java/com/atomyn/logger/
│           │   ├── MainActivity.java           # 767 lines: Insets/cutout bleed, 90-144Hz ARR, PixelCopy veil, LoggerNativeBridge
│           │   ├── PosterWidgetProvider.java   # 70 lines: 2:3 widget broadcast & touch zone handler
│           │   ├── PosterWidgetManager.java    # 813 lines: Non-repeating shuffled cyclic deck + PREWARM_EXECUTOR
│           │   ├── PosterRotateJobService.java # 68 lines: Periodic hourly rotation scheduler
│           │   ├── PosterContentProvider.java  # 99 lines: Cached high-res JPEG provider for home launcher
│           │   ├── LogboxReminderManager.java  # 372 lines: AlarmManager 10 AM plan & 3-slot release notifications
│           │   └── LogboxReminderReceiver.java # 29 lines: Notification broadcast & Dismiss receiver
│           └── res/                     # Dark #111318/#191C20 styles, adaptive icons, widget XML, launch drawables
│
├── .github/workflows/
│   ├── pages-and-fdroid.yml             # Builds PWA (_site/) + signed F-Droid repo (/fdroid/repo) -> GitHub Pages
│   └── prune-releases.yml               # Prunes old GitHub Releases (keeps latest 1) & dispatches pages-and-fdroid.yml
│
├── fdroid/
│   ├── index.html                       # F-Droid landing page (__FDROID_FINGERPRINT__ replaced at CI build time)
│   ├── metadata/com.atomyn.logger.yml   # F-Droid app metadata
│   └── repo-keystore.p12                # GITIGNORED repo signing key (mirrored in GitHub Secrets)
│
├── fastlane/metadata/android/en-US/     # Store listing + per-versionCode release notes (changelogs/2..34.txt)
├── dist/                                # GITIGNORED output directory for verified signed APKs (Logbox-v2.2.25.apk)
│
├── worker/
│   ├── src/index.js                     # Cloudflare Worker API router (926 lines)
│   ├── src/search-engine.js             # Local/KV catalog, acronyms, trigrams & Indian phonetic fuzzy search (1,351 lines)
│   ├── wrangler.jsonc                   # Wrangler config (SEARCH_INDEX KV binding + 04:00 UTC daily cron)
│   ├── package.json                     # Wrangler devDependency
│   └── .dev.vars                        # GITIGNORED local TMDB/Twitch secrets
│
└── LOGGER-VAULT/                        # Obsidian Second Brain knowledge base
```

---

## 2. Anatomy of `../index.html` (`28,168` Lines — Verified Anchors)

### 2A. `<head>`, CSS & Splash (`L1 – L10119`)

| Section | Exact Line Range | Key Responsibilities |
|---|---|---|
| **HTML `<head>` & Early Gates** | `L1 – L60` | Viewport, Google Fonts (`Playfair Display` + `Source Serif 4`, `L28–L30`), deferred `html2canvas` `1.4.1` (`L31`), early `sw.js` registration (`L32`), `?u=` public-profile flash gate (`L37`) |
| **`<style>` Stylesheet** | `L61 – L9990` | `:root` dark slate tokens (`#191C20` / `#111318`), frosted-glass `.nav-dock`, `overflow-x: clip`, Diary/Watchlist/Upcoming/Calendar/Stats/Profile styles, fullscreen `#deepOverlay`/`#personOverlay`/`#collOverlay`/`#overlay.is-fullscreen-log`, Movie Wall, `#launchSplash` & doodle CSS |
| **`<body>` & Launch Splash** | `L9992 – L10119` | `#launchSplash` (`L9993`) with monochrome doodle illustrations & inline splash boot-gate `<script>` (`L10090`) |

### 2B. HTML Pages, Overlays & Modals (`L10120 – L11606`)

| DOM Container | Line Anchor | Purpose |
|---|---|---|
| `#page-log` | `L10120` | Diary timeline + `#logStickyHeader` + filter/three-dots menu + counters |
| `#page-watchlist` | `L10190` | Watchlist flat rows + Upcoming countdown shelf + media filter |
| `#page-favs` | `L10233` | Favourites list (`renderFavs()`) |
| `#page-calendar` | `L10260` | Full-screen 1-swipe monthly calendar grid + spillover dates |
| `#calDayOverlay`, `#calPlanOverlay`, `#notifOverlay`, `#calPickerOverlay` | `L10296`, `L10334`, `L10353`, `L10417` | Day sheet, Planned Watch picker, Updates/Notifications sheet (with Dismiss), any-year Month/Year picker |
| `#page-profile` & `#page-public-profile` | `L10440`, `L10537` | Personal Profile (5 Top Picks, editable bio, borderless 7-section Stats, Activity) & `?u=` public view + `#pubNotFound` |
| `#infoOverlay`, `#diarySearchOverlay`, `#movieWallOverlay` | `L10617`, `L10687`, `L10708` | Entry sheet, frosted Universal Search + history, headerless edge-to-edge Media Wall (`#wallSplash` + `#wallShareBtn`) |
| `#deepOverlay`, `#personOverlay`, `#collOverlay` | `L10780`, `L10987`, `L11090` | Full-screen Media Info Card (with collapsing `.deep-sticky-hdr`), Cast/Director Card, Franchise Collection timeline (`Log it` / `Watchlist` + pruning) |
| `#settingsSheet` | `L11244` | Anchored Settings sheet, `#checkUpdateBtn` / `#checkUpdateSub` (`L11311`), `2×2` SVG tiles, TMDB/IGDB links |
| `#overlay.is-fullscreen-log` & `#aboutOverlay` | `L11341`, `L11508` | Full-screen Log/Edit Entry sheet (shimmer season skeleton, `50px` rating bar beside `Like`, bottom dock) & Support sheet |

### 2C. Main `<script type="module">` Engine (`L11607 – L28168`)

| Section / Verified Symbols | Line Anchors | Responsibilities |
|---|---|---|
| **Native Capacitor Bridges & Version** | `L11607 – L12239` | Firebase `10.12.0` + `persistentLocalCache`, `IS_NATIVE_APP` (`L11640`), `performGoogleSignIn()` (`L11667`), `signOutUnified()` (`L11703`), `copyTextUnified()` (`L11711`), `nativeSaveOrShareFile()` (`L11723`), `initNativeBackHandler()` (`L11777`), `NATIVE_APP_VERSION = '2.2.25'` (`L11812`), `checkNativeAppUpdate()` (`L12065`) |
| **Firestore, Constants & Counters** | `L12240 – L14030` | `fsLoad()` (`L12240`), `OWNER_UID` (`L12348`), `fsLoadPublic()` (`L12436`), `API_BASE` (`L12525`), `RATINGS` (`L12528`), `syncTruncatedTitleFades()` (`L13679`), `triggerLightHaptic()` (`L13720`), `getUniqueMediaCounts()` (`L13877`), `countUniquePeakMedia()` (`L13890`), 4:00 AM day helpers, Delete Undo toast helpers |
| **Diary, Favourites, Watchlist & Calendar** | `L14031 – L16127` | `renderLog()` (`L14031`), `renderFavs()` (`L14176`), `renderWL()` (`L14336`), `renderCalendar()` (`L15682`), planned watch & upcoming calendar integration |
| **Tab Switching & GPU Spring Engine** | `L16128 – L17401` | `activateAppPage()` (`L16128`), `playPageSwitchAnim()` (`L16146`), `switchAppPage()` (`L16182`), `animateBoundSpringPill()` (`L16230`), bottom nav, seg bar, `.stats-filter-indicator` & `.act-range-indicator` GPU spring pills |
| **Identity Match, IME & Log/Edit Modal** | `L17402 – L18910` | `pickBestMediaMatch()` (`L17402`), `dismissKeyboardUnified()` (`L17811`), `openModal()` (`L18271`), optional rating + edit rewatch protection + season skeleton |
| **Boot Cache, Stats, Profile & Dev Mode** | `L18911 – L22563` | `syncStickyTopNow()` (`L18911`), `bootCacheRead()` (`L18937`), `renderStats()` (`L18976`), `loadUserProfile()` (`L19145`), `renderProfile()` (`L19198`), `buildDetailedStatsHtml()` (`L19518`), `renderJourneySection()` (`L20422`), `activateDevMode()` (`L21201`), `renderPublicProfile()` (`L21829`) |
| **Universal Search, Deep Cards, Cast & Collections** | `L22564 – L27035` | `openDiarySearch()` (`L22564`), `closeDiarySearch()` (`L22593`), `closeDeepCard()` (`L23439`), `openDeepCard()` (`L23468`, FLIP + parallax + collapsing header), `renderDeepCard()` (`L23819`), `openCollectionOverlay()` (`L25154`), `openCastMember()` (`L25348`), `openDirectorMember()` (`L25354`), `openPersonCard()` (`L25426`) |
| **Media Wall, Warm-Up & Widget/Notification Sync** | `L27036 – L28168` | `onWallPosterError()` (`L27036`), `openMovieWall()` (`L27085`), `renderMovieWall()` (`L27389`), `shareMovieWall()` (`L27537`), `warmAppAssetsInBackground()` (`L27944`), `syncNativePosterWidget()` (`L28013`) |

---

## 3. Anatomy of `../sw.js` (`116` Lines)

| Section | Lines | Behavior |
|---|---|---|
| `SW_CACHE = 'logbox-cache-v2225'` | `L1 – L22` | Shell assets (`./`, `./index.html`, `./manifest.json`, `./icon-192.png`, `./icon-512.png`, `./logo.png`) + immutable Firebase `10.12.0` & `html2canvas` `1.4.1` |
| `install` & `activate` | `L24 – L41` | `skipWaiting()`, `clients.claim()`, deletes stale cache generations |
| `fetch` handlers | `L43 – L116` | Cache-First immutable CDN assets (`L50–L62`), Capacitor `https://localhost` bypass (`L65`), offline Google Fonts caching (`fonts.googleapis.com`/`fonts.gstatic.com`, `L68–L81`), exclusions for cross-origin/APIs/`/fdroid/` (`L84–L86`), Cache-First static assets (`L89–L98`), Network-First HTML shell with offline cache fallback (`L101–L115`) |

---

## 4. Native Android Layer (`../android/app/src/main/java/com/atomyn/logger/`)

| File | Size | Verified Components |
|---|---|---|
| `MainActivity.java` | `767` lines | Edge-to-edge cutout status-bar bleed (`--native-safe-top` `getStatusBarInsetCssPx()`), dual-zone status/nav bar paint (`#111318` / `#191C20`, dynamic `setStatusBarColor()`), `PixelCopy` long-background resume snapshot veil (`captureResumeSnapshot()`, `showResumeSnapshotOverlay()`), `enableHighRefreshRate()` (`90–144Hz` + API 35 ARR), `ensureFirebaseInitialized()`, native IME bridge (`hideKeyboard()`, `__onNativeImeVisibility`, `__onNativeImeHidden`), deep links (`openExternalUrl()`, `openAppOrUrl()`, `openGoogleSearch()`), widget tap forwarding (`consumePendingWidgetTap()`, `syncPosterWidgetEntries()`), and reminder bridges (`syncScheduledNotifications()`, `showImmediateNotification()`, `dismissReminderItem()`, `getDismissedReminderKeys()`, `requestNotificationPermission()`) |
| `PosterWidgetProvider.java` | `70` lines | `2:3` Android home-screen widget provider (`onReceive`, `onEnabled`, `onDisabled`, `onUpdate`, `onAppWidgetOptionsChanged`) |
| `PosterWidgetManager.java` | `813` lines | Non-repeating shuffled cyclic poster queue (`shuffleFreshCycle()`, `reconcileCycleOrder()`), `PREWARM_EXECUTOR` full-deck disk caching, Left/Center/Right widget touch actions |
| `PosterRotateJobService.java` | `68` lines | Android `JobService` for scheduled widget poster rotation |
| `PosterContentProvider.java` | `99` lines | Content provider streaming cached high-resolution poster JPEGs to home launchers |
| `LogboxReminderManager.java` | `372` lines | `AlarmManager` notification scheduler (`10:00 AM` planned watches + 3-slot release-day notifications + persistent dismissed keys) |
| `LogboxReminderReceiver.java` | `29` lines | `BroadcastReceiver` firing notifications & handling persistent **Dismiss** button intents |

---

## 5. Cloudflare Worker & Local Server (`../worker/src/` & `../server.js`)

- **`worker/src/index.js` (`926` lines)**:
  - Telemetry & Index Maintenance: `POST /api/search/event` (`L465`), `/api/search/metrics` (`L484`), `/api/search/reindex` (`L493`), `/api/health` (`L499`)
  - Search Routes: `/api/search/universal` (`L642`), `/api/search/movie` (`L685`), `/api/search/collection` (`L698`), `/api/search/tv` (`L710`), `/api/search/game` (`L723`), IGDB test routes (`L534`, `L576`, `L611`)
  - Entity & Asset Routes: `/api/movie/collection/:id` (`L741` — MUST precede `/api/movie/:id`), `/api/movie/:id` (`L757`), `/api/tv/:id` (`L788`), `/api/person/:id` (`L819`), `/api/game/:id` (`L830`), `/api/image` (`L874` — TMDB proxy, allowlisted `?url=` proxy & `notaint=1` CORS mode)
- **`worker/src/search-engine.js` (`1,351` lines)**:
  - Exports `SearchIndex`, `buildDailyCatalog`, `compileCatalogItem`, `computePhoneticKeys`, `buildTrigrams`, `damerauLevenshtein`, `jaroWinkler`, `scoreCandidate`, `executeUniversalSearch`, `mergeAndRankUniversalResults`, `CURATED_ALIASES`, and telemetry helpers; backed by KV namespace `SEARCH_INDEX` and daily `0 4 * * *` UTC cron in `worker/wrangler.jsonc`.
- **`server.js` (`745` lines)**: Serves static root assets on port `8080`, proxies/serves `/api/*` locally, and logs all LAN IP URLs for device testing.
