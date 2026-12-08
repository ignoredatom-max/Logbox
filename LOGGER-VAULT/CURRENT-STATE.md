# 📊 Current State — Verified Project Status

> **Status Date**: December 2026 (`Logbox v2.2.13` / `versionCode 22`)
> **Tag**: `#status` `#project-state`
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-TASK]], [[Feature Inventory]], [[Known Issues]]

This document records the **verified ground-truth state** of the Logbox Web PWA, Android APK, Cloudflare Worker, and CI/CD pipelines.

---

## 1. Verified Feature Status

### ✅ Fully Implemented (`v2.2.13`)

| Feature | Description | Primary Implementation |
|---|---|---|
| **Launch Logo Splash & Background Warm-Up** | Subtle `#launchSplash` wordmark reveal (`820ms` min / `1600ms` max, skipped on `?u=` & `?test=1`) masking parallel pre-decode of up to `48` Diary/Watchlist/Picks/Avatar posters | `index.html` `#launchSplash`, `window.__notifyLoggerBootReady`, `warmAppAssetsInBackground()` |
| **Editorial Diary List & Monospace Counters** | Borderless SVG toolbar actions (`#toolbarSearchBtn`, `#movieWallBtn`, `#sortSel`), monospace numbers & labels on Films/Series/Games counters, compact `60px` rows with thin transparent date boxes (`38×44px`), inset `1px` dividers (`left: 103px`), label-only ratings, inline series `S1`/`S2` tags, monochrome borderless `Rewatched`/`Started` labels, and 4-line review SVGs | `index.html` `renderLog()`, `renderRow()`, `.row-*` CSS |
| **Watchlist Flat List & Green/Red Swipe** | Borderless flat Watchlist rows matching Diary proportions (`34×50px` posters, `60px` height) without date boxes, new items appended to bottom (`push`) so older items rise naturally, overlap-free green `#00c566` swipe-right (`Log It`) & red `#ef4444` swipe-left (`Remove`), touch drag-to-reorder, and compact `112px` Upcoming cards | `index.html` `renderWL()`, `renderWatchlistCardHtml()`, `initWatchlistSwipe()`, `initWatchlistDrag()`, `renderUpcoming()` |
| **Full-Screen One-Swipe Monthly Calendar** | Sticky `Calendar` header above subtle `14.5px` inline `Month Year ▾` trigger & `[DD]` Today button; single-month full-height grid with faint spillover dates (`.cal-other-month`); adaptive multi-poster day grids (`2×2` up to `4` posters, `3×2` `.is-dense-6` up to `6` posters, `.cal-more-tile` `+N` badge for `7+`); discrete 1-month-per-swipe navigation (`stepCalendarMonth()`); clickable `#calDayOverlay` entry sheet; `#calPickerOverlay` any-year (`1900–2100`) month picker | `index.html` `renderCalendar()`, `calBuildDayCellHtml()`, `stepCalendarMonth()`, `initCalSwipeNavigation()`, `openCalendarDayOverlay()`, `openCalPickerOverlay()` |
| **Minimalist Profile, 5 Top Picks & Monochrome Stats** | Sticky `Profile` header with borderless Favourites Heart (`#profileFavsShortcut`) + Settings (`#settingsBtn`) icons, horizontal left-PFP identity header + editable Bio (`editProfileBio()`) + corner Preview/Copy-Link icons, 5 Top Picks max fitting 1 row (`repeat(5, 1fr)`) with 2-line titles, and monochrome stats using color strictly for Films/Series/Games & Ratings | `index.html` `renderProfile()`, `renderTopPicks()`, `editProfileBio()`, `renderActivityGraphHtml()` |
| **Edge-to-Edge Log Entry Modal (`#overlay`)** | Full-screen dark borderless sheet (`border: none; border-radius: 0`), aligned borderless `#dateBtn`, `#favBtn`, `#modalCloseBtn` icons in `.modal-title-row`, TMDB seasons, 4-tier rating bar, and Single-Rating Rewatch enforcement | `index.html` `#overlay`, `openModal()`, `saveBtn` |
| **Deep Media Info Card, Cast/Director Cards & India Streaming** | Transparent hero close button inside `#deepHeroWrap`, SVG-only type chip, borderless 1-click `#deepGoogleBtn` (4-color Google `G`) & `#deepMoctaleBtn` (official Moctale emblem/wordmark opening `moctale.android.app` or `https://www.moctale.in/`) in `#deepHeroActions`, borderless **Your Logbox Entry** above **Overview** with color-coded rating hero & icon-only Edit/Share/Delete actions, **Where to Watch · IN** restricted to India (`IN`) streaming options (`flatrate`/`free`/`ads`), fixed `84px` cast cards with uniform horizontal spacing & 2-line wrapping (`#deepCastRow`), interactive **Cast & Director Info Cards** (`#personOverlay`, `openCastMember()`, `openDirectorMember()` from clickable `.deep-kv-link` director names, `openPersonCard()`) with person-accurate ambient portrait wash / dark studio fallback cover, biography toggle, **Socials & Links** (`Instagram`, `X`, `TikTok`, `YouTube`, `Facebook`, `IMDb`, `Official Site`, 4-color `Google` routing via `LoggerNativeBridge.openGoogleSearch()` / `openExternalUrl()` into native Android apps), Personal Details, filterable clickable Filmography (`All`/`Films`/`Series` horizontal row for Cast; vertical `.is-grid` 3-col mobile / 4-col desktop grid of directed films without bottom photo strip for Directors), Portrait gallery, inset dividers (`syncDeepSectionDividers()` / `syncPersonSectionDividers()`), and TMDB Franchise timeline with **per-movie Watchlist collection pruning** (`excludedIds` remove/restore) | `index.html` `openDeepCard()`, `renderDeepCard()`, `openCastMember()`, `openDirectorMember()`, `openPersonCard()`, `applyPersonHeroCover()`, `openGoogleSearch()`, `openMoctaleApp()`, `removeMovieFromCollection()`, `restoreMovieToCollection()`, `MainActivity.java`, `worker/src/index.js` `/api/person/:id` |
| **Public Profiles (`?u=UID`) & 404 Guard** | Early `.is-public-profile` `<head>` class eliminates private diary flash; read-only visitor view via `?u=<uid>` with `#pubNotFound` error card and fixed `renderPosterHtml()` grid tiles | `index.html` `fsLoadPublic()`, `renderPublicProfile()`, `pubPosterCard()` |
| **Bounded Sliding Pill Springs & Directional Transitions** | Shared `animateBoundSpringPill()` (`k=240, c=16.2`) drives `#navIndicator`, `.seg-indicator`, and `#ratingIndicator` with `tanh()` edge compression inside `overflow: hidden` tracks; `#navAddBtn` is a `64×64` `20px` squircle; `switchAppPage()` slides pages directionally (`210ms`, `fill: 'none'`) | `index.html` `animateBoundSpringPill()`, `switchAppPage()`, `.nav-add-btn` |
| **Immediate Keyboard Dismissal (Web + Android APK)** | `dismissKeyboardUnified()` cancels pending `_searchFocusTimer`, blurs inputs **before** `inert`, hides `navigator.virtualKeyboard`, and triggers native `LoggerNativeBridge.hideKeyboard()` (`IMM` + `WindowInsetsControllerCompat`) | `index.html` `dismissKeyboardUnified()`, `MainActivity.java` `setupNativeImeBridge()` |
| **Movie Wall & Single-Frame Snapshot Export** | Dynamic $O(N)$ edge-to-edge poster mosaic with `_renderedWallSig` layout reuse, CORS-free / non-lazy DOM tiles, 3-stage `onWallPosterError()` Worker fallback, and `1080px` Canvas snapshot exporter (`shareMovieWall()` with `notaint=1` + Capacitor Share) | `index.html` `renderMovieWall()`, `onWallPosterError()`, `shareMovieWall()` |
| **Deep Media Info Card & Franchise Timeline** | Parallax hero backdrop, cast carousel, regional certifications (`US`/`GB`/`IN`/`JP`), IGDB game ratings, watch providers, exact identity matcher (`pickBestMediaMatch()`, self-healing IDs), and TMDB Franchise timeline sheet (`#collOverlay`) | `index.html` `openDeepCard()`, `openCollectionOverlay()`, `pickBestMediaMatch()` |
| **Universal Search** | `280ms` debounced parallel search across TMDB movies/TV/collections, IGDB games (with acronym expansion), and local Diary entries | `index.html` `openDiarySearch()`, `closeDiarySearch()` |
| **Compact SVG Settings Sheet** | `#settingsSheet` features Google Auth card, `2×2` SVG tile grid (`Refresh Data`, `Support`, `Download Backup`, `Restore Backup`), APK conditional `#checkUpdateBtn`, and high-contrast `var(--text)` TMDB/IGDB links | `index.html` `#settingsSheet`, `openSheet()`, `window.closeSheet` |
| **Offline-First Storage & Service Worker** | `sw.js` (`logbox-cache-v2210`) caches Firebase `10.12.0` + `html2canvas` `1.4.1` Cache-First; Firestore uses `persistentLocalCache` (IndexedDB); `bootCacheRead()` + `lgr_last_uid` hydrate synchronously | `sw.js`, `index.html` `initializeFirestore()`, `bootCacheRead()`, `fsLoad()` |
| **Android APK (`com.atomyn.logger`) & Auto-Updates** | Signed release APK built cleanly with JDK 21 + Capacitor 8 + SDK 36; includes `WindowInsetsCompat` padding, `90–144Hz` ARR (`enableHighRefreshRate()`), native Google Sign-In/Clipboard/Share/Back bridges, Obtainium compatibility, custom GitHub Pages F-Droid repo (`/fdroid/repo`), and auto-pruning GitHub Releases | `android/`, `scripts/release-apk.ps1`, `.github/workflows/pages-and-fdroid.yml` |

