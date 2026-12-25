# 🛠️ Technology Stack — Architectural Choices & Rationale

> **Tag**: `#tech-stack` `#architecture`
> **Updated For**: `v2.2.26` (`versionCode 35`, December 2026)
> **Related Notes**: [[System Architecture]], [[Frontend Architecture]], [[Backend Architecture]], [[Android APK and F-Droid]]

## Architecture Matrix

- **Frontend Runtime**: Vanilla HTML5, CSS3, ES6+ Modules (`../index.html`, `28,242` lines). Zero bundler or framework overhead — single file copied directly to Capacitor `www/` and GitHub Pages `_site/`.
- **Typography & Editorial Dark Palette**: Permanent **Playfair Display** (`--font-brand` / `--font-display`) paired with **Source Serif 4** (`--font-sans` and `--font-mono`, full `200..900` weights) over dark slate (`#191C20` canvas, `#111318` chrome/headers), translucent frosted-glass dock (`rgba(34,36,40,0.5)`, `24px` blur, `180%` saturate), and inset hairline dividers.
- **Motion & Physics**:
  - **Sliding Pill Physics**: Shared GPU `scaleX` + `translate3d` spring solver (`animateBoundSpringPill()`, `stiffness = 300`, `damping = 21.0`) across bottom nav, Diary/Watchlist/Favs/Public seg bars, Rating bar, Stats filter bar, and Activity range bar.
  - **Page & Cover Transitions**: Decoupled `activateAppPage()` + WAAPI `playPageSwitchAnim()` (`195ms`, `fill: 'none'`), FLIP poster-to-detail opening transition (`openDeepCard()`), `:active` scale shrink feedback, and smooth `.poster-fade` image loading.
- **Offline Caching & PWA Layer**:
  - **Service Worker (`../sw.js`, `SW_CACHE = 'logbox-cache-v2226'`)**: `Cache-First` for Firebase `10.12.0`, `html2canvas` `1.4.1`, Google Fonts, and local icons; `Network-First` for HTML shell on Web PWA; explicit bypass for Capacitor `https://localhost`.
  - **Firestore Local Persistence**: IndexedDB `persistentLocalCache` (`persistentMultipleTabManager` -> `persistentSingleTabManager` -> `getFirestore` fallback).
  - **Synchronous Local Cache**: `localStorage` keyed by `lgr_last_uid` + `lgr_cache_<uid>`.
- **Authentication & Primary Database**: Firebase Authentication (`signInWithPopup` on Web PWA; native Google Credential Manager -> `signInWithCredential` in APK) + Cloud Firestore (`users/{uid}/entries`, `users/{uid}/meta/*`).
- **Mobile Wrapper & Native Android Layer (`com.atomyn.logger`)**:
  - Capacitor 8 (`@capacitor/core`, `@capacitor/android`, `@capacitor-firebase/authentication`, `@capacitor/app`, `@capacitor/clipboard`, `@capacitor/filesystem`, `@capacitor/share`).
  - 7 custom Java classes: `MainActivity.java` (`767` lines: cutout bleed + `--native-safe-top`, `PixelCopy` resume veil, `90–144Hz` ARR, IME visibility/hide bridge, `LoggerNativeBridge`), `PosterWidgetProvider` / `PosterWidgetManager` / `PosterRotateJobService` / `PosterContentProvider` (cyclic `2:3` poster widget), and `LogboxReminderManager` / `LogboxReminderReceiver` (`AlarmManager` planned watch & 3-slot release notifications + persistent Dismiss).
- **Android Build & Distribution**: JDK 21 (Eclipse Temurin), Android SDK 36 (`build-tools;36.0.0`), Gradle `8.14.3`, `scripts/release-apk.ps1`, GitHub Releases (latest 1 auto-pruned), Obtainium, custom GitHub Pages F-Droid repository via `fdroidserver`, and In-App Updater.
- **Edge API Proxy & Search Engine**: Cloudflare Workers (`../worker/src/index.js` `926` lines + `../worker/src/search-engine.js` `1,351` lines + KV `SEARCH_INDEX` + daily `0 4 * * *` cron in `wrangler.jsonc`) powering TMDB API v3, IGDB API v4 (Twitch OAuth), normalized popularity + acronym + trigram/Jaro-Winkler + Indian phonetic fuzzy search, `/api/person/:id`, and allowlisted `/api/image`.
- **Snapshot Rendering**: HTML5 Canvas 2D API + `html2canvas` `1.4.1` (`notaint=1` CORS image proxy).
- **Local Dev Server**: Zero-dependency Node.js HTTP server (`../server.js`, `745` lines, port `8080`).
