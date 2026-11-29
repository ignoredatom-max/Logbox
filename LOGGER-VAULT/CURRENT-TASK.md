# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Current Production Version**: **`Logger v2.2.6` (`versionCode 15`)**
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logger v2.2.6` (`versionCode 15`)** is **implemented and ready for dual-platform release**:
- **Web PWA (`main`)**: Deployed to `https://ignoredatom-max.github.io/Project-FlickShelft/` with Service Worker `logger-cache-v226`.
- **Android APK (`com.atomyn.logger`)**: Signed Release APK (`Logger-v2.2.6.apk`, `versionCode 15`) published on [GitHub Releases](https://github.com/ignoredatom-max/Project-FlickShelft/releases/latest) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Synchronized with `v2.2.6` modal bottom-right controls, `46×46` square `.row-day` boxes, flat Favourites list, and Public Overview deduplication.

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Changes Inside Current Baseline (`v2.2.6`)
1. **Bottom-Right Modal Controls (`index.html`)**: Relocated `#dateBtn`, `#favBtn`, `#modalCloseBtn`, and `#dateRow` from the modal title bar to `.modal-bottom-tools` at the bottom-right of `#overlay`.
2. **Square `46×46px` Date Boxes (`index.html`)**: Updated `.row-day` to `46×46px` square and `.row-sep` to `left: 112px`.
3. **Flat Favourites List & Icon-Only Back Button (`index.html`)**: Styled `.fav-card` / `renderFavs()` to match the flat Watchlist/Diary list with `35×52px` posters, inset `57px` dividers, and a borderless icon-only `.favs-back-btn`.
4. **Public Overview Favourites Deduplication (`index.html`)**: `renderPublicOverview()` excludes titles already in `topPicks` from Overview's 4-card Favourites preview row.

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 16`** and **`v2.2.7`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/16.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
