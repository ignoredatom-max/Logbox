# 📊 Current State — Verified Project Status

> **Status Date**: November 2026 (`Logger v2.1.9` / `versionCode 8`)
> **Tag**: `#status` `#project-state`
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-TASK]], [[Feature Inventory]], [[Known Issues]]

This document records the **verified ground-truth state** of the Logger Web PWA, Android APK, Cloudflare Worker, and CI/CD pipelines.

---

## 1. Verified Feature Status

### ✅ Fully Implemented & Live in Production (`v2.1.8`)

| Feature | Description | Primary Implementation |
|---|---|---|
| **Launch Logo Splash & Background Warm-Up** | Subtle `#launchSplash` wordmark reveal (`820ms` min / `1600ms` max, skipped on `?u=` & `?test=1`) masking parallel pre-decode of up to `48` Diary/Watchlist/Picks/Avatar posters | `index.html` `#launchSplash`, `window.__notifyLoggerBootReady`, `warmAppAssetsInBackground()` |
| **Diary Logging & Single-Rating Rewatch Rule** | Log movies, TV series (with TMDB seasons), and games; 4-tier rating scale (`skip`, `decent`, `excellent`, `peak`); `Rewatched` entries omit rating/review and link back to the original review (`findFirstWatchEntry()`, `jumpToDeepEntry()`) | `index.html` `openModal()`, `saveEntry()`, `isEntryRewatch()`, `migrateRatings()` |
| **Zero-Seam Sticky Headers & Month Grouping** | Chronological month headers (`.month-header`) with subtle right `.month-count`, tucked `1px` beneath `#logStickyHeader` (`z-index: 860`) via synchronous `syncStickyTopNow()` + `ResizeObserver` | `index.html` `.sticky-header`, `.month-header`, `syncStickyTopNow()` |
| **Watchlist Management** | Segmented filtering (`All`, `Film`, `Series`, `Game`), upcoming release countdown carousel, iOS touch drag reordering, horizontal swipe-to-log & swipe-to-delete | `index.html` `renderWL()`, `renderUpcoming()`, `saveWL()` |
| **Calendar View (Month, Year & All-Time)** | `#calViewSeg` switches cleanly between **Month** (poster cell thumbnails + `+N` badges + selected-day drawer), **Year** (`3×4` 12-month weekday heatmap bento grid with media legend & month drill-down), and **All Time** (multi-year archive cards, `F/S/G` color ratio bars, `Best Streak`, 12-month strips, year-grouped timeline) | `index.html` `renderCalendar()`, `renderCalendarYearView()`, `renderCalendarAllTimeView()`, `computeLongestStreakDays()` |
| **User Profiles & Top Picks** | Custom display name editing, compressed `200×200` avatar upload, Top Picks 4-poster showcase, segmented stats, activity bar graph, `?u=<uid>` public profile preview | `index.html` `renderProfile()`, `loadUserProfile()` |
| **Public Profiles (`?u=UID`) & 404 Guard** | Early `.is-public-profile` `<head>` class eliminates private diary flash; read-only visitor view via `?u=<uid>` with `#pubNotFound` error card and fixed `renderPosterHtml()` grid tiles | `index.html` `fsLoadPublic()`, `renderPublicProfile()`, `pubPosterCard()` |
| **Bounded Sliding Pill Springs & Directional Transitions** | Shared `animateBoundSpringPill()` (`k=240, c=16.2`) drives `#navIndicator`, `.seg-indicator`, and `#ratingIndicator` with `tanh()` edge compression inside `overflow: hidden` tracks; `#navAddBtn` is a `64×64` `20px` squircle; `switchAppPage()` slides pages directionally (`210ms`, `fill: 'none'`) | `index.html` `animateBoundSpringPill()`, `switchAppPage()`, `.nav-add-btn` |
| **Immediate Keyboard Dismissal (Web + Android APK)** | `dismissKeyboardUnified()` cancels pending `_searchFocusTimer`, blurs inputs **before** `inert`, hides `navigator.virtualKeyboard`, and triggers native `LoggerNativeBridge.hideKeyboard()` (`IMM` + `WindowInsetsControllerCompat`) | `index.html` `dismissKeyboardUnified()`, `MainActivity.java` `setupNativeImeBridge()` |
| **Movie Wall & Single-Frame Snapshot Export** | Dynamic $O(N)$ edge-to-edge poster mosaic with `_renderedWallSig` layout reuse, CORS-free / non-lazy DOM tiles, 3-stage `onWallPosterError()` Worker fallback, and `1080px` Canvas snapshot exporter (`shareMovieWall()` with `notaint=1` + Capacitor Share) | `index.html` `renderMovieWall()`, `onWallPosterError()`, `shareMovieWall()` |
| **Deep Media Info Card & Franchise Timeline** | Parallax hero backdrop, cast carousel, regional certifications (`US`/`GB`/`IN`/`JP`), IGDB game ratings, watch providers, exact identity matcher (`pickBestMediaMatch()`, self-healing IDs), and TMDB Franchise timeline sheet (`#collOverlay`) | `index.html` `openDeepCard()`, `openCollectionOverlay()`, `pickBestMediaMatch()` |
| **Universal Search** | `280ms` debounced parallel search across TMDB movies/TV/collections, IGDB games (with acronym expansion), and local Diary entries | `index.html` `openDiarySearch()`, `closeDiarySearch()` |
| **Compact SVG Settings Sheet** | `#settingsSheet` features Google Auth card, `2×2` SVG tile grid (`Refresh Data`, `Support`, `Download Backup`, `Restore Backup`), APK conditional `#checkUpdateBtn`, and high-contrast `var(--text)` TMDB/IGDB links | `index.html` `#settingsSheet`, `openSheet()`, `window.closeSheet` |
| **Offline-First Storage & Service Worker** | `sw.js` (`logger-cache-v218`) caches Firebase `10.12.0` + `html2canvas` `1.4.1` Cache-First; Firestore uses `persistentLocalCache` (IndexedDB); `bootCacheRead()` + `lgr_last_uid` hydrate synchronously | `sw.js`, `index.html` `initializeFirestore()`, `bootCacheRead()`, `fsLoad()` |
| **Android APK (`com.atomyn.logger`) & Auto-Updates** | Signed release APK built cleanly with JDK 21 + Capacitor 8 + SDK 36; includes `WindowInsetsCompat` padding, `90–144Hz` ARR (`enableHighRefreshRate()`), native Google Sign-In/Clipboard/Share/Back bridges, Obtainium compatibility, custom GitHub Pages F-Droid repo (`/fdroid/repo`), and auto-pruning GitHub Releases | `android/`, `scripts/release-apk.ps1`, `.github/workflows/pages-and-fdroid.yml` |

