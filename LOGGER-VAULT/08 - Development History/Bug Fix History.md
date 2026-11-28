# 🐛 Bug Fix History — Significant Solved Problems

> **Tag**: `#bugs` `#history` `#troubleshooting`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[CHANGELOG]], [[Lessons Learned]]

1. **Android 12+ Grey System StartingWindow & Double-Splash (`v2.1.9`)**:
   - *Cause*: `AppTheme.NoActionBarLaunch` inherited `Theme.SplashScreen` (`DayNight` background) with only `android:background="@drawable/splash"`, omitting `windowSplashScreenBackground` / `values-v31` overrides and WebView `backgroundColor`. Android 12+ showed a grey OS starting window + static `@mipmap/ic_launcher` squircle before WebView mounted `#launchSplash`.
   - *Fix*: Added `values/colors.xml` (`logger_bg = #0D0D0F`), `drawable/launch_transparent.xml`, `values-v31/styles.xml`, explicit `Theme.SplashScreen` dark overrides (`windowSplashScreenBackground`, `windowSplashScreenAnimatedIcon`, `postSplashScreenTheme`, `isLightTheme = false`, `android:background = @null`), `capacitor.config.json` `"backgroundColor": "#0d0d0f"`, and `webView.setBackgroundColor(darkBg)` in `MainActivity.java`.
2. **Movie Wall Intermittent Blank Posters & Module Handler Bug (`v2.1.8`)**:
   - *Cause*: (a) Visible Movie Wall `<img>` tiles carried `crossorigin="anonymous"` on identical TMDB/IGDB URLs already cached non-CORS by Diary/Watchlist, poisoning HTTP cache reads in Chromium/WebView; (b) `loading="lazy"` inside tiny dense CSS grid cells skipped image intersection/decoding; (c) immediate `openMovieWall()` + `rAF` double-render wiped live `<img>` nodes mid-fetch; (d) `onPosterError` was unexposed on `window` inside ES `<script type="module">`.
   - *Fix*: Removed `crossorigin` & `loading="lazy"` on visible Wall tiles, added `_renderedWallSig` layout-only reuse, implemented 3-stage `onWallPosterError()` cascade + `.wall-item-ph-icon svg` sizing + Canvas `notaint=1`, and exported `window.onPosterError`.
2. **Sticky Headers Broken During Horizontal Transitions (`v2.1.8`) & `1px` Seam (`v2.1.6`)**:
   - *Cause*: Adding `overflow-x: hidden` alone on `body` (or keeping a transform on `.page.on`) turns scroll ancestors into containing blocks that disable `position: sticky`; additionally floating-point header heights left a 1px hairline bleed above `.month-header`.
   - *Fix*: Used `overflow-x: hidden; overflow-x: clip;` on `body`, used WAAPI `fill: 'none'` in `switchAppPage()`, tucked `.month-header` at `top: calc(var(--sticky-top, 96px) - 1px)`, and replaced delayed checks with synchronous `syncStickyTopNow()` + `ResizeObserver`.
3. **Android Keyboard Staying Open After Closing Add/Search Modals (`v2.1.8`)**:
   - *Cause*: `closeModal()` added `inert` before blurring inputs, queued `_searchFocusTimer` (`50ms`) could fire after close, and Chromium WebView IME ignores JS `.blur()` alone without native `InputMethodManager` dismissal.
   - *Fix*: Created `dismissKeyboardUnified()` (cancels `_searchFocusTimer`, blurs before `inert`, hides `virtualKeyboard`, invokes `LoggerNativeBridge.hideKeyboard()` backed by `IMM` + `WindowInsetsControllerCompat` in `MainActivity.java`).
4. **Sliding Pill Overshoot Outside Rounded Tracks & Jittery Physics (`v2.1.7`–`v2.1.8`)**:
   - *Cause*: CSS `cubic-bezier(0.34, 1.56, 0.64, 1)` pushed active indicators past outer borders, while initial high-stiffness solver constants moved too abruptly.
   - *Fix*: Implemented `animateBoundSpringPill()` tuned to `stiffness = 240, damping = 16.2` with `tanh()` wall compression inside `overflow: hidden` tracks.
5. **Dark Settings Attribution Links & Empty Calendar Dot Squares (`v2.1.8`)**:
   - *Cause*: Browser `:link`/`:visited` anchor defaults rendered TMDB/IGDB cards illegible against `#16161a`, and Calendar Year leading day spacers rendered subtle square blocks without `.is-empty`.
   - *Fix*: Forced `color: var(--text) !important` on `.sheet-attr-card` and styled `.cal-mini-dot.is-empty { background: transparent; }`.
6. **Public Profile `?u=<uid>` Overlapping/Broken Posters & Flash (`v2.1.6`)**:
   - *Cause*: Inline `onerror="..."` handlers contained unescaped double quotes from `getMediaSvgIcon()`, breaking HTML attributes cleanly, while CSS grids lacked `min-width: 0`.
   - *Fix*: Replaced manual SVG strings with `renderPosterHtml()` + `window.onPosterError`, added `min-width: 0`, and added `<head>` synchronous `.is-public-profile` gate.
7. **Exact Title Resolution Mismatch on Same-Name Franchises (Nov 2026)**:
   - *Cause*: Taking `sd.results[0]` mismatched remakes/homonymous shows, games, and movies.
   - *Fix*: Implemented `pickBestMediaMatch()` scoring poster key, title, and year `±1` + `isFetchedDetailMismatched()` self-healing.
8. **Android 15/16 Status Bar Overlap (`v2.1.3`)**:
   - *Cause*: Capacitor 8 default `SystemBars` CSS passthrough overlapped top logo with status bar / flipped icons black in phone Light Mode.
   - *Fix*: Disabled `SystemBars` insets handling (`style: "DARK"`) and handled `systemBars() | displayCutout() | ime()` cleanly in `MainActivity.configureSystemWindow()`.
