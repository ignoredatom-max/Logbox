# 🚀 AI Start Here — Instruction Manual for Future Coding Sessions

> **Audience**: AI Coding Assistants (Antigravity, Claude, Cursor, Copilot, ChatGPT, Gemini, etc.) entering a fresh session on this codebase.
> **Last Updated**: November 2026 (`v2.1.8` / `versionCode 7`)
> **Tag**: `#guide` `#ai-workflow`

---

## 1. Welcome to Logger

You are pairing with **Aditya Kachare (ATOMYN)** on **Logger** (internal repository name: `Project-FlickShelft`, Android application ID: `com.atomyn.logger`).

Logger is a dual-platform **personal media diary**: it ships simultaneously as a **Web PWA** (GitHub Pages) and an offline-bundled **Capacitor 8 Android APK** (GitHub Releases + custom F-Droid repo + Obtainium). Users log, rate, review, and organize **movies**, **TV series**, and **video games** they have watched, played, or queued on their watchlist.

### Core Philosophy
1. **Zero-Framework, Single-File Simplicity**: The entire client frontend lives in `../index.html` (`17,457` lines of handcrafted HTML, CSS, and ES module JavaScript). There is no React, Vue, Svelte, Tailwind, Vite, or Webpack build step.
2. **Instant Cold Boot & Background Asset Warm-Up**: Multi-tier `localStorage` caching (`lgr_last_uid` + `lgr_cache_<uid>`), Firestore IndexedDB `persistentLocalCache`, and `sw.js` (`logger-cache-v218`) hydrate the UI synchronously before network auth finishes, while the `#launchSplash` logo reveal (`820ms` min hold) masks parallel background poster decoding (`warmAppAssetsInBackground()`).
3. **ISP DNS Immunity**: All external media requests (TMDB for movies/TV and IGDB for games) route through the Cloudflare Worker proxy (`../worker/src/index.js`) so mobile carriers with upstream DNS blocks never break search or images.
4. **Native-Feeling Mobile & Desktop Parity**: Bounded underdamped spring sliding pills (`animateBoundSpringPill()`), directional `210ms` WAAPI page transitions (`switchAppPage()`), Android native IME dismissal (`LoggerNativeBridge.hideKeyboard()`), Capacitor 8 Google Sign-In/Filesystem/Share/Clipboard/Back bridges, `90–144Hz` high refresh rate display selection, and exact Android `WindowInsets` safe-area padding.

---

## 2. Repository Layout

```text
Project-FlickShelft/
├── index.html                  ← ENTIRE FRONTEND (17,457 lines): CSS, HTML, Firebase SDK, App UI, Launch Splash, Capacitor bridges
├── sw.js                       ← Service Worker (99 lines): Cache-First for Firebase/html2canvas CDNs, Network-First HTML shell
├── server.js                   ← Local Node.js dev server (port 8080) with mock/proxy routes & LAN IP preview
├── package.json                ← Capacitor 8 CLI/plugins and APK sync/build/publish scripts (v2.1.8)
├── capacitor.config.json       ← Capacitor config (com.atomyn.logger, SystemBars insetsHandling: disable + DARK)
├── manifest.json               ← PWA manifest (standalone display, theme color #0d0d0f, icons)
├── icon-192.png                ← PWA/favicon app icon (192x192)
├── icon-512.png                ← Master app icon (512x512, source for Android mipmaps & Fastlane)
├── logo.png                    ← Wordmark branding asset (header, share card, launch splash)
├── AGENTS.md                   ← Compact machine quick-reference & dual-platform release checklist
├── README.md                   ← Public README with install methods (APK, F-Droid, Obtainium, PWA)
├── LICENSE                     ← MIT License
├── scripts/
│   ├── sync-www.js             ← Copies index.html, manifest.json, sw.js, icon-192.png, icon-512.png, logo.png -> www/
│   └── release-apk.ps1         ← Automated release pipeline: sync -> gradlew assembleRelease -> apksigner -> commit/tag/push -> GH Release -> prune
├── android/                    ← Capacitor 8 Gradle project (MainActivity.java, variables.gradle, google-services.json, res/)
├── fdroid/                     ← Custom F-Droid repo landing page & metadata (fdroid/metadata/com.atomyn.logger.yml)
├── fastlane/metadata/android/  ← Store descriptions, icon, and release changelogs (en-US/changelogs/<versionCode>.txt)
├── .github/workflows/
│   ├── pages-and-fdroid.yml    ← Builds & deploys Web PWA (/) + signed F-Droid repo (/fdroid/repo) to GitHub Pages
│   └── prune-releases.yml      ← Keeps only newest 1 GitHub Release and dispatches Pages/F-Droid rebuild
├── worker/                     ← Cloudflare Worker serverless API proxy (TMDB, IGDB, /api/image)
└── LOGGER-VAULT/               ← THIS OBSIDIAN VAULT (Complete living architecture & feature documentation)
```

