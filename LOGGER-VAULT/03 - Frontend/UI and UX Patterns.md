# 📐 Frontend: UI, Motion, Keyboard & UX Patterns

> **Tag**: `#ux` `#patterns` `#interactions` `#keyboard`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[Design System]], [[Navigation System]], [[Application Shell]], [[Android APK and F-Droid]]

---

## Key UX & Mobile Engineering Patterns

1. **Android Software Keyboard (IME) Dismissal Hygiene (`dismissKeyboardUnified()`, `L10958`)**:
   - **Rule**: Whenever closing any sheet, modal, or search overlay (`closeModal()`, `closeDiarySearch()`, etc.), call `dismissKeyboardUnified(container)` **before** setting `inert` or hiding the container.
   - **Why**: If `#overlay` receives `inert` before `.blur()`, Chromium/Android WebView skips blurring the active `<input>`, keeping the virtual keyboard stuck open on Android until hardware Back is pressed. Also, `openModal()` sets a delayed `_searchFocusTimer` (`50ms`) auto-focusing `#searchInp`; `dismissKeyboardUnified()` explicitly cancels `_searchFocusTimer`, blurs all descendant inputs + `document.activeElement`, invokes `navigator.virtualKeyboard?.hide()`, AND calls Android native `window.LoggerNativeBridge?.hideKeyboard()` (`MainActivity.java` `InputMethodManager` + `WindowInsetsControllerCompat`).
2. **Smooth Gliding Bounded Springs**:
   - All horizontal segmented bars and the bottom dock use `animateBoundSpringPill()` (`k=240, c=16.2`) for elastic glide + rubbery wall cushioning (`tanh()` width squish).
3. **Zero-Stutter Directional Page Switches + Dirty Flags**:
   - `switchAppPage()` glides pages directionally (`±16px`, `210ms`, `fill: 'none'`) while `_tabDirty` ensures tabs only re-render HTML when underlying state actually changed (`markTabsDirty(...)`).
4. **High-Refresh-Rate Frame Pacing (90Hz–144Hz)**:
   - Native Android calls `enableHighRefreshRate()` (`preferredDisplayModeId` + Android 15+ `REQUESTED_FRAME_RATE_CATEGORY_HIGH`); frontend avoids scroll-frame layout reads and uses `translate3d` / GPU-composited `opacity`/`transform`.
5. **High-Density Letterboxd Rows & Native SVG Aesthetics**:
   - Zero emojis across UI chrome; crisp single-weight inline SVGs everywhere (`getMediaSvgIcon`, `renderFavHeartSvg`, Settings `2×2` tiles, close `×`, ISO certification codes).
6. **Tactile Feedback & Spring Press**:
   - Subtle `navigator.vibrate(6..8)` pulses on tab selection, watchlist swipes, Movie Wall taps, and rating bar drags, paired with `scale(0.92–0.985)` press states.
7. **Keyboard-Proof Modal Positioning**:
   - Floating Add/Edit card anchors near top safe-area (`calc(32px + env(safe-area-inset-top))`) while `MainActivity.configureSystemWindow()` merges `ime()` insets smoothly with `SOFT_INPUT_ADJUST_RESIZE`.
