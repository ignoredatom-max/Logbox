# 📝 Feature: Media Logging Lifecycle

> **Tag**: #feature #logging #diary
> **Related Notes**: [[Movies]], [[TV Series]], [[Games]], [[Add and Edit Entry Modal]], [[Ratings and Reviews]]

## Purpose
The central activity of Logger: logging an entertainment title (movie, TV series, or video game) into the user's permanent diary.

## Status: Implemented
- **Primary Source Files**: `index.html` (`openModal()`, `saveEntry()`, `fsSave()`)

## Logging Lifecycle
1. **Initiation**: User taps the center floating `+` button or selects a title from [[Universal Search]].
2. **Prefill**: If chosen from search, `openModal(null, prefillItem)` pre-populates title, poster, year, genre, and TMDB/IGDB IDs.
3. **Type-Specific Fields**:
   - *Movies*: Watched/Rewatched status, 4-tier rating bar (`skip`, `decent`, `excellent`, `peak`), date picker, notes, favorite toggle.
   - *TV Series*: Season picker up to last watched season, automatic episode counts.
   - *Games*: Status options (*Completed, Started, Ongoing, Dropped, Backlog*).
4. **Rewatch Detection & Single-Rating Rule**:
   - Users can mark any movie, series, or game as `Rewatched` via the Status picker, or trigger automatic rewatch detection (`isEntryRewatch()`) when logging a previously logged movie, an equal/lower TV season, or a replay of a completed game.
   - Rewatched entries hide both the Rating bar and Review field on logging/editing and save with empty `rating` and `notes` (`rewatched: true`), ensuring a title is rated only once.
   - One-time startup/sync migration (`migrateRatings()`) strips any legacy ratings and reviews from existing rewatched entries across `localStorage` and Firestore.
5. **Persistence**:
   - Generates unique ID (`Date.now()`).
   - Appends to in-memory `DATA`.
   - Updates `localStorage.getItem('lgr_cache_' + uid)`.
   - Dispatches async write to Firestore: `users/{uid}/entries/{id}`.
   - Triggers quick sync cloud icon animation (`flashCloud()`).
