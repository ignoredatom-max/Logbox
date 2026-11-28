# 💡 Lessons Learned

> **Tag**: `#lessons` `#insights` `#postmortem`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[Bug Fix History]], [[Performance Optimizations]], [[AI Development Rules]]

1. **CSS `overflow-x: hidden` Breaks `position: sticky`, Whereas `overflow-x: clip` Preserves It**:
   - Never use `overflow-x: hidden` by itself on `body`/page ancestors if sticky headers live inside; pair fallback `overflow-x: hidden; overflow-x: clip;` so modern engines clip horizontal WAAPI transitions cleanly without creating a scroll container.
2. **Never Leave Persistent Transforms on Sticky Ancestors (Use WAAPI `fill: 'none'`)**:
   - Even a settled CSS animation with `transform: none` + `fill-mode: both` breaks sticky headers. Web Animations API with `fill: 'none'` automatically removes transform promotion the frame an animation finishes.
3. **Mixing Non-CORS and `crossorigin="anonymous"` Image Loads on the Same URL Poisons Browser Cache**:
   - If Diary/Watchlist load TMDB/IGDB posters normally, Movie Wall DOM tiles MUST also omit `crossorigin="anonymous"`. Reserve CORS headers (`notaint=1` on Worker) strictly for offscreen Canvas exporters.
4. **Always Blur & Clear Focus Timers BEFORE Setting `inert` or Hiding Modals on Android**:
   - Setting `inert` first traps focus in Android WebView, leaving the IME keyboard pinned open until hardware Back is pressed. Combine pre-`inert` `.blur()` with native `InputMethodManager.hideSoftInputFromWindow()` via `JavascriptInterface`.
5. **Module-Scoped Functions Referenced Inside Template-String HTML Break Unless Exported on `window`**:
   - Always check `window.fnName = fnName;` when wiring inline `onclick=""` or `onerror=""` inside `<script type="module">`.
6. **Capacitor WebView Origin Is `https://localhost`**:
   - Never rely on `hostname === 'localhost'` alone to route `/api/` locally; guard with `!IS_NATIVE_APP`.
7. **2D Physics Canvas Simulations Fail Mobile Battery & Frame Budgets**:
   - Native DOM CSS Grid (Movie Wall) + targeted `rAF` pill springs dramatically outperform continuous full-screen canvas physics loops at 90Hz–144Hz.
8. **Verify Upstream API Capabilities Before Designing UI Badges**:
   - Never assume TMDB exposes structured IMDb-style Parents Guide flags; check live JSON payloads before building pills that could falsely mark mature content as family-friendly.
