# 🧩 Component: Add and Edit Entry Modal (`#addModal`)

> **Tag**: #component #modal #entry-form
> **Related Notes**: [[Media Logging]], [[Ratings and Reviews]], [[TV Series]]

## Purpose
Floating squircle sheet used to create a new diary log entry or edit an existing one.

## Implementation Details
- **Source**: `index.html` (`openModal()`, `closeModal()`, `saveEntry()`)
- **Top-Anchored Squircle Layout**: Positioned at `calc(32px + env(safe-area-inset-top))` with optical center offset to stay completely clear of mobile on-screen keyboards.
- **Form Controls**:
  - Live title search integration with autocomplete suggestions.
  - Media type toggle (Film, Series, Game).
  - Status selector (`Watched`, `Finished`, `Completed`, `Watching`, `Started`, `Ongoing`, `Rewatched`, `Dropped`).
  - TV Season picker (automatically fetches and lists seasons from TMDB).
  - Tactile 4-tier rating bar (`Skip`, `Decent`, `Excellent`, `Peak`) — hidden automatically when status is `Started` (games) or when the entry is marked/detected as `Rewatched`.
  - Multiline notes and review quote input — hidden automatically alongside Rating for `Started` games and `Rewatched` entries.
  - Favorite toggle switch.
