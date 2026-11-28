# 💻 Development Environment Setup (Windows, Node, Android SDK & Worker)

> **Tag**: `#infrastructure` `#dev-env` `#setup` `#windows`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[Local Development Server]], [[Build and Execution Process]], [[How to Release Changes]]

---

## 1. Prerequisites
- **Node.js**: v18+ (verified on v24.19.0) at `C:\Program Files\nodejs\`.
- **Android Build Stack**:
  - JDK 21 (Eclipse Temurin: `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`)
  - Android SDK (`%LOCALAPPDATA%\Android\Sdk`, `platforms;android-36`, `build-tools;36.0.0`, Gradle `8.14.3`)
- **GitHub CLI**: `%LOCALAPPDATA%\Programs\gh\gh.exe` (for automated release creation, release pruning, and CI watching).

---

## 2. Critical Windows PowerShell Quirks (MUST FOLLOW)

1. **Execution Policy vs `npm` / `npx`**:
   - PowerShell blocks unsigned `npm.ps1` / `npx.ps1` wrappers (`UnauthorizedAccess`).
   - Always invoke npm/npx via `.cmd`:
     ```powershell
     & 'C:\Program Files\nodejs\npm.cmd' run apk:publish
     & 'C:\Program Files\nodejs\npx.cmd' cap sync android
     ```
2. **PowerShell 5.1 Does Not Support `&&`**:
   - Chain dependent commands with `; if ($LASTEXITCODE -eq 0) { ... }` or newline statements (`set -e` equivalent: `$ErrorActionPreference = 'Stop'`).
3. **Preserve User's Running `server.js` Process**:
   - Check if `http://localhost:8080` is already listening before starting a second background server. Launch local preview cleanly with `node server.js`.

---

## 3. Running Local Services

- **Frontend + API Proxy (`http://localhost:8080`)**:
  ```powershell
  node server.js
  ```
  Useful local URL flags:
  - `http://localhost:8080/?guest=1` — Loads Diary directly in guest mode + plays `#launchSplash` animation.
  - `http://localhost:8080/?guest=1&test=1` — Skips splash & transition delays for rapid UI inspection.
  - `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` — Loads read-only public profile view.
- **Cloudflare Worker Locally (`port 8787`)**:
  ```powershell
  cd worker
  & 'C:\Program Files\nodejs\npm.cmd' install
  & 'C:\Program Files\nodejs\npx.cmd' wrangler dev --port 8787
  ```
  *(Requires gitignored `worker/.dev.vars` containing `TMDB_API_KEY`, `TWITCH_CLIENT_ID`, `TWITCH_CLIENT_SECRET`.)*
