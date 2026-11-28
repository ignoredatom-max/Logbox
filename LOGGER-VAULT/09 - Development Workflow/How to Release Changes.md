# 🚢 How to Release Changes

> **Tag**: `#workflow` `#release` `#deployment` `#android`
> **Related Notes**: [[Deployment Workflows]], [[Android APK and F-Droid]], [[CURRENT-STATE]], [[CHANGELOG]]

> [!IMPORTANT]
> **Permanent Dual-Platform Release Rule**: Whenever the user asks for **"the update"** (or asks to ship changes to Logger), ALWAYS deploy to **both**:
> 1. **Web PWA** (`origin/main` -> GitHub Pages via `.github/workflows/pages-and-fdroid.yml`)
> 2. **Signed Android APK (`com.atomyn.logger`)** via version bump + `C:\Program Files\nodejs\npm.cmd run apk:publish` (GitHub Release + Custom F-Droid `/fdroid/repo` + Obtainium).

## 1. Web-Only Frontend Update (Explicit Web-Only Request)
1. Verify JS syntax in `index.html` using Node `vm.Script`.
2. Commit and push to `origin/main`:
   ```powershell
   git add index.html
   git commit -m "feat: your descriptive commit message"
   git push origin main
   ```
   `.github/workflows/pages-and-fdroid.yml` automatically updates GitHub Pages + preserves `/fdroid/repo`.

## 2. Cloudflare Worker Update (If `worker/src/index.js` Changed)
```powershell
cd worker
C:\Program Files\nodejs\npm.cmd run deploy
```

## 3. Full Android APK Release (`vX.Y.Z`)
1. Bump version numbers across:
   - `android/app/build.gradle` (`versionCode` +1, `versionName "X.Y.Z"`)
   - `package.json` (`"version": "X.Y.Z"`)
   - `index.html` (`NATIVE_APP_VERSION = 'X.Y.Z'` and `#checkUpdateSub` text)
   - `README.md` (if version number is mentioned)
   - `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`
2. Update vault notes: [[CURRENT-STATE]], [[CHANGELOG]], and [[CURRENT-TASK]].
3. Publish signed APK + tag + GitHub Release + auto-prune old releases:
   ```powershell
   C:\Program Files\nodejs\npm.cmd run apk:publish
   ```
4. Verify `.github/workflows/pages-and-fdroid.yml` succeeds and `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json` serves the new `versionCode`.
