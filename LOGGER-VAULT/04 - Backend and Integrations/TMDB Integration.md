# 🎥 TMDB (The Movie Database) Integration

> **Tag**: `#integration` `#tmdb` `#movies` `#series`
> **Updated For**: `v2.1.8` (`worker/src/index.js` + `index.html`)
> **Related Notes**: [[Movies]], [[TV Series]], [[Cloudflare Worker Proxy]], [[Deep Media Info Card]]

## Overview
Provides movie and television search, cast/crew credits, runtimes, seasons, watch providers, regional age certifications, franchise collection timelines, and proxied poster imagery via the Cloudflare Worker (`logger-proxy.ignoredatom.workers.dev`).

---

## Worker Routes (`../worker/src/index.js`)

- `/api/search/movie?query=...&year=...`: Movie search.
- `/api/search/tv?query=...`: TV series search.
- `/api/search/collection?query=...`: Film collection/franchise search.
- `/api/movie/collection/:id`: Complete franchise film timeline *(MUST be registered before `/api/movie/:id` in `worker/src/index.js`)*.
- `/api/movie/:id`: Movie details, `credits`, `release_dates` (for regional certifications), `recommendations` / `similar`.
- `/api/tv/:id`: TV details, `credits`, `content_ratings`, seasons.
- `/api/person/:id`: Cast/person profile, `combined_credits` (movie/TV credits), `external_ids` (`instagram_id`, `twitter_id`, `tiktok_id`, `youtube_id`, `facebook_id`, `imdb_id`), and `images` (portraits).
- `/api/image?path=...&size=...[&notaint=1]`: Edge proxy to `https://image.tmdb.org/t/p/:size/:path` bypassing ISP DNS blocks; `notaint=1` adds CORS response headers for offscreen Canvas snapshots (`shareMovieWall()`, `openShareCard()`).

---

## Known TMDB Data Boundaries (Verified `v2.1.8`)

- **No Structured Parents Guide / Nudity Severity**: TMDB `/movie/:id` and `/tv/:id` expose only country age certifications (`US R`, `TV-MA`, `UA`, etc.) — NOT granular flags for nudity, profanity, or violence severity (unlike IMDb Parents Guide). Community `/keywords` cannot safely substitute because high-profile titles routinely omit `"nudity"` tags. Logbox strictly avoids inventing binary nudity/family-friendly pills from missing data.
- **Poster Thumbnail Optimization (`getOptimizedPosterUrl()`)**: Converts `/original|w500|w300|w200/` paths to `/t/p/w185/` on the dense Movie Wall grid while keeping full/raw fallbacks inside `data-raw-poster` for `onWallPosterError()`.
