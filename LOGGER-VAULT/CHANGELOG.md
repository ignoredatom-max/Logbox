# 📜 Changelog — Version History & Major Milestones

> **Tag**: `#changelog` `#history`
> **Related Notes**: [[HOME]], [[CURRENT-STATE]], [[Feature Evolution]], [[Bug Fix History]]

This document records the chronological development history of **Logbox** (Logbox) from its initial release to the present day.

---

## 🏷️ Release History

### December 2026 — Web PWA & Android APK `v2.2.18` (2:3 Poster Widget, Fullscreen Media Wall Splash, 4 AM Day Cutoff, Inline Trailers & OTT App Links)
- **Android 2:3 Poster Widget (`PosterWidgetProvider`, `PosterWidgetManager`, `PosterRotateJobService`, `PosterContentProvider`, `MainActivity`, `AndroidManifest`, `index.html`)**: Built full-bleed resizable `2:3` home-screen widget rotating hourly through shuffled unique diary posters (`ContentProvider` max-API resolution up to `900×1350` JPEG) with invisible Left (prev), Center (open entry Info Card via `onCreate`/`onNewIntent`), and Right (next) touch zones and bidirectional neighbor caching.
- **Fullscreen Headerless Media Wall & Splash Wave Reveal (`index.html`)**: Removed Media Wall header and filter bar to expand the poster mosaic below the status bar (`env(safe-area-inset-*)`), added compact floating Share pill (`#wallShareBtn`), `popstate`/backdrop dismissal, `1s` editorial `media wall.` splash lockup matched to launch splash scale, and `0.54s` diagonal poster wave reveal.
- **4:00 AM Diary Day Cutoff (`index.html`)**: Shifted logical day rollover to `04:00 AM` local time via `toDiaryDate()` / `getDiaryNow()` across Diary rows/months, Calendar, Streaks, Profile Stats/Insights, Game Journeys, backup filenames, and Public Diary while keeping legacy `00:00:00` custom dates intact and storing new custom dates at `12:00` noon.
- **Inline Trailer Player & Direct OTT App Icons (`index.html`, `MainActivity`, `AndroidManifest`)**: Played YouTube trailers/clips inside `#deepMediaPlayerStage` (`Media & Trailers`) and screenshots inside `#deepImageLightbox`; made TMDB streaming provider icons launch installed OTT apps (`openAppOrUrl()` with browser homepage fallback); added isolated `dev` sandbox seed (`activateDevMode()`, `IS_DEV_SESSION`); replaced main header breakdown with faint `27px` monochrome expandable `#headerCounts` numeral + uniform `logged N this month` subheading; enlarged Public Profile Top Picks/Favourites posters and added inline written reviews to Recent Activity; bumped `sw.js` to `logbox-cache-v2218`.

### December 2026 — Web PWA & Android APK `v2.2.17` (Info Card Title Prominence & Watchlist / Calendar / Profile Scale-Up)
- **Info Card Content Titles (`+2px`) & List Titles (`+1px`) (`index.html`, `sw.js`)**: Increased `#deepTitle` / `#personName` (`.deep-title` `23px -> 25px`), `#collHeaderTitle` (`.coll-header-title` `18px -> 20px`), and `.info-title` (`19px -> 21px`) while keeping all other Info Card copy unchanged; bumped `.row-title`, `.wl-title`, `.fav-title`, `.diary-search-title`, and `.diary-search-coll-title` (`16px -> 17px`) while leaving `.row-day` date boxes (`19px`) and `.header` untouched; bumped `sw.js` to `logbox-cache-v2217`.
- **Watchlist, Calendar & Profile Components (`+1px`) (`index.html`)**: Scaled all `#page-watchlist` (`#page-watchlist .seg-btn`, `.wl-count-label`, `.wl-*`, `#page-watchlist .row-year`, `.upcoming-*`), `#page-calendar` (`.cal-month-name`/`.cal-year-name`, `.cal-weekday`, `.cal-day-num` `14.5px`, `.cal-more-*`, `.cal-day-sheet-*`, `.cal-picker-*`), and `#page-profile` (`.profile-name` `24px`, `.profile-*`, `#topPicksGrid`, `.pstat-*`, `.act-*`, `buildDetailedStatsHtml()`, `#page-profile .atomyn-signature`) components by `+1px` with page headers and subheadings unchanged.

### December 2026 — Web PWA & Android APK `v2.2.16` (Permanent Editorial Serif, `logbox.` Wordmark, Optically Aligned Headers & Typography Scale-Up)
- **Permanent Editorial Serif & Cleanup (`index.html`, `sw.js`)**: Locked Classic Editorial Serif (**Playfair Display**, **Tinos**, **Source Serif 4**) as the sole app typography; removed the Settings `#fontModeRow` switcher, `.font-normal` CSS overrides, `setFontMode()` / `lgr_font_mode`, `fontMode` Firestore sync, and unused `.logo-img-slot` PNG slots; bumped `sw.js` to `logbox-cache-v2216`.
- **`logbox.` Editorial Imprint Period, Larger Splash & Optically Equal Headers (`index.html`)**: Rendered `.logo-text` across Launch Splash, Diary header, Public Profile, Tutorial, and Share Card as **`logbox.`** with a red Playfair Display period (`.logo-period`); enlarged `.logo-text.is-splash` (`clamp(50px, 13vw, 64px)`), `.launch-accent-bar` (`84px × 3px`), and `.launch-splash-glow` (`340×170px`); unified `.header` padding (`10px 16px 6px`) and balanced `.logo-text` (`34px`) alongside Title Case `.page-header-title` (`31px`, `height: 38px; line-height: 38px`) and `.header-sub` (`11px`, `line-height: 15px`) so all tab headers and subheadings share exact coordinates.
- **`+1px` Hierarchy Scale Across Info Cards, Lists, Upcoming, Calendar & Profile (`index.html`)**: Increased all text components in `#deepOverlay`, `#personOverlay`, `#collOverlay`, `#infoOverlay`, and `.journey-horiz-*` by `+1px`; increased list names (`15px -> 16px` on `.row-title`, `.wl-title`, `.fav-title`, `.diary-search-title`, `.diary-search-coll-title` while keeping `.row-day` date boxes unchanged), `.upcoming-title` (`11px -> 12px`), Calendar `.cal-day-num` (`12.5px -> 13.5px`), Profile username `.profile-name` (`20px -> 23px`), and all Profile cards/stats/charts (`+1px`).

