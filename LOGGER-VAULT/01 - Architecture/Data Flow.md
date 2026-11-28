# 🔄 Data Flow — Lifecycle Pipelines

> **Tag**: `#data-flow` `#architecture`
> **Updated For**: `v2.1.8` (`index.html` `L7457–L8087`, `L17412–L17455`)
> **Related Notes**: [[State Management]], [[Data Lifecycle and Synchronization]], [[Universal Search]]

---

## 1. Cold Boot, Cache Hydration & Background Warm-Up

1. Browser / Android WebView opens `index.html`:
   - `sw.js` serves Firebase `10.12.0` & `html2canvas 1.4.1` `Cache-First` on Web PWA (skipped on Capacitor `https://localhost`, where shell files come directly from APK assets).
   - `#launchSplash` renders immediately (`MIN_MS = 820`, `MAX_MS = 1600`, skipped on `?u=` & `?test=1`).
2. ES module initializes Firestore with IndexedDB `persistentLocalCache`.
3. `bootCacheRead()` resolves `getLastUid()` (`lgr_last_uid`) -> `lgr_cache_<lastUid>` synchronously (`0ms` blocking):
   - Populates `DATA`, runs `migrateRatings(DATA)`, renders `#page-log`, binds `syncStickyTopNow()` `ResizeObserver`.
4. Module end (`L17448–L17454`) calls `renderAllTabs()`, launches `warmAppAssetsInBackground()` (parallel pre-decode of up to `48` posters across Picks, Watchlist, Favourites, Recent Diary, Avatar), and notifies `window.__notifyLoggerBootReady()`.
5. Meanwhile `onAuthStateChanged()` completes -> fires `await Promise.all([loadUserProfile(), fsLoad()])`.
   - `fsLoad()` fetches `[getDocs(colEntries()), getDoc(docWL())]`, checks JSON equality against current memory, and updates `localStorage` + `renderAllTabs()` + `warmAppAssetsInBackground()` only when remote data actually differs (note: **uses `getDocs`, NOT `onSnapshot`**).
   - `hydrateMissingMediaArtwork()` backfills any entries lacking poster URLs.

---

## 2. Public Diary Loading (`?u=<uid>`)

1. `<head>` inline script sets `html.is-public-profile`, hiding `#page-log`, `.nav`, `#tutorialOverlay`, `.readonly-banner`, and `#launchSplash` before first paint.
2. Module script immediately invokes `fsLoadPublic(PUBLIC_UID)` in parallel across profile meta, `users/{uid}/entries`, and `users/{uid}/meta/watchlist` without waiting for `onAuthStateChanged`.
3. If no local cache, profile name, entries, or watchlist exist for `uid`, sets `window._pubProfileNotFound = true` to show `#pubNotFound`; otherwise renders `#page-public-profile`.

---

## 3. Universal Search & Deep Detail Resolution

1. User types in `#diarySearchInput` -> `280ms` debounce.
2. Parallel fetches hit `API_BASE` (`/api/search/movie`, `/api/search/tv`, `/api/search/collection`, `/api/search/game`) combined with local `DATA` matches.
3. Selecting any item runs `findMatchingLoggedEntry()` -> `openDeepCard()`:
   - Matches exact media identity (`pickBestMediaMatch()`, checking poster key, exact title/original title, and release year `±1` rather than blind `[0]`) and self-heals missing/wrong IDs (`isFetchedDetailMismatched()`).
   - Note: All APK API calls route via `https://logger-proxy.ignoredatom.workers.dev` because `!IS_NATIVE_APP` prevents Capacitor's `https://localhost` origin from routing to `''`.
