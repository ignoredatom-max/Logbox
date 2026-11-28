# 💾 Local Storage Schemas & Keys

> **Tag**: `#localstorage` `#cache`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[ADR-005 Client-Side Multi-Tier Caching for Instant Boot]], [[State Management]]

Complete catalog of every `localStorage` key actively read/written in `../index.html`:

| Key Pattern | Value Type | Purpose |
|---|---|---|
| `lgr_last_uid` (`LAST_UID_KEY`) | `string` (Firebase UID) | Remembers the last signed-in user across reloads so `bootCacheRead()` hydrates `lgr_cache_<lastUid>` instantly and skips tutorial flash |
| `lgr_cache_<uid>` | JSON `Array<Entry>` | Per-user cached diary entries for `0ms` synchronous boot |
| `lgr_cache` (`CACHE_KEY`) | JSON `Array<Entry>` | Fallback diary cache when no UID is active |
| `logger-wl` | JSON `Array<WatchlistItem>` | Active user's local watchlist queue |
| `lgr_<uid>_wl` | JSON `Array<WatchlistItem>` | Per-UID mirrored watchlist cache (used for both owner hydration & public profile fallback) |
| `lgr_<uid>_name` | `string` | Cached user display name (`profileKey('name')`) |
| `lgr_<uid>_pfp` | `string` (Base64 Data URL / URL) | Cached `200×200` compressed user avatar (`profileKey('pfp')`) |
| `lgr_<uid>_picks` | JSON `Array` | Cached 4-slot Top Picks list (`profileKey('picks')`) |
| `lgr_<uid>_extras` | JSON `Object` | Extra per-profile metadata (`profileKey('extras')`) |
| `lgr_migrated_v5_rewatch_clean` (`MIGRATION_FLAG`) | `'1'` | Persistent one-time guard after sweeping legacy `mediocre` ratings and stripping ratings/reviews from existing `Rewatched` entries across `localStorage` |
| `lgr_install_dismissed` (`INSTALL_DISMISSED_KEY`) | Epoch timestamp string | Cooldown timestamp for dismissing the Web PWA install prompt |
| `lgr_last_upd_chk` | Epoch timestamp string | Throttle timestamp preventing automatic APK update checks more often than once every `6` hours |
| `lgr_upd_dismissed` | Tag string (e.g. `v2.1.8`) | Suppresses repeated launch banners if the user taps `Later` on a specific APK release version |