### December 2026 — Web PWA & Android APK `v2.2.15` (Classic Serif Typography Toggle, Status Tag Cleanup & Horizontal Game Journey)
- **Classic Editorial Serif & Persistent App Font Setting (`index.html`, `sw.js`)**: Switched default typography to **Playfair Display** (`logbox` wordmark & display headings), **Tinos** (Times New Roman equivalent for lists, dates, reviews & overviews), and **Source Serif 4** (submenus, nav dock, filters, counters & tags); added a persistent **App Font** (`Serif` | `Normal`) toggle in `#settingsSheet` (`setFontMode()`, `lgr_font_mode` `<head>` pre-paint script + Firestore `meta/profile.fontMode` sync) restoring standard Sans + box-pill `logo.png` cleanly across opens; added offline caching for Google Fonts in `sw.js` (`logbox-cache-v2215`).
- **Streamlined Status Tags & Game Replays (`index.html`)**: Removed `Dropped` across Films, Series, and Games, removed `Watching` from Series (`Finished` & `Rewatched` only), labeled Game repeat entries **`Replayed`** (`getRepeatLabel()`) across Diary, Favourites, Public Profiles, Share Cards, Top Picks, `#dupBanner`, and Deep Cards, normalized legacy `dropped`/`watching` values on read/edit, and updated `isEntryRewatch()` for per-season duplicate detection.
- **Horizontal Monochromatic Game / Series Journey (`index.html`)**: Moved `#deepJourneySec` directly below Review (`#deepPersonalSec`) and redesigned it into `.journey-horiz-shell` featuring borderless monochrome **Started** → track line/dots/arrow → **Finished** nodes beside a separated **Completed in** column with bold dates and `Weeks` / `Months` / `Years` / `Days` durations.

### December 2026 — Web PWA & Android APK `v2.2.14` (Bottom Navbar Reordering)
- **Bottom Navigation Order (`index.html`)**: Swapped `Watchlist` and `Calendar` inside `.nav-dock` (`Diary` → `Watchlist` → `Calendar` → `Profile`) and updated `PAGE_TAB_ORDER` so sliding page transitions (`switchAppPage()`) and the bounded spring `#navIndicator` match tab sequence seamlessly.

### December 2026 — Web PWA & Android APK `v2.2.13` (Clickable Directors & Vertical-Grid Director Info Cards)
- **Clickable Director Info Links (`index.html`)**: Converted plain director names inside `renderDeepCard()`'s `#deepDetailsGrid` into individually clickable `.deep-kv-link` buttons (`_activeDeepDirectors`, `openDirectorMember(idx)`), supporting both single-director and multi-director films.
- **Director Info Card Vertical Grid (`index.html`)**: Added `mode: 'director'` to `openPersonCard()` / `renderPersonCard()` / `renderPersonCredits()` inside `#personOverlay` featuring Logbox's ambient blurred hero cover & portrait, `Directing` & `N Films` chips, `Director · <Title>` subtitle, Socials & Google links, optional Biography & Details, no bottom Photos gallery (`#personImagesSec` hidden), and a `.person-credits-row.is-grid` vertical scroll grid (`3` columns mobile / `4` columns desktop) of movies directed by the filmmaker where tapping any film poster opens its `#deepOverlay`.

### December 2026 — Web PWA & Android APK `v2.2.12` (Borderless Official Moctale & Google App Links, Adaptive 4/6-Poster Calendar Cells)
- **Borderless Official Google & Moctale Hero Links (`index.html`, `MainActivity.java`, `AndroidManifest.xml`)**: Added `LoggerNativeBridge.openAppOrUrl(packageName, fallbackUrl)` and `moctale.android.app` `<queries>` declaration so `#deepMoctaleBtn` on Movie/Series Info Cards launches the installed Moctale Android app directly (or falls back to `https://www.moctale.in/`); replaced pill hero button styling with transparent `.hero-app-link` logo + text controls featuring the verbatim `Moctale-logo-HQ.svg` vector mark and Google's official 4-color `G` mark across `#deepGoogleBtn`, `#deepWebsitesList`, and Cast Card `Socials & Links`.
- **Adaptive Multi-Poster Calendar Cells (`index.html`)**: Upgraded `calBuildDayCellHtml()` and Calendar cell grid styles from capping at `2` thumbnails (`+2` pill at `3+`) to responsive `2×2` (`3–4` posters at `21×31px`) and `3×2` (`.is-dense-6` displaying up to `6` posters at `15×22px`), showing a matching `.cal-more-tile` (`+N`) in the 6th slot only when more than `6` entries are logged on a single date.

### December 2026 — Web PWA & Android APK `v2.2.11` (Cast Member Cards, Google App Search, Collection Pruning, Queue Order & Chrome Polish)
- **One-Click Google App Search (`index.html`, `MainActivity.java`, `AndroidManifest.xml`)**: Added `LoggerNativeBridge.openGoogleSearch(query)` (`Intent.ACTION_WEB_SEARCH` targeting `com.google.android.googlequicksearchbox` with `ACTION_VIEW` fallback and Android 11+ `<queries>` declarations) wired to `openGoogleSearch()` across `#deepGoogleBtn` / `#deepWebsitesList` on Media Info Cards and `Socials & Links` on Cast Member Info Cards (including fallbacks).
- **Watchlist Bottom Append (`index.html`)**: Changed all Watchlist add paths (`addBtn`, `showInfoCard`, `toggleCollectionWL`, `toggleMovieWLFromCollection`, `quickAddDeepToWL`) from `wl.unshift(...)` to `wl.push(...)` so newly added entries queue at the bottom and older items naturally rise to the top as entries are watched and logged.
- **Static Diary Heart & Hidden System Scrollbars (`index.html`, `MainActivity.java`)**: Removed the `@keyframes heartPop` CSS beat animation on `.row-fav-inline.on` / `.fav-btn.on` so favourite hearts stay static across tab switches; hid system vertical/horizontal scrollbars app-wide via `scrollbar-width: none !important` / `::-webkit-scrollbar { display: none !important }` and `webView.setVerticalScrollBarEnabled(false)` / `setHorizontalScrollBarEnabled(false)`.
- **Person-Accurate Cast Hero Backdrop (`index.html`)**: Replaced credit-based movie artwork behind `#personHeroWrap` with `applyPersonHeroCover()` rendering the cast member's own blurred ambient portrait wash (`.person-ambient-backdrop`) or a sleek studio radial/grid placeholder (`.person-backdrop-ph`) when no portrait exists.
- **Custom Watchlist Collection Pruning (`index.html`)**: Users with a Movie Collection in their Watchlist can now remove individual unwanted movies directly inside `#collOverlay` (`removeMovieFromCollection()`), dynamically shrinking `parts`, `partIds`, `partsCount`, `year` span, and `#1..#N` timeline numbering; Watchlist rows show trimmed counts (`3 of 4 Films`), `isCollectionComplete()` honors `excludedIds`, and a collapsible bottom drawer lets users inspect or restore removed movies (`restoreMovieToCollection()`, `restoreAllCollectionMovies()`).
- **Cast Member Info Card (`index.html`, `worker/src/index.js`, `server.js`)**: Added `GET /api/person/:id` (`append_to_response=combined_credits,external_ids,images`) and matching `#personOverlay` bottom sheet (`z-index: 965`) opened on tapping any cast member in `#deepCastRow`; includes cinematic credit backdrop, portrait hero, expandable biography (`Read more`/`Show less`), Socials & Links (`Instagram`, `X`, `TikTok`, `YouTube`, `Facebook`, `IMDb`, `Official Site`), Personal Details (`Born`/`Died`/Age, Birthplace, Role in title, Also Known As), filterable clickable Filmography (`All`/`Films`/`Series` with `Logged`/`Watchlist` badges), and Portrait gallery with synchronized Escape + Android Back stack dismissal.
- **Native Social App Deep Linking (`MainActivity.java`, `index.html`)**: Added `LoggerNativeBridge.openExternalUrl(url)` (`Intent.ACTION_VIEW`) and wired `openExternalUrl()` across cast social links and Deep Card websites so Android APKs launch Instagram, X, TikTok, YouTube, Facebook, and IMDb directly in their native apps.
- **Consistent Cast Carousel Spacing (`index.html`)**: Fixed flexbox `min-width: auto` widening on `.deep-cast-card` by enforcing uniform `84px` card widths (`min-width: 84px; max-width: 84px`), `10px` gaps, and 2-line text clamping (while preserving `#deepFranchiseRow .deep-cast-card` widths).

