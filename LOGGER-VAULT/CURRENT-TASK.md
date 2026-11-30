# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Current Production Version**: **`Logbox v2.2.9` (`versionCode 18`)**
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logbox v2.2.9` (`versionCode 18`)** is **implemented and ready for dual-platform release**:
- **Web PWA (`main`)**: Deployed to `https://ignoredatom-max.github.io/Logbox/` with Service Worker `logbox-cache-v229`.
- **Android APK (`com.atomyn.logger`)**: Signed Release APK (`Logbox-v2.2.9.apk`, `versionCode 18`) published on [GitHub Releases](https://github.com/ignoredatom-max/Logbox/releases/latest) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Logbox/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Synchronized with `v2.2.9` flush/enlarged main header wordmark and borderless enlarged app icons.

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Changes Inside Current Baseline (`v2.2.9`)
1. **Flush & Enlarged Main Header Wordmark (`logo.png`, `index.html`, `sw.js`)**: Auto-cropped `logo.png` (`686×192`, `visible_bbox=[0,0..685,191]`) to eliminate transparent left/vertical overhang so `"log"` aligns flush (`0px` delta) above `"personal media diary"`, enlarged visible height to `37px` inside the locked `76px` header (`object-position: left center`), scaled splash/tutorial/share-card logos to match, and bumped `SW_CACHE` to `logbox-cache-v229`.
2. **Borderless Enlarged App Icons (`icon-192.png`, `icon-512.png`, `fastlane/.../icon.png`, `android/app/src/main/res/mipmap-*`)**: Removed the `#1B1F27` inner box border from the `lb` monogram + dots icon and enlarged glyph scaling cleanly to outer icon borders (`0.64` squircle, `0.52` round, `0.39` adaptive foreground inside Android's `66.7%` circular safe zone).

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 19`** and **`v2.2.10`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/19.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
