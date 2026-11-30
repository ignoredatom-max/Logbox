# 🧩 Component Relationships — UI Hierarchy

> **Tag**: #components #ui-hierarchy
> **Related Notes**: [[Application Shell]], [[Navigation System]], [[Diary Log Page]], [[Add and Edit Entry Modal]]

The UI architecture follows a strict hierarchy of shell, active page views, and global overlays:

1. **Application Shell** ([[Application Shell]]):
   - Houses `#launchSplash` boot reveal, top dynamic glass sticky header (`z-index: 860`, `overflow-x: clip`), and bottom navigation dock ([[Navigation System]]) with squircle `+` FAB (`.nav-add-btn`).
2. **Page Views** (`.page`):
   - [[Diary Log Page]] (`#page-log`) — Default diary view with Letterboxd rows and zero-seam month separators.
   - [[Watchlist Page]] (`#page-watchlist`) — Drag-and-drop watchlist and upcoming cards.
   - [[Favourites Page]] (`#page-favs`) — Filtered favorites list.
   - [[Calendar Page]] (`#page-calendar`) — Switchable Monthly poster grid, Yearly 12-month heatmap, and All-Time archive.
   - [[Profile Page]] (`#page-profile`) — User stats, avatar, and Top Picks.
3. **Overlays & Modals**:
   - [[Add and Edit Entry Modal]] (`#overlay`) — Modal for adding/editing items (`dismissKeyboardUnified()` before `inert`).
   - [[Deep Media Info Card]] (`#deepOverlay`) — Full encyclopedia media sheet + franchise links.
   - [[Movie Wall Overlay]] (`#movieWallOverlay`) — Full-screen poster mosaic (`notaint=1` snapshot export).
   - [[Universal Search Overlay]] (`#diarySearchOverlay`) — Global multi-source search.
   - [[Settings and About Modal]] (`#settingsSheet` / `#aboutOverlay`) — Compact `2×2` SVG tile settings sheet and Logbox support.
