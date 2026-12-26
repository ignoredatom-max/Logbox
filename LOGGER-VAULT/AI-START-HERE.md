# 🚀 AI Start Here — Instruction Manual for Future Coding Sessions

> **Audience**: AI Coding Assistants (Antigravity, Claude Code, Codex, Cursor, Copilot, Gemini CLI, etc.) entering a fresh session on a new or existing machine.
> **Last Updated**: December 2026 (`v2.2.30` / `versionCode 39`)
> **Tag**: `#guide` `#ai-workflow`

---

## 1. Welcome to Logbox

You are pairing with **Aditya Kachare (Logbox)** on **Logbox** (repo: `Logbox`, Android package ID: `com.atomyn.logger`).

Logbox is a dual-platform **personal media diary**: it ships simultaneously as a **Web PWA** (`https://ignoredatom-max.github.io/Logbox/`) and an offline-bundled **Capacitor 8 Android APK** (GitHub Releases + custom F-Droid repo + Obtainium). Users log, rate (or leave unrated), review, schedule, and organize **movies**, **TV series** (per-season tracking), and **video games** they have watched, played, or queued on their watchlist.

### Core Philosophy
1. **Zero-Framework, Single-File Simplicity**: The entire client frontend lives in `../index.html` (`28,242` lines of handcrafted HTML, CSS, and ES module JavaScript). No React, Vue, Svelte, Tailwind, Vite, or Webpack build step.
2. **Editorial Monochrome Slate Aesthetic**: Permanent classic editorial serif typography (**Playfair Display** display headers + **Source Serif 4** across body/labels/UI controls) on dark slate surfaces (`#191C20` canvas, `#111318` chrome/headers), translucent frosted-glass floating bottom navigation (`rgba(34,36,40,0.5)` with `24px` blur), and color reserved strictly for media type strips (`Films` red, `Series` blue, `Games` green) and ratings (`Skip`/`Decent`/`Excellent`/`Peak`).
3. **Instant Cold Boot & Native-Grade Polish**: Synchronous `localStorage` cache (`lgr_last_uid` + `lgr_cache_<uid>`), Firestore IndexedDB `persistentLocalCache`, Service Worker `sw.js` (`logbox-cache-v2230`), `#launchSplash` (`820ms` min hold) masking 48-poster `warmAppAssetsInBackground()`, GPU-only spring pills (`animateBoundSpringPill()`), poster fade-ins, FLIP poster-to-detail transitions, light rating/like haptics, 5s Undo delete toasts, and tab scroll memory.
4. **ISP DNS Immunity & Fuzzy/Phonetic Worker Search**: All TMDB/IGDB calls route through the Cloudflare Worker (`../worker/src/index.js` + `../worker/src/search-engine.js`, backed by KV `SEARCH_INDEX` & daily cron), with normalized popularity ranking, acronym expansion (`gta`, `rdr2`, `lotr`), and Indian phonetic key matching.
5. **Deep Native Android Capabilities**: Capacitor 8 bridges plus custom Java services for edge-to-edge transparent status bar hero bleed (`--native-safe-top` + collapsing sticky dark `.deep-sticky-hdr`), `90–144Hz` ARR (`enableHighRefreshRate()`), `PixelCopy` background resume veil, single-back IME dismissal (`__onNativeImeVisibility`), resizable `2:3` cycling Poster Widget (`PosterWidget*`), and daytime/3-slot release `AlarmManager` notifications (`LogboxReminder*`).

---

## 2. Repository Layout

