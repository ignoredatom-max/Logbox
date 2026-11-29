# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Current Production Version**: **`Logger v2.2.2` (`versionCode 11`)**
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logger v2.2.2` (`versionCode 11`)** is **implemented, verified locally in Chromium (`0` console errors), and ready for dual-platform release**:
- **Web PWA (`main`)**: Deployed to `https://ignoredatom-max.github.io/Project-FlickShelft/` with Service Worker `logger-cache-v222`.
- **Android APK (`com.atomyn.logger`)**: Signed Release APK (`Logger-v2.2.2.apk`, `versionCode 11`) published on [GitHub Releases](https://github.com/ignoredatom-max/Project-FlickShelft/releases/latest) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Synchronized with `v2.2.2` dark slate `#191C20`/`#111318` theme, pure-GPU FAB morph, Media Wall poster zoom, single-chip age rating, and Android Recents resume persistence.

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Changes Inside Current Baseline (`v2.2.2`)
1. **Dark Slate Surface Hierarchy & Scroll Shadow**: `#191C20` background, solid `#111318` non-blurred headers and opaque nav dock/FAB, `#23272D` `.month-header` separators casting `.is-stuck` scroll shadow below stuck dates (`updateStuckMonthHeaders()`), and restored vibrant accents.
2. **Pure-GPU `+` Morph & Empty-Space Log Sheet**: Compositor-only `#modalMorphSurface` expanding from `#navAddBtn` into the lowered `#overlay` sheet, closing both dialog & keyboard when clicking empty space above or below.
3. **Calendar, Watchlist, Profile, Media Wall & Deep Card**: Seamless Calendar header with top-right `#calTodayBtn`, restored `130px` Upcoming cards, `78×78px` spacious Profile header, Calendar-matched Media Wall header with `#wallSeg` white spring filter + poster-only morph zoom (`#wallZoomWrap`), and single primary `#deepAgeChip` below `#deepTitle` without multi-country `#deepAgeSec`.
4. **Android Recents Resume Fix (`MainActivity.java`)**: One-time `preferredDisplayModeId` (`displayModeApplied`), `setOffscreenPreRaster(true)`, `RENDERER_PRIORITY_IMPORTANT`, and `postInvalidateOnAnimation()` on resume.

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 12`** and **`v2.2.3`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/12.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
