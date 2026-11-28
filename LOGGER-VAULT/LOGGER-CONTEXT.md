# 🧠 Logger Context — Durable Project Knowledge

> **Tag**: `#context` `#architecture` `#overview`
> **Last Updated**: November 2026 (`v2.1.8` / `versionCode 7`)
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[PROJECT-MAP]], [[Technology Stack]], [[System Architecture]]

---

## 1. Project Purpose & Background

**Logger** (internal repository name: `Project-FlickShelft`, Android package ID: `com.atomyn.logger`) is an independent personal media diary Web PWA + Native Android application created by **ATOMYN** (Aditya Kachare).

It gives movie, television, and video game enthusiasts a fast, opinionated, noise-free way to:
- Log films, TV series (with per-season tracking), and video games using a crisp **4-tier emotive rating scale** (`skip`, `decent`, `excellent`, `peak`) paired with the **Single-Rating Rewatch Rule** (one canonical rating & review on the first experience; subsequent rewatches carry a `Rewatched` badge and link back to the original review).
- Organize a drag-and-drop Watchlist with upcoming release countdown cards and one-swipe log/delete gestures.
- Explore consumption history across **Calendar Monthly** (poster tiles), **Calendar Yearly** (3×4 interactive weekday heatmap), and **Calendar All-Time** (multi-year archive, media ratio bars, streaks, and timeline) views.
- Showcase their complete logged library as an edge-to-edge **[[Movie Wall]]** and export high-resolution 1080px Share Cards & collection mosaic snapshots.
- Publish read-only public diaries via `?u=<uid>` URL links without exposing write controls or requiring visitors to sign in.

---

## 2. Technology Stack & Architectural Mapping

| Subsystem | Technology Choice | Rationale & Production Reality | Deep Note |
|---|---|---|---|
| **Frontend Runtime** | Vanilla HTML5 / CSS3 / ES6+ Modules (`../index.html`, `17,457` lines) | Zero build tooling, zero framework churn, instant direct edits, trivial bundling into Capacitor `www/` | [[Frontend Architecture]] |
| **Offline Shell & SDK Cache** | Service Worker (`../sw.js`, `SW_CACHE = 'logger-cache-v218'`) | Caches Firebase `10.12.0` ES modules + `html2canvas` `1.4.1` Cache-First for instant offline cold starts while keeping Web PWA HTML Network-First; bypasses `https://localhost` in APK | [[PWA Configuration]] |
| **Authentication** | Firebase Auth (`signInWithPopup` on Web; `@capacitor-firebase/authentication` + `signInWithCredential` in APK) | Seamless Google Sign-In on both Web PWA and Android WebView (`disallowed_useragent` bypass via native Credential Manager) | [[Firebase Authentication]] |
| **Primary Database** | Google Cloud Firestore with `persistentLocalCache` (IndexedDB multi-tab -> single-tab fallback) | Offline-capable per-user cloud sync (`users/{uid}/entries` and `users/{uid}/meta/*`) paired with diff-checked `Promise.all([loadUserProfile(), fsLoad()])` | [[Firestore Database]] |
| **Local Instant Boot Cache** | `localStorage` (`lgr_last_uid`, `lgr_cache_<uid>`, `lgr_name_<uid>`, etc.) | Sub-millisecond synchronous render on boot (`bootCacheRead()`) before Firebase SDK resolves auth | [[Local Storage Schemas]] |
| **API Proxy** | Cloudflare Workers (`../worker/src/index.js`, `734` lines) | Bypasses ISP DNS blocks on TMDB/IGDB (critical on Indian mobile networks), hides API keys, handles Twitch OAuth tokens, and provides CORS-safe `/api/image` | [[Cloudflare Worker Proxy]] |
| **Film & TV Data** | TMDB API v3 via Worker | Search, credits, cast, watch providers, regional certifications (`US`/`IN`/`GB` etc.), collections | [[TMDB Integration]] |
| **Video Game Data** | IGDB API v4 (Twitch Client Credentials) + legacy RAWG shape translation | Comprehensive modern game metadata, acronym search (`gta`, `rdr2`, `gow`), PEGI/ESRB mapping | [[IGDB Integration]] |
| **Motion & Physics** | Custom `requestAnimationFrame` spring solver (`animateBoundSpringPill`) + WAAPI (`switchAppPage`) | Silky underdamped glide (`k=240, c=16.2`) with `tanh()` edge compression + directional `210ms` tab transitions (`fill: 'none'`) safe for `position: sticky` | [[Navigation System]] |
| **Android Native Shell** | Capacitor 8 (`com.atomyn.logger`, SDK 36) + custom `MainActivity.java` (`194` lines) | Native Google Auth, Filesystem/Share/Clipboard/App-Back, `WindowInsetsCompat` padding, `90–144Hz` ARR (`enableHighRefreshRate`), programmatic `FirebaseApp` fallback, and `LoggerNativeBridge.hideKeyboard()` | [[Android APK and F-Droid]] |
| **CI/CD & Distribution** | GitHub Pages (`pages-and-fdroid.yml`) + GitHub Releases (`prune-releases.yml` + `release-apk.ps1`) | Single GitHub Pages deployment serves Web PWA at `/` AND signed F-Droid repo at `/fdroid/repo`, alongside Obtainium and In-App Updater | [[Deployment Workflows]] |
| **Local Dev Server** | Zero-dependency Node.js HTTP server (`../server.js`, port `8080`) | Serves root static files + forwards `/api/*` locally and prints LAN URLs | [[Local Development Server]] |

---

