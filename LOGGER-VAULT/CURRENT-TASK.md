# 📌 Current Task — Active Work & Session Handoff

> **Tag**: `#task` `#handoff`
> **Last Updated**: November 2026
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[CURRENT-STATE]]

---

## 1. Active Task
**Standalone Android APK Packaging via Capacitor (`com.atomyn.logger`)**

## 2. Objective
- Package the single-file Logger PWA (`index.html`) into a standalone offline-bundled Android APK (`com.atomyn.logger`) with native bridges for Google Sign-In, Cloudflare Worker API calls, Share Card / Movie Wall export, JSON backups, clipboard/profile link sharing, and Android hardware Back navigation.

## 3. Relevant Source Files
- `index.html` — Capacitor native platform detection (`IS_NATIVE_APP`), Worker `API_BASE` routing, `performGoogleSignIn()`, `signOutUnified()`, `copyTextUnified()`, `nativeSaveOrShareFile()`, and `initNativeBackHandler()`.
- `package.json`, `capacitor.config.json`, `scripts/sync-www.js` — Capacitor 8 configuration, plugins (`@capacitor-firebase/authentication`, `@capacitor/app`, `@capacitor/clipboard`, `@capacitor/filesystem`, `@capacitor/share`), and `www/` sync script.
- `android/` — Generated Android Gradle project configured with `#0d0d0f` dark theme/icons/splash, `rgcfaIncludeGoogle = true`, `file_paths.xml`, and `MainActivity.java` FirebaseApp fallback initialization + dark system bars.
- `dist/Logger-v2.1.8.apk` (`versionCode 7`) — Compiled and release-signed APK artifact (plus matching GitHub Release & F-Droid repo entry).

## 4. Work Completed
1. **Android Toolchain & Capacitor Setup**: Configured JDK 21 + Android SDK (`platforms;android-35/36`, `build-tools;35.0.0/36.0.0`), installed Capacitor 8 + 5 native Android plugins, and generated `android/` (`com.atomyn.logger`).
2. **Native Android Configuration**: Enabled Google Auth (`variables.gradle`), added `FirebaseApp` fallback initialization + dark `#0d0d0f` window/status/nav bars + `adjustResize` + `LoggerNativeBridge.hideKeyboard()` native IME bridge in `MainActivity.java`, expanded `file_paths.xml`, and generated Logger dark launcher icons and splash screens.
3. **Single-File WebView Bridges (`index.html`)**: Wired native Google Sign-In/Sign-Out, forced Worker `API_BASE` inside native WebView, Share Card JPEG + Movie Wall PNG + JSON backup saving/sharing via `@capacitor/filesystem` + `@capacitor/share`, public profile sharing via `@capacitor/clipboard` / `PUBLIC_APP_BASE`, and hardware Back button overlay stack dismissal via `@capacitor/app`.
4. **APK Distribution, Performance & UX (`v2.1.5`–`v2.1.8`)**: High-refresh-rate ARR support, offline Firestore `persistentLocalCache` + `sw.js` SDK caching + `lgr_last_uid` boot hydration, `0px` sticky header/month seam, fixed Public Profile poster grid, bounded edge-compressing spring pills + squircle `+` button + directional page transitions, instant keyboard dismissal on modal close, fixed Movie Wall CORS poster loading + fallbacks, Calendar Monthly / Yearly / All-Time views, compact SVG Settings sheet, and launch splash backing background poster warm-up. Plus permanent rule: **"the update" ALWAYS targets both Web PWA and Android APK**.