---

## 2. Intentionally Unimplemented / Upstream API Limitations

1. **No Automated "Nude Scenes / Family Friendly" Pill in Deep Media Info Card**:
   - *Verified During `v2.1.8` Investigation*: Inspected live Worker `/api/movie/:id` and `/api/tv/:id` payloads (`TMDB API v3`). TMDB exposes only coarse regional certifications (`R`, `TV-MA`, `UA`, etc.) without IMDb-style Parents Guide breakdowns ("Sex & Nudity: None/Mild/Moderate/Severe"). TMDB community `/keywords` are user-curated and routinely omit `"nudity"` on titles containing explicit scenes (*Oppenheimer*, *Game of Thrones*, *The Boys*). Adding a pill backed by sparse keywords would actively mislead users into thinking mature content is family-friendly; therefore Logbox intentionally shows only verified age certifications and genres.
2. **Guest Mode Data Volatility**:
   - Guest mode (`?guest=1` or tutorial "Continue as guest") keeps entries in memory for testing/browsing and does not persist across page reloads unless signed into Google/Firebase.
3. **Cloudflare Worker Separate Deploy**:
   - Pushing to `main` deploys the Web PWA & F-Droid repo, NOT `worker/src/index.js`. Any change to `worker/src/index.js` requires `cd worker && npm.cmd run deploy`.

