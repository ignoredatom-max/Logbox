# 🚢 How to Release Changes

> **Tag**: `#workflow` `#release` `#deployment` `#android`
> **Updated For**: `v2.2.26` (`versionCode 35`)
> **Related Notes**: [[Deployment Workflows]], [[Android APK and F-Droid]], [[CURRENT-STATE]], [[CHANGELOG]]

> [!IMPORTANT]
> **Permanent Dual-Platform Release Rule**: Whenever the user asks for **"the update"** / **"push"** (or asks to ship production app fixes), ALWAYS deploy to **both**:
> 1. **Web PWA** (`origin/main` -> GitHub Pages via `.github/workflows/pages-and-fdroid.yml`)
> 2. **Signed Android APK (`com.atomyn.logger`)** via version bump + `& 'C:\Program Files\nodejs\npm.cmd' run apk:publish` (GitHub Release + Custom F-Droid `/fdroid/repo` + Obtainium).

## 1. Docs-Only or Explicit Web-Only Update
1. Verify JS syntax if `index.html` or `sw.js` changed (`node --experimental-vm-modules` + `node -c sw.js`).
2. Stage and commit **only the intended files** (avoid stray local files such as `LOGGER-VAULT/.obsidian/appearance.json`) and push to `origin/main`.
3. Confirm `.github/workflows/pages-and-fdroid.yml` finishes `success`.

## 2. Cloudflare Worker Update (If `worker/src/*.js` or `wrangler.jsonc` Changed)
```powershell
cd worker
& 'C:\Program Files\nodejs\npm.cmd' run deploy    # runs wrangler deploy
```

## 3. Full Android APK + Web PWA Release (`vX.Y.Z`)
1. **Bump versions & release notes**:
   - `android/app/build.gradle`: `versionCode` +1, `versionName "X.Y.Z"`
   - `package.json`: `"version": "X.Y.Z"`
   - `sw.js`: `SW_CACHE = 'logbox-cache-vXXXX'`
   - `index.html`: `NATIVE_APP_VERSION = 'X.Y.Z'` (`L11812`) and `#checkUpdateSub` (`L11311`)
   - `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`
   - `Patchnotes.txt` (prepend release notes at top)
   - Vault notes: [[CURRENT-TASK]], [[CHANGELOG]], and [[CURRENT-STATE]]
2. **Validate scripts**: Run Node `vm.SourceTextModule`/`vm.Script` check across `index.html` and `node -c sw.js`.
3. **Publish signed APK + tag + GitHub Release + prune superseded releases**:
   ```powershell
   & 'C:\Program Files\nodejs\npm.cmd' run apk:publish
   ```
4. **Verify Live CI & Production Endpoints**:
   - Wait for `Deploy Pages & F-Droid Repo` (`push` & post-release `workflow_dispatch`) and `Prune Old Releases & Refresh F-Droid Repo` to complete with `success`.
   - Verify `https://ignoredatom-max.github.io/Logbox/` HTTP `200`, live `/sw.js` cache key, GitHub Release `vX.Y.Z`, and `https://ignoredatom-max.github.io/Logbox/fdroid/repo/index-v2.json` serving the new `versionCode`.
