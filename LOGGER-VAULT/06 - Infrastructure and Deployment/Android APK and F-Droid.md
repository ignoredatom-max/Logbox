# 📱 Android APK, Capacitor 8 & F-Droid Architecture

> **Tag**: `#android` `#capacitor` `#fdroid` `#release` `#architecture`
> **Updated For**: `v2.2.26` (`versionCode 35`, December 2026)
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[LOGGER-CONTEXT]], [[PROJECT-MAP]], [[Deployment Workflows]], [[How to Release Changes]]

Logbox packages its single-file frontend (`../index.html`) and `../sw.js` directly into an offline-bundled signed Android APK (**`com.atomyn.logger`**) using **Capacitor 8**, JDK 21, Android SDK 36 (`build-tools;36.0.0`), and Gradle `8.14.3` — with zero frontend bundlers.

---

## 1. Distribution & Update Pipeline

```mermaid
flowchart LR
    Src["index.html + sw.js + android/"] -->|"scripts/release-apk.ps1"| Apk["Signed Logbox-vX.Y.Z.apk"]
    Apk -->|"gh release create --latest"| GH["GitHub Releases (latest 1)"]
    GH -->|"Obtainium App"| Phone1["Auto-Update via Obtainium"]
    GH -->|"checkNativeAppUpdate()"| Phone2["Settings & Launch Update Prompt"]
    GH -->|"pages-and-fdroid.yml + fdroidserver"| FD["GitHub Pages /fdroid/repo"]
    FD -->|"F-Droid / Droid-ify / Neo Store"| Phone3["Auto-Update via Custom F-Droid"]
    Main["main branch push"] -->|"pages-and-fdroid.yml"| PWA["GitHub Pages Web PWA (/)"]
```

---

## 2. Capacitor Plugins & WebView Native Bridges (`../index.html`)

Gated by `IS_NATIVE_APP` and wired via `window.Capacitor?.Plugins` plus `window.LoggerNativeBridge` (`MainActivity.java`):

| Feature | Native Android Behavior (`IS_NATIVE_APP`) | Implementation |
|---|---|---|
| **API Routing** | Forces `https://logger-proxy.ignoredatom.workers.dev` (skips `localhost` local-dev shortcut) | `API_BASE` (`!IS_NATIVE_APP && ...`) |
| **Google Sign-In / Out** | `@capacitor-firebase/authentication` (`signInWithGoogle`, fallback `{ useCredentialManager: false }`) -> `signInWithCredential` | `performGoogleSignIn()`, `signOutUnified()` |
| **Edge-to-Edge Status Bar & Cutout Bleed** | `TRANSPARENT` cutout-bleeding hero artwork behind white icons (`getStatusBarInsetCssPx()` -> `--native-safe-top`), dynamic overlay bar colors (`setStatusBarColor()`), collapsed sticky headers (`#0d0f13`) | `MainActivity.configureSystemWindow()`, `syncSystemBarColor()` |
| **IME Visibility & Single-Back Dismissal** | Hides frosted bottom `.nav` behind open keyboard (`__onNativeImeVisibility`), supports single-back modal+keyboard dismissal (`__onNativeImeHidden`), blurs before `inert` + calls `hideKeyboard()` | `dismissKeyboardUnified()`, `MainActivity.setupNativeImeBridge()` |
| **Share Card / Movie Wall / Backup** | Writes `Documents/Logbox/` + `Cache/`, opens Android Share Sheet (`@capacitor/filesystem` + `@capacitor/share`) | `nativeSaveOrShareFile()` |
| **Profile Link Share** | Uses `https://ignoredatom-max.github.io/Logbox/?u=<uid>` via `@capacitor/clipboard` / `@capacitor/share` | `copyTextUnified()`, `profileShareBtn` |
| **Native App / Google Deep Links** | Launches installed social/OTT/Moctale apps directly (`openAppOrUrl`, `openExternalUrl`, `openGoogleSearch`) with HTTPS fallback; declared in `AndroidManifest.xml` `<queries>` | `MainActivity.java` `L600–L690` |
| **Hardware Back Navigation** | `@capacitor/app` `backButton` closes open sheets/overlays in z-order -> Diary tab -> exit | `initNativeBackHandler()` |
| **2:3 Poster Widget Sync** | Exports formatted diary poster payloads (`syncNativePosterWidget()` -> `syncPosterWidgetEntries()`), handles widget center-tap launches (`consumePendingWidgetTap()`) | `PosterWidgetProvider/Manager/JobService/ContentProvider` |
| **Release & Plan Notifications** | Syncs upcoming release & planned watch dates (`syncScheduledNotifications()`, `showImmediateNotification()`, `dismissReminderItem()`, `getDismissedReminderKeys()`, `requestNotificationPermission()`) | `LogboxReminderManager`, `LogboxReminderReceiver` |
| **App Update Checker** | Compares `NATIVE_APP_VERSION` against GitHub `releases/latest` every `6h` or via `#checkUpdateBtn` | `checkNativeAppUpdate()` |

