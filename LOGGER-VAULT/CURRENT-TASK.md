# 📌 Current Task — Active Work & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]]

---

## 1. Active Task
**Single-Rating Rewatch Rule — Remove Rating & Review from Rewatched Entries**

## 2. Objective
- Prevent asking for a rating or review when logging or editing any title marked or auto-detected as `Rewatched` so users rate a title once.
- Remove rating and review data from rewatched entries (both on save and via startup/sync migration for existing rewatched logs).
- Ensure every UI view cleanly omits rating badges and reviews on rewatched entries without falling back to `Decent`.

## 3. Relevant Source Files
- `index.html` — `isRewatchedEntry`, `getEntryRatingKey`, `migrateRatings`, `statusOpts`, `isEntryRewatch`, `getModalRewatchState`, `updateStatusDependentFields`, `openModal`, `#saveBtn`, `renderRow`, `renderFavs`, `openShareCard`, `renderProfile`, `profileCard`, `findMatchingLoggedEntry`, `findFirstWatchEntry`, `jumpToDeepEntry`, `showInfoCard`, `pubDiaryRow`, `pubPosterCard`, `renderPublicStats`, `renderSearchItemCard`, `openCollectionOverlay`, `renderDeepPersonalSection`.
- `LOGGER-VAULT/` — Updated feature, component, changelog, and task notes.

## 4. Work Completed
1. **Modal & Save Enforcement**: Added `Rewatched` to `statusOpts()` across films, series, and games; hid `#ratingField` and `#notesField` and saved `rating: ''`, `notes: ''` whenever `status === 'rewatched'` or `isEntryRewatch()` matches.
2. **Timestamp-Safe Rewatch Detection**: Updated `isEntryRewatch()` with `isSameMediaEntry()` and `x.id < effectiveId` on edits so original entries stay editable while rewatches/replays cannot re-rate.
3. **Migration & Cleanup**: Extended `migrateRatings()` (`lgr_migrated_v5_rewatch_clean`) across `localStorage`, Firestore `fsLoad`/`refreshAllUserData`, `fsLoadPublic`, and JSON import to strip `rating` and `notes` from rewatched entries.
4. **Zero-Fallback Rendering**: Updated all diary, profile, share, search, collection, deep card, and public views to use `getEntryRatingKey()` / `isRewatchedEntry()` and hide rating/review elements on rewatched logs.
5. **First-Watch Rating & Review Jump**: Opening a rewatched entry's detail card now displays the rating given on the first watch (`findFirstWatchEntry()`) and includes a small `First Watch Review` button (`jumpToDeepEntry()`) to switch directly to the first watch review and back.
