# 📱 Android APK, Capacitor 8 & F-Droid Architecture

> **Tag**: `#android` `#capacitor` `#fdroid` `#release` `#architecture`
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[LOGGER-CONTEXT]], [[Deployment Workflows]], [[How to Release Changes]], [[ADR-008 Capacitor Android Wrapper and Distribution]]

Logger packages its single-file frontend (`../index.html`) directly into a native Android APK (**`com.atomyn.logger`**) using **Capacitor 8**, without splitting `index.html` or adding frontend bundlers.

---

## 1. Distribution & Update Pipeline

```mermaid
flowchart LR
    Src["index.html + android/"] -->|"scripts/release-apk.ps1"| Apk["Signed Logger-vX.Y.Z.apk"]
    Apk -->|"gh release create (latest 1)"| GH["GitHub Releases"]
    GH -->|"Obtainium App"| Phone1["Auto-Update via Obtainium"]
    GH -->|"In-App Updater (index.html)"| Phone2["Settings / Launch Prompt"]
    GH -->|"pages-and-fdroid.yml + fdroidserver"| FD["GitHub Pages /fdroid/repo"]
    FD -->|"F-Droid / Droid-ify / Neo Store"| Phone3["Auto-Update via Custom F-Droid"]
    Main["main branch push"] -->|"pages-and-fdroid.yml"| PWA["GitHub Pages Web PWA (/)"]
```

---

## 2. Capacitor Plugins & WebView Bridges (`../index.html`)

Because Logger runs without a bundler, Capacitor plugins are accessed at runtime via `window.Capacitor?.Plugins` gated by `IS_NATIVE_APP`.

| Feature | Web Behavior | Native Android Behavior (`IS_NATIVE_APP`) | Helper in `index.html` |
|---|---|---|---|
| **API Routing** | `''` on localhost/LAN; Worker on GitHub Pages | Always forces `https://logger-proxy.ignoredatom.workers.dev` | `API_BASE` (`!IS_NATIVE_APP && ...`) |
| **Google Sign-In / Out** | `signInWithPopup` / `signOut` | `@capacitor-firebase/authentication` (`signInWithGoogle`, fallback `{ useCredentialManager: false }`) -> `signInWithCredential` | `performGoogleSignIn()`, `signOutUnified()` |
| **Share Card / Movie Wall / Backup** | Canvas download URL / `navigator.share` | Writes `Documents/Logger/` + `Cache/`, shares via native sheet (`@capacitor/filesystem` + `@capacitor/share`) | `nativeSaveOrShareFile()` |
| **Profile Link Share** | Uses `window.location.origin` | Always builds `https://ignoredatom-max.github.io/Project-FlickShelft/?u=<uid>` via `@capacitor/clipboard` / `@capacitor/share` | `copyTextUnified()`, `profileShareBtn` |
| **Back Button** | Browser history / Escape key | `@capacitor/app` `backButton` closes open overlays/modals top-down -> returns to Diary -> exits | `initNativeBackHandler()` |
| **App Updates** | N/A | Checks GitHub `releases/latest` every 6h or via `#checkUpdateBtn` in Settings | `checkNativeAppUpdate()`, `NATIVE_APP_VERSION` |

---

## 3. Native Android Layer (`../android/`)

### `MainActivity.java` Responsibilities
1. **`ensureFirebaseInitialized()`**: Runs **before** `super.onCreate()` and initializes default `FirebaseApp` programmatically if `FirebaseApp.getApps(this).isEmpty()`, preventing crashes if `google-services.json` is missing.
2. **`configureSystemWindow()`**: Uses `WindowCompat.setDecorFitsSystemWindows(window, false)`, dark `#0d0d0f` bars + `styles.xml` dark attributes, `SOFT_INPUT_ADJUST_RESIZE`, and `ViewCompat.setOnApplyWindowInsetsListener` on `android.R.id.content` consuming `systemBars() | displayCutout()` and `ime()`. Combined with `capacitor.config.json` `SystemBars: { insetsHandling: "disable", style: "DARK" }`, this fixes Android 15/16 status bar overlap and white-icon contrast uniformly across Android 7–16.
3. **`enableHighRefreshRate()`**: Runs on `onCreate()`, `onAttachedToWindow()`, and `onResume()`. Selects the highest `Display.Mode` refresh rate matching native resolution (`preferredDisplayModeId`) and signals Android 15+ (`API 35+`) `View.REQUESTED_FRAME_RATE_CATEGORY_HIGH` on the `WebView` and `DecorView`, backed by `android:hardwareAccelerated="true"`.

---

## 4. Keystores, Firebase & GitHub Secrets

> [!CAUTION]
> **Never commit `*.jks`, `*.p12`, `*.keystore`, `android/keystore.properties`, `fdroid/config.yml`, or `dist/*.apk` to Git.**

| Asset / Secret | Purpose | Location / Storage |
|---|---|---|
| **APK Release Keystore** | Signs public APKs (`CN=Logger, O=ATOMYN, C=IN`) | `android/logger-release.jks` + `android/keystore.properties` (local gitignored; back up safely!) |
| **Firebase Android Config** | Bakes `default_web_client_id` & OAuth SHA-1s (`46:78...` release, `44:50...` debug) | `android/app/google-services.json` (committed, non-secret client IDs) |
| **F-Droid Repo Keystore** | Persistently signs `/fdroid/repo` `index-v1.jar` / `index-v2.json` | `fdroid/repo-keystore.p12` (local gitignored) + GitHub Secrets (`FDROID_KEYSTORE_B64`, `FDROID_KEYSTORE_PASS`, `FDROID_KEY_PASS`, `FDROID_KEY_ALIAS`) |
| **F-Droid SHA-256 Fingerprint** | Verifies repo authenticity in F-Droid clients | `A645081C216FB21B849AD6F3FFE66E638C536DFD74842C9B81B046E211796916` |

---

## 5. GitHub Actions Workflows & Store Metadata

- **`.github/workflows/pages-and-fdroid.yml`**: Triggered on `push` to `main` or `workflow_dispatch`. Stages Web PWA assets (`_site/`), downloads the latest GitHub Release APK, runs `fdroidserver` (`fdroid update --create-metadata --pretty`) using `fastlane/metadata/android/` and `fdroid/metadata/com.atomyn.logger.yml`, builds `_site/fdroid/index.html`, and deploys `_site/` to GitHub Pages (`build_type: workflow`).
- **`.github/workflows/prune-releases.yml`**: Triggered on `release: [published]`. Deletes superseded GitHub Releases (keeping only the newest 1 release) and dispatches `pages-and-fdroid.yml` on `main`.
- **`fastlane/metadata/android/en-US/`** & **`LICENSE` (MIT)**: Standardized metadata (`title.txt`, `short_description.txt`, `full_description.txt`, `images/icon.png`, `changelogs/<versionCode>.txt`) used by both our Custom F-Droid repo and potential IzzyOnDroid submission. *(Note: Official `f-droid.org` main repo cannot accept Logger while it bundles Google Play Services / Firebase SDKs and remote JS CDNs.)*
