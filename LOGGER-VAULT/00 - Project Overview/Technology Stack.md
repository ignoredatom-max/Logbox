# 🛠️ Technology Stack — Architectural Choices & Rationale

> **Tag**: `#tech-stack` `#architecture`
> **Updated For**: `v2.1.8` (`versionCode 7`, November 2026)
> **Related Notes**: [[System Architecture]], [[Frontend Architecture]], [[Backend Architecture]], [[Android APK and F-Droid]]

## Architecture Matrix

- **Frontend Runtime**: Vanilla HTML5, CSS3, ES6+ Modules (`../index.html`, `17,457` lines). No Vite, Webpack, TypeScript compiler, or React/Svelte framework — guarantees zero build latency and seamless packaging into Capacitor `www/`.
- **Styling & Layout Architecture**: Native CSS Custom Properties (`:root`), Flexbox, CSS Grid, glassmorphism backdrop filters, `body { overflow-x: hidden; overflow-x: clip; }` (keeps sticky headers working during horizontal slide transitions).
- **Motion & Physics**:
  - **Sliding Pill Physics**: Shared sub-stepped `requestAnimationFrame` underdamped spring solver (`animateBoundSpringPill()`, `stiffness = 240`, `damping = 16.2`, `tanh()` boundary squish inside `overflow: hidden` tracks).
  - **Page Transitions**: Web Animations API (`Element.animate` in `switchAppPage()`, `210ms`, `fill: 'none'`).
- **Offline Caching & PWA Layer**:
  - **Service Worker (`../sw.js`, `SW_CACHE = 'logger-cache-v218'`)**: `Cache-First` for immutable CDN SDKs (Firebase `10.12.0` + `html2canvas` `1.4.1`) and static icons; `Network-First` for HTML shell on Web PWA; explicit bypass for Capacitor `https://localhost`.
  - **Firestore Local Persistence**: IndexedDB `persistentLocalCache` (`persistentMultipleTabManager` -> `persistentSingleTabManager` -> `getFirestore` fallback).
  - **Synchronous Local Cache**: `localStorage` keyed by `lgr_last_uid` + `lgr_cache_<uid>`.
- **Authentication**: Firebase Authentication (`signInWithPopup` on Web PWA; native Google Credential Manager / `@capacitor-firebase/authentication` + `signInWithCredential` inside the Android APK).
- **Primary Database**: Google Cloud Firestore (per-user collections under `users/{uid}/entries` and `users/{uid}/meta/*`).
- **Mobile Wrapper (`com.atomyn.logger`)**: Capacitor 8 (`@capacitor/core`, `@capacitor/android`, `@capacitor-firebase/authentication`, `@capacitor/app`, `@capacitor/clipboard`, `@capacitor/filesystem`, `@capacitor/share`) + custom Java bridges in `MainActivity.java` (`ensureFirebaseInitialized`, `configureSystemWindow`, `enableHighRefreshRate`, `setupNativeImeBridge` / `LoggerNativeBridge.hideKeyboard`).
- **Android Build & Distribution**: JDK 21 (Eclipse Temurin), Android SDK 36 (`build-tools;36.0.0`), Gradle `8.14.3`, `scripts/release-apk.ps1`, GitHub Releases (auto-pruned to latest 1), Obtainium, and custom GitHub Pages F-Droid repository via `fdroidserver` (`.github/workflows/pages-and-fdroid.yml`).
- **Edge API Proxy Layer**: Cloudflare Workers (`../worker/src/index.js`, `logger-proxy.ignoredatom.workers.dev`) deployed via Wrangler.
- **Third-Party Media APIs**:
  - **TMDB API v3**: Movies & TV metadata, cast, release dates/certifications, collections, and posters (`/api/image`).
  - **IGDB API v4 via Twitch OAuth**: Video game catalog, acronym expansion, PEGI/ESRB age ratings (replaces legacy RAWG).
- **Snapshot Rendering**: HTML5 Canvas 2D API + `html2canvas` `1.4.1` (loaded with `defer`, Worker `notaint=1` CORS image proxy).
- **Typography**: System native typography stack (`system-ui`, `-apple-system`, `BlinkMacSystemFont`, `"SF Pro Display"`, `"Segoe UI"`, `Roboto`) paired with async non-blocking `@font-face` (`SF Pro Display`) and `Playfair Display` accents where used.
- **Local Dev Server**: Zero-dependency Node.js HTTP server (`../server.js`, port `8080`).