```text
Logbox/
├── index.html                  ← ENTIRE FRONTEND (28,242 lines): CSS, HTML, Firebase SDK, App UI, Launch Splash, Capacitor bridges
├── sw.js                       ← Service Worker (116 lines): SW_CACHE = 'logbox-cache-v2230'
├── server.js                   ← Local Node.js dev server (745 lines, port 8080) with /api/* proxy/fallbacks & LAN URLs
├── package.json                ← Capacitor 8 CLI/plugins and APK sync/build/publish scripts (v2.2.30)
├── capacitor.config.json       ← Capacitor config (com.atomyn.logger, backgroundColor #111318, SystemBars disable + DARK)
├── manifest.json               ← PWA manifest (standalone display, theme_color #111318, background_color #191C20)
├── icon-192.png / icon-512.png ← App icons (512 used for Android mipmaps & Fastlane icon)
├── logo.png                    ← Wordmark branding asset
├── AGENTS.md / GEMINI.md       ← Compact root guides & dual-platform release rules
├── Patchnotes.txt              ← Complete chronological user-facing patch notes (v1.0.0 -> v2.2.30)
├── README.md                   ← Public README with install methods (Direct APK, F-Droid, Obtainium, Web PWA)
├── LICENSE                     ← MIT License
├── scripts/
│   ├── sync-www.js             ← Copies index.html, manifest.json, sw.js, icon-192.png, icon-512.png, logo.png -> www/
│   └── release-apk.ps1         ← Release automation: sync -> gradlew assembleRelease -> apksigner -> commit/tag/push -> GH Release -> prune
├── android/                    ← Capacitor 8 Gradle project (MainActivity.java, PosterWidget*, LogboxReminder*, google-services.json, res/)
├── fdroid/                     ← Custom F-Droid repo landing page & metadata (fdroid/metadata/com.atomyn.logger.yml)
├── fastlane/metadata/android/  ← Store listing & release changelogs (en-US/changelogs/2..39.txt)
├── .github/workflows/
│   ├── pages-and-fdroid.yml    ← Builds & deploys Web PWA (_site/) + signed F-Droid repo (/fdroid/repo) to GitHub Pages
│   └── prune-releases.yml      ← Keeps latest 1 GitHub Release and dispatches Pages/F-Droid refresh
├── worker/                     ← Cloudflare Worker proxy (index.js 926 lines, search-engine.js 1,351 lines, wrangler.jsonc)
└── LOGGER-VAULT/               ← THIS OBSIDIAN VAULT (architecture, ADRs, component specs, handoffs)
```

---

## 3. Orientation Trail (Read Before Coding)

1. **Orientation**:
   - Read `[[CURRENT-STATE]]` and `[[CURRENT-TASK]]` first for the exact `v2.2.27` baseline and recent design choices.
   - Read `[[LOGGER-CONTEXT]]` for architecture, constraints, and runtime invariants.
   - Read `[[PROJECT-MAP]]` for exact line-number anchors in `../index.html`, `../sw.js`, `MainActivity.java`, and `../worker/src/`.
2. **Target Subsystem**:
   - Mobile / Widget / Notifications / Keystores: `[[Android APK and F-Droid]]`, `[[How to Release Changes]]`
   - Feature & UI notes: `02 - Features/`, `03 - Frontend/`, `04 - Backend and Integrations/` *(Note: inspect actual source in `index.html` / `MainActivity.java` / `worker/` whenever checking details beyond the latest changelog.)*

---

## 4. Non-Negotiable Architecture Rules & Technical Invariants

> [!IMPORTANT]
> **Source Code Is Ground Truth**: Always verify exact code in `../index.html`, `../sw.js`, `../android/app/src/main/java/com/atomyn/logger/*.java`, and `../worker/src/*.js`.

1. **Single-File Frontend (`index.html`)**: Keep all CSS, markup, and client JS inside `../index.html` unless Aditya explicitly requests otherwise.
2. **Inline HTML Handler Exports (`window.*`)**: Any function called from HTML attribute strings (`onclick`, `onerror`) inside the `<script type="module">` scope **MUST** be assigned on `window.*` (e.g., `window.onPosterError`, `window.onWallPosterError`, `window.closeSheet`).
3. **Sticky Headers, Scroll Memory & GPU Transitions**:
   - `body` uses `overflow-x: hidden; overflow-x: clip;`; never leave persistent CSS `transform`/`filter`/`perspective` on `.page.on` or scroll ancestors (except momentary `playPageSwitchAnim()` with `fill: 'none'`).
   - Do not re-add per-frame `width` layout animations to sliding pills; `animateBoundSpringPill()` runs purely on GPU `scaleX` + `translate3d` inside `overflow: hidden` tracks.
   - `.month-header` tucks `1px` beneath `#logStickyHeader` (`syncStickyTopNow()` + `ResizeObserver`), while `#page-log` / tabs maintain `_tabScrollY` across switches and active-tab scroll-to-top.
4. **Movie Wall Poster Loading Contract**:
   - Never add `loading="lazy"` or `crossorigin="anonymous"` to visible Movie Wall grid tiles (`renderMovieWall()`); keep 3-stage `onWallPosterError()` fallback and `notaint=1` confined to Canvas exports (`shareMovieWall()`).
5. **Android Edge-to-Edge Status Bar & Keyboard/IME Hygiene**:
   - Wide cover art bleeds behind the transparent status bar (`--native-safe-top`) while collapsing single-line `.deep-sticky-hdr` (`#0d0f13`) protects scrolled text.
   - Always call `dismissKeyboardUnified(container)` **before** applying `inert` on modals/search overlays, and preserve `__onNativeImeVisibility` / `__onNativeImeHidden` for soft keyboard bottom-nav hiding and single-back dismissal.
