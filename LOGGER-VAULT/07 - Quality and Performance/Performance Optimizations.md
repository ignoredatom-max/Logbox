# ⚡ Performance Optimizations

> **Tag**: `#performance` `#optimization` `#rendering`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[Movie Wall]], [[PWA Configuration]], [[ADR-005 Client-Side Multi-Tier Caching for Instant Boot]], [[ADR-006 Replacing Graph View with Native DOM Movie Wall]]

1. **Instant Cold Boot (`lgr_last_uid` + `bootCacheRead()` + Diff-Checked Sync)**:
   - Hydrates cached `DATA` synchronously in `0ms` before Firebase auth finishes; `fsLoad()` fetches collections in parallel (`Promise.all([getDocs, getDoc])`) and skips DOM rebuilds when JSON snapshots match boot cache.
2. **Service Worker Immutable SDK Caching (`sw.js`) & Non-Blocking Assets**:
   - Caches Firebase `10.12.0` modules and `html2canvas 1.4.1` `Cache-First`, marks `html2canvas` `defer`, and loads custom font sheets asynchronously (`media="print" onload="this.media='all'"`).
3. **Background Poster Warm-Up Masked by `#launchSplash`**:
   - During the initial `820ms` logo reveal (`#launchSplash`), `warmAppAssetsInBackground()` decodes up to `48` unique posters asynchronously across Picks, Watchlist, Favourites, Recent Diary, and Avatar so switching tabs renders already-warm images immediately.
4. **Dirty-Flag Tab Caching (`_tabDirty`) & Zero-Animation Cards**:
   - Eliminates redundant DOM rebuilds on tab switches (`if(_tabDirty.calendar) renderCalendar()`), strips per-card stagger delays, and animates tab navigation solely with GPU-composited `210ms` WAAPI `switchAppPage()` (`fill: 'none'`).
5. **High-Refresh-Rate Spring Solver (`animateBoundSpringPill()`) & Native ARR**:
   - Uses fixed sub-step integration (`dt <= 0.008s`) with zero layout thrashing per frame, paired with `MainActivity.enableHighRefreshRate()` (`preferredDisplayModeId` + Android 15+ `REQUESTED_FRAME_RATE_CATEGORY_HIGH`).
6. **Zero-Re-Fetch Movie Wall Resize & Thumbnail Sizing**:
   - `getOptimizedPosterUrl()` maps TMDB posters to `/t/p/w185/` and IGDB to `t_cover_small`; `_renderedWallSig` avoids wiping live `<img>` nodes on orientation/resize events.
   - *(Note: Visible Movie Wall DOM tiles explicitly skip `loading="lazy"` and `crossorigin="anonymous"` so dense scaled grids never drop posters.)*
7. **Synchronous `ResizeObserver` Sticky Tracking**:
   - Replaces delayed offset polling with synchronous `Math.floor(getBoundingClientRect().height)` inside `syncStickyTopNow()`, updating `--sticky-top` and eliminating scroll-frame layout reads.
8. **Firestore IndexedDB `persistentLocalCache`**:
   - Keeps cloud reads snappy even on spotty cellular connections.
