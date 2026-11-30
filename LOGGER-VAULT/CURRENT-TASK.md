# 📌 Current Task — Release Baseline & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Current Production Version**: **`Logbox v2.2.10` (`versionCode 19`)**
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]], [[CHANGELOG]], [[How to Release Changes]]

---

## 1. Current Baseline Status
All planned work for **`Logbox v2.2.10` (`versionCode 19`)** is **implemented and ready for dual-platform release**:
- **Web PWA (`main`)**: Deployed to `https://ignoredatom-max.github.io/Logbox/` with Service Worker `logbox-cache-v2210`.
- **Android APK (`com.atomyn.logger`)**: Signed Release APK (`Logbox-v2.2.10.apk`, `versionCode 19`) published on [GitHub Releases](https://github.com/ignoredatom-max/Logbox/releases/latest) and indexed in the signed F-Droid repo at `https://ignoredatom-max.github.io/Logbox/fdroid/repo/index-v2.json`.
- **Obsidian Knowledge Base (`LOGGER-VAULT/`)**: Synchronized with `v2.2.10` multi-minute Android resume fix, editorial Universal Search & Movie Collection redesigns, borderless monochrome Toasts / Support / Settings, Profile wide Favourites button, Public Profile bio rendering, Upcoming shelf spacing & fade, and Diary sticky month stacking.

There are **zero open half-finished code tasks** in the working tree.

---

## 2. Key Changes Inside Current Baseline (`v2.2.10`)
1. **Multi-Minute Android Background Resume Fix (`MainActivity.java`)**: Removed redundant `View.LAYER_TYPE_HARDWARE` on `WebView` (`View.LAYER_TYPE_NONE`) so Android does not evict a separate View FBO on multi-minute trims, and added an `API 26+` `PixelCopy` + `WebView.postVisualStateCallback` resume freeze-frame veil captured on `onPause()`, shown only when `onStop()` occurs, and cleared once Chromium commits its live GPU frame.
2. **Editorial Universal Search Redesign (`index.html`)**: Monochrome search bar focus/Cancel/icon-only Clear controls (`.diary-search-clear`, `.sel-clear`), `58×84px` posters, borderless rows & collection cards with `1px` inset dividers (`left: 74px`), monochrome `.search-type-svg` icons replacing text labels, and borderless color-coded rating labels.
3. **Movie Collection Timeline Overhaul (`index.html`)**: Borderless cards/posters/close icon, borderless `#1`, `#2`… rail connected by faint `1px` vertical white segments, faint horizontal inset dividers (`left: 112px`), color-coded borderless ratings, monochrome Watchlist controls, and single `Log it` button when the collection is queued (`.is-coll-in-wl`).
4. **Borderless Monochrome Toasts, Support & Settings (`index.html`)**: Bare monochrome toast icons without circular borders (`toast-error` red without ring), borderless `#aboutOverlay` Support/Data Providers/Socials sections + label-only Close button, and borderless monochrome `#settingsSheet` rows/icons with TMDB (`#01b4e4`) and IGDB (`#9147ff`/`#a970ff`) signature accents.
5. **Profile, Public Profile, Upcoming Shelf & Diary Polish (`index.html`)**: Moved Favourites shortcut below `#profileHeaderBlock` as full-width `.profile-favs-wide-btn`; rendered saved user bios (`getPubBio(uid)`) in `#pubBio`; tightened `.upcoming-grid` gap (`10px` → `7px`) and added adaptive `#upcomingScrollWrap` right-edge fade shadow; kept `.month-header` at equal `z-index: 50` above `.row` (`z-index: 1`) for smooth incoming month overlap.

---

## 3. Ready-State Checklist for the Next Request
- **Next APK Release Version**: Increment to **`versionCode 20`** and **`v2.2.11`** (unless minor/major version specified otherwise) across all 5 version locations (`android/app/build.gradle`, `package.json`, `index.html` `NATIVE_APP_VERSION` + `#checkUpdateSub`, `sw.js` `SW_CACHE` if shell assets change, and `fastlane/metadata/android/en-US/changelogs/20.txt`).
- **QA Tip for Automated Browser Checks**:
  - Load `http://localhost:8080/?guest=1` to inspect `#launchSplash` boot animation + asset warm-up timing (`820–1600ms`).
  - Load `http://localhost:8080/?guest=1&test=1` to bypass `#launchSplash` & directional transition delays for rapid UI/DOM checks.
  - Load `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` to inspect read-only public profiles.
- **Remember Permanent Dual-Platform Rule**: Whenever the user asks to apply/publish **"the update"**, ship **both** the Web PWA and a newly signed Android APK via `C:\Program Files\nodejs\npm.cmd run apk:publish`.
