# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Current Production Version**: **`Logger v2.1.9` (`versionCode 8`)** (local signed APK built & ready; push/release gated by `ignoredatom-max` GitHub account `404`/`401` status)
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logger v2.1.8` (`versionCode 7`)** is **completed, signed, published, and live across both platforms**:
- **Web PWA (`main` `5bb24ac`)**: Deployed to `https://ignoredatom-max.github.io/Project-FlickShelft/` with Service Worker `logger-cache-v218`.
- **Android APK (`com.atomyn.logger`)**: Release APK (`Logger-v2.1.8.apk`, `versionCode 7`) published on [GitHub Releases](https://github.com/ignoredatom-max/Project-FlickShelft/releases/latest) (old releases pruned) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Fully synchronized with exact `v2.1.8` line anchors, subsystem architectures, native Android bridges, and bug-fix invariants.

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Implemented Systems Inside Current Baseline (`v2.1.8`)
1. **Smooth Spring Pills, Squircle FAB & Page Transitions**: `animateBoundSpringPill()` (`stiffness = 240, damping = 16.2`), `.nav-add-btn` (`border-radius: 20px`), `switchAppPage()` (`210ms` directional WAAPI slide, `fill: 'none'`), and `body overflow-x: clip`.
2. **Calendar Month, Year & All-Time Views**: `#calViewSeg` + `renderCalendarYearView()` (`3×4` mini weekday dot grid) + `renderCalendarAllTimeView()` (multi-year breakdown, `Best Streak`, color ratio bars, year-grouped timeline).
3. **Movie Wall Poster Reliability**: CORS-free / non-lazy DOM grid tiles, `_renderedWallSig` layout reuse, 3-stage `onWallPosterError()` Worker fallback, `window.onPosterError` exposed, and `notaint=1` inside `shareMovieWall()`.
4. **Native Android IME Dismissal**: `dismissKeyboardUnified()` cancelling `_searchFocusTimer` + blurring before `inert` + calling `LoggerNativeBridge.hideKeyboard()` (`MainActivity.java`).
5. **Compact Settings Sheet & Launch Splash**: `#settingsSheet` `2×2` SVG tile grid with legible TMDB/IGDB cards, `#launchSplash` (`820ms` min hold) backing parallel `48`-poster `warmAppAssetsInBackground()` decode.

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 8`** and **`v2.1.9`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/8.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
