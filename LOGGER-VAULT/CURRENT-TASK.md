# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Current Production Version**: **`Logger v2.2.3` (`versionCode 12`)**
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logger v2.2.3` (`versionCode 12`)** is **implemented and ready for dual-platform release**:
- **Web PWA (`main`)**: Deployed to `https://ignoredatom-max.github.io/Project-FlickShelft/` with Service Worker `logger-cache-v223`.
- **Android APK (`com.atomyn.logger`)**: Signed Release APK (`Logger-v2.2.3.apk`, `versionCode 12`) published on [GitHub Releases](https://github.com/ignoredatom-max/Project-FlickShelft/releases/latest) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Synchronized with `v2.2.3` Android `#111318`/`#191C20` system bar integration and dynamic overlay bar sync.

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Changes Inside Current Baseline (`v2.2.3`)
1. **Seamless Android Status Bar (`#111318`) & Gesture Bar (`#191C20`)**: `MainActivity.configureSystemWindow()` renders `#111318` behind the top status bar inset (compatible with both Android <=14 `setStatusBarColor` and Android 15/16 edge-to-edge) and `#191C20` behind the bottom navigation gesture bar, alongside updated `colors.xml`, `capacitor.config.json`, and `manifest.json`.
2. **Dynamic Overlay Status Bar Sync (`syncSystemBarColor()`)**: `LoggerNativeBridge.setStatusBarColor(hex)` switches the top bar cleanly to `#191C20` while `#overlay` or `#deepOverlay` is open and restores `#111318` on close.

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 13`** and **`v2.2.4`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/13.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
