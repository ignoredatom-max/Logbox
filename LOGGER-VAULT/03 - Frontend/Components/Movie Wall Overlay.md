# 🧩 Component: Movie Wall Overlay (`#movieWallOverlay`)

> **Tag**: `#component` `#movie-wall` `#gallery` `#canvas`
> **Updated For**: `v2.1.8` (`index.html` CSS `L5790–L6145`, HTML `L6720`, JS `L16764–L17409`)
> **Related Notes**: [[Movie Wall]], [[Sharing and Snapshots]], [[ADR-006 Replacing Graph View with Native DOM Movie Wall]]

## Purpose
Full-screen, zero-scroll poster mosaic overlay rendering the user's unique logged movies, series, and video games edge-to-edge without labels, with category tabs, desktop tooltips, Deep Card click-through, and `1080px` Canvas image export.

---

## Technical Architecture & Key Safeguards

- **Stage & Grid (`#wallStage` / `#wallGrid`)**:
  - Dynamically solves optimal `cols × rows` matrix inside `#wallStage` client area for `2:3` posters (`aspect = 1.5`) without scrollbar overflow, setting grid CSS vars `--wall-radius`, `--wall-hover-scale`, `--wall-item-w` and persisting `_lastWallLayout` for `shareMovieWall()`.
- **Non-Poisoning Image DOM Contract (`renderMovieWall()`, `L17014–L17034`)**:
  - Renders `<img class="wall-item-img" src="${optPoster}" data-raw-poster="${safeRaw}" data-type="..." decoding="async" onerror="onWallPosterError(this)">`.
  - **MUST NOT** include `crossorigin="anonymous"` or `loading="lazy"` on visible Movie Wall tiles (either causes intermittent blank tiles in Chromium/Android WebView!).
  - `_renderedWallSig` deduplicates immediate follow-up `requestAnimationFrame` resize passes so freshly added `<img>` tags are never torn down mid-flight.
- **3-Stage Fallback (`onWallPosterError()`, `L16797`)**:
  - `stage 0` (optimized `w185` / `t_cover_small`) -> `stage 1` (`data-raw-poster` original URL) -> `stage 2` (`${API_BASE}/api/image?path=...&size=w200` via Worker) -> `.wall-item-ph` vector tile (`getTypeIcon` inside `.wall-item-ph-icon svg { width: 1em; height: 1em; }` + uppercase initials).
- **Canvas Snapshot Pipeline (`shareMovieWall()`, `L17064`)**:
  - Uses dedicated off-DOM Canvas loaders (`crossOrigin = 'anonymous'`) with `notaint=1` Worker URLs so pixel drawing never taints Canvas 2D extraction while keeping live grid tiles zero-CORS.
  - Supports Web PNG/JPEG download, Web Share API, and Android APK `nativeSaveOrShareFile()`.