### November 2026 — Web PWA & Android APK `v2.2.10` (Long-Background Resume Veil, Search/Collection Redesign & Monochrome Polish)
- **Android Multi-Minute Background Resume Fix (`MainActivity.java`)**: Removed redundant `View.LAYER_TYPE_HARDWARE` (`View.LAYER_TYPE_NONE`) on `WebView` and added an `API 26+` `PixelCopy` + `WebView.postVisualStateCallback` snapshot veil captured on `onPause()`, displayed when `onStop()` occurs, and faded once Chromium commits its live GPU frame.
- **Universal Search Editorial Redesign (`index.html`)**: Replaced blue focus/Cancel/highlight accents with monochrome styling, removed backgrounds/borders from `.diary-search-clear` & `.sel-clear`, enlarged posters to `58×84px`, flattened cards with `1px` inset hairline dividers (`left: 74px`), replaced `"Film"`/`"Series"`/`"Game"` text tags with monochrome SVG icons (`.search-type-svg`), and added borderless color-coded rating labels.
- **Movie Collection View Redesign (`index.html`)**: Removed card/poster/close borders, replaced circled node badges and solid blue spine with borderless `#1`, `#2`… numerals joined by faint `1px` vertical white segments, added `1px` inset horizontal dividers (`left: 112px`), color-coded borderless ratings, made Watchlist tags monochrome, and hid per-movie `+ Watchlist` buttons whenever the collection is already in the watchlist (`.is-coll-in-wl`).
- **Borderless Monochrome Toasts, Support & Settings (`index.html`)**: Removed toast circle borders/fills and `<circle>` SVG outlines (`toast-error` red icon only), stripped borders/boxes from `#aboutOverlay` Support sections and Close button, and stripped borders/boxes from `#settingsSheet` buttons/icons while keeping TMDB (`#01b4e4`) and IGDB (`#9147ff`/`#a970ff`) signature colors.
- **Profile, Public Profile Bio, Upcoming Shelf & Diary Scroll Polish (`index.html`)**: Relocated `#profileFavsShortcut` below `#profileHeaderBlock` as full-width `.profile-favs-wide-btn`; rendered user bio (`getPubBio(uid)`) in `#pubBio`; tightened `.upcoming-grid` gap (`10px` → `7px`) and added adaptive `#upcomingScrollWrap` right-edge fade shadow; kept `.month-header` at uniform `z-index: 50` above `.row` (`z-index: 1`) for smooth sticky transitions.

### November 2026 — Web PWA & Android APK `v2.2.9` (Flush Header Logo & Borderless Enlarged App Icons)
- **Flush & Enlarged Header Wordmark (`logo.png`, `index.html`, `sw.js`)**: Auto-cropped transparent padding from `logo.png` (`686×192`, `visible_bbox=[0,0..685,191]`) so the `"log"` stem aligns flush (`0px` delta) above `"personal media diary"`, enlarged visible logo height inside `#page-log .header` (`37px` visible height inside locked `76px` header with `object-position: left center`), scaled splash (`38px`), tutorial (`30px`), and share card (`15px`) wordmarks proportionally, and bumped `SW_CACHE` to `logbox-cache-v229`.
- **Borderless Enlarged App Icons (`icon-192.png`, `icon-512.png`, `fastlane/metadata/android/en-US/icon.png`, `android/app/src/main/res/mipmap-*`)**: Removed the `#1B1F27` inner box border from the `lb` monogram + 3 colored dots icon and enlarged mark scaling right to the outer edges (`0.64` squircle, `0.52` round, `0.39` Android adaptive foreground safely inside `66.7%` circular launcher masks).

### November 2026 — Web PWA & Android APK `v2.2.8` (Logbox Rebrand, Box Pill Logo & Unified 76px Headers)
- **Complete Logbox Rebrand & Repository Rename (`index.html`, `manifest.json`, `capacitor.config.json`, `README.md`, `fdroid/`, `fastlane/`, `scripts/`, `worker/`, `LOGGER-VAULT/`)**: Renamed all visible `Logger` / `loGGer`, `ATOMYN`, and `Project-FlickShelft` references across UI, About/Footers, Single Entry Share Card, Movie Wall Canvas export, backups, GitHub repo (`ignoredatom-max/Logbox`), and documentation to **Logbox**.
- **Box Pill Brand Graphics (`logo.png`, `icon-192.png`, `icon-512.png`, `android/app/src/main/res/`)**: Designed and generated crisp Box Pill transparent header wordmark (`log [box]` + 3 media dots), matching `lb` squircle/circle favicons & app icons, adaptive Android mipmaps, and `#111318` splash drawables.
- **Unified `76px` Headers Across All Views (`index.html`)**: Standardized `.header` height (`76px`, `padding: 14px 16px 8px`), `.header .logo-wrap` min-height (`38px`), and `.page-header-title` typography across Diary, Watchlist, Favourites, Calendar, Profile, and Media Wall.

### November 2026 — Web PWA & Android APK `v2.2.7` (Date Box Square Lock & Slight Numeral Size Bump)
- **Diary Date Box Refinement (`index.html`)**: Reinforced `46×46px` square lock (`min-width: 46px; min-height: 46px; aspect-ratio: 1 / 1`) on `.row-day` and slightly bumped date numeral size from `17.5px` to `19px`.

### November 2026 — Web PWA & Android APK `v2.2.6` (Bottom-Right Modal Controls, Square Date Boxes, Flat Favourites & Deduplicated Public Overview)
- **Bottom-Right Add/Edit Modal Tools (`index.html`)**: Moved `#dateBtn`, `#favBtn`, `#modalCloseBtn`, and expandable `#dateRow` from `.modal-title-row` into `.modal-bottom-tools` at the bottom-right of `#overlay`.
- **Square Diary Date Boxes (`index.html`)**: Widened `.row-day` from `39×46px` to `46×46px` (`box-sizing: border-box`, symmetric horizontal padding) and shifted `.row-sep` from `105px` to `112px`.
- **Flat Favourites List & Icon-Only Back Button (`index.html`)**: Converted `.fav-card` / `#fav-list` (`renderFavs()`) to the flat edge-to-edge Watchlist/Diary row design (`35×52px` poster, `left: 57px` `.fav-row-sep`, label-only ratings, `S1` tags, 4-line review SVG) and made `.favs-back-btn` transparent borderless icon-only.
- **Public Profile Deduplication (`index.html`)**: Filtered `topPicks` out of Overview's 4-card `topFavs` showcase inside `renderPublicOverview()` so Top 5 Picks never repeat right below in Favourites.

