# 🐞 How to Debug Logbox

> **Tag**: `#workflow` `#debugging` `#troubleshooting`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[Bug Fix History]], [[Known Issues]], [[Lessons Learned]]

1. **Syntax Errors Across Inline Scripts or `sw.js`**:
   Run the full multi-script validator from [[How to Test Changes]] — testing only the first `<script>` misses syntax errors in `#launchSplash` (`<script>` #3) or main `<script type="module">` (`<script>` #4).
2. **Sticky Header Seam or Disabled `position: sticky`**:
   - Check `getComputedStyle(document.body).overflowX` — must resolve to `clip`, NOT `hidden` alone.
   - Verify `.page.on` has no lingering CSS `transform` after `switchAppPage()` (`fill: 'none'`).
   - Run `updateStickyTop()` or check `--sticky-top` against `#logStickyHeader.getBoundingClientRect().height` (`ResizeObserver` in `syncStickyTopNow()`).
3. **Movie Wall Posters Missing or ReferenceError on Image Failure**:
   - Inspect `.wall-item-img`: confirm neither `crossorigin` nor `loading="lazy"` is set, verify `window.onWallPosterError` and `window.onPosterError` exist, and check Worker `/api/image` responses if raw TMDB fails on carrier DNS.
4. **Android Keyboard Stuck After Closing Modal**:
   - Check closing path invokes `dismissKeyboardUnified(container)` **before** `container.setAttribute('inert', '')`, cancels `_searchFocusTimer`, and confirms `window.LoggerNativeBridge?.hideKeyboard()` exists in WebView (`MainActivity.java`).
5. **API Proxy & APK Routing Issues**:
   - Verify `API_BASE` returns `'https://logger-proxy.ignoredatom.workers.dev'` inside Capacitor (`IS_NATIVE_APP === true`, `origin === https://localhost`).
   - Verify `https://logger-proxy.ignoredatom.workers.dev/api/health` returns `{"status":"ok"}`.
6. **Stale Service Worker / Local Cache**:
   - Check `Application -> Service Workers` / `Cache Storage` (`logger-cache-v218`), or clear `localStorage` keys starting with `lgr_` (`lgr_last_uid`, `lgr_cache_*`, `lgr_migrated_v5_rewatch_clean`) when debugging cold Firestore sync.
