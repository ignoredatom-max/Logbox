# 📦 State Management — Global State, Caching & Persistence

> **Tag**: `#state` `#frontend` `#persistence`
> **Updated For**: `v2.1.8` (`index.html` `L7457–L8098`, `L11734–L11770`)
> **Related Notes**: [[Data Models]], [[Local Storage Schemas]], [[Firestore Database]], [[Data Lifecycle and Synchronization]]

All application state lives inside the ES module scope of `../index.html`, backed synchronously by `localStorage` and asynchronously by Cloud Firestore (`persistentLocalCache`).

---

## 1. Primary State Variables

| Variable | Type / Values | Role |
|---|---|---|
| `DATA` (`window.DATA`) | `Array<Entry>` | In-memory canonical diary entries for the active signed-in or public user |
| `WL` / `getWL()` | `Array<WatchlistItem>` | Active watchlist items (`logger-wl` & `lgr_<uid>_wl`) |
| `PUBLIC_UID` / `PUBLIC_WL` | `String \| null`, `Array` | Target UID parsed from `?u=<uid>` and its fetched watchlist |
| `currentUser` | `FirebaseUser \| null` | Active Firebase Auth session |
| `filter` / `sortBy` | `'all'\|'movie'\|'series'\|'game'`, `'new'\|'old'\|'rate'\|'az'` | Active Diary filter & sort criteria |
| `calViewMode` | `'month' \| 'year' \| 'all'` | Active Calendar tab view mode (`#calViewSeg`) |
| `_wallFilter` | `'all'\|'movie'\|'series'\|'game'` | Active category filter inside `#movieWallOverlay` |
| `_tabDirty` | `{ log, watchlist, wl, upcoming, favs, calendar, profile }` | Dirty flags avoiding redundant DOM rebuilds when switching tabs (`markTabsDirty(...)`) |
| `_renderedWallSig` | `String` | Signature (`filter:id:poster|...`) preventing redundant Movie Wall image teardown on window resize |
| `_warmedPosterUrls` | `Set<string>` | Tracks up to `48`-URL background image warm-up batches already dispatched by `warmAppAssetsInBackground()` |

---

## 2. Three-Tier Persistence & Boot Hydration Pipeline

```mermaid
flowchart LR
    Boot["bootCacheRead() (lgr_last_uid -> lgr_cache_<uid>)"] -->|"0ms Sync"| Mem["DATA / WL in Memory"]
    Mem --> Render["renderAllTabs() + warmAppAssetsInBackground()"]
    FS["Firestore persistentLocalCache (IndexedDB)"] -->|"fsLoad() Promise.all([getDocs, getDoc])"| Diff{"JSON Diff Check?"}
    Diff -->|"Identical to Boot Cache"| Skip["Zero DOM Rebuild + flashCloud()"]
    Diff -->|"Remote Updated"| Update["Update DATA/WL + cacheWrite() + renderAllTabs() + warmAppAssetsInBackground()"]
```

1. **Tier 1 — Instant Cold Boot (`localStorage`)**:
   - On startup (when `!PUBLIC_UID`), `bootCacheRead()` checks `getLastUid()` (`lgr_last_uid`), reads `lgr_cache_<lastUid>` immediately (falling back to the largest `lgr_cache_*` or `lgr_cache`), runs `migrateRatings(DATA)`, and paints `#page-log` synchronously before Firebase resolves.
   - `lgr_last_uid` also hides `#tutorialOverlay` immediately on returning users so signed-in users never see a flash of the onboarding gate during cold boot.
2. **Tier 2 — Firestore IndexedDB Offline Persistence**:
   - `initializeFirestore(fbApp, { localCache: persistentLocalCache({ tabManager: persistentMultipleTabManager() }) })` (with `persistentSingleTabManager()` and default `getFirestore()` fallbacks).
3. **Tier 3 — Diff-Checked Cloud Sync (`fsLoad()`, `L7828`)**:
   - Triggered alongside `loadUserProfile()` in `Promise.all([loadUserProfile(), fsLoad()])` when `onAuthStateChanged` confirms a user.
   - Compares JSON snapshots before triggering `renderAllTabs()`, avoiding janky duplicate DOM rebuilds when local cache is already up to date.
   - Guards against overwriting populated local `DATA` if an initial offline `getDocs` snapshot returns `fromCache: true` with `0` entries (`allowEmptyOverwrite`).
4. **Optimistic Local Writes (`fsSave()`, `saveWL()`)**:
   - Updates `DATA` or `WL` in memory -> marks relevant tabs dirty (`markTabsDirty()`) -> writes `localStorage` -> asynchronously commits to Firestore.