---

## 2. Intentionally Unimplemented / Upstream API Limitations

1. **No Automated "Nude Scenes / Family Friendly" Pill in Deep Media Info Card**:
   - *Verified During `v2.1.8` Investigation*: Inspected live Worker `/api/movie/:id` and `/api/tv/:id` payloads (`TMDB API v3`). TMDB exposes only coarse regional certifications (`R`, `TV-MA`, `UA`, etc.) without IMDb-style Parents Guide breakdowns ("Sex & Nudity: None/Mild/Moderate/Severe"). TMDB community `/keywords` are user-curated and routinely omit `"nudity"` on titles containing explicit scenes (*Oppenheimer*, *Game of Thrones*, *The Boys*). Adding a pill backed by sparse keywords would actively mislead users into thinking mature content is family-friendly; therefore Logger intentionally shows only verified age certifications and genres.
2. **Guest Mode Data Volatility**:
   - Guest mode (`?guest=1` or tutorial "Continue as guest") keeps entries in memory for testing/browsing and does not persist across page reloads unless signed into Google/Firebase.
3. **Cloudflare Worker Separate Deploy**:
   - Pushing to `main` deploys the Web PWA & F-Droid repo, NOT `worker/src/index.js`. Any change to `worker/src/index.js` requires `cd worker && npm.cmd run deploy`.

---

## 3. Chronology of Recent Shipped Milestones (`v2.1.6` – `v2.1.9`)

- **`v2.1.9` (`versionCode 8`, local signed APK built)**: Fixed Android 12+ grey StartingWindow double-splash (`values/styles.xml`, `values-v31/styles.xml`, `launch_transparent.xml`, `capacitor.config.json` `"backgroundColor": "#0d0d0f"`, `webView.setBackgroundColor(darkBg)`) so cold launch enters pitch `#0d0d0f` straight into `#launchSplash`.
- **`v2.1.8` (`versionCode 7`, `5bb24ac`)**: Smooth gliding springs (`k=240, c=16.2`), `20px` squircle `+` button, `210ms` directional WAAPI page transitions, `body overflow-x: clip`, `LoggerNativeBridge.hideKeyboard()` native IME dismissal, Movie Wall CORS/lazy fix + `onWallPosterError()` + `window.onPosterError`, Calendar `Year` (`3×4` heatmap) & `All Time` archive views, compact `2×2` SVG Settings sheet with legible TMDB/IGDB cards, `#launchSplash` logo reveal + background `48`-poster warm-up.
- **`v2.1.7` (`versionCode 6`)**: Initial `animateBoundSpringPill()` edge-compressing spring solver eliminating pill overshoot past dock/segment boundaries.
- **`v2.1.6` (`versionCode 5`)**: Zero-delay tab switching (`_tabDirty`), `sw.js` CDN caching, Firestore `persistentLocalCache`, `0px` sticky header/month seam (`-1px` tuck + `ResizeObserver`), and Public Profile overlapping poster grid fix (`renderPosterHtml()`).

---

## 4. Verified Production Environment Health (`v2.1.8`)

- **Git Branch**: `main` at `5bb24ac` (`tag: v2.1.8`), Release APK `dist/Logger-v2.1.8.apk` (`4,889,742` bytes, SHA-1 `46:78:69:C2:4B:F7:D3:57:E0:0C:C5:3C:6C:D4:16:6B:49:0C:F9:AB`).
- **GitHub Releases**: [`v2.1.8`](https://github.com/ignoredatom-max/Project-FlickShelft/releases/tag/v2.1.8) live (`v2.1.7` automatically pruned).
- **Web PWA**: Live HTTP `200` at `https://ignoredatom-max.github.io/Project-FlickShelft/` (`sw.js` serving `logger-cache-v218`).
- **Custom F-Droid Repo**: Live signed `index-v2.json` at `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json` serving `2.1.8 (vc=7)`.
- **Cloudflare Worker**: Live at `https://logger-proxy.ignoredatom.workers.dev`.
