# 🎨 Design System — Tokens, Typography & Aesthetics

> **Tag**: `#design-system` `#tokens` `#styling`
> **Updated For**: `v2.1.8` (`index.html` `:root` `L60–L91`)
> **Related Notes**: [[Styling and Design Tokens]], [[UI and UX Patterns]], [[Navigation System]]

Logger uses an intentionally stark, AMOLED-friendly dark palette defined in `:root` inside `../index.html` (`L60–L91`) with high-contrast monochrome surfaces and chromatic semantic accents.

---

## 1. Core `:root` Color & Surface Tokens

| Token | Exact Value | Usage |
|---|---|---|
| `--bg` | `#0d0d0f` | App canvas background, Android window background, status/nav bar color (`MainActivity.java`) |
| `--bg2` | `#16161a` | Primary cards, diary list alternating rows, calendar/settings surfaces |
| `--bg3` | `#1f1f25` | Nested pills, modal inputs, update banner surface |
| `--bg4` | `#2b2b35` | Pressed states, drag handles, elevated chips |
| `--border` | `rgba(255, 255, 255, 0.08)` | Hairline borders across cards and tiles |
| `--border2` | `rgba(255, 255, 255, 0.14)` | Highlighted card borders, scrolled sticky header divider |
| `--text` | `#f5f5f7` | Primary headings, labels, TMDB/IGDB attribution links (`.sheet-attr-card`) |
| `--text2` | `#d4d4d8` | Secondary body copy, month headers |
| `--text3` | `#a1a1aa` | Subtle helper subtitles |
| `--text4` | `#71717a` | Muted placeholders, inactive counters (`cal-year-m-cnt.is-empty`) |

---

## 2. Media Type & 4-Tier Rating Semantic Palette

- **Rating Tiers** (legacy `mediocre` automatically migrated to `decent`):
  - **Skip**: `--red: #ff453a` (bar pill `#ff4d42`)
  - **Decent**: `--teal: #00b4d8`
  - **Excellent**: `--green: #00c566` (bar pill `#30d158`)
  - **Peak**: `--purple: #bf5af2`
- **Additional Accent Tokens**: `--blue: #2d7ff9`, `--orange: #ff9f0a`, `--yellow: #ffd60a`, `--pink: #ff375f`, `--mint: #00c7be`.
- **Signature Tri-Color Line**: Used in `body::before` top 1px hairline and `#launchSplash` `.launch-accent-bar` (`linear-gradient(90deg, var(--red) 0%, var(--teal) 50%, var(--green) 100%)`).

---

## 3. Navigation Dock, Squircle FAB & Spring Pill Tokens

- **Floating Capsule (`.nav-dock`)**: `height: 64px`, `background: rgba(26, 27, 30, 0.92)`, `backdrop-filter: blur(30px) saturate(180%) brightness(0.95)`, `border-radius: 9999px`, `overflow: hidden`.
- **Squircle `+` FAB (`.nav-add-btn`)**: `64×64`, **`border-radius: 20px`** (upgraded from circle in `v2.1.8` while preserving pill indicators), translucent charcoal glass matching `.nav-dock`.
- **Sliding Pill Indicators (`#navIndicator`, `.seg-indicator`, `#ratingIndicator`)**:
  - High-contrast solid white (`#ffffff`) pills with bold black active ink (`#000000`) on Navigation & Segment bars; vibrant tier colors + `#000000` ink on the rating bar.
  - Driven exclusively by `animateBoundSpringPill()` (`stiffness = 240`, `damping = 16.2`) for smooth mid-track gliding and `tanh()` elastic compression inside track boundaries — **no CSS `cubic-bezier(0.34, 1.56, 0.64, 1)` overshoot transitions**.

---

## 4. Typography & Radii

- **Font Stack (`--font-sans`)**: `system-ui, -apple-system, BlinkMacSystemFont, "SF Pro Display", "SF Pro Text", "Segoe UI", Roboto, sans-serif` (non-blocking async load of `SF Pro Display` via `media="print" onload="this.media='all'"`).
- **Corner Radii**: `--radius-sm: 12px`, `--radius-md: 16px`, `--radius-lg: 22px`, `--radius-pill: 999px`.
- **Sticky Header Blur**: `rgba(13, 13, 15, 0.72)` transitioning to `.is-scrolled` `rgba(16, 16, 20, 0.92)` with `backdrop-filter: blur(22px) saturate(190%)`.
