# 🛠️ Technical Debt & Future Architecture

> **Tag**: #technical-debt #refactoring
> **Related Notes**: [[ADR-001 Single-File Frontend Architecture]]

1. **Monolithic Source File**:
   - `index.html` contains `17,457` lines. While intentional for zero-build Web PWA + Capacitor portability, edits require disciplined section targeting and multi-script `vm.Script` syntax verification.
2. **Manual Worker & Multi-File Version Sync**:
   - Pushing to `main` deploys Web PWA & `/fdroid/repo`, whereas `worker/src/index.js` requires `npm run deploy` inside `worker/`, and APK releases require syncing `versionCode`/`versionName`/`NATIVE_APP_VERSION`/`SW_CACHE`.
3. **Absence of Automated Repo Test Suite**:
   - Core helpers (e.g. `pickBestMediaMatch()`, `animateBoundSpringPill()`, `computeLongestStreakDays()`, `calculateGameRelevance()`) rely on manual/browser QA passes rather than a committed Jest or Playwright test suite in-repo.
