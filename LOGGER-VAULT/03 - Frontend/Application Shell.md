# 🖥️ Frontend: Application Shell & Launch Splash

> **Tag**: `#frontend` `#component` `#shell` `#splash` `#sticky`
> **Updated For**: `v2.1.8` (`index.html` `L1–L105`, `L786–L825`, `L6146–L6261`, `L11706–L11770`, `L17411–L17455`)
> **Related Notes**: [[Navigation System]], [[Styling and Design Tokens]], [[UI and UX Patterns]]

## Purpose
Manages viewport framing, safe-area insets, zero-seam sticky headers, the subtle startup logo splash masking real background asset warm-up, metadata/SEO tags, and public-profile flash prevention.

---

## 1. Launch Logo Splash & Parallel Warm-Up (`#launchSplash`, `L6146–L6261`, `L17411–L17455`)

- **Purpose**: Displays a brief, silky startup reveal featuring `logo.png`, a sweeping tri-color bar (`.launch-accent-bar`), and soft ambient glow (`.launch-splash-glow`) while hiding initial tab paint and pre-decoding poster artwork in parallel.
- **Timing Contract**:
  - `MIN_MS = 820`, `MAX_MS = 1600`, fade-out `0.28s cubic-bezier(0.4, 0, 0.2, 1)` (`.is-done` lifts logo `translate3d(0, -4px, 0) scale(1.045)` -> `opacity: 0`), removed cleanly from DOM after `320ms`.
  - Uses `pointer-events: none` so it never blocks gestures even if dismissing early.
- **App Ready Hook & Warm-Up**:
  - At module startup, `renderAllTabs()` paints all sections -> `warmAppAssetsInBackground()` schedules non-blocking background `Image` decoding (`decoding = 'async'`) for up to `48` unique URLs across avatar (`getPfp()`), `getPics()` Top Picks, first `24` Watchlist items, `16` Favourites, and `32` recent Diary entries (both raw + optimized URLs, deduplicated via `_warmedPosterUrls`).
  - Calls `window.__notifyLoggerBootReady()` so splash lingers cleanly until `>= 820ms` elapsed. `fsLoad()`, `refreshAllUserData()`, and JSON import (`fileInput`) also trigger `warmAppAssetsInBackground()`.
- **Bypass Guards**:
  - Public profiles (`html.is-public-profile` via `?u=`) hide `#launchSplash` immediately (`display: none !important`).
  - `?test=1` removes `#launchSplash` synchronously at parse time for instant automated tests.
  - `@media (prefers-reduced-motion: reduce)` hides `#launchSplash` automatically.

---

## 2. Zero-Seam Sticky Headers & Scroll Isolation

- **Body Containment (`L93`)**:
  ```css
  body{background:var(--bg);color:var(--text);font-family:var(--font-sans);min-height:100vh;overflow-x:hidden;overflow-x:clip;-webkit-font-smoothing:antialiased}
  ```
  `overflow-x: clip` prevents horizontal scrollbars during `16px` horizontal page slides **without** turning `body` into a scroll container that would break `position: sticky`.
- **Sticky Header Stack & Seam Elimination**:
  - `#logStickyHeader` uses `position: sticky; top: 0; z-index: 860;` with scroll darkening (`.sticky-header.is-scrolled`).
  - `.month-header` sticks at `top: calc(var(--sticky-top, 96px) - 1px); z-index: 50;` tucked `1px` beneath `#logStickyHeader`.
  - `syncStickyTopNow()` (`L11708`) measures `Math.floor(wrapper.getBoundingClientRect().height)` synchronously + observes resizes with `ResizeObserver` (`document.fonts.ready`, window resize), eliminating any `1px` gap/bleed between the header and month separator.

---

## 3. Metadata, Early Public Gate, Favicons & Copyright

- Synchronously adds `html.is-public-profile` in `<head>` (`L38–L45`) when `?u=` is present so normal diary/nav/splash never flash before public data arrives.
- Declares OpenGraph (`og:*`), Twitter Summary Card, `manifest.json`, shortcuts (`32x32`, `192x192`, `512x512`), and dynamic copyright year spans (`.current-year`).
