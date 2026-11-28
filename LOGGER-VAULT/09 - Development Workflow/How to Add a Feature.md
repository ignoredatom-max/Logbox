# 🔨 How to Add a Feature to Logger

> **Tag**: `#workflow` `#guide` `#features`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[AI Development Rules]], [[How to Test Changes]], [[How to Release Changes]]

1. **Architecture Check**:
   - Determine whether changes live in `../index.html` (UI/CSS/JS), `../sw.js` (offline caching), `../worker/src/index.js` (edge API), `../server.js` (local mocks/proxy), or `../android/.../MainActivity.java` (native Capacitor Android layer).
2. **Design & Physics Consistency**:
   - Reuse `:root` tokens (`--bg`..`--mint`), crisp single-weight SVGs (no UI emojis), `animateBoundSpringPill()` for sliding pills, and `switchAppPage()` (`fill: 'none'`) for page switches.
3. **Draft Safely Inside Single-File SPA**:
   - Add CSS styles cleanly within the semantic CSS block inside `<style>`.
   - Place HTML pages before overlays or overlays before `<script type="module">`.
   - Export any template-string `onclick=""`/`onerror=""` handlers onto `window.*`.
   - Wire overlay dismissal cleanly into both `dismissKeyboardUnified()` (if inputs exist) AND `initNativeBackHandler()` (`index.html:7597`) so Android hardware Back closes your new overlay naturally!
4. **Verify**:
   - Validate all `4` inline scripts + `sw.js`, compile `android/` Java if touched, test in Chromium across `?guest=1`, `?guest=1&test=1`, and `?u=<uid>`.
5. **Document & Release Dual-Platform**:
   - Update affected `LOGGER-VAULT/` notes + [[Feature Inventory]] / [[PROJECT-MAP]] / [[CHANGELOG]] / [[CURRENT-STATE]].
   - Bump versions and run `C:\Program Files\nodejs\npm.cmd run apk:publish` so both Web PWA and Android APK + F-Droid repo receive the feature cleanly.
