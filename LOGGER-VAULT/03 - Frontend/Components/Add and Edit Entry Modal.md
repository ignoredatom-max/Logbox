# 🧩 Component: Add and Edit Entry Modal (`#overlay`)

> **Tag**: #component #modal #entry-form #keyboard
> **Updated For**: `v2.1.8` (`index.html` CSS `L1653+`, HTML `L7191`, JS `openModal()`, `closeModal()`, `dismissKeyboardUnified()`)
> **Related Notes**: [[Media Logging]], [[Ratings and Reviews]], [[TV Series]], [[UI and UX Patterns]]

## Purpose
Floating squircle sheet used to create a new diary log entry or edit an existing one.

## Implementation Details
- **Source**: `index.html` (`openModal()`, `closeModal()`, `saveEntry()`, `dismissKeyboardUnified()`)
- **Top-Anchored Squircle Layout**: Positioned near the top safe area (`calc(32px + env(safe-area-inset-top))`) while `MainActivity.configureSystemWindow()` merges `ime()` insets so Android on-screen keyboards never cover form controls.
- **Immediate Android IME Dismissal (`closeModal()`, `L11272`)**: Calls `dismissKeyboardUnified(overlay)` (cancels `_searchFocusTimer`, blurs inputs, invokes `navigator.virtualKeyboard?.hide()`, calls native `LoggerNativeBridge.hideKeyboard()`) **before** setting `inert` and removing `.show`.
- **Form Controls**:
  - Live title search integration with autocomplete suggestions.
  - Media type toggle (Film, Series, Game).
  - Status selector (`Watched`, `Finished`, `Completed`, `Watching`, `Started`, `Ongoing`, `Rewatched`, `Dropped`).
  - TV Season picker (automatically fetches and lists seasons from TMDB).
  - Tactile 4-tier rating bar (`Skip`, `Decent`, `Excellent`, `Peak`) — hidden automatically when status is `Started` (games) or when the entry is marked/detected as `Rewatched`.
  - Multiline notes and review quote input — hidden automatically alongside Rating for `Started` games and `Rewatched` entries.
  - Favorite toggle switch.