---

## 3. Orientation Trail (Read Before Coding)

Do not read all ~65 notes blindly; follow this targeted sequence:

1. **Orientation**:
   - Read `[[LOGGER-CONTEXT]]` for architecture, constraints, and runtime invariants.
   - Read `[[PROJECT-MAP]]` for exact line-number anchors in `../index.html`, `../sw.js`, `../android/app/src/main/java/com/atomyn/logger/MainActivity.java`, and `../worker/src/index.js`.
2. **Current State**:
   - Read `[[CURRENT-STATE]]` to see verified features, recent fixes through `v2.1.8`, and intentional API omissions (such as why TMDB cannot reliably power a "Nude Scenes / Family Friendly" pill).
   - Read `[[CURRENT-TASK]]` for the current release baseline and any pending work.
3. **Target Subsystem**:
   - Features in `02 - Features/`, UI components in `03 - Frontend/`, integrations in `04 - Backend and Integrations/`, release/APK internals in `06 - Infrastructure and Deployment/`.

---

## 4. Non-Negotiable Architecture Rules & Technical Invariants

> [!IMPORTANT]
> **Source Code Is Ground Truth**: If any documentation contradicts `index.html`, `sw.js`, `MainActivity.java`, or `worker/src/index.js`, trust the source code and update the vault note.

1. **Single-File Frontend (`index.html`)**:
   - Keep all UI CSS, markup, and client JS inside `index.html`. Never introduce frameworks or bundlers unless explicitly commanded by Aditya.
2. **Inline HTML Handler Exports (`window.*`)**:
   - Because the main `<script type="module">` executes in module scope, ANY function invoked from inline HTML attributes (`onclick=""`, `onerror=""`), such as `window.onPosterError`, `window.onWallPosterError`, `window.closeSheet`, `window.setCalViewMode`, or `window.openModal`, **MUST** be attached to `window.*`. Missing exports cause runtime `ReferenceError`s inside modals and image fallbacks.
3. **Sticky Headers Must Never Break (`position: sticky`)**:
   - `body` uses `overflow-x: hidden; overflow-x: clip;` (`index.html:93`). Never drop `overflow-x: clip` back to `overflow-x: hidden` alone, and never leave persistent CSS `transform`, `perspective`, or `filter` on `.page.on` or sticky ancestors.
   - `.month-header` sits at `top: calc(var(--sticky-top, 96px) - 1px)` tucked behind `#logStickyHeader` (`z-index: 860`) and measured synchronously via `syncStickyTopNow()` + `ResizeObserver` so zero sub-pixel hairline gap ever appears during scroll.
   - Page transitions in `switchAppPage()` use Web Animations API with `fill: 'none'` so no transform persists after the `210ms` slide finishes.
4. **Bounded Sliding Pill Physics (`animateBoundSpringPill()`)**:
   - Sliding indicators (`#navIndicator`, `.seg-indicator`, `#ratingIndicator`) run on an underdamped `requestAnimationFrame` spring (`stiffness = 240`, `damping = 16.2`, sub-stepped `dt <= 0.008`, `done` threshold `< 0.08px` & `< 0.4px/s`) with `tanh()` edge compression inside `overflow: hidden` tracks. Never re-enable unconstrained CSS `cubic-bezier(0.34, 1.56, 0.64, 1)` on `.nav-indicator`, `.seg-indicator`, or `#ratingIndicator`.
5. **Movie Wall Poster Loading Contract (DO NOT RE-ADD `loading="lazy"` OR `crossorigin="anonymous"`)**:
   - Movie Wall DOM `<img>` tiles (`renderMovieWall()`) intentionally OMIT both `loading="lazy"` and `crossorigin="anonymous"`. Sharing non-CORS cached URLs with CORS `<img>` tags poisons HTTP cache reads, while `loading="lazy"` inside fixed/clipped grids can leave scaled posters blank.
   - Keep `_renderedWallSig` layout-only reuse, keep the 3-stage `onWallPosterError()` fallback (optimized -> raw URL -> Worker `/api/image?path=...&size=w200` -> `.wall-item-ph` SVG placeholder), and keep `notaint=1` inside `shareMovieWall()` when painting Canvas snapshots.
6. **Android Keyboard & `inert` Focus Hygiene**:
   - Always call `dismissKeyboardUnified(container)` **before** setting `inert` or removing `.show` on `#overlay` (`closeModal()`), `#diarySearchOverlay` (`closeDiarySearch()`), or other overlays, and cancel pending `_searchFocusTimer` timers so async auto-focus cannot reopen the keyboard after dismissal.
   - On Android APK, `dismissKeyboardUnified()` invokes `window.LoggerNativeBridge.hideKeyboard()`, which calls `InputMethodManager.hideSoftInputFromWindow()` + `WindowInsetsControllerCompat.hide(ime())` in `MainActivity.java`.
