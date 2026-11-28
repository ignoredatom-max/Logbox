# 🧭 Frontend: Navigation Dock, Squircle FAB & Page Transitions

> **Tag**: `#frontend` `#navigation` `#dock` `#spring` `#transitions`
> **Updated For**: `v2.1.8` (`index.html` `L106–L311`, `L7035–L7092`, `L9629–L9674`, `L9929–L10095`)
> **Related Notes**: [[Application Shell]], [[Routing Architecture]], [[Design System]]

## 1. Bottom Navigation Dock & Squircle `+` FAB

- **Floating Capsule (`.nav-dock`)**:
  - Centered max-width `440px` dock above safe-area bottom inset, height `64px`, `border-radius: 9999px`, frosted `backdrop-filter: blur(30px) saturate(180%)`, and `overflow: hidden` so `#navIndicator` stays clipped strictly inside the track.
  - Houses 4 tabs in `PAGE_TAB_ORDER`: `Diary` (`log`), `Calendar` (`calendar`), `Watchlist` (`watchlist`), `Profile` (`profile`).
  - Active white `#ffffff` pill (`#navIndicator`) switches active button icon & text color to solid `#000000` (`font-weight: 700`).
- **Squircle Add FAB (`.nav-add-btn`, `L275–L310`)**:
  - Detached `64×64` button on the right of `.nav-dock` styled with an iOS-inspired **`border-radius: 20px`** squircle (updated in `v2.1.8` while keeping the pill tabs pill-shaped).
  - Tapping triggers haptic `navigator.vibrate?.(6)` and `openModal()`.

---

## 2. Bounded Spring Physics Solver (`animateBoundSpringPill()`, `L9934`)

Used uniformly across **all** sliding indicator bars: `#navIndicator`, every `.seg-indicator` (Diary, Watchlist, Favourites, `#calViewSeg`), and `#ratingIndicator` inside `#overlay`.

- **Why a JS `rAF` Solver Replaced CSS `cubic-bezier(0.34, 1.56, 0.64, 1)`**:
  - Unconstrained overshoot Beziers caused outer buttons' active pills to visibly swing past the rounded edge of the pill bar.
- **Physics Parameters (`v2.1.8` glide tune)**:
  - **Spring stiffness**: `stiffness = 240`
  - **Damping**: `damping = 16.2` (smooth gliding bounce tuned down from faster initial constants so transitions glide naturally at 60Hz, 90Hz, and 120Hz/144Hz).
  - **Sub-stepped Integration**: Clamps frame delta `<= 50ms` and sub-steps at `dt <= 0.008s` (`>= 125Hz` math stability across high-refresh displays).
  - **Settle Threshold (`done`)**: `|tx - x| < 0.08px`, `|v| < 0.4px/s`, `|tw - w| < 0.08px`, `|wv| < 0.4px/s`.
  - **Elastic Boundary Compression**: Whenever simulated `x` or `x + w` exceeds `[minLeft, maxRight]`, excess displacement is fed into `maxSquish * Math.tanh(over / maxSquish)` (`maxSquish = min(38% width)`), converting boundary overshoot into crisp rubbery width compression while locking `drawLeft >= lo` and `drawLeft + drawWidth <= hi`.
- **Haptics**: Tapping dock or segment tabs dispatches subtle `navigator.vibrate?.(6)`.

---

## 3. Directional Native Page Transitions (`switchAppPage()`, `L9631`)

- Tracks active/next tab index in `PAGE_TAB_ORDER` (`['log', 'calendar', 'watchlist', 'profile', 'favs']`).
- Cancels any in-flight `pg._pageAnim` before swapping `.on`.
- Runs Web Animations API (`210ms`, `cubic-bezier(0.22, 1, 0.36, 1)`, **`fill: 'none'`**):
  - `[{ opacity: 0.12, transform: 'translate3d(±16px, 0, 0)' }, { opacity: 1, transform: 'translate3d(0, 0, 0)' }]`.
- Automatically bypassed on `prevId === nextId`, `prefers-reduced-motion: reduce`, and `?test=1`.

---

## 4. Clickable Logo Navigation (`navigateToHome()`)

- Tapping `.logo-wrap` or `.sc-logo-wrap` triggers `navigateToHome()`, switching smoothly back to Diary (`#page-log`) with updated `#navIndicator` and smooth scroll to top.
