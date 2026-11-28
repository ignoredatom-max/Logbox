# 🚀 Deployment Workflows

> **Tag**: `#deployment` `#ci-cd` `#android` `#fdroid`
> **Related Notes**: [[Development Environment]], [[Android APK and F-Droid]], [[How to Release Changes]]

## 1. Web PWA & Custom F-Droid Repo (GitHub Pages Workflow)
- Branch: `main` (GitHub Pages `build_type: workflow`).
- Workflow: `.github/workflows/pages-and-fdroid.yml`
  - Stages root Web PWA files (`index.html`, `manifest.json`, icons, `logo.png`) to `_site/`.
  - Downloads the latest GitHub Release `.apk` and runs `fdroid update` using GitHub Secrets (`FDROID_KEYSTORE_B64`, `FDROID_KEYSTORE_PASS`, `FDROID_KEY_PASS`, `FDROID_KEY_ALIAS`) + `fastlane/metadata/android/` -> deploys to `_site/fdroid/repo/`.
- URLs:
  - Web PWA: `https://ignoredatom-max.github.io/Project-FlickShelft/`
  - Custom F-Droid Repo: `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo`

## 2. GitHub Releases & Auto-Pruning
- Workflow: `.github/workflows/prune-releases.yml` (runs on `release: [published]`).
- Automatically deletes superseded GitHub Releases (keeping only the **latest 1** release) and triggers `pages-and-fdroid.yml` on `main`.
- Supports **Obtainium** (`https://github.com/ignoredatom-max/Project-FlickShelft`), **Custom F-Droid clients**, and the **In-App Updater** inside `index.html`.

## 3. Cloudflare Worker Deployment
- Manual deployment required after changes to `worker/src/index.js`:
  ```powershell
  cd worker
  C:\Program Files\nodejs\npm.cmd run deploy    # executes: npx wrangler deploy
  ```