## 3. High-Level System Architecture

```mermaid
graph TD
    User["📱 User (Web Browser PWA / Android APK WebView)"]

    subgraph Client["index.html (17,457 lines) + sw.js (logger-cache-v218)"]
        Splash["Launch Splash (#launchSplash 820ms min) + warmAppAssetsInBackground()"]
        UI["Pages, Modals, Calendar (Month/Year/All-Time), Movie Wall, Settings 2x2"]
        Motion["animateBoundSpringPill() + switchAppPage() + dismissKeyboardUnified()"]
        State["Global State (DATA, WL, _tabDirty, bootCacheRead)"]
        Bridge["Capacitor Bridges (IS_NATIVE_APP + LoggerNativeBridge)"]
    end

    subgraph NativeAndroid["Android Native Layer (MainActivity.java)"]
        Insets["WindowInsetsCompat (systemBars | displayCutout | ime)"]
        Refresh["enableHighRefreshRate() (Display.Mode + API 35 ARR)"]
        IME["LoggerNativeBridge.hideKeyboard() (IMM + WindowInsetsController)"]
        FBInit["ensureFirebaseInitialized() + Google Credential Manager"]
    end

    subgraph Persistence["Storage & Auth"]
        LS["localStorage (lgr_last_uid, lgr_cache_UID, logger-wl)"]
        IDB["Firestore IndexedDB persistentLocalCache"]
        Cloud["Cloud Firestore (users/{uid}/entries & meta/*)"]
    end

    subgraph Edge["API Proxies"]
        Worker["Cloudflare Worker (logger-proxy.ignoredatom.workers.dev)"]
        Local["server.js (:8080, non-native localhost/LAN only)"]
    end

    User --> Splash --> UI
    UI <--> Motion
    UI <--> State
    UI <--> Bridge
    Bridge <--> NativeAndroid
    State <--> LS
    State <--> IDB <--> Cloud
    State -- "Production Web + ALL APK Calls" --> Worker
    State -- "Desktop/Mobile Localhost Browser" --> Local
    Worker -->|"TMDB + IGDB + /api/image"| UI
```

---

## 4. Critical Architectural Constraints & Hard-Won Invariants

1. **Single-File Client Architecture**: All HTML, CSS, and client JS stay in `index.html`.
2. **`API_BASE` `!IS_NATIVE_APP` Check**: Inside Capacitor Android, WebView serves from `https://localhost`. Because `IS_NATIVE_APP` is `true`, `API_BASE` skips the `localhost -> ''` local-dev shortcut and forces `https://logger-proxy.ignoredatom.workers.dev`. Breaking this condition breaks all search, metadata, and `/api/image` fallbacks in the Android APK.
3. **Sticky Positioning Safety (`overflow-x: clip` + WAAPI `fill: 'none'`)**:
   - `body` sets `overflow-x: hidden; overflow-x: clip;` so horizontal slide transitions never clip `position: sticky` headers and never create horizontal page scrollbars.
   - `.page.on` has NO permanent CSS `transform`. `switchAppPage()` runs `nextPageEl.animate(..., { fill: 'none' })` so `transform` disappears immediately after `210ms`.
   - `#logStickyHeader` (`z-index: 860`) overlaps `.month-header` (`top: calc(var(--sticky-top, 96px) - 1px)`) synchronously updated by `syncStickyTopNow()` + `ResizeObserver`.
4. **Movie Wall CORS / Lazy Exemption & 3-Stage Fallback**:
   - Visible Movie Wall `<img class="wall-item-img">` tiles must **NOT** carry `crossorigin="anonymous"` (avoids HTTP cache CORS poisoning with Diary/Watchlist non-CORS poster fetches) and must **NOT** carry `loading="lazy"` (eliminates intermittent blank poster tiles).
   - Failures cascade through `onWallPosterError(img)` -> raw `data-raw-poster` -> Worker `/api/image` -> `.wall-item-ph` SVG placeholder; canvas export (`shareMovieWall()`) uses a separate `notaint=1` query + `crossOrigin = 'anonymous'`.
5. **Android IME Dismissal Ordering**:
   - Closing a modal/search overlay calls `dismissKeyboardUnified(el)` (clears `_searchFocusTimer`, blurs descendant inputs & `activeElement`, calls `navigator.virtualKeyboard?.hide()`, calls `window.LoggerNativeBridge?.hideKeyboard()`) **BEFORE** adding `inert` or hiding the container, because blurring an already-`inert` element fails silently in Chromium WebView and leaves Android IME open.
6. **Upstream TMDB Certification Boundary (No Unbacked Nudity Pill)**:
   - Investigation during `v2.1.8` verified across live `/api/movie/:id` and `/api/tv/:id` responses that TMDB only supplies regional age ratings (`R`, `TV-MA`, `UA`, etc.) and inconsistent community keywords (often omitting `"nudity"` on titles like *Oppenheimer*, *Game of Thrones*, or *The Boys*). Logger deliberately displays regional age ratings and genres **only**, never fabricating an unreliable "Nude Scenes / Family Friendly" badge.
7. **Dual-Platform Release Mandate & Secrets**:
   - `"update it"` ALWAYS deploys to **both** Web PWA (`origin/main` -> GitHub Pages) and signed Android APK (`npm run apk:publish` -> GitHub Release + `/fdroid/repo`).
   - `worker/src/index.js` requires a separate `cd worker && npm.cmd run deploy`.
   - Keystores (`*.jks`, `*.p12`, `keystore.properties`) and `.dev.vars` are strictly gitignored.
