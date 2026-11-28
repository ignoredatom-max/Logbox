# 📱 Android APK, Capacitor 8 & F-Droid Architecture

> **Tag**: `#android` `#capacitor` `#fdroid` `#release` `#architecture`
> **Updated For**: `v2.1.9` (`versionCode 8`)
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[LOGGER-CONTEXT]], [[Deployment Workflows]], [[How to Release Changes]], [[ADR-008 Capacitor Android Wrapper and Distribution]]

Logger packages its single-file frontend (`../index.html`) and `../sw.js` directly into an offline-bundled Android APK (**`com.atomyn.logger`**) using **Capacitor 8**, with zero frontend bundlers.

---

## 1. Distribution & Update Pipeline

```mermaid
flowchart LR
    Src["index.html + sw.js + android/"] -->|"scripts/release-apk.ps1"| Apk["Signed Logger-vX.Y.Z.apk"]
    Apk -->|"gh release create (latest 1)"| GH["GitHub Releases"]
    GH -->|"Obtainium App"| Phone1["Auto-Update via Obtainium"]
    GH -->|"In-App Updater (index.html)"| Phone2["Settings / Launch Prompt"]
    GH -->|"pages-and-fdroid.yml + fdroidserver"| FD["GitHub Pages /fdroid/repo"]
    FD -->|"F-Droid / Droid-ify / Neo Store"| Phone3["Auto-Update via Custom F-Droid"]
    Main["main branch push"] -->|"pages-and-fdroid.yml"| PWA["GitHub Pages Web PWA (/)"]
```

---

## 2. Capacitor Plugins & WebView Bridges (`../index.html`)

Because Logger runs without a bundler, Capacitor plugins are accessed dynamically via `window.Capacitor?.Plugins` gated by `IS_NATIVE_APP`.

| Feature | Web Behavior | Native Android Behavior (`IS_NATIVE_APP`) | Implementation |
|---|---|---|---|
| **API Routing** | `''` on localhost/LAN; Worker on GitHub Pages | Forces `https://logger-proxy.ignoredatom.workers.dev` (skips `localhost` local-dev shortcut) | `API_BASE` (`!IS_NATIVE_APP && ...`) |
| **Google Sign-In / Out** | `signInWithPopup` / `signOut` | `@capacitor-firebase/authentication` (`signInWithGoogle`, fallback `{ useCredentialManager: false }`) -> `signInWithCredential` | `performGoogleSignIn()`, `signOutUnified()` |
| **Native Hardware Haptics** | Micro touch pulse `(pointer: coarse)` only via `haptic()` (`2–4ms`) | Android `View.performHapticFeedback` waveforms via `LoggerNativeBridge.triggerHaptic()` (`SEGMENT_TICK`, `SEGMENT_FREQUENT_TICK`, `CONTEXT_CLICK`, `TOGGLE_ON/OFF`, `CONFIRM`, `REJECT`; **zero** motor buzzes / zero `VIBRATE` permission) | `haptic()`, `MainActivity.performNativeHaptic()` |
| **Native IME Dismissal** | Blurs + `virtualKeyboard.hide()` | Cancels `_searchFocusTimer` -> blurs before `inert` -> invokes `window.LoggerNativeBridge.hideKeyboard()` (`IMM` + `WindowInsetsControllerCompat.hide(ime())`) | `dismissKeyboardUnified()` + `MainActivity.setupNativeImeBridge()` |
| **Share Card / Movie Wall / Backup** | Browser download / `navigator.share` | Writes `Documents/Logger/` + `Cache/`, opens Android Share Sheet (`@capacitor/filesystem` + `@capacitor/share`) | `nativeSaveOrShareFile()` |
| **Profile Link Share** | Uses `window.location.origin` | Always builds `https://ignoredatom-max.github.io/Project-FlickShelft/?u=<uid>` via `@capacitor/clipboard` / `@capacitor/share` | `copyTextUnified()`, `profileShareBtn` |
| **Back Button** | Browser history / Escape key | `@capacitor/app` `backButton` closes open overlays top-down -> returns to Diary tab -> exits | `initNativeBackHandler()` |
| **App Updates** | N/A (`#checkUpdateBtn` hidden) | Checks GitHub `releases/latest` every `6h` (`lgr_last_upd_chk`) or manually via Settings | `checkNativeAppUpdate()`, `NATIVE_APP_VERSION` |

---

## 3. Native Android Layer (`../android/app/src/main/java/com/atomyn/logger/MainActivity.java`, `194` lines)

