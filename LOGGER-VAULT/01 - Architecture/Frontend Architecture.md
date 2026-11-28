# 💻 Frontend Architecture — Single-File SPA Design

> **Tag**: `#frontend` `#architecture` `#spa`
> **Updated For**: `v2.1.8` (`index.html`: `17,457` lines)
> **Related Notes**: [[Application Shell]], [[State Management]], [[Routing Architecture]], [[ADR-001 Single-File Frontend Architecture]]

The entire client frontend of Logger lives in a single standalone file: `../index.html` (`17,457` lines).

---

## 1. Structural Anatomy (`4` Inline Scripts + Single `<style>` + Static/Dynamic DOM)

1. **Pre-Body Metadata & Early Guards (`L1 – L46`)**:
   - Standard PWA/SEO `<meta>`, OpenGraph/Twitter tags, `icon-192.png` / `icon-512.png`, `manifest.json`, non-blocking `media="print" onload="this.media='all'"` font stylesheet, and `defer`ed `html2canvas 1.4.1`.
   - **Script #1 (`L32–L36`)**: Registers `./sw.js` immediately on load (`navigator.serviceWorker.register('./sw.js')`).
   - **Script #2 (`L37–L46`)**: Synchronously checks `?u=<uid>` before first paint and adds `document.documentElement.classList.add('is-public-profile')` so `#page-log`, `.nav`, `#tutorialOverlay`, `.readonly-banner`, and `#launchSplash` stay hidden (`display: none !important`) without a frame of private UI flash.
2. **Embedded Design System & Component Stylesheet (`L47 – L6224`)**:
   - Modular CSS sections organized cleanly inside `<style>` tokens, dock/FAB, calendar Month/Year/All-Time, sticky headers, diary rows, modals, watchlist, `#settingsSheet` tiles, `#deepOverlay`, `#movieWallOverlay`, and `#launchSplash`.
   - **Critical CSS Invariant (`L93`)**: `body { overflow-x: hidden; overflow-x: clip; }`. Modern engines honor `overflow-x: clip`, allowing horizontal slide animations without creating a scroll container that breaks `position: sticky` headers.
3. **Launch Splash DOM + Independent Boot Controller (`L6227 – L6261`)**:
   - `#launchSplash` overlay renders `logo.png` + `.launch-accent-bar` + ambient `.launch-splash-glow` immediately before the main ES module even finishes parsing.
   - **Script #3 (`L6234–L6261`)**: Defines `window.__notifyLoggerBootReady()` (`MIN_MS = 820`, `MAX_MS = 1600`, `0.28s` `.is-done` fade-out, element `.remove()` after `320ms`). Immediately removes `#launchSplash` when `?test=1` is present.
4. **HTML Page Containers (`L6263 – L6629`)**:
   - Six `.page` containers (`#page-log`, `#page-watchlist`, `#page-favs`, `#page-calendar`, `#page-profile`, `#page-public-profile`).
   - Visible tab holds `.page.on { display: block; }` (with NO permanent CSS `transform`).
5. **Overlays, Modals & Navigation Dock (`L6630 – L7437`)**:
   - Quick Info (`#infoOverlay`), Universal Search (`#diarySearchOverlay`), Movie Wall (`#movieWallOverlay`), Encyclopedia Deep Card (`#deepOverlay`), Franchise Collection (`#collOverlay`), Bottom Nav Dock (`.nav` + `#navIndicator` + squircle `#navAddBtn`), Settings Bottom Sheet (`#settingsSheet`), Add/Edit Modal (`#overlay`), About Sheet (`#aboutOverlay`), Tutorial, Confirm, and Toast.
6. **Main ES Module Runtime (`L7439 – L17457`, Script #4)**:
   - Imports Firebase `10.12.0` modules (`firebase-app`, `firebase-auth`, `firebase-firestore`).
   - Encapsulates Capacitor detection (`IS_NATIVE_APP`), offline Firestore `persistentLocalCache`, synchronous `bootCacheRead()` hydration, `_tabDirty` dirty-flag tab rendering, bounded spring pill solver, Calendar Month/Year/All-Time engines, Movie Wall mosaic/snapshot engine, and `warmAppAssetsInBackground()` pre-decoder.

---

## 2. Module Scope vs Global `window.*` Contract

Because Script #4 uses `<script type="module">`, functions are module-scoped by default. Every handler referenced by dynamic HTML template literals (`onclick="..."`, `onerror="..."`) or inline attributes **must** be explicitly attached to `window.*` (e.g., `window.onPosterError`, `window.onWallPosterError`, `window.closeSheet`, `window.setCalViewMode`, `window.openDeepCard`, `window.dismissKeyboardUnified`, `window.__notifyLoggerBootReady`).

---

## 3. Boot Sequence Timeline

1. HTML parser paints `#launchSplash` (`logo.png` + accent bar) while `sw.js` warms cached SDKs.
2. Module script initializes Firestore `persistentLocalCache`, reads `lgr_last_uid` -> `bootCacheRead()`, synchronously hydrates `DATA` and `WL`, paints `#page-log` (`renderLog()`, `updateStickyTop()`, `renderUpcoming()`), and triggers `renderAllTabs()` + `warmAppAssetsInBackground()` (`48`-URL batch) + `window.__notifyLoggerBootReady()`.
3. `onAuthStateChanged()` runs concurrently, executing `await Promise.all([loadUserProfile(), fsLoad()])` when signed in; if Firestore returns newer data, `renderAllTabs()` + `warmAppAssetsInBackground()` refresh silently.
4. Once both initial render is queued AND `MIN_MS` (`820ms`) elapses, `#launchSplash` fades smoothly (`0.28s`) revealing an already-hydrated, poster-warmed UI.