7. **`API_BASE` Dual-Environment Routing**:
   - Inside Capacitor WebView (`IS_NATIVE_APP === true`), the origin is `https://localhost`. `API_BASE` explicitly checks `!IS_NATIVE_APP && (...)` before defaulting to `''`, guaranteeing native builds route media/image calls to `https://logger-proxy.ignoredatom.workers.dev` rather than broken local `/api/` routes.
8. **Launch Splash & Background Asset Warm-Up**:
   - `#launchSplash` (`MIN_MS = 820`, `MAX_MS = 1600`, `0.28s` fade-out, `pointer-events: none`) stays visible just long enough for `__notifyLoggerBootReady()` + `warmAppAssetsInBackground()` (`48`-poster parallel pre-decode batch across Diary, Watchlist, Top Picks, Profile avatar).
   - It automatically skips on `?u=<uid>` (`is-public-profile`), `?test=1`, and `prefers-reduced-motion: reduce`.
9. **Permanent Data & Signing Guardrails**:
   - Never modify `OWNER_UID` (`'kFMRmHi4hzakOaQFx7ccanUsIbl1'`) or Firestore paths (`users/{uid}/entries`, `users/{uid}/meta/*`).
   - Never commit `worker/.dev.vars`, `android/logger-release.jks`, `android/keystore.properties`, `fdroid/repo-keystore.p12`, `fdroid/config.yml`, or `dist/*.apk`.
10. **Windows PowerShell & Dual-Platform Release Rule**:
    - PowerShell blocks `npm.ps1` execution policy: invoke `& 'C:\Program Files\nodejs\npm.cmd'` and `& 'C:\Program Files\nodejs\npx.cmd'`. Windows PowerShell 5.1 does not support `&&` — use `; if ($LASTEXITCODE -eq 0) { ... }`.
    - Whenever the user says **"update it"** / **"publish the update"**, ALWAYS ship **both** the Web PWA (`origin/main`) and a newly version-bumped signed Android APK (`npm run apk:publish` + verified CI `/fdroid/repo/index-v2.json`). See `[[How to Release Changes]]`.

---

## 5. Ten-Step Procedure for a Fresh AI Session

```mermaid
flowchart TD
    A["1. Read AI-START-HERE, LOGGER-CONTEXT & CURRENT-TASK"] --> B["2. Check PROJECT-MAP & CURRENT-STATE"]
    B --> C["3. Read Feature/Component Note in 02/ or 03/"]
    C --> D["4. Read Exact Source Lines in index.html / worker / MainActivity"]
    D --> E["5. Check CSS Sticky, Spring, CORS & IME Invariants"]
    E --> F["6. Apply Targeted Edits"]
    F --> G["7. Run Node vm.Script Validation on ALL Inline Scripts + sw.js"]
    G --> H["8. Inspect Live Browser at localhost:8080/?guest=1 (+ ?test=1 if skipping splash)"]
    H --> I["9. Update LOGGER-VAULT Notes Thoroughly"]
    I --> J["10. Ship Both Web PWA & Android APK when releasing"]
```

1. **Orient**: Read `CURRENT-STATE`, `CURRENT-TASK`, and `PROJECT-MAP` before touching code.
2. **Read target code**: Locate line numbers in `PROJECT-MAP`, read 50–100 lines around every edit target.
3. **Check invariants**: Verify `window.*` exports, `overflow-x: clip`, `animateBoundSpringPill()`, `dismissKeyboardUnified()`, `API_BASE`, and `sw.js` `SW_CACHE` bump if cached assets change.
4. **Edit surgically**: Never rewrite `index.html` whole; make exact targeted edits.
5. **Validate syntax across ALL inline `<script>` tags + `sw.js`** using PowerShell + Node `vm.Script` (stripping ES `import ... from '...';` lines inside `<script type="module">`).
6. **Verify Gradle if touching `android/`**: Run `.\gradlew.bat compileReleaseJavaWithJavac` inside `android/`.
7. **Visually verify in Chromium** against `http://localhost:8080/?guest=1` (and `?test=1` to skip splash timers cleanly, or without `?test=1` when verifying `#launchSplash`) plus `?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` for public profiles, verifying zero console errors and mobile `390×844` responsiveness.
8. **Update `LOGGER-VAULT/`**: Document every new symbol, state flag, UI flow, CSS behavior, bug root cause, or constraint in rich detail (do not leave skeletal stubs).
9. **Release dual-platform**: Bump all 5 version locations, create `fastlane/metadata/android/en-US/changelogs/<vc>.txt`, run `npm run apk:publish`, watch `pages-and-fdroid.yml`, and verify live GitHub Releases + Pages `/index.html` + `/sw.js` + `/fdroid/repo/index-v2.json`.
10. **Report strictly observed facts**: Cite only verified paths, line ranges, build outputs, and live checks actually observed.