---

## 3. Chronology of Recent Shipped Milestones (`v2.1.6` – `v2.2.0`)

- **`v2.2.0` (`versionCode 9`)**: Minimalist UI overhaul across every screen: borderless Diary toolbar + monospace counters + compact `60px` rows with thin no-fill date boxes, label-only ratings, inline `S1/S2`, monochrome `Rewatched`/`Started` labels, and 4-line review SVG; Deep Info Card with scrolled transparent Hero close button, Your Logbox Entry above Overview with colored rating hero, India-only streaming OTTs, `3:4` Cast squircles, borderless inset-divided sections, and removed More Like This; flat Watchlist rows + pure green `#00c566` swipe-to-log + smaller `112px` Upcoming cards; full-screen discrete 1-swipe Calendar with spillover dates, day sheet, and any-year picker; sticky Profile header (`♥` + `⚙`), horizontal avatar/bio header, 5 single-row Top Picks, monochrome stats, and edge-to-edge borderless Log modal.
- **`v2.1.9` (`versionCode 8`)**: Hardware waveform micro-haptics (`LoggerNativeBridge.triggerHaptic()`) + eliminated Android 12+ grey StartingWindow double-splash (`#0d0d0f` cold handoff straight into `#launchSplash`).
- **`v2.1.8` (`versionCode 7`, `5bb24ac`)**: Smooth gliding springs (`k=240, c=16.2`), `20px` squircle `+` button, `210ms` directional WAAPI page transitions, `body overflow-x: clip`, `LoggerNativeBridge.hideKeyboard()` native IME dismissal, Movie Wall CORS/lazy fix + `onWallPosterError()` + `window.onPosterError`, Calendar `Year` (`3×4` heatmap) & `All Time` archive views, compact `2×2` SVG Settings sheet with legible TMDB/IGDB cards, `#launchSplash` logo reveal + background `48`-poster warm-up.
- **`v2.1.7` (`versionCode 6`)**: Initial `animateBoundSpringPill()` edge-compressing spring solver eliminating pill overshoot past dock/segment boundaries.
- **`v2.1.6` (`versionCode 5`)**: Zero-delay tab switching (`_tabDirty`), `sw.js` CDN caching, Firestore `persistentLocalCache`, `0px` sticky header/month seam (`-1px` tuck + `ResizeObserver`), and Public Profile overlapping poster grid fix (`renderPosterHtml()`).

---

## 4. Verified Production Environment Health (`v2.1.8`)

- **Git Branch**: `main` at `5bb24ac` (`tag: v2.1.8`), Release APK `dist/Logger-v2.1.8.apk` (`4,889,742` bytes, SHA-1 `46:78:69:C2:4B:F7:D3:57:E0:0C:C5:3C:6C:D4:16:6B:49:0C:F9:AB`).
- **GitHub Releases**: [`v2.1.8`](https://github.com/ignoredatom-max/Logbox/releases/tag/v2.1.8) live (`v2.1.7` automatically pruned).
- **Web PWA**: Live HTTP `200` at `https://ignoredatom-max.github.io/Logbox/` (`sw.js` serving `logger-cache-v218`).
- **Custom F-Droid Repo**: Live signed `index-v2.json` at `https://ignoredatom-max.github.io/Logbox/fdroid/repo/index-v2.json` serving `2.1.8 (vc=7)`.
- **Cloudflare Worker**: Live at `https://logger-proxy.ignoredatom.workers.dev`.