1. **`ensureFirebaseInitialized()` (`L98–L118`)**: Runs **before** `super.onCreate()` and initializes default `FirebaseApp` programmatically if `FirebaseApp.getApps(this).isEmpty()`, preventing crashes even if `google-services.json` is absent.
2. **`configureSystemWindow()` (`L121–L154`)**: Uses `WindowCompat.setDecorFitsSystemWindows(window, false)`, dark `#0d0d0f` bars (`styles.xml` matching), `webView.setBackgroundColor(darkBg)`, `SOFT_INPUT_ADJUST_RESIZE`, dark-icon appearance disabled (`setAppearanceLightStatusBars(false)`), and `ViewCompat.setOnApplyWindowInsetsListener` consuming `systemBars() | displayCutout()` and `ime()`. Combined with `capacitor.config.json` (`"backgroundColor": "#0d0d0f"`, `SystemBars: { insetsHandling: "disable", style: "DARK" }`), this eliminates both Android 15/16 status bar overlap and white/grey WebView pre-paint flashes.
3. **Seamless Single-Stage Launch Window (`values/colors.xml`, `values/styles.xml`, `values-v31/styles.xml`, `drawable/launch_transparent.xml`)**: Sets `AppTheme.NoActionBarLaunch` (`Theme.SplashScreen`) explicit dark overrides (`windowSplashScreenBackground = #0d0d0f`, `windowSplashScreenAnimatedIcon = @drawable/launch_transparent`, `android:windowSplashScreenAnimationDuration = 0`, `postSplashScreenTheme = @style/AppTheme.NoActionBar`, `isLightTheme = false`, `android:windowLightNavigationBar = false`, `android:background = @null`). This prevents Android 12+ from rendering a grey OS starting window + static `@mipmap/ic_launcher` squircle before WebView paints `#launchSplash`.
4. **`enableHighRefreshRate()` (`L49–L91`)**: Called on `onCreate()`, `onAttachedToWindow()`, and `onResume()`. Selects the peak `Display.Mode` matching native physical resolution (`preferredDisplayModeId`) and sets Android 15+ (`API 35+`) `View.REQUESTED_FRAME_RATE_CATEGORY_HIGH` on `DecorView` and `WebView` (`android:hardwareAccelerated="true"`).
5. **`setupNativeImeBridge()` & `hideSoftKeyboardNative()` (`L157–L196`)**: Exposes `LoggerNativeBridge.hideKeyboard()` on WebView so closing modals dismisses Android IME immediately on the UI thread via both `InputMethodManager` and `WindowInsetsControllerCompat.hide(WindowInsetsCompat.Type.ime())`.

---

## 4. Keystores, Firebase & GitHub Secrets

> [!CAUTION]
> **Never commit `*.jks`, `*.p12`, `*.keystore`, `android/keystore.properties`, `fdroid/config.yml`, or `dist/*.apk`.**

| Asset / Secret | Purpose | Location / Storage |
|---|---|---|
| **APK Release Keystore** | Signs public APKs (`CN=Logger, O=ATOMYN, C=IN`) | `android/logger-release.jks` + `android/keystore.properties` (local gitignored) |
| **Firebase Android Config** | Bakes `default_web_client_id` & OAuth SHA-1s (`46:78:69...` release, `44:50:D7...` debug) | `android/app/google-services.json` |
| **F-Droid Repo Keystore** | Signs `/fdroid/repo` `index-v1.jar` / `index-v2.json` | `fdroid/repo-keystore.p12` (local gitignored) + GitHub Secrets (`FDROID_KEYSTORE_B64`, `FDROID_KEYSTORE_PASS`, `FDROID_KEY_PASS`, `FDROID_KEY_ALIAS`) |
| **F-Droid SHA-256 Fingerprint** | Verifies custom repo authenticity | `A645081C216FB21B849AD6F3FFE66E638C536DFD74842C9B81B046E211796916` |

---

## 5. GitHub Actions Workflows & Store Metadata

- **`.github/workflows/pages-and-fdroid.yml`**: Triggered on `push` to `main` or `workflow_dispatch`. Stages `index.html`, `manifest.json`, `sw.js`, icons, and `logo.png` into `_site/`, downloads latest GitHub Release APK, runs `fdroid update --create-metadata --pretty`, writes `_site/fdroid/index.html`, and deploys via `actions/deploy-pages@v4`. *(Tip: if `deploy-pages` ever fails with a transient artifact error, rerun the workflow via `gh run rerun <id>`.)*
- **`.github/workflows/prune-releases.yml`**: Runs on `release: [published]`, deletes older releases (keeping only latest 1), and dispatches `pages-and-fdroid.yml`.
- **`fastlane/metadata/android/en-US/`** & **`LICENSE` (MIT)**: Powers custom F-Droid listings and Obtainium release notes (`changelogs/<versionCode>.txt`).
