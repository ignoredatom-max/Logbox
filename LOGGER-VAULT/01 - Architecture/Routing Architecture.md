# 🚦 Routing Architecture — In-Page Navigation & Deep Links

> **Tag**: `#routing` `#frontend` `#transitions`
> **Updated For**: `v2.1.8` (`index.html`: `switchAppPage`, `initNativeBackHandler`)
> **Related Notes**: [[Navigation System]], [[ADR-007 Public Read-Only Profiles via URL Parameters]], [[Application Shell]]

Logger uses a hashless client-side tab switcher paired with URL query parameters for public viewing and automated QA test modes.

---

## 1. Directional Page Switching (`switchAppPage()`, `L9629–L9674`)

Tab containers use `.page` (`#page-log`, `#page-calendar`, `#page-watchlist`, `#page-profile`, `#page-favs`, `#page-public-profile`).
Instead of immediately snapping visibility with `display: none -> block` alone, all tab transitions flow through `switchAppPage(nextPageEl)`:

1. **Track Logical Order (`PAGE_TAB_ORDER`)**: `['log', 'calendar', 'watchlist', 'profile', 'favs']`.
2. **Cancel Any In-Flight Page Animation**: Iterates `.page`, cancels `pg._pageAnim` if still running, strips `.on`, and adds `.on` to `nextPageEl`.
3. **Directional WAAPI Slide (`210ms`)**:
   - Skips animation if `prevId === nextId`, `prefers-reduced-motion: reduce`, or `?test=1` is active.
   - Computes direction: `nextIdx >= prevIdx ? 1 : -1`, applying `translate3d(dir * 16px, 0, 0)` + `opacity: 0.12` -> `translate3d(0, 0, 0)` + `opacity: 1` over `210ms` with `cubic-bezier(0.22, 1, 0.36, 1)` and **`fill: 'none'`**.
   - **Critical Invariant**: `fill: 'none'` ensures no transform lingers on `.page.on` after the `210ms` frame finishes, keeping `.sticky-header` and `.month-header` sticky positioning 100% functional; meanwhile `body { overflow-x: clip; }` prevents horizontal scrollbar flash during the `16px` slide.
4. **Dirty-Flag Paint Optimization (`_tabDirty`)**:
   - Clicking a tab checks `_tabDirty[tab]` before rebuilding DOM (`if(_tabDirty.calendar) renderCalendar()`), making tab switches zero-latency when underlying `DATA`/`WL` didn't change.

---

## 2. Bottom Navigation & Return-to-Home Routing

- `.nav-btn` buttons carry `data-page="log|calendar|watchlist|profile"`. Tapping triggers `switchAppPage()`, updates `#navIndicator` via `animateBoundSpringPill()`, scrolls to top (`window.scrollTo(0,0)`), and renders the target page only if dirty.
- **Clickable Logo (`navigateToHome()`)**: Tapping the main header logo or scrolled mini header switches cleanly back to `#page-log` and smoothly scrolls to `y = 0`.
- **Android Hardware Back Button (`initNativeBackHandler()`, `L7597`)**: Dismisses topmost visible overlays (`confirmOverlay` -> `aboutOverlay` -> `shareOverlay` -> `collOverlay` -> `deepOverlay` -> `infoOverlay` -> `overlay` -> `settingsSheet` -> `movieWallOverlay` -> `diarySearchOverlay` -> `tutorialOverlay`) -> switches non-Diary tabs back to `#page-log` -> exits the Android app on Diary root.

---

## 3. URL Query Parameters (`window.location.search`)

| Query Param | Purpose | Behavior |
|---|---|---|
| `?u=<uid>` | Public read-only profile view | `<head>` adds `html.is-public-profile` synchronously; hides `#page-log`, `.nav`, `#tutorialOverlay`, `.readonly-banner`, `#launchSplash`; loads remote data via `fsLoadPublic(uid)` and renders `#page-public-profile` (or `#pubNotFound` 404 card) |
| `?guest=1` / `?dev=1` | Guest preview bypass | Suppresses the sign-in `#tutorialOverlay` on unauthenticated load so local/guest testing lands directly on Diary |
| `?test=1` | Fast headless QA mode | Immediately removes `#launchSplash` at boot and skips the `210ms` WAAPI slide animation for instant automated Playwright/Chromium assertions |