### November 2026 — Web PWA & Android APK `v2.2.5` (Single-Back Modal Dismiss, FAB Hover Fix & Public Profile Overhaul)
- **Single-Back Dialog Dismissal with Open IME (`MainActivity.java`, `index.html`)**: Tracked non-programmatic IME visibility dismissal transitions in `configureSystemWindow()` -> `window.__onNativeImeHidden()`, guarded by recent non-input pointerdowns inside `#overlay`, so a single Android back swipe closes both the auto-opened keyboard and `#overlay` cleanly.
- **Sticky `:hover` Fix on `+` Button (`index.html`)**: Scoped `.nav-add-btn:hover` inside `@media (hover: hover) and (pointer: fine)` and blurred `#navAddBtn` inside `cancelModalMorphAnims()` / `openModal()` so closing `#overlay` via Android back gesture always restores `#111318`.
- **Public Profile Overhaul & Shared Detailed Stats (`index.html`)**: Removed the `.pub-hero` card border/shadow and matched `.pub-topbar` to `#111318`; evenly distributed the 4 `.pub-tabs-bar` columns (`Overview`, `Diary`, `Favourites`, `Stats`); fit all 5 Top Picks into one horizontal row (`.pub-favs-grid`); capped Overview Favourites to 4 in one row with a `View More ›` button; matched Recent Activity & Diary (with month headers and `#pubDiaryTypeSeg` spring filter bar) to the full-width editorial `.row` list & `.row-sep` dividers; extracted shared `buildDetailedStatsHtml(entries, prefix)` / multi-prefix `renderActivityGraphHtml()` to bring full breakdown, donut, ratings, activity graph, top genres, and Best Of stats to Public Profile; and updated `#deepPersonalHdr` to `User Logged Entry` in read-only mode.

### November 2026 — Web PWA & Android APK `v2.2.4` (Clean Top Header Edge & `#111318` Launch Splash)
- **Removed Top 1px Gradient Line (`index.html`)**: Removed the legacy `body::before` fixed `1px` red/teal/green gradient strip at `top: 0`, which was visible between the Android status bar and headers on Watchlist, Calendar, and Profile tabs.
- **Header-Matched Launch & Splash Backgrounds (`index.html`, `colors.xml`, `values/styles.xml`, `values-v31/styles.xml`)**: Updated `.launch-splash` background from `#191C20` to `#111318` and added `@color/logger_splash_bg` (`#111318`) for `AppTheme.NoActionBarLaunch` (and `android:statusBarColor` across app themes) so the loading screen matches the header cleanly.

### November 2026 — Web PWA & Android APK `v2.2.3` (Seamless Android Status Bar `#111318` & Gesture Bar `#191C20` Integration)
- **Native Android System Bar Color Matching (`MainActivity.java`, `colors.xml`, `capacitor.config.json`)**: Updated `configureSystemWindow()` with a dual-zone `contentView` background drawable (paints `#111318` behind the top `bars.top` status-bar inset even on Android 15/16 edge-to-edge and `#191C20` across app/bottom navigation insets), updated `setStatusBarColor` / `setNavigationBarColor` / `WebView` / `logger_bg` / `capacitor.config.json` accordingly, and synced `manifest.json` (`theme_color: #111318`, `background_color: #191C20`).
- **Dynamic Overlay Status Bar Sync (`MainActivity.java`, `index.html`)**: Exposed `LoggerNativeBridge.setStatusBarColor(hex)` and `syncSystemBarColor(hex)` so opening `#overlay` or `#deepOverlay` switches the status bar smoothly to `#191C20` and restores `#111318` on close.

### November 2026 — Web PWA & Android APK `v2.2.2` (Dark Slate Chrome, Pure-GPU FAB Morph, Seamless Calendar/Media Wall & Recents Resume Fix)
- **Dark Slate Surfaces & Scroll Shadow Polish (`index.html`)**: Updated app canvas to `#191C20` (`--bg2: #20242A`, `--bg3: #272C33`, `--bg4: #313740`), solid `#111318` non-blurred headers & opaque bottom nav/FAB, and `#23272D` `.month-header` separators; moved Diary scroll shadow from `#logStickyHeader` onto `.month-header.is-stuck` (`updateStuckMonthHeaders()`).
- **Pure-GPU `+` Button Morph & Lower Log Modal (`index.html`)**: Added compositor-only `#modalMorphSurface` + `#modalMorphTint` squircle expansion from `#navAddBtn` into the lower-positioned borderless `#overlay` Log sheet (`padding-top: 58px`), with empty-space click dismissal closing both the modal and keyboard cleanly.
- **Calendar, Media Wall, Watchlist, Profile & Deep Card Refinements (`index.html`)**: Removed the border between the Calendar header and month selector and moved `#calTodayBtn` inline to the top-right header; updated Profile header to a spacious `78×78px` avatar layout; restored `130px` Upcoming cards in Watchlist; styled Media Wall header like Calendar/Watchlist with pure-white `#wallSeg` spring pills and poster-only `#wallZoomWrap` morph zoom; kept only `#deepAgeChip` below `#deepTitle` and removed the multi-country `#deepAgeSec` grid.
- **Android Recents Resume Blank-Flash Fix (`MainActivity.java`)**: Prevented `window.setAttributes(params)` (`preferredDisplayModeId`) from re-running on every `onResume()`, enabled `WebSettings.setOffscreenPreRaster(true)` + `RENDERER_PRIORITY_IMPORTANT` (`false`), and added `postInvalidateOnAnimation()` on `onStart()`/`onResume()`.

### November 2026 — Web PWA & Android APK `v2.2.1` (Balanced Row Spacing, Log Modal Keyboard Fix & Haptics Removal)
- **Balanced Middleground List Density (`index.html`)**: Tuned both Diary (`.row`) and Watchlist (`.wl-card`) rows to a balanced `66px` vertical rhythm (`7px` vertical padding, `35×52px` posters, `39×46px` Diary day box, `105px`/`57px` inset dividers).
- **Log Entry Modal Spacing & Android Keyboard Fix (`index.html`)**: Increased `.modal-inner` top padding to `calc(34px + env(safe-area-inset-top, 0px))` and scoped `.modal` field/action spacing (`20px`/`15px`/`26px`); removed `virtualkeyboardpolicy="manual"` from `#searchInp`, forced synchronous reflow before focusing `#searchInp` inside `openModal()`, and scoped `scrollTop = 0` to `#searchInp` focus so the Android keyboard opens reliably on both dialog open and input tap.
- **UI Haptics Removed (`index.html`, `MainActivity.java`)**: Removed `haptic()`, `initGlobalUiHaptics()`, all UI `haptic(...)` triggers, and native `LoggerNativeBridge.triggerHaptic` / `performNativeHaptic()` while keeping `LoggerNativeBridge.hideKeyboard()` intact.

