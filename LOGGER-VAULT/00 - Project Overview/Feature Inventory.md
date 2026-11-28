# 📋 Feature Inventory — Detailed Functional Matrix

> **Tag**: `#inventory` `#features`
> **Updated For**: `v2.1.8` (`versionCode 7`, November 2026)
> **Related Notes**: [[CURRENT-STATE]], [[Feature Evolution]], [[Technology Stack]]

| Feature Area | Status | Implementation Details | Key Reference |
|---|---|---|---|
| **Media Logging & Single-Rating Rewatch Rule** | Implemented | Add/edit modal for movies, TV series (with seasons), and games; `4`-tier rating scale; `Rewatched` entries omit rating/review and link back to the original review (`findFirstWatchEntry()`, `jumpToDeepEntry()`) | [[Media Logging]] |
| **Diary Timeline & Zero-Seam Sticky Headers** | Implemented | Letterboxd-style rows with `.month-header` tucked `1px` beneath `#logStickyHeader` (`syncStickyTopNow()` + `ResizeObserver`) and right-aligned `.month-count` | [[Diary Log Page]] |
| **Watchlist** | Implemented | Segmented type filter, touch drag-and-drop reordering, upcoming release countdown carousel, horizontal swipe-to-log & swipe-to-delete | [[Watchlist]] |
| **Calendar View (Month, Year & All-Time)** | Implemented | `#calViewSeg` switches **Month** (poster cell thumbnails + `+N` badges), **Year** (`3×4` 12-month weekday dot heatmap + drill-down), and **All Time** (multi-year cards, color ratio bars, `Best Streak`, year-grouped timeline) | [[Calendar View]] |
| **User Profiles & Top Picks** | Implemented | Custom inline display name editing, `200×200` compressed avatar upload, 4-poster Top Picks showcase, segmented stats, interactive activity bar graph | [[User Profiles]] |
| **Public Viewing (`?u=UID`) & 404 Guard** | Implemented | Early `<html class="is-public-profile">` flash guard, read-only Firestore loader (`fsLoadPublic()`), `#pubNotFound` error card, fixed `renderPosterHtml()` grid tiles | [[ADR-007 Public Read-Only Profiles via URL Parameters]] |
| **Movie Wall** | Implemented | Dynamic $O(N)$ edge-to-edge poster showcase, `_renderedWallSig` layout reuse, CORS-free / non-lazy DOM tiles, 3-stage `onWallPosterError()` Worker fallback, `window.onPosterError` export | [[Movie Wall]] |
| **Snapshot Export & Native Sharing** | Implemented | Single-frame `1080px` Canvas collection mosaic & blurred review share card with `notaint=1` Worker proxy and native Android share sheet (`nativeSaveOrShareFile()`) | [[Sharing and Snapshots]] |
| **Deep Media Info Card & Franchise Timeline** | Implemented | Parallax hero backdrop, cast carousel, regional certifications, watch providers, exact ID resolution (`pickBestMediaMatch()`, self-healing IDs), TMDB franchise timeline sheet (`#collOverlay`) | [[Deep Media Info Card]] |
| **Universal Search** | Implemented | `280ms` debounced parallel query across TMDB movies/shows/collections, IGDB games (with acronym expansion), and local Diary entries | [[Universal Search]] |
| **Navigation, Bounded Springs & Transitions** | Implemented | Floating bottom dock with shared `animateBoundSpringPill()` (`k=240, c=16.2`) edge-compressing spring solver, `20px` squircle `+` FAB (`.nav-add-btn`), and `210ms` directional WAAPI `switchAppPage()` | [[Navigation System]] |
| **Launch Splash & Background Asset Warm-Up** | Implemented | `#launchSplash` (`820ms` min / `1600ms` max, skipped on `?u=`/`?test=1`) coordinated via `__notifyLoggerBootReady()` alongside parallel `48`-poster `warmAppAssetsInBackground()` pre-decoding | [[Application Shell]] |
| **Compact High-Contrast Settings Sheet** | Implemented | `#settingsSheet` Google Auth row, `2×2` SVG tile grid (`Refresh Data`, `Support`, `Download Backup`, `Restore Backup`), APK `#checkUpdateBtn`, legible `var(--text)` TMDB/IGDB cards | [[Settings and About Modal]] |
| **Android APK & Dual Distribution** | Implemented | Capacitor 8 APK (`com.atomyn.logger`) with native Google Sign-In, `LoggerNativeBridge.hideKeyboard()`, `WindowInsetsCompat`, `90–144Hz` ARR, Obtainium support, custom GitHub Pages F-Droid repo, auto-pruned GitHub Releases | [[Android APK and F-Droid]] |
| **Edge API Proxy** | Implemented | Cloudflare Worker proxying TMDB, IGDB (Twitch OAuth caching), and `/api/image` (with `notaint=1` CORS mode) | [[Cloudflare Worker Proxy]] |
| **Nudity / Parents-Guide Pill** | Intentionally Omitted | TMDB omits consistent nudity descriptors on major titles; UI displays verified regional age ratings and genres rather than misleading keywords | [[Deep Media Info Card]] |
| **Universe Graph View** | Sunset | Scrapped in October 2026 due to mobile 2D canvas frame drops and battery drain; replaced by [[Movie Wall]] | [[Obsidian Graph View Sunset]] |
