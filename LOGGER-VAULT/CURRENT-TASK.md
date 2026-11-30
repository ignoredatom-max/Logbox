# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Current Production Version**: **`Logbox v2.2.8` (`versionCode 17`)**
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logbox v2.2.8` (`versionCode 17`)** is **implemented and ready for dual-platform release**:
- **Web PWA (`main`)**: Deployed to `https://ignoredatom-max.github.io/Logbox/` with Service Worker `logbox-cache-v228`.
- **Android APK (`com.atomyn.logger`)**: Signed Release APK (`Logbox-v2.2.8.apk`, `versionCode 17`) published on [GitHub Releases](https://github.com/ignoredatom-max/Logbox/releases/latest) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Logbox/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Synchronized with `v2.2.8` **Logbox** rebrand, Box Pill logo/icon assets, and unified `76px` headers across all screens.

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Changes Inside Current Baseline (`v2.2.8`)
1. **Logbox Rebrand & GitHub Repo Rename (`index.html`, `README.md`, `fdroid/`, `fastlane/`, `scripts/`, `LOGGER-VAULT/`)**: Renamed `Logger` / `ATOMYN` / `Project-FlickShelft` across all app UI, Share Card, Movie Wall export, Android strings, scripts, docs, and GitHub (`ignoredatom-max/Logbox`).
2. **Box Pill Header Logo & App Icons (`logo.png`, `icon-192.png`, `icon-512.png`, `mipmap-*`, `splash.png`)**: Replaced all icons/logos with the Box Pill design and `#111318` splash/icon backgrounds.
3. **Unified `76px` Headers (`index.html`)**: Matched height (`76px`), spacing, and `26px` title sizing across Diary, Watchlist, Favourites, Calendar, Profile, and Media Wall.

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 18`** and **`v2.2.9`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/18.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