### November 2026 — Web PWA & Android APK `v2.2.0` (Minimalist Editorial UI Overhaul, Full-Screen Swipe Calendar, Flat Watchlist & Profile Redesign)
- **Diary Header, Counters & Compact Row Layout (`index.html`)**: Removed borders/outlines from Search, Movie Wall, and Sort toolbar controls (`#toolbarSearchBtn`, `#movieWallBtn`, `#sortSel`); moved `#settingsBtn` to Profile; applied `--font-mono` to both numbers and labels on `Films / Series / Games` counters. Updated Diary rows (`.row`) to `60px` compact height (`5px` vertical padding), thin no-fill date boxes (`38×44px`, `font-weight: 300`), inset dividers starting after posters (`.row-sep`), label-only rating text, inline series season tags (`Severance S1`), 4-line written-review SVGs, and monochrome borderless `Rewatched`/`Started` labels for unrated logs.
- **Deep Media Info Card Redesign (`index.html`)**: Removed close button frame and moved `#deepClose` into `#deepHeroWrap` so it scrolls off cleanly with the hero backdrop; made metadata chips monochrome borderless with SVG-only media type icon; moved **Your Logbox Entry** above **Overview** with borderless styling, rating-colored hero typography, and icon-only Edit/Share/Delete buttons; filtered **Where to Watch · IN** strictly to India (`IN`) streaming platforms (no Rent/Buy); stripped box borders across lower sections with inset dividers (`syncDeepSectionDividers()`) and white-shaded icons; enlarged Cast portraits to `75×100px` (`3:4`) vertical squircles; removed `#deepSimilarSec`.
- **Full-Screen One-Swipe Calendar (`index.html`)**: Removed `Month / Year / All Time` switcher and persistent bottom entries list; re-added sticky `Calendar` header above compact inline `14.5px` `Month Year ▾` trigger & `[DD]` Today button; built full-viewport single-month grid with faint previous/next month spillover dates (`.cal-day.cal-other-month`); implemented discrete 1-month-per-swipe vertical navigation (`stepCalendarMonth()`, `initCalSwipeNavigation()`) plus clickable `#calDayOverlay` entry sheet and `#calPickerOverlay` any-year (`1900–2100`) month selector.
- **Watchlist Flat Rows, Pure Green Swipe & Compact Upcoming (`index.html`)**: Styled Watchlist rows flat (`background: var(--bg)`, `34×50px` posters, inset dividers, no date box); fixed `.wl-swipe-action-left`/`.wl-swipe-action-right` overlap so right-swipe `Log It` reveals pure `#00c566` green while preserving red `Remove` and `.wl-drag-handle` reordering; shrank Upcoming cards (`112px` width).
- **Profile Header, Bio, 5-Pick Row, Monochrome Stats & Edge-to-Edge Modal (`index.html`)**: Added matching sticky `Profile` header holding borderless Heart (`#profileFavsShortcut`) and Settings (`#settingsBtn`) icons; redesigned `#profileHeaderBlock` with left `68×68px` PFP + right Name, basic stats, editable Bio (`editProfileBio()`), and corner Preview/Copy-Link icons; resized Top Picks to `5` max fitting one line (`repeat(5, minmax(0, 1fr))`) with 2-line title wrapping; updated Stats to monochrome typography/bars using color strictly for Films/Series/Games and Ratings; made `#overlay` Log Entry modal full-bleed edge-to-edge without outer card border and with 3 borderless top-right icons.

### November 2026 — Web PWA & Android APK `v2.1.9` (Seamless `#0d0d0f` Cold Launch Handoff & Hardware Micro-Haptics)
- **Hardware-Calibrated Micro-Haptics (`MainActivity.java`, `index.html`)**: Replaced all legacy timed `navigator.vibrate(...)` buzzes across the UI with `haptic(style)` (`22ms` debounced) + `initGlobalUiHaptics()` global tap delegation. Inside Android APKs, calls `LoggerNativeBridge.triggerHaptic(style)` -> `View.performHapticFeedback()` waveforms (`SEGMENT_TICK`, `SEGMENT_FREQUENT_TICK` / `TEXT_HANDLE_MOVE`, `TOGGLE_ON/OFF`, `CONFIRM`, `REJECT`, `CONTEXT_CLICK`, `CLOCK_TICK`) instead of motor buzzes.
- **Eliminated Grey Android 12+ StartingWindow Double-Splash (`values/styles.xml`, `values-v31/styles.xml`, `values/colors.xml`, `drawable/launch_transparent.xml`, `capacitor.config.json`, `MainActivity.java`)**: Fixed `AppTheme.NoActionBarLaunch` (`Theme.SplashScreen`) missing Android 12+ overrides (`windowSplashScreenBackground = #0d0d0f`, `windowSplashScreenAnimatedIcon = @drawable/launch_transparent`, `windowSplashScreenAnimationDuration = 0`, `postSplashScreenTheme = @style/AppTheme.NoActionBar`, `isLightTheme = false`, `android:background = @null`) and set Capacitor `backgroundColor: "#0d0d0f"` + `webView.setBackgroundColor(darkBg)` so the APK opens cleanly into pitch `#0d0d0f` straight into WebView's single `#launchSplash` animation.

### November 2026 — Web PWA & Android APK `v2.1.8` (Smooth Glide, Calendar Yearly/All-Time, Movie Wall Fix, IME Dismissal, Settings Redesign & Launch Splash)
- **Spring Glide, Squircle FAB & Page Transitions (`index.html`)**: Tuned `animateBoundSpringPill()` (`stiffness = 240, damping = 16.2`) for silky gliding motion while preserving strict edge-compressing bounds; converted `#navAddBtn` (`64×64`) to an iOS-style `20px` squircle; added `switchAppPage()` directional `210ms` page transitions (`fill: 'none'` + `body overflow-x: clip` preserving sticky headers).
- **Android IME Keyboard Dismissal (`index.html`, `MainActivity.java`)**: Added `dismissKeyboardUnified()` calling `.blur()` before `inert`, `navigator.virtualKeyboard.hide()`, cancellable focus timers, and native `LoggerNativeBridge.hideKeyboard()` (`InputMethodManager` + `WindowInsetsControllerCompat`) on closing modals/search/sheets.
- **Movie Wall Poster Reliability & Global Fallback (`index.html`)**: Removed `crossorigin="anonymous"` and `loading="lazy"` on visible Movie Wall tiles to eliminate HTTP cache CORS failures, added `_renderedWallSig` to stop double-wipe fetches, added 3-stage `onWallPosterError()` (optimized -> raw -> Worker `/api/image` -> `.wall-item-ph` SVG placeholder), added `notaint=1` + fallbacks to `shareMovieWall()`, and exposed `window.onPosterError`.
- **Calendar Yearly & All-Time Views (`index.html`)**: Added `#calViewSeg` (`Month | Year | All Time`) with `renderCalendarYearView()` (3×4 12-month weekday heatmap + totals + month drill-down) and `renderCalendarAllTimeView()` (multi-year archive cards, ratio bars, longest streak calculation, 12-month strips, and year-grouped timeline).
- **Compact High-Contrast Settings Sheet (`index.html`)**: Replaced vertical rows and `⬇️`/`⬆️` emojis with a compact 2×2 SVG action tile grid and high-contrast TMDB/IGDB footer cards (`color: var(--text) !important`).
- **Launch Logo Splash + Background Warm-Up (`index.html`)**: Added `#launchSplash` (`~0.82s` + `0.28s` fade-out) coordinated via `__notifyLoggerBootReady()` alongside `warmAppAssetsInBackground()` pre-decoding up to 48 posters across Diary, Watchlist, Profile, Calendar, and Movie Wall during launch.

