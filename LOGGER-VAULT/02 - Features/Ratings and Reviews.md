# ⭐ Feature: Ratings and Reviews

> **Tag**: #feature #ratings #reviews
> **Related Notes**: [[Media Logging]], [[Design System]], [[Sharing and Snapshots]]

## Purpose
Emotive, non-numeric evaluation system providing immediate clarity on how much a user enjoyed an experience.

## The 4-Tier Rating Scale
| Rating Key | Display Label | Color Token | Semantic Meaning |
|---|---|---|---|
| `skip` | Skip | `--red: #ff453a` | Not recommended, disappointing, or abandoned |
| `decent` | Decent | `--teal: #00b4d8` | Solid, enjoyable, well worth the time |
| `excellent`| Excellent | `--green: #00c566` | High quality, outstanding execution |
| `peak` | Peak | `--purple: #bf5af2` | Masterpiece, personal favorite |

> [!NOTE] Legacy Tier Migration & Single-Rating Rewatch Rule
> - In November 2026, the intermediate *Mediocre* tier was sunset (`mediocre` → `decent` across local caches and Firestore).
> - Rewatched entries (whether marked `Rewatched` in Status or auto-detected via `isEntryRewatch()`) do not ask for or store a rating or review, enforcing a single rating per title. Startup/sync migration (`lgr_migrated_v5_rewatch_clean`) strips any legacy rating and review fields from existing rewatched entries, and UI views omit rating/review badges for rewatched logs.

## Interactive Rating Bar
- Segmented pill container (`.rating-bar`, height `46px`, `border-radius: 14px`) spanning 100% modal dialog width.
- Sliding indicator (`.rating-indicator`) driven by `animateBoundSpringPill()` (`stiffness = 240, damping = 16.2`) inside `overflow: hidden` bounds.
- Distinct per-tier vibrant pill colors: Skip (`#ff4d42`), Decent (`#00b4d8`), Excellent (`#30d158`), Peak (`#bf5af2`).
- High-contrast active typography: Active button text becomes solid bold black (`#000000`, 800) on top of the colored indicator.
- Supports both single-tap button selection and continuous touch/pointer swipe gestures with haptic vibration.

## Review & Notes Field
- Optional multiline text field attached to any entry.
- Displayed with an italicized quote styling (`ᯓ`) in diary rows.
- Included in high-res share cards generated for Instagram or social media.
