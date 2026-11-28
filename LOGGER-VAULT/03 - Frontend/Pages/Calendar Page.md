# 📄 Page: Calendar Page (`#page-calendar`)

> **Tag**: `#page` `#calendar` `#heatmap` `#archive`
> **Updated For**: `v2.1.8` (`index.html` CSS `L312–L785`, HTML `L6408–L6460`, JS `L9405–L9913`)
> **Related Notes**: [[Calendar View]], [[Navigation System]], [[Media Logging]]

## Purpose
Dedicated tab displaying consumed media chronologically across three switchable lenses: **Month** (visual posters per day), **Year** (12-month weekday heatmap bento grid), and **All Time** (multi-year stats, streaks, media splits, and full chronological timeline).

---

## DOM Structure (`#page-calendar`, `L6408`)

- **Sticky Header**:
  - `#calHeaderSub`: Dynamic subtitle (`Your diary timeline by date`, `Year at a glance · YYYY`, or `Complete multi-year diary timeline`).
  - **`#calViewSeg`**: Segmented switcher (`Month` | `Year` | `All Time`, `data-calv="month|year|all"`) wired to `setCalViewMode()` + sliding `.seg-indicator`.
  - **`#calToolbar`**: Left/Right `.cal-nav-btn` arrows (`#calPrevMonth`, `#calNextMonth`), dynamic `#calCurrentMonthLabel`, and context button `#calTodayBtn` (`Today` vs `This Year`, hidden in `All Time`).
- **Stage Containers (`.cal-body`)**:
  - `#calMonthCard` -> `#calendarGrid` (7-column poster cell calendar)
  - `#calYearCard` -> `.cal-summary-row`, `.cal-type-legend`, `.cal-year-grid` (`3` cols `<600px`, `4` cols `>=600px`)
  - `#calAllCard` -> `.cal-summary-row` (`Total Logs`, `Active Days`, `Best Streak`), `.cal-all-years-list` of `.cal-all-year-card` (title/meta, `.cal-all-ratio-bar`, clickable 12-month strip `.cal-all-months-strip`)
- **Lower Feed**: `#calendarDayHeader` + `#calendarDayEntries` (renders selected date entries in Month view, full year entries in Year view, or year-header-grouped diary timeline in All Time view).

---

## Subtle CSS Pitfalls & Fixes

- **Empty Weekday Slots (`.cal-mini-dot.is-empty`)**: Leading day-of-week spacers (`firstDow`) must carry `.is-empty { background: transparent }` so non-existent dates (before the 1st of a month) don't appear as dark square cells.
- **Sticky Navigation Compatibility**: Toolbar & view switcher remain inside `#page-calendar > .sticky-header` (`z-index: 91`).
- **Interactive Drill-Downs**:
  - Tapping a month tile inside `#calYearCard` switches cleanly to `setCalViewMode('month', calYear, m)`.
  - Tapping a `J..D` cell inside `#calAllCard` calls `event.stopPropagation(); setCalViewMode('month', y, mIdx)` while tapping the parent `.cal-all-year-card` zooms into `setCalViewMode('year', y)`.