### November 2026 — Web PWA & Android APK `v2.1.7` (Elastic Edge-Compressing Spring Pill Indicators)
- **Bounded Spring Physics Across All Sliding Pills (`index.html`)**: Replaced unconstrained CSS `cubic-bezier(0.34, 1.56, 0.64, 1)` overshoot on `#navIndicator` (bottom navigation dock), `.seg-indicator` (Diary/Watchlist/Favourites filter bars), and `#ratingIndicator` (modal rating selector) with a shared high-refresh-rate spring solver (`animateBoundSpringPill()`) plus `overflow: hidden` track containment. Preserves lively middle-to-middle spring bounce while cushioning overshoot past either edge into smooth width compression inside the track boundary so pills never slide outside the bar.

### November 2026 — Web PWA & Android APK `v2.1.6` (Zero-Delay Tabs, Offline Cold-Boot Cache, 1px Sticky Seam Fix & Public Profile Repair)
- **Removed 1px Sticky Header / Month Seam (`index.html`)**: Tucked `.month-header` sticky position (`top: calc(var(--sticky-top, 96px) - 1px)`) behind `#logStickyHeader` (`z-index: 860`) and replaced delayed integer `offsetHeight` reads with synchronous `Math.floor(getBoundingClientRect().height)` + `ResizeObserver` (`syncStickyTopNow()`).
- **Offline-First Cold Boot & Background Cloud Sync (`index.html`, `sw.js`)**: Enabled Firestore `persistentLocalCache` (`initializeFirestore` with `persistentMultipleTabManager` / fallback), added `sw.js` (`Cache-First` for Firebase `10.12.0` & `html2canvas` SDKs; `Network-First` shell on Web PWA), non-blocking font loading + `defer` on `html2canvas`, `lgr_last_uid` cold hydration + parallel `Promise.all([loadUserProfile(), fsLoad()])` diff-checked sync, and pre-rendered all 5 tabs on boot.
- **Instant Zero-Delay Tab Switching (`index.html`)**: Removed `pageFadeIn`/`fadeIn`/`fadeUp`/`posterFadeIn` delays and per-card inline `animation-delay` stagger on rows/watchlist/favourites/upcoming/profile cards, removed the 450ms profile counter ticker delay, and added `_tabDirty` dirty-flag tracking so clicking bottom nav tabs paints instantaneously without rebuilding unchanged DOM.
- **Fixed Public Profile (`?u=<uid>`) Overlapping & Oversized Posters (`index.html`)**: Replaced inline `onerror="..."` SVG markup strings (`getMediaSvgIcon` containing unescaped `"`) in `pubPosterCard()` and `pubDiaryRow()` with `renderPosterHtml()` and added CSS Grid `min-width: 0` containment.
- **Dual-Platform Release Policy**: Documented across `AGENTS.md`, `AI-START-HERE.md`, and `How to Release Changes.md` that `"the update"` always deploys to both the Web PWA and Android APK.

### November 2026 — Android APK `v2.1.5` (High Refresh Rate 90Hz/120Hz/144Hz Support)
- **Native Peak Refresh Rate**: Updated `MainActivity.java` (`enableHighRefreshRate()`) to select the highest `Display.Mode` refresh rate matching native resolution (`preferredDisplayModeId`) and set Android 15+ `REQUESTED_FRAME_RATE_CATEGORY_HIGH` on the `WebView`, with `android:hardwareAccelerated="true"` explicitly enabled in `AndroidManifest.xml`.
- **120fps WebView Polish (`index.html`)**: Eliminated redundant per-scroll `.sticky-header` DOM queries/toggles, added `will-change: transform, opacity` on `.nav` and `.deep-backdrop`, and switched hero parallax to `translate3d`.

### November 2026 — Android APK `v2.1.4` (F-Droid Repo, Auto-Prune Releases, In-App Updater & FOSS Metadata)
- **Custom F-Droid Repository on GitHub Pages**: Added `.github/workflows/pages-and-fdroid.yml`, `fdroid/metadata/com.atomyn.logger.yml`, and `fdroid/index.html` to publish a persistently signed F-Droid repo at `/fdroid/repo` alongside the main Web PWA.
- **Auto-Prune Old GitHub Releases & Release Automation**: Workflow and `scripts/release-apk.ps1` (`npm run apk:publish`) keep only the latest 1 release on GitHub Releases and locally in `dist/` so APKs do not pile up.
- **In-App Update Checker (`index.html`)**: Added Settings update item (`#checkUpdateBtn`) and non-intrusive launch update check (`checkNativeAppUpdate()`) gated strictly to `IS_NATIVE_APP`.
- **IzzyOnDroid Readiness & Documentation**: Added MIT `LICENSE`, `fastlane/metadata/android/en-US/` (title, summary, description, icon, changelogs), and Obtainium + F-Droid setup guides in `README.md`.

### November 2026 — Android APK `v2.1.3` (Status Bar Safe-Area Insets Fix)
- **Fixed Status Bar Overlap (`targetSdkVersion 36`)**: Disabled Capacitor `SystemBars` CSS passthrough in `capacitor.config.json` (`insetsHandling: "disable"`, `style: "DARK"`), set dark `#0d0d0f` window attributes in `styles.xml`, and wired `ViewCompat.setOnApplyWindowInsetsListener` in `MainActivity.java` for `systemBars() | displayCutout()` and `ime()` so Logbox's top logo, sticky headers, and modals sit cleanly below the Android status bar and camera cutout.

### November 2026 — Standalone Android APK via Capacitor (`com.atomyn.logger`)
- **Capacitor 8 Android Project (`android/`)**: Added `package.json`, `capacitor.config.json`, `scripts/sync-www.js`, and generated the native Android project (`com.atomyn.logger`, `targetSdkVersion 36`, `minSdkVersion 24`) with dark `#0d0d0f` launcher icons, adaptive icon foreground/background, splash screens, dark system bars, and `SOFT_INPUT_ADJUST_RESIZE`.
- **Single-File WebView Native Bridges (`index.html`)**:
  - Routed `API_BASE` to the live Cloudflare Worker inside native WebView (`IS_NATIVE_APP`) so TMDB/IGDB search and artwork load cleanly offline from GitHub Pages.
  - Added unified native Google Sign-In (`performGoogleSignIn()`, `@capacitor-firebase/authentication` + `signInWithCredential`) and `signOutUnified()`, plus safe `FirebaseApp` fallback initialization in `MainActivity.java` when `google-services.json` is absent.
  - Added `nativeSaveOrShareFile()` (`@capacitor/filesystem` + `@capacitor/share`) for Share Card JPEG export, Movie Wall PNG sharing, and JSON diary backup export.
  - Updated `profileShareBtn` to copy/share the live GitHub Pages `?u=<uid>` URL via `@capacitor/clipboard` / `@capacitor/share`, and wired `@capacitor/app` hardware Back button dismissal across all modals and overlays.

