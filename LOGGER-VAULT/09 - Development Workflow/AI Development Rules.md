# 🤖 AI Development Rules — Mandatory Coding Standards

> **Tag**: `#workflow` `#rules` `#ai`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[AI-START-HERE]], [[How to Add a Feature]], [[How to Modify a Component]], [[How to Release Changes]]

## Non-Negotiable Directives for AI Coding Assistants
1. **Source Code Is Ground Truth**: Whenever docs conflict with `../index.html`, `../sw.js`, `../android/app/src/main/java/com/atomyn/logger/MainActivity.java`, or `../worker/src/index.js`, trust source code and bring the vault into sync.
2. **Preserve Single-File Architecture**: Never split `index.html` (`17,457` lines) into frameworks or bundler modules unless explicitly instructed by Aditya.
3. **Export Inline-Called Helpers to `window`**: Because `<script type="module">` is module-scoped, every handler invoked from template-literal `onclick`/`onerror` attributes must be assigned on `window.*`.
4. **Protect `position: sticky` & Bounded Motion**:
   - Keep `body { overflow-x: hidden; overflow-x: clip; }`.
   - Never keep persistent CSS `transform`/`filter`/`perspective` on `.page.on`; page switches go through `switchAppPage()` (`fill: 'none'`).
   - Sliding bar indicators use `animateBoundSpringPill()` (`k=240, c=16.2`) inside `overflow: hidden` tracks.
5. **Protect Movie Wall Poster Rendering**:
   - Never add `crossorigin="anonymous"` or `loading="lazy"` back onto visible Movie Wall grid tiles; keep `notaint=1` confined to Canvas snapshot loaders.
6. **Dismiss Android Keyboard Before `inert`**:
   - Always run `dismissKeyboardUnified(container)` before hiding or marking modals `inert` so both Chromium focus and native Android `LoggerNativeBridge.hideKeyboard()` close IME reliably.
7. **Dual-Platform Releases ("update it" -> Web + Android)**:
   - Every production update requested by the user must update **both** Web PWA (`main`) and the Android APK (`versionCode`/`versionName`/`NATIVE_APP_VERSION`/`#checkUpdateSub`/`changelogs/<vc>.txt` + `npm run apk:publish`), verifying CI + `/fdroid/repo/index-v2.json`.
8. **Preserve Secrets & Identities**:
   - Never commit `worker/.dev.vars`, `android/logger-release.jks`, `android/keystore.properties`, `fdroid/repo-keystore.p12`, `fdroid/config.yml`, or `dist/*.apk`.
   - Never alter `OWNER_UID` (`'kFMRmHi4hzakOaQFx7ccanUsIbl1'`) or Firestore document paths.
9. **Targeted Surgical Edits & Updated Vault**:
   - Make surgical line/block replacements via `edit_file` (never rewrite `index.html` wholesale) and always update `LOGGER-VAULT/` with any feature/architecture change.
