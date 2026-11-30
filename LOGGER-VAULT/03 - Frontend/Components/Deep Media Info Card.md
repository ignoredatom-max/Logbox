# 🧩 Component: Deep Media Info Card (`#deepOverlay`)

> **Tag**: `#component` `#overlay` `#encyclopedia` `#tmdb` `#igdb`
> **Updated For**: `v2.1.8` (`index.html` CSS `L3878+`, HTML `L6776`, JS `L14701+`)
> **Related Notes**: [[Movies]], [[TV Series]], [[Games]], [[Franchise Collection Overlay]], [[TMDB Integration]]

## Purpose
Full-screen encyclopedia detail sheet displaying backdrop hero, tagline, synopsis, regional certifications, genre pills, cast carousel, streaming watch providers, personal diary status/rating, and franchise collection timelines.

---

## Key Capabilities & Exact Resolution Pipeline

1. **Parallax Hero & Poster Presentation**: Scroll-linked `translate3d` backdrop parallax (`closeDeepCard()` restores state cleanly).
2. **Exact Media Identity Resolution (`pickBestMediaMatch()`, `isFetchedDetailMismatched()`)**:
   - Never blindly picks `sd.results[0]`. Scores search candidates by poster filename key (`extractMediaImageKey()`), exact/original title match, and release year (`±1` year tolerance).
   - Automatically detects mismatched details and backfills verified `tmdbId` / `igdbId` onto saved entries without clobbering existing posters.
   - `openLogModalFromDeep()`, `quickAddDeepToWL()`, `showInfoCard()` and collection sheets preserve exact `tmdbId`/`igdbId` values (`validMediaId()`).
3. **Single-Rating Rewatch Linkage (`renderDeepPersonalSection()`, `jumpToDeepEntry()`)**:
   - Rewatched entries show the original watch's rating (`findFirstWatchEntry()`) alongside `Rewatched`, plus a `First Watch Review` jump pill and `Back to Rewatch` return navigation.
4. **Regional Certifications & Content Boundary (`L14720+`)**:
   - **What Is Displayed**: Country-badged certifications from TMDB `/release_dates` (movies) and `/content_ratings` (TV series), e.g., `US R`, `GB 15`, `IN UA`, `US TV-MA`, and PEGI/ESRB game ratings from IGDB.
   - **Why There Is NO "Nude Scenes / Family Friendly" Pill**: Audited against live Worker `/api/movie/:id` and `/api/tv/:id` endpoints. TMDB v3 does NOT provide structured Parents Guide severity fields ("Sex & Nudity: None/Mild/Moderate/Severe"). Even when querying community keywords (`keywords`), major titles containing explicit nudity (*Oppenheimer*, *Game of Thrones*, *The Boys*) lack standardized nudity keywords. Displaying an automated "Family Friendly / No Nudity" pill from absent keywords would create dangerous false positives, so Logbox intentionally omits unverified content-flag pills.
5. **Franchise Timeline Link**: Detects TMDB `belongs_to_collection` and opens `#collOverlay` via `openCollectionOverlay()`.
6. **Hardware Back Support**: Listed in `initNativeBackHandler()` overlay z-order right below `#collOverlay` / `#shareOverlay` / `#confirmOverlay`.
