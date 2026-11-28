# 📅 Feature: Calendar View (Month, Year & All-Time)

> **Tag**: `#feature` `#calendar` `#timeline` `#heatmap`
> **Updated For**: `v2.1.8` (`index.html` `#calViewSeg`, `L6408–L6456`, `L9405–L9913`)
> **Related Notes**: [[Calendar Page]], [[Media Logging]], [[Design System]]

## Purpose
Visualizes a user's logged diary timeline across three zoom levels — **Monthly poster grid**, **Yearly 12-month weekday heatmap**, and **All-Time multi-year archive** — with instant interactive drill-down between tiers.

---

## Status: Fully Implemented (`v2.1.1` Monthly -> `v2.1.8` Year + All-Time)
- **Primary Symbols**: `setCalViewMode()`, `getCalendarVisibleEntries()`, `renderCalendar()`, `renderCalendarYearView()`, `renderCalendarAllTimeView()`, `computeLongestStreakDays()`, `selectCalendarDate()`.

---

## Views & Capabilities

### 1. Segmented View Switcher (`#calViewSeg`)
- Pinned inside `#page-calendar`'s `.sticky-header` (`data-calv="month | year | all"`), using the shared white sliding `.seg-indicator` driven by `animateBoundSpringPill()`.
- Respects `shouldDisplayInLog(entry, DATA)` so inactive started games or hidden duplicates stay consistent with the Diary log.
- Automatically adapts toolbar buttons:
  - **Month**: `< Previous month`, `January 2026`, `Today`, `Next month >`
  - **Year**: `< Previous year`, `2026`, `This Year`, `Next year >`
  - **All Time**: Hides prev/next arrows and `Today` pill (`.is-hidden` / `display: none`); label reads `<minY> – <maxY>` or `All Time · <year>`.

### 2. Monthly View (`calViewMode === 'month'`)
- 7-column Sun–Sat calendar grid (`#calendarGrid`) displaying poster thumbnails (`renderPosterHtml()`) directly inside logged date cells.
- Multi-entry days render split poster tiles + `+N` overflow badge.
- Tapping any day highlights the cell and populates `#calendarDayHeader` & `#calendarDayEntries` below.

### 3. Yearly View (`calViewMode === 'year'`, `renderCalendarYearView()`)
- **Summary KPIs**: `Logged`, `Active Days`, and `Months (X/12)` plus per-type legend pills (Red = Films, Teal = Series, Green = Games, Pink = Favs).
- **12-Month Weekday Heatmap Bento Grid (`.cal-year-grid`)**:
  - `3` columns on mobile (`repeat(3, 1fr)`), expanding to `4` columns at `>= 600px`.
  - Each `.cal-year-tile` renders month name, circular count badge (`.cal-year-m-cnt` with `.is-empty` for `0` count), and a 7-column day-of-week mini matrix (`.cal-mini-days`).
  - Weekday alignment starts at `firstDow = new Date(calYear, m, 1).getDay()` using `.cal-mini-dot.is-empty { background: transparent }` spacer slots (crucial so empty leading slots don't render faint grey boxes!).
  - Multi-type day logs render white `.mixed` dots; multi-entry days add `.heavy` glow.
- **Drill-Down**: Tapping any month tile triggers `setCalViewMode('month', calYear, m)`.

### 4. All-Time View (`calViewMode === 'all'`, `renderCalendarAllTimeView()`)
- **All-Time KPIs**: `Total Logs`, `Active Days`, and **`Best Streak`** (`computeLongestStreakDays()` using UTC calendar-day boundaries to avoid DST bugs).
- **Yearly Archive Cards (`.cal-all-year-card`)**:
  - Lists every logged year in reverse chronological order (`total entries · XF · YS · ZG`).
  - Proportional horizontal media ratio bar (`.cal-all-ratio-bar`: Films/Series/Games split).
  - Interactive 12-month strip (`J..D` cells with `.active` / `.peak` highlights) where tapping a month cell jumps straight into that month (`event.stopPropagation(); setCalViewMode('month', y, mIdx)`), and tapping the card opens `Year` view (`setCalViewMode('year', y)`).
- **Unified Multi-Year Diary Feed**: Renders entries below grouped by `.cal-day-header` year headings.