6. **`API_BASE` Dual-Environment Routing**: Preserve `!IS_NATIVE_APP && (...)` so Capacitor WebView (`https://localhost`) always routes requests to `https://logger-proxy.ignoredatom.workers.dev`.
7. **Counters, Ratings, Rewatches & 4:00 AM Rollover**:
   - Use `getUniqueMediaCounts()`, `countUniquePeakMedia()`, and `shouldDisplayInLog()` so `#ct`, Stats, Activity, and Public Profiles never double-count.
   - Never let Edit Entry lock existing reviews behind Rewatch (`editId != null`); unrated logging (`mRating = -1`) is valid, and `"unrated, rate now"` excludes rewatches/replays.
   - Logical diary day cutoff is `04:00 AM` (`toDiaryDate()`, `getDiaryNow()`, noon `dateToMidnightTs()`).
8. **Permanent Data & Signing Guardrails**:
   - Never modify `OWNER_UID` (`'kFMRmHi4hzakOaQFx7ccanUsIbl1'`) or Firestore collection paths (`users/{uid}/entries`, `users/{uid}/meta/*`).
   - Never commit `worker/.dev.vars`, `android/logger-release.jks`, `android/keystore.properties`, `fdroid/repo-keystore.p12`, `fdroid/config.yml`, or `dist/*.apk`.
9. **Windows PowerShell & Dual-Platform Release Rule**:
   - Invoke `& 'C:\Program Files\nodejs\npm.cmd'` / `npx.cmd` and use `; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }` (PowerShell 5.1 has no `&&`).
   - Production updates MUST ship to **both** Web PWA (`origin/main`) and signed Android APK (`npm run apk:publish`), bumping all version references + `Patchnotes.txt` + `LOGGER-VAULT/` + `fastlane/.../<vc>.txt`.

---

## 5. Ten-Step Procedure for a Fresh AI Session

```mermaid
flowchart TD
    A["1. Read AGENTS.md, AI-START-HERE, CURRENT-STATE & CURRENT-TASK"] --> B["2. Check LOGGER-CONTEXT & PROJECT-MAP"]
    B --> C["3. Inspect Exact Source Lines (index.html / worker / Java)"]
    C --> D["4. Verify Sticky, GPU Spring, IME, CORS & Counter Invariants"]
    D --> E["5. Apply Surgical Edits"]
    E --> F["6. Validate JS Syntax (node --experimental-vm-modules + node -c sw.js)"]
    F --> G["7. Compile Java If android/ Changed (gradlew assembleRelease / compileReleaseJavaWithJavac)"]
    G --> H["8. Mobile Browser QA at localhost:8080/?guest=1&test=1 (390x844)"]
    H --> I["9. Update LOGGER-VAULT Notes + Patchnotes.txt"]
    I --> J["10. Ship Web PWA + Signed APK (npm run apk:publish) & Verify Live CI"]
```

1. **Orient**: Read `CURRENT-STATE`, `CURRENT-TASK`, `LOGGER-CONTEXT`, and `PROJECT-MAP`.
2. **Locate & Read Source**: Use `PROJECT-MAP` line anchors or targeted search, reading exact functions in `index.html`, `worker/src/*.js`, or `MainActivity.java`.
3. **Preserve Invariants**: Check `window.*` exports, GPU spring transforms, `position: sticky`, transparent cutout bleed, IME dismissal order, and deduplicated counters.
4. **Edit Surgically**: Modify only targeted blocks; never rewrite `index.html` wholesale.
5. **Validate Syntax**: Run Node `vm.SourceTextModule` / `vm.Script` (`node --experimental-vm-modules`) across all inline `<script>` blocks in `index.html` and `node -c sw.js`.
6. **Verify Android Build (if Java/res/Gradle touched)**: Run `.\gradlew.bat compileReleaseJavaWithJavac` inside `android/`.
7. **Browser & Visual QA**: Run `node server.js` and inspect `http://localhost:8080/?guest=1&test=1` (or `?guest=1` for `#launchSplash` tests and `?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` for public profiles) at `390×844` mobile viewport with zero console/page errors.
8. **Update Docs**: Update `LOGGER-VAULT/CURRENT-TASK.md`, `CURRENT-STATE.md`, `CHANGELOG.md`, `Patchnotes.txt`, and `fastlane/metadata/android/en-US/changelogs/<vc>.txt`.
9. **Dual-Platform Release**: Run `& 'C:\Program Files\nodejs\npm.cmd' run apk:publish`, watch `pages-and-fdroid.yml` & `prune-releases.yml`, and verify live GitHub Releases + Web PWA (`sw.js`) + `/fdroid/repo/index-v2.json`.
10. **Strict Reporting**: Cite only verified paths, symbol names, edits, and command outputs actually observed.
