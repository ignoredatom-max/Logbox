# 🤖 AI Development Rules — Mandatory Coding Standards

> **Tag**: `#workflow` `#rules` `#ai`
> **Updated For**: `v2.2.26` (`versionCode 35`)
> **Related Notes**: [[AI-START-HERE]], [[How to Add a Feature]], [[How to Modify a Component]], [[How to Release Changes]]

## Non-Negotiable Directives for AI Coding Assistants
1. **Source Code Is Ground Truth**: Whenever docs conflict with `../index.html`, `../sw.js`, `../android/app/src/main/java/com/atomyn/logger/*.java`, `../worker/src/index.js`, or `../worker/src/search-engine.js`, trust the source code and keep `LOGGER-VAULT/` synchronized.
2. **Preserve Single-File Architecture**: Never split `../index.html` (`28,242` lines) into frameworks or bundler modules unless explicitly instructed by Aditya.
3. **Export Inline-Called Helpers to `window`**: Because `<script type="module">` is module-scoped, every handler invoked from template-literal `onclick`/`onerror` attributes must be assigned on `window.*`.
4. **Protect `position: sticky`, Frosted Glass & GPU Motion**:
   - Keep `body { overflow-x: hidden; overflow-x: clip; }`.
   - Never keep persistent CSS `transform`/`filter`/`perspective` on `.page.on`; page transitions run `activateAppPage()` before `playPageSwitchAnim()` (`195ms`, `fill: 'none'`).
   - Sliding bar indicators (`#navIndicator`, `.seg-indicator`, `#ratingIndicator`, `.stats-filter-indicator`, `.act-range-indicator`) use pure-GPU `scaleX` + `translate3d` inside `animateBoundSpringPill()` inside `overflow: hidden` tracks. Never re-introduce per-frame `width` animations over `backdrop-filter`.
5. **Protect Movie Wall Poster Rendering**:
   - Never add `crossorigin="anonymous"` or `loading="lazy"` onto visible Movie Wall grid tiles; keep `notaint=1` confined to Canvas snapshot loaders (`shareMovieWall()`).
6. **Dismiss Android Keyboard Before `inert` & Hide Dock on IME**:
   - Always run `dismissKeyboardUnified(container)` before hiding or marking modals `inert` so both Chromium focus and native `LoggerNativeBridge.hideKeyboard()` close IME reliably; preserve `__onNativeImeVisibility` / `__onNativeImeHidden`.
7. **Unified Counters, 4:00 AM Rollover & Edit Safety**:
   - Keep Profile & Stats peak/type totals consistent via `countUniquePeakMedia()` and `getUniqueMediaCounts()`.
   - Preserve `toDiaryDate()` / `getDiaryNow()` (`04:00 AM` day rollover) and ensure editing existing entries (`editId != null`) never locks behind Rewatch unless explicitly marked `rewatched` / `started`.
8. **Dual-Platform Releases ("update it" / "push" -> Web + Android)**:
   - Production updates must update **both** Web PWA (`origin/main`) and signed Android APK (`package.json`, `android/app/build.gradle`, `sw.js`, `index.html` `NATIVE_APP_VERSION` & `#checkUpdateSub`, `fastlane/.../<vc>.txt`, `Patchnotes.txt`, `LOGGER-VAULT/` + `npm run apk:publish`), verifying CI + `/fdroid/repo/index-v2.json`.
9. **Preserve Secrets & Identities**:
   - Never commit `worker/.dev.vars`, `android/logger-release.jks`, `android/keystore.properties`, `fdroid/repo-keystore.p12`, `fdroid/config.yml`, or `dist/*.apk`.
   - Never alter `OWNER_UID` (`'kFMRmHi4hzakOaQFx7ccanUsIbl1'`) or Firestore document paths.
10. **Targeted Surgical Edits & Validation**:
    - Use targeted edits (`edit_file`) rather than wholesale rewrites; verify JS syntax via `node --experimental-vm-modules` + `node -c sw.js` and compile Android Java cleanly when touched.
