# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Current Production Version**: **`Logger v2.2.4` (`versionCode 13`)**
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logger v2.2.4` (`versionCode 13`)** is **implemented and ready for dual-platform release**:
- **Web PWA (`main`)**: Deployed to `https://ignoredatom-max.github.io/Project-FlickShelft/` with Service Worker `logger-cache-v224`.
- **Android APK (`com.atomyn.logger`)**: Signed Release APK (`Logger-v2.2.4.apk`, `versionCode 13`) published on [GitHub Releases](https://github.com/ignoredatom-max/Project-FlickShelft/releases/latest) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Synchronized with `v2.2.4` top gradient line removal and `#111318` launch splash background.

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Changes Inside Current Baseline (`v2.2.4`)
1. **Top `1px` Gradient Line Removed (`index.html`)**: Removed `body::before` fixed red/teal/green `1px` line at `top: 0` that appeared between the status bar and Watchlist/Calendar/Profile headers.
2. **Header-Matched Startup Loading Screen (`index.html`, `colors.xml`, `styles.xml`, `values-v31/styles.xml`)**: Updated `.launch-splash` and `AppTheme.NoActionBarLaunch` (`@color/logger_splash_bg`) from `#191C20` to `#111318` so both the native cold-start splash and `#launchSplash` match the `#111318` header color.

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 14`** and **`v2.2.5`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/14.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