---

## 3. Native Android Classes (`../android/app/src/main/java/com/atomyn/logger/`)

1. **`MainActivity.java` (`767` lines)**:
   - `ensureFirebaseInitialized()`: Initializes default `FirebaseApp` programmatically before `super.onCreate()` if needed.
   - `configureSystemWindow()`: Handles edge-to-edge cutout insets, dual `#111318`/`#191C20` background painting, dynamic `setStatusBarColor(hex)`, and soft IME observer hooks (`__onNativeImeVisibility` / `__onNativeImeHidden`).
   - `captureResumeSnapshot()` / `showResumeSnapshotOverlay()`: `API 26+` `PixelCopy` + `WebView.postVisualStateCallback` veil preventing blank/black flashes after multi-minute background pauses.
   - `enableHighRefreshRate()`: Selects highest native-resolution `Display.Mode` (`preferredDisplayModeId`) + Android 15+ `REQUESTED_FRAME_RATE_CATEGORY_HIGH`.
   - `setupNativeImeBridge()`: Exposes `@JavascriptInterface` `LoggerNativeBridge` methods (`L580–L742`).
2. **`PosterWidgetProvider.java` (`70` lines), `PosterWidgetManager.java` (`813` lines), `PosterRotateJobService.java` (`68` lines), `PosterContentProvider.java` (`99` lines)**:
   - Resizable edge-to-edge `2:3` poster widget rotating hourly and on Left/Right tap through a non-repeating shuffled cyclic full deck (`shuffleFreshCycle()`, `reconcileCycleOrder()`) pre-warmed via `PREWARM_EXECUTOR`; Center tap opens the entry's Deep Info Card inside `MainActivity` via `onCreate()`/`onNewIntent()`.
3. **`LogboxReminderManager.java` (`372` lines) & `LogboxReminderReceiver.java` (`29` lines)**:
   - `AlarmManager` notifications locked to `10:00 AM` local time for Planned Watch dates and 3 daily release slots (Morning/Afternoon/Evening), with persistent **Dismiss** actions canceling future alerts per title.

---

## 4. Keystores, Firebase Secrets & Moving Machines

> [!CAUTION]
> **Gitignored Signing & API Secrets — Must Be Copied Manually When Switching Machines!**
> `git clone` does **NOT** include `android/logger-release.jks`, `android/keystore.properties`, `fdroid/repo-keystore.p12`, or `worker/.dev.vars`. Always back them up securely before changing computers, and **never commit them**.

| Asset / Secret | Purpose | Location / Git Status |
|---|---|---|
| **APK Release Keystore** | Signs release APKs (`CN=Logger, O=ATOMYN, C=IN`, SHA-1 `46:78:69:C2:4B:F7:D3:57:E0:0C:C5:3C:6C:D4:16:6B:49:0C:F9:AB`) | `android/logger-release.jks` + `android/keystore.properties` (**gitignored** — copy on machine move) |
| **Firebase Android Config** | Bakes `default_web_client_id` & Release/Debug SHA-1s (`movie-logs`) | `android/app/google-services.json` (**tracked in Git**) |
| **F-Droid Repo Keystore** | Signs `/fdroid/repo` (`SHA-256`: `A645081C216FB21B849AD6F3FFE66E638C536DFD74842C9B81B046E211796916`) | `fdroid/repo-keystore.p12` (**gitignored** locally + mirrored in GitHub Secrets `FDROID_KEYSTORE_B64`, `FDROID_KEYSTORE_PASS`, `FDROID_KEY_PASS`, `FDROID_KEY_ALIAS`) |
| **Worker Local Secrets** | Local dev TMDB & Twitch secrets (`TMDB_API_KEY`, `TWITCH_CLIENT_ID`, `TWITCH_CLIENT_SECRET`) | `worker/.dev.vars` (**gitignored** — copy or recreate from Cloudflare secrets for local `worker` dev) |
| **New Machine Toolchain** | JDK 21 (path in `scripts/release-apk.ps1`), Android SDK `platforms;android-36` + `build-tools;36.0.0`, Node.js, `gh auth login`, `wrangler login` | Machine-local CLI/SDK installs |

---

## 5. GitHub Actions Workflows & Store Metadata

- **`.github/workflows/pages-and-fdroid.yml`**: Runs on `push` to `main` or `workflow_dispatch`; stages Web PWA files (`index.html`, `manifest.json`, `sw.js`, `icon-192.png`, `icon-512.png`, `logo.png`), downloads latest GitHub Release `.apk`, runs `fdroid update --create-metadata --pretty`, injects F-Droid fingerprint into `fdroid/index.html`, and deploys GitHub Pages.
- **`.github/workflows/prune-releases.yml`**: Runs on `release: [published]`, deletes older releases (keeps latest 1), and dispatches `pages-and-fdroid.yml`.
- **`fastlane/metadata/android/en-US/`** & **`LICENSE` (MIT)**: Store metadata and per-`versionCode` changelogs (`changelogs/2..35.txt`).
