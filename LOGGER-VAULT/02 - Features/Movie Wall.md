# 🧱 Feature: Movie Wall (Poster Collection Showcase)

> **Tag**: `#feature` `#movie-wall` `#ui-showcase` `#cors`
> **Updated For**: `v2.1.8` (`index.html` `L16764–L17409`)
> **Related Notes**: [[Movie Wall Overlay]], [[Sharing and Snapshots]], [[ADR-006 Replacing Graph View with Native DOM Movie Wall]]

## Purpose
Displays every unique logged film, TV series, and video game poster in a single-viewport, edge-to-edge mosaic without text clutter, plus a matching `1080px` Canvas snapshot exporter.

---

## Key Capabilities & `v2.1.8` Reliability Fixes

1. **Deduplication & Ordering (`getWallItems()`)**:
   - Deduplicates repeated rewatches via `getUniqueMediaKey()` so each unique title appears once, sorted newest-logged first (`(b.id || 0) - (a.id || 0)`).
2. **Single-Viewport $O(N)$ Geometric Packing (`renderMovieWall()`)**:
   - Computes exact available dimensions inside `#wallStage` (excluding padding) and scans $c = 1 \dots N$ columns to maximize `2:3` poster width while fitting every tile without scrolling (`_lastWallLayout`).
   - Caps small collections (`maxCapW = Math.min(220, availW * 0.42)`) and scales gap (`8px -> 2px`), border radius (`--wall-radius`), and hover magnification (`--wall-hover-scale`) dynamically.
3. **Why `crossorigin="anonymous"` AND `loading="lazy"` Were Removed**:
   - **Root Bug Solved in `v2.1.8`**: Randomly missing movie & game posters were traced to (a) browser HTTP cache CORS mismatch — Diary/Watchlist loaded TMDB/IGDB URLs *without* `crossorigin="anonymous"`, so when Movie Wall requested the same cached URL *with* `crossorigin="anonymous"`, Chromium rejected the cached non-CORS response — and (b) `loading="lazy"` inside tiny dynamically scaled CSS Grid tiles failing to trigger decode intersections cleanly.
   - Visible Movie Wall `<img class="wall-item-img">` tags therefore intentionally **omit** both `crossorigin` and `loading="lazy"`, keeping only `decoding="async"` and `onerror="onWallPosterError(this)"`.
   - **`_renderedWallSig` Layout Reuse**: When `openMovieWall()` fires a follow-up `requestAnimationFrame` resize pass (or window resizes), identical item signatures update grid tracks/sizes in place without destroying and re-fetching live `<img>` nodes (`openMovieWall()` still resets `_renderedWallSig = ''` once on fresh open).
4. **3-Stage `onWallPosterError(img)` Cascade (`L16797`)**:
   - Stage 0 fails (`w185` / `t_cover_small` optimized URL) -> retries Stage 1 (`data-raw-poster`, e.g., `/w500` or `t_cover_big`).
   - Stage 1 fails (TMDB URL) -> retries Stage 2 (`getWallProxyUrl()`: `${API_BASE}/api/image?path=...&size=w200` via Cloudflare Worker).
   - Stage 2 fails (or non-proxied host unreachable offline) -> replaces `<img>` with `.wall-item-ph` containing the scaled SVG type icon (`.wall-item-ph-icon svg { width: 1em; height: 1em; }`) + title initials.
5. **Global Inline Error Handler Fix (`window.onPosterError`)**:
   - Both `window.onPosterError` (`L8358`) and `window.onWallPosterError` (`L16822`) are exposed on `window` so inline `onerror="..."` handlers across Diary/Watchlist/Calendar/Public Profile/Movie Wall never fail module scope lookup.
6. **Zero-Scroll Mosaic Snapshot Export (`shareMovieWall()`, `L17064`)**:
   - Draws radial dark studio backdrop, `LOGGER` wordmark, user collection header, badge pill, centered mosaic matching `_lastWallLayout`, and corner watermark on a `1080px`-wide Canvas.
   - Uses separate CORS-enabled Canvas loaders (`notaint=1` on Worker `/api/image` + CORS fallback proxy + colored/initialed tile fallback if any image rejects) so exported Canvas pixels never throw `SecurityError: Tainted canvases may not be exported` while keeping on-screen tiles CORS-free!
   - On Android APK (`IS_NATIVE_APP`), writes JPEG/PNG via `nativeSaveOrShareFile()`.
