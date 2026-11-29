# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Current Production Version**: **`Logger v2.2.5` (`versionCode 14`)**
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logger v2.2.5` (`versionCode 14`)** is **implemented and ready for dual-platform release**:
- **Web PWA (`main`)**: Deployed to `https://ignoredatom-max.github.io/Project-FlickShelft/` with Service Worker `logger-cache-v225`.
- **Android APK (`com.atomyn.logger`)**: Signed Release APK (`Logger-v2.2.5.apk`, `versionCode 14`) published on [GitHub Releases](https://github.com/ignoredatom-max/Project-FlickShelft/releases/latest) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Synchronized with `v2.2.5` single-back dialog dismissal, FAB sticky-hover fix, and redesigned Public Profile (`buildDetailedStatsHtml`).

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Changes Inside Current Baseline (`v2.2.5`)
1. **Single-Back Dialog Dismissal (`MainActivity.java`, `index.html`)**: Closing `#overlay` when `#searchInp`/`#fNotes` keyboard is open now completes in one Android back swipe via `MainActivity` IME-hide detection (`window.__onNativeImeHidden()`) without interfering with in-modal non-input taps.
2. **FAB `#navAddBtn` Color Restore (`index.html`)**: Touchscreens no longer retain sticky `:hover` slate tint on `#navAddBtn` after Android back gesture close (`@media (hover: hover) and (pointer: fine)` + blur on morph restore).
3. **Redesigned Public Profile (`index.html`)**: Flat borderless hero, evenly spaced 4-column tabs, 5-in-1-row Top Picks, 4-in-1-row Favourites with `View More ›`, full-bleed editorial Diary/Recent rows + spring `.seg` filter bar, full shared detailed Stats (`buildDetailedStatsHtml`), and `User Logged Entry` deep card heading.

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 15`** and **`v2.2.6`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/15.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