### November 2026 — Exact Media Identity Resolution (Fix Same-Title Info Card & Backdrop Mismatch)
- **Eliminated Blind First-Result Lookup (`sd.results[0]`)**: Replaced blind `[0]` picks in `fetchDeepDetails()`, `fetchAndRenderSeasons()`, `hydrateMissingMediaArtwork()`, and `fetchExtraInfo()` with `pickBestMediaMatch()`, scoring candidates by poster image key (`extractMediaImageKey()`), exact title/original title, and release year (`±1` year tolerance).
- **Mismatch Self-Healing & ID Backfill**: Added `isFetchedDetailMismatched()` in `fetchDeepDetails()` and updated `renderDeepCard()` to backfill and heal `tmdbId` / `igdbId` on diary and watchlist entries even when `poster` was already saved.
- **Preserved IDs Across All Flows**: Replaced inline stringified Deep Card log actions with `openLogModalFromDeep()`, fixed `showInfoCard()` "Log It", `quickAddDeepToWL()`, `addPick()` / `addPickFromSearch()`, `openModal()` (`validMediaId()`), similar-title cards, `DEEP_CACHE` keys, `findMatchingLoggedEntry()`, and Universal Search `combinedMap` deduplication so same-name movies, series, and games never cross-wire.

### November 2026 — Single-Rating Rewatch Rule (No Rating or Review on Rewatches)
- **No Rating or Review Prompts for Rewatches**: Added `Rewatched` as an explicit status option across films, series, and games, and updated the Add/Edit modal (`updateStatusDependentFields()`, `getModalRewatchState()`) to hide both Rating and Review whenever an entry is marked `Rewatched` or auto-detected as a rewatch (`isEntryRewatch()`).
- **One Rating Per Title**: Fixed `isEntryRewatch()` timestamp/ID awareness so editing an original watch remains editable while subsequent rewatches/replays cannot re-rate or add reviews (and logging a new higher season of a TV series still unlocks rating/review).
- **Removed Ratings & Reviews from Existing Rewatched Entries**: Extended `migrateRatings()` (flag `lgr_migrated_v5_rewatch_clean`) to strip `rating` and `notes` from existing rewatched entries across `localStorage`, Firestore sync/refresh, public views, and JSON backup imports.
- **Clean UI Rendering**: Added `isRewatchedEntry()` / `getEntryRatingKey()` so Diary rows, Favourites, Profile stats, Top Picks, Share Cards, Universal Search, Collection chips, Deep Cards, and Public Profiles omit rating pills and reviews for rewatched entries rather than falling back to `Decent`.
- **First-Watch Rating & Review Jump on Rewatch Detail**: Opening a rewatched entry's detail card (`renderDeepPersonalSection()`, `showInfoCard()`) displays the rating already given on the original watch (`findFirstWatchEntry()`) alongside `Rewatched` and adds a compact `First Watch Review` button (`jumpToDeepEntry()`) to jump straight to the first watch's review (with a `Back to Rewatch` return pill).

### November 2026 — Comprehensive SVG Icon System & Zero-Emoji Overhaul
- **Full Emoji Elimination**: Replaced all user-facing emojis throughout the app with bespoke, modern, inline SVG icons and clean typography.
- **List Row Favourite Spacing & Size Polish**: Conditionally rendered `.row-fav-inline` only on favourited entries (`e.fav ? ... : ''`), eliminating the phantom gap before the review note indicator (`ᯓ`) on non-favourited items. Reduced heart size to a compact, proportionate `11px` with zero padding.
- **SVG Heart Favourites System**: Replaced legacy emoji hearts (`❤️`/`🤍`) in log rows, favourites view, and detail sheets with crisp, hardware-accelerated vector SVGs (`renderFavHeartSvg`) featuring smooth scaling transitions on tap.
- **Modern Action & Status Icons**:
  - Replaced modal share & delete emojis with clean SVG Share and Trash vectors.
  - Replaced status dropdown emojis (`⚡`, `♾️`, `🏆`, `❌`, `🎬`, `📺`) with clean typography (`Started`, `Ongoing`, `Completed`, `Dropped`, `Watched`, `Watching`, `Finished`).
  - Upgraded timeline journey badges with dedicated inline SVGs (Zap, Check, Clock, TV).
- **Settings & About Modals**: Replaced legacy emoji icons (`🔑`, `🔄`, `🎬`, `🎮`, `🙋`, `📧`, `📸`, `✈️`) with crisp SVGs for Google Auth, sync, data providers, and social platforms (Instagram, Discord, Telegram).
- **Placeholders & Empty States**: Replaced all fallback poster and avatar emojis with vector placeholders (`getMediaSvgIcon(type)`, SVG User avatar, SVG TV).
- **Precision Close Buttons**: Upgraded all modal, sheet, and search close buttons (`✕`) to sharp high-DPI SVG cross vectors.
- **Consistent Certification Tags**: Replaced OS-inconsistent flag emojis with standardized ISO country code pills (e.g., `US`, `GB`, `JP`, `INTL`).

### November 2026 — Web Checklist Audit, Dynamic Titles, Clickable Logo & Custom 404
- **Dynamic Document Page Titles**: Added context-aware page titles across the app. Switching tabs updates the title to `Logbox · Diary`, `Logbox · Watchlist`, `Logbox · Calendar`, etc.; opening a media detail sheet dynamically updates to `${title} (${year}) · Logbox`; viewing public profiles sets `${Name}'s Diary · Logbox`.
- **Clickable Header Logo**: Added `.logo-clickable` styling (`cursor: pointer`, tactile scaling on tap) to the main and scrolled mini header logos. Tapping smoothly navigates back to Diary (`#page-log`), updates the dock indicator, and scrolls to top.
- **Dedicated Public Profile 404 State**: Introduced `#pubNotFound` card displaying a clean error state (*"Diary Not Found — This media diary does not exist, has been removed, or the link is incorrect"*) with a "Return to Logbox" button when visiting invalid or private `?u=...` URLs.
- **Social Sharing & SEO Metadata**: Added `<meta name="description">`, OpenGraph tags (`og:title`, `og:description`, `og:image`, `og:type`), and Twitter Card metadata for rich link previews across messaging and social platforms.
- **Desktop Favicon Link**: Declared standard `<link rel="shortcut icon" type="image/png" href="icon-192.png">` and `sizes="32x32"` for universal browser tab support.
- **Dynamic Copyright Year**: Integrated dynamic JavaScript year synchronization (`© <year> Logbox · All rights reserved`) in the About modal and public footer.
- **Design & Contrast Polish**: Preserved intentional touch carousels (Upcoming shelf, Top Picks, Cast & Crew, Calendar Heatmap) and glassmorphic blurs while eliminating artificial design tropes.

