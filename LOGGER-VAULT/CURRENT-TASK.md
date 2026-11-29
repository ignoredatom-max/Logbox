# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Current Production Version**: **`Logger v2.2.1` (`versionCode 10`)**
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logger v2.2.1` (`versionCode 10`)** is **implemented, verified locally in Chromium (`0` console errors), and ready for dual-platform release**:
- **Web PWA (`main`)**: Deployed to `https://ignoredatom-max.github.io/Project-FlickShelft/` with Service Worker `logger-cache-v221`.
- **Android APK (`com.atomyn.logger`)**: Signed Release APK (`Logger-v2.2.1.apk`, `versionCode 10`) published on [GitHub Releases](https://github.com/ignoredatom-max/Project-FlickShelft/releases/latest) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Synchronized with `v2.2.1` UI spacing, Log Entry keyboard focus fix, and haptics removal.

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Changes Inside Current Baseline (`v2.2.1`)
1. **Balanced Middleground Diary & Watchlist Rows**: Tuned `.row` and `.wl-card` rows to `66px` height (`7px` top/bottom padding, `35×52px` posters, `39×46px` Diary date box, `105px`/`57px` inset dividers).
2. **Log Entry Modal Spacing & Android Keyboard Fix**: Added top/field vertical clearance inside `.modal-inner`, removed `virtualkeyboardpolicy="manual"` on `#searchInp`, forced synchronous overlay reflow before focusing inside `openModal()`, and kept `scrollTop = 0` scoped to `#searchInp`.
3. **UI Haptics Removed**: Removed web/native UI haptics (`haptic()`, `initGlobalUiHaptics()`, `triggerHaptic`, `performNativeHaptic`) while preserving `LoggerNativeBridge.hideKeyboard()`.

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 11`** and **`v2.2.2`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/11.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
