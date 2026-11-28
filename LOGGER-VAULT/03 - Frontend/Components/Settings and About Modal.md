# 🧩 Component: Settings Bottom Sheet (`#settingsSheet`) & About Modal (`#aboutOverlay`)

> **Tag**: `#component` `#settings` `#about` `#capacitor`
> **Updated For**: `v2.1.8` (`index.html` CSS `L2296–L2363`, HTML `L7094–L7190` & `L7340+`, JS `L7915–L7998`, `L10418–L10424`)
> **Related Notes**: [[Application Shell]], [[Firebase Authentication]], [[Android APK and F-Droid]]

*(Historical note: UI uses the slide-up bottom sheet `#settingsSheet` + `#sheetOverlay`, opened/closed via `openSheet()` and `window.closeSheet()` — not `#settingsModal`.)*

---

## Layout & Sections Inside `#settingsSheet` (`v2.1.8` Compact Redesign)

1. **Header Bar (`.sheet-header`)**: Drag handle `.sheet-handle`, `"SETTINGS"` label, and circular SVG `.sheet-close-btn` (`onclick="closeSheet()"`).
2. **Primary Account Row (`#authBtn` `.sheet-card-row`)**:
   - Displays Sign-In / Signed-In Google identity state (`updateAuthUI()`), using `performGoogleSignIn()` (Web popup vs Capacitor native Credential Manager) and `signOutUnified()`.
3. **`2×2` Action Tile Grid (`.sheet-action-grid`, `L7114–L7154`)**:
   - All legacy full-width stacked rows and `⬇️`/`⬆️` emojis replaced by compact crisp SVG icon tiles (`.sheet-tile`):
     - **`#refreshDataBtn`**: *Refresh Data* (`Sync library`) — forces Firestore re-sync + poster warm-up.
     - **`#supportBtn`**: *Support* (`Help & contact`) — opens `#aboutOverlay` (`ATOMYN` info, email/Discord/Instagram/Telegram links, dynamic `.current-year`).
     - **`#exportBtn`**: *Download Backup* (`Export JSON`) — downloads JSON on Web or writes `Documents/Logger/` + opens Android Share Sheet via `nativeSaveOrShareFile()` on APK.
     - **`#importBtn`**: *Restore Backup* (`Merge JSON`) — imports diary JSON (`#fileInput`), deduplicating, migrating, and syncing via `warmAppAssetsInBackground()`.
4. **Native App Updater Row (`#checkUpdateBtn`, `display: none` on Web PWA)**:
   - Shown automatically when `IS_NATIVE_APP === true`. Displays `Installed v2.1.8 · check GitHub Releases` (`#checkUpdateSub`, synced on every release) and triggers `checkNativeAppUpdate({ manual: true })`.
5. **High-Contrast Data Sources Footer (`.sheet-attr-grid`, `L2347–L2362`, `L7167–L7189`)**:
   - Compact side-by-side **TMDB** (`https://www.themoviedb.org`) and **IGDB** (`https://www.igdb.com`) cards.
   - Explicitly sets `.sheet-attr-card, .sheet-attr-card:link, .sheet-attr-card:visited { color: var(--text) !important; text-decoration: none !important; }` to override browser default dark purple `:visited` / `:link` anchor colors that were barely legible against `#16161a` dark glass.
