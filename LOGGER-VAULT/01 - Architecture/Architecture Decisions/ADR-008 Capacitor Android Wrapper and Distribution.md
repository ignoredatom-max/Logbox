# ADR-008: Capacitor Android Wrapper and Distribution Architecture

> **Tag**: `#adr` `#architecture` `#decision` `#android` `#fdroid`
> **Date**: November 2026
> **Status**: Accepted
> **Related Notes**: [[Decision Index]], [[Android APK and F-Droid]], [[ADR-001 Single-File Frontend Architecture]], [[ADR-004 Firebase Authentication and Firestore Data Storage]]

---

## Context

Logger started as a zero-bundler, single-file PWA (`index.html`). When packaging Logger into an installable standalone Android APK (`com.atomyn.logger`) with full feature parity (Google Sign-In, Firestore sync, TMDB/IGDB proxy access, Share Card / Movie Wall sharing, JSON backup exports, hardware back navigation, and seamless updates without piling up manual APK files), several platform constraints emerged:

1. Android WebView blocks Firebase's `signInWithPopup` (`disallowed_useragent`).
2. Android 15/16 (`targetSdkVersion 36`) enforces edge-to-edge layout, causing Capacitor 8's default `SystemBars` CSS passthrough to overlap Logger's top logo with the status bar.
3. Official F-Droid (`f-droid.org`) rejects apps containing proprietary Google Play / Firebase dependencies or runtime external JS CDNs.
4. Hosting a custom F-Droid repo cleanly alongside the GitHub Pages PWA cannot break the existing PWA at `/`.

---

## Decision

1. **Wrap `index.html` with Capacitor 8 (`@capacitor/android`) without splitting frontend files**:
   - `scripts/sync-www.js` copies static web assets into `www/` without introducing Vite/Webpack/frameworks.
   - `index.html` checks `IS_NATIVE_APP` to swap only native-incompatible browser APIs (`API_BASE`, Google OAuth, file save/share, clipboard share URL, back button, in-app update checker).
2. **Enforce system-bar safe areas & high refresh rate natively in `MainActivity.java`**:
   - Configure `SystemBars` `insetsHandling: "disable"` and `style: "DARK"` in `capacitor.config.json`.
   - Apply `ViewCompat.setOnApplyWindowInsetsListener` in `MainActivity.java` for uniform padding across Android 7–16, plus `preferredDisplayModeId` and Android 15+ `REQUESTED_FRAME_RATE_CATEGORY_HIGH` for 90Hz–144Hz smoothness.
3. **Host Web PWA + Custom F-Droid Repo together on GitHub Pages + support Obtainium & In-App Updater**:
   - Switch GitHub Pages to workflow deployments (`.github/workflows/pages-and-fdroid.yml`) serving PWA at `/` and signed F-Droid repo at `/fdroid/repo`.
   - Auto-prune superseded GitHub Releases via `.github/workflows/prune-releases.yml` (keeping latest 1 release) so APKs never accumulate, while supporting Obtainium, custom F-Droid clients, and an in-app update banner simultaneously.
   - Add MIT `LICENSE` and `fastlane/metadata/android/en-US/` metadata for F-Droid and IzzyOnDroid compatibility.

---

## Consequences

- **Positive**: Zero duplication between Web PWA and Android codebase (`index.html` stays single-file), Google Sign-In works natively, updates work in place across F-Droid clients / Obtainium / in-app prompt, and old APKs never pile up.
- **Trade-off**: Each APK update requires incrementing `versionCode`/`versionName`, updating `NATIVE_APP_VERSION`, and signing with the persistent local `android/logger-release.jks` keystore (`npm run apk:publish`). Official `f-droid.org` main repo remains out-of-scope unless Firebase/Google Auth and remote CDNs are stripped behind a FOSS flavor.