### November 2026 — High-Contrast Spring Navigation, 4-Tier Rating Scale & Seamless Data Migration
- **Bottom Navigation Dock Visual Redesign**: Upgraded active indicator to a solid pure white (`#ffffff`) pill with bold solid black (`#000000`, 700) active tab text and icons for maximum contrast. Added physics-based playful spring animation (`cubic-bezier(0.34, 1.56, 0.64, 1)`).
- **Top Segment Filter Bars**: Applied the identical solid pure white sliding pill, bold black active text, and playful spring interaction to the top filter bars (`All`, `Film`, `Series`, `Game`) across Diary, Watchlist, and Favourites.
- **Redesigned Rating Control**: Replaced legacy HTML5 range slider with a modern segmented pill bar (`.rating-bar`) spanning the full dialog width. Adjusted height to `46px` for comfortable touch targets.
- **Removed Mediocre Tier (4-Tier Scale)**: Streamlined rating system to 4 tiers: `Skip` (Red), `Decent` (Teal), `Excellent` (Green), and `Peak` (Purple).
- **Automated Zero-Loss Migration**: Built an automated startup migration (`migrateRatings`, `migrateAllLocalCaches`) that shifts all legacy `mediocre` entries to `decent` across local caches and Firebase Firestore, protected by a persistent one-time flag (`lgr_migrated_v4_ratings`) ensuring zero ongoing CPU or network overhead.
- **Analytics & Profile Charts**: Updated Diary stats and Public Profile distribution charts to reflect the clean 4-tier rating model.

### October 2026 — Performance Overhaul, Movie Wall & Second Brain
- **Watchlist Media Filter & Typography Parity Layout**: Introduced segmented filter pill bar (`All`, `Film`, `Series`, `Game`) in the sticky header with synchronized upcoming carousel and live counters. Refined card spacing to a compact 72px row pitch while strictly preserving full **15px bold typography parity** with the main Diary log page, and maintained the original spacious 130px upcoming carousel layout.
- **Movie Wall Feature**: Replaced the canvas-based Universe Graph View with a 100% native DOM [[Movie Wall]]. Displays all logged media posters edge-to-edge with no labels, responsive 4-column mobile grid, and zero scroll lag.
- **Collection Snapshot Generator**: Added high-resolution (1080px) collection picture exporter with Logbox branding, user profile title, total count badge, and native mobile share integration via `navigator.share`.
- **Faint Month Counter**: Added subtle `.month-count` badge to the right side of `.month-header` separators showing total logged titles per month.
- **Sticky Month Separators Bugfix**: Removed CSS `transform` from `.page.on` fade-in animation to eliminate transformed containing block issues that disabled `position: sticky`.
- **Logbox Second Brain**: Established the portable [[HOME|LOGGER-VAULT]] Obsidian technical knowledge base.

---

### September / Early October 2026 — UI Polish & Touch Interactions
- **Watchlist Swipe Actions**: Implemented smooth horizontal swipe-to-delete (red trash reveal) and swipe-to-log (green check reveal) with haptic feedback.
- **Sliding Nav Indicator**: Added animated sliding white capsule behind active nav icons.
- **iOS Drag-and-Drop Reordering**: Added dedicated touch drag handle to watchlist items for effortless list sorting without opening modals.
- **Dynamic Glassmorphism Blur**: Upgraded sticky headers to dynamically darken and blur on scroll (`.sticky-header.is-scrolled`).
- **Tactile Card Press**: Added spring-based scale down effects (`scale(0.96)`) on interactive media cards.
- **Animated Number Ticker**: Added smooth cubic-bezier count-up animation to profile statistics.

---

### v2.1.1 (15 August 2026) — Calendar Overhaul & Navigation Refinement
- **Navigation Redesign**: Moved Add action to center floating FAB in the bottom dock; dedicated Calendar tab added.
- **Calendar Visual Overhaul**: Logged entries appear as poster thumbnails directly on calendar date cells with `+N` multi-item overflow indicator.
- **Rating Slider Improvements**: Thicker track, color-coded progress fill, enhanced mobile touch responsiveness.
- **Profile Activity Graph Ranges**: Added time range toggles (Last 6 Months, Last 12 Months, All Time) with monthly media breakdown.
- **Soft Keyboard Handling**: Anchored floating modal card to prevent Android on-screen keyboard from obscuring rating, notes, or action buttons.

---

### v2.1.0 (15 August 2026) — Cloudflare Worker API & IGDB Migration
- **Cloudflare Worker API Proxy**: Introduced `logger-proxy` worker to bypass Indian ISP DNS blocks on TMDB and game endpoints without requiring user VPNs.
- **IGDB Migration**: Migrated video game database from RAWG to Twitch IGDB v4. Implemented Twitch OAuth client credentials caching.
- **Smart Game Search & Ranking**: Added acronym expansion (`gta`, `rdr2`, `botw`, `gow`), fuzzy wildcard fallback, and relevance scoring to filter out DLCs, skins, and editions.
- **Graceful Upstream Fallbacks**: Timeouts return safe empty lists rather than crashing frontend components.

---

### v2.0.1 (25 March 2026) — Rewatch Logic & Glassmorphism
- **Rewatch Detection**: Logging a new season of a previously logged series no longer erroneously marks it as Rewatched.
- **Frosted Sticky Headers**: Sticky headers on Log, Watchlist, and Favourites gained frosted glass backdrop blur.
- **Stats Redesign**: Taller rating bars, rounded corners, higher contrast count numbers.

---

### v1.9.1 (23 March 2026) — Guest Mode & Instant Cache
- **Guest Mode**: Added in-app browsing mode without signing into Firebase.
- **Support & Contact Card**: Tapping Logbox signature opens developer contact sheet (email, Discord, Instagram, Telegram).
- **Instant Boot Cache**: Boot script scans all `lgr_cache_<uid>` keys, rendering the diary instantly on the first frame before Firestore sync.
- **Upcoming Watchlist Sync**: Real-time sync between watchlist additions and the upcoming countdown banner.

---

### v1.7.0 – v1.8.1 (March 2026) — Public Profiles & Letterboxd Polish
- **Public Profile URLs (`?u=UID`)**: Allowed users to share their diary in read-only mode via URL parameters.
- **Custom Display Name**: Inline editing of profile name saved directly to Firestore metadata.
- **Avatar Compression**: Images compressed to 200x200px before uploading to prevent Firestore document size bloat.
- **Letterboxd-Style Diary**: Tight row spacing, day numbers, poster thumbnails, and type color stripes.

---

### v1.0.0 (11 March 2026) — Initial Release
- **Core Diary**: Logging movies, series, and games with 5-stage rating (Skip, Mediocre, Decent, Excellent, Peak).
- **Initial Sync**: Local storage and early Firebase sync.
- **Android PWA**: Web manifest and installability on mobile home screens.
