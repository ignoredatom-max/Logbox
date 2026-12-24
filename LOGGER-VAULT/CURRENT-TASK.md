# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: December 2026
> **Current Production Version**: **`Logbox v2.2.19` (`versionCode 28`)**
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logbox v2.2.19` (`versionCode 28`)** is **deployed across Web PWA (`main`) and Android APK**:
- **Cloudflare Worker (`logger-proxy.ignoredatom.workers.dev`)**: Live with `/api/person/:id` (`append_to_response=combined_credits,external_ids,images`).
- **Web PWA (`main`)**: Deployed to `https://ignoredatom-max.github.io/Logbox/` with Service Worker `logbox-cache-v2219` (including offline Google Fonts caching).
- **Android APK (`com.atomyn.logger`)**: Signed Release APK (`Logbox-v2.2.19.apk`, `versionCode 28`) published on [GitHub Releases](https://github.com/ignoredatom-max/Logbox/releases/latest) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Logbox/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Synchronized with `v2.2.19` full-deck Poster Widget cycling, unified deduplicated counters, Public Profile non-scrollable Top 5 row, Edit Entry rewatch fix, and per-season Series Watchlist/Upcoming countdown support.

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Changes Inside Current Baseline (`v2.2.19`)
1. **Cyclic Poster Widget Deck & Pre-Warming (`PosterWidgetManager.java`, `index.html`)**: Upgraded widget rotation into a non-repeating cyclic deck (`shuffleFreshCycle()`, `reconcileCycleOrder()`, sorted content signature ignoring volatile `id`) with full-deck background pre-warming (`PREWARM_EXECUTOR`), image deduplication, and Cloudflare Worker `/api/image` fallback URLs inside `buildWidgetPosterUrls()`.
2. **Unified Deduplicated Counters Everywhere (`index.html`)**: Fixed `#ct` in `refreshStats()`, `renderStats()`, `renderFavs()`, `renderProfile()`, `buildDetailedStatsHtml()`, `getActivityMonthData()`, `renderPublicProfile()`, `renderPublicOverview()`, and `renderPublicDiary()` via `getUniqueMediaCounts()` (`movies + series + games`) and `shouldDisplayInLog()` so `#ct`, Stats totals/breakdown/ratings/genres, and Public Profile strip match zero duplicate counts.
3. **Public Profile Top 5 Picks 1-Row Grid (`index.html`)**: Updated `.pub-favs-grid` to a non-scrollable `repeat(5, minmax(0, 1fr))` grid (`margin: 0; padding: 0; overflow: visible`) with compact typography inside `.pub-container`.
4. **Edit Entry Rewatch Lock Fix (`index.html`)**: Guarded `isEntryRewatch()`, `getModalRewatchState()`, `openModal()`, `setMediaType()` (`triggerSearch`), and `#saveBtn` so editing existing entries (`editId != null`) never displays `#dupBanner`, preserves saved seasons (`lastSeason`) & notes, and keeps Rating/Review editable unless `#fStatus` is explicitly `rewatched` or `started`.
5. **Per-Season Series Watchlist & Upcoming Support (`index.html`)**: Added season-aware Watchlist/Upcoming entries (`season`/`lastSeason`, per-season `air_date` + `next_episode_to_air`, `${tmdbId}_sN` UIDs, timezone-safe `parseLocalDateYmd()`), `S1`/`S2` selection inside the `+` Modal (`renderSeasonPicker()`, `#seasonInfoNote`, `#modalWlBtn` label), season-exact `findMatchingLoggedEntry()`, and interactive per-season `+ Log` / `+ Upcoming` / `In Watchlist` controls in `#deepSeasonsGrid` (`renderDeepSeasonsSection()`).

### Previous (`v2.2.18` Baseline Highlights)
1. **Android 2:3 Poster Widget (`PosterWidgetProvider`, `PosterWidgetManager`, `PosterRotateJobService`, `PosterContentProvider`, `MainActivity`, `AndroidManifest`, `index.html`)**: Full-bleed edge-to-edge resizable `2:3` poster widget rotating hourly through shuffled unique diary posters cached via `ContentProvider` at maximum TMDB/IGDB resolution, with Left (`prev`), Center (`openDeepCard` deep-link), and Right (`next`) touch zones and bidirectional neighbor prefetching.
2. **Headerless Fullscreen Media Wall & Cascade Reveal (`index.html`)**: Removed `.wall-header` and filter bar for fullscreen status-bar-safe layout (`#wallStage`), added floating bottom-right Share button (`#wallShareBtn`), hardware/gesture `popstate` back exit, enlarged `#wallSplash` (`media wall.`) lockup (`1s`), and `0.54s` diagonal wave poster cascade.
3. **4:00 AM Diary Day Rollover (`index.html`)**: Added `toDiaryDate()`, `getDiaryNow()`, and noon-based `dateToMidnightTs()` so entries logged from `00:00`–`03:59 AM` belong to the previous diary day across Diary rows/months, Calendar cells/today highlight, Streaks, Stats, Export filenames, Game Journeys, and Public Diary (preserving legacy `00:00:00` custom dates).
4. **Inline Trailer Player, OTT App Links & UI Polish (`index.html`, `MainActivity`, `AndroidManifest`)**: Added inline 16:9 YouTube player (`#deepMediaPlayerStage`) + screenshot lightbox (`#deepImageLightbox`); clickable streaming icons launching installed OTT apps (`openAppOrUrl()` with homepage browser fallback); isolated Dev Mode seed (`activateDevMode()`, `IS_DEV_SESSION`); single borderless expandable `#headerCounts` numeral (`27px`) + faint `logged N this month` subheading; and larger Top 5 Picks/Favourites posters + inline Recent Activity reviews on Public Profiles.

### Previous (`v2.2.17` Baseline Highlights)
1. **Info Card Title Emphasis & List Title Scale (`index.html`, `sw.js`)**: Increased Info Card content titles by `+2px` (`.deep-title` `23px -> 25px`, `.coll-header-title` `18px -> 20px`, `.info-title` `19px -> 21px`) while holding all other Info Card text unchanged; bumped list titles by `+1px` (`.row-title`, `.wl-title`, `.fav-title`, `.diary-search-title`, `.diary-search-coll-title` `16px -> 17px`) with `.row-day` date boxes preserved at `19px`; bumped Service Worker cache to `logbox-cache-v2217`.
2. **Watchlist, Calendar & Profile Component Scale-Up (`index.html`)**: Increased all Watchlist (`#page-watchlist` controls, `.wl-*`, `.upcoming-*`), Calendar (`.cal-month-name`/`.cal-year-name`, `.cal-weekday`, `.cal-day-num` `14.5px`, `.cal-more-*`, `.cal-day-sheet-*`, `.cal-picker-*`), and Profile (`#page-profile` `.profile-name` `24px`, `.profile-*`, `#topPicksGrid`, `.pstat-*`, `.act-*`, `buildDetailedStatsHtml()`) components by `+1px` while leaving top navigation headers (`.logo-text`, `.page-header-title`, `.header-sub`, `.counts`, `.cal-today-box`) untouched.

### Previous (`v2.2.16` Baseline Highlights)
1. **Permanent Classic Editorial Serif Typography (`index.html`, `sw.js`)**: Locked the Playfair Display (`--font-brand`), Tinos (`--font-sans`), and Source Serif 4 (`--font-mono`) pairing permanently; removed `.font-normal`, `#fontModeRow`, `setFontMode()`, `lgr_font_mode`, Firestore `fontMode` sync, and legacy `.logo-img-slot` PNG tags; bumped Service Worker cache to `logbox-cache-v2216`.
2. **Editorial Imprint Wordmark, Enlarged Splash & Optically Equal Headers (`index.html`)**: Styled `.logo-text` as **`logbox.`** with a red Playfair Display imprint period (`.logo-period`), scaled `.logo-text.is-splash` (`clamp(50px, 13vw, 64px)`) + `.launch-accent-bar` (`84px × 3px`) + `.launch-splash-glow` (`340×170px`), unified `.header` & `.wall-header .header` padding (`10px 16px 6px`), and optically matched `.logo-text` (`34px`) with Title Case `.page-header-title` (`31px`, `height: 38px; line-height: 38px`) and `.header-sub` (`11px`, `line-height: 15px`).
3. **Scaled Typography Hierarchy Across Cards, Lists, Upcoming, Calendar & Profile (`index.html`)**: Increased every component across `#deepOverlay`, `#personOverlay`, `#collOverlay`, `#infoOverlay`, and `.journey-horiz-*` by `+1px`; bumped list titles (`.row-title`, `.wl-title`, `.fav-title`, `.diary-search-title`, `.diary-search-coll-title` to `16px` without changing `.row-day` date box), `.upcoming-title` (`11px -> 12px`), Calendar `.cal-day-num` (`12.5px -> 13.5px`), Profile `.profile-name` username (`20px -> 23px`), and all Profile page sections/cards/stats/charts (`+1px`).

### Previous (`v2.2.15` Baseline Highlights)
1. **Persistent Serif & Normal App Font Toggle (`index.html`, `sw.js`)**: Switched default typography to a classic 3-serif editorial pairing (`Playfair Display` `logbox` wordmark/headers, `Tinos` / Times New Roman lists/dates/copy, `Source Serif 4` submenus/controls) with a Settings `App Font` (`Serif` | `Normal`) segmented toggle (`setFontMode()`, `lgr_font_mode` zero-flash `<head>` boot + Firestore `meta/profile.fontMode` sync) restoring standard Sans + box-pill `logo.png` cleanly across every reopen; added Google Fonts caching in `sw.js`.
2. **Streamlined Status Tags & Game Replays (`index.html`)**: Removed `Dropped` across Films/Series/Games and `Watching` from Series (`statusOpts()`), displayed `Replayed` instead of `Rewatched` on Games (`getRepeatLabel()`, Diary, Favourites, Public Diary, Share Cards, Profile Top Picks, `#dupBanner`, Deep Card), normalized legacy `dropped`/series `watching` entries on read/edit, and tightened `isEntryRewatch()` for per-season duplicate checks.
3. **Horizontal Monochrome Game Journey (`index.html`)**: Moved `#deepJourneySec` directly below Review (`#deepPersonalSec`) and redesigned it into `.journey-horiz-shell` (borderless monochrome **Started** → track dot/line/arrow → **Finished** beside a separated **Completed in** column with bold dates and `Weeks`/`Months`/`Days` durations).

### Previous (`v2.2.14` Baseline Highlights)
1. **Bottom Navbar Tab Reordering (`index.html`)**: Swapped `Watchlist` and `Calendar` inside `.nav-dock` (`Diary` → `Watchlist` → `Calendar` → `Profile`) and updated `PAGE_TAB_ORDER` (`['log', 'watchlist', 'calendar', 'profile', 'favs']`) so directional `switchAppPage()` slide transitions and the `#navIndicator` spring pill stay aligned with visual tab order.

### Previous (`v2.2.13` Baseline Highlights)
1. **Clickable Directors & Director Info Card (`index.html`)**: Made `Director` / `Directors` names in `#deepDetailsGrid` clickable inline `.deep-kv-link` buttons calling `openDirectorMember(idx)`; extended `#personOverlay` (`openPersonCard(..., { mode: 'director' })`) with `Directing` & film-count chips, `Director · <Title>` subtitle, Socials & Links (Google + IMDb/socials), expandable Biography & Details when present, omitted bottom portrait gallery (`#personImagesSec`), and switched `#personCreditsRow` to `.is-grid` (`3` columns mobile / `4` columns desktop) displaying directed films vertically scrollable in `#personScrollBody` (`openCreditFromPerson()`).

### Previous (`v2.2.12` Baseline Highlights)
1. **Borderless Official Google & Moctale Links (`index.html`, `MainActivity.java`, `AndroidManifest.xml`)**: Added `LoggerNativeBridge.openAppOrUrl("moctale.android.app", "https://www.moctale.in/")` + `<queries>` declaration for `moctale.android.app`; styled `#deepHeroActions` as pill-free `.hero-app-link` logo + text controls displaying Google's 4-color official `G` SVG (`OFFICIAL_GOOGLE_G_SVG`) and Moctale's verbatim `Moctale-logo-HQ.svg` wordmark beside it on Movies & Series.
2. **Adaptive Multi-Poster Calendar Cells (`index.html`)**: Updated `calBuildDayCellHtml()` to show `3–4` posters in a `2×2` `.is-quad` grid (`21×31px`), `5–6` posters in a `3×2` `.is-dense-6` grid (`15×22px`), and `5` posters + a `.cal-more-tile` (`+N`) when `7+` entries fall on one day — fitting both 5-week and 6-week mobile grids cleanly without vertical overflow.

### Previous (`v2.2.11` Baseline Highlights)
1. **Cast Member Info Card (`index.html`, `worker/src/index.js`, `server.js`)**: `#personOverlay` (`openCastMember()`, `openPersonCard()`, `renderPersonCard()`) with expandable biography, Socials & Links (`Instagram`, `X`, `TikTok`, `YouTube`, `Facebook`, `IMDb`, `Official Site`), Details, clickable `All`/`Films`/`Series` Filmography with `Logged`/`Watchlist` badges, Portraits gallery, and `Escape` + Android `backButton` handling.
2. **Native Social App Links (`MainActivity.java`, `index.html`)**: `LoggerNativeBridge.openExternalUrl(url)` dispatches `Intent.ACTION_VIEW` for `http(s)` links from cast socials and Deep Card external links.
3. **Cast Carousel Uniform Spacing (`index.html`)**: Locked `#deepCastRow` `.deep-cast-card` width to `84px` (`gap: 10px`) with 2-line wrapping so long actor/character labels no longer stretch gaps between photos.
4. **Watchlist Collection Per-Movie Pruning (`index.html`)**: Added persistent `excludedIds` support for Watchlist collections (`removeMovieFromCollection()`, `restoreMovieToCollection()`, `restoreAllCollectionMovies()`, `syncCollectionWatchlistEntry()`), live Watchlist counter/year shrinkage, `isCollectionComplete()` filtering, and collapsible removed-movies drawer in `#collOverlay`.
5. **Watchlist Bottom Append, Static Heart & Zero Scrollbars (`index.html`, `MainActivity.java`)**: Appended new Watchlist additions (`push` instead of `unshift`), removed `@keyframes heartPop` animation on tab switch, hid browser & native Android `WebView` scrollbars globally, and switched `#personBackdrop` to `applyPersonHeroCover()` (ambient blurred portrait wash / dark studio fallback).
6. **1-Click Google App Search (`index.html`, `MainActivity.java`, `AndroidManifest.xml`)**: Added `#deepGoogleBtn` in Movie/Media Info Cards (and `#deepWebsitesList`) plus `Google` in Cast Card `Socials & Links` dispatching `LoggerNativeBridge.openGoogleSearch()` (`Intent.ACTION_WEB_SEARCH` -> `com.google.android.googlequicksearchbox` with HTTPS fallback).

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 29`** and **`v2.2.20`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/29.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
