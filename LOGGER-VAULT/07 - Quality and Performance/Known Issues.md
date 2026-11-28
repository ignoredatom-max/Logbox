# ⚠️ Known Issues, Upstream Limits & Active Constraints

> **Tag**: `#known-issues` `#bugs` `#boundaries`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[CURRENT-STATE]], [[Technical Debt]], [[TMDB Integration]]

1. **No Automated "Nude Scenes / Family Friendly" Pill (Upstream API Limit)**:
   - Investigated in `v2.1.8`: TMDB (`/movie/:id`, `/tv/:id`) provides coarse age certifications (`R`, `TV-MA`, `UA`) but lacks structured Parents Guide severity fields, and community `/keywords` frequently omit `"nudity"` on titles that contain explicit nudity (*Oppenheimer*, *Game of Thrones*, *The Boys*). UI deliberately shows regional certifications + genres only rather than unreliable safety pills.
2. **Official `f-droid.org` Main Repo Eligibility**:
   - While our self-hosted `/fdroid/repo` on GitHub Pages works cleanly across F-Droid / Droid-ify / Neo Store (and Obtainium works via GitHub Releases), official `f-droid.org` inclusion would require stripping Firebase/Google Play Services & external JS CDNs into a separate FOSS flavor.
3. **Guest Mode Data Volatility**:
   - Data logged without Google Sign-In stays in-memory (`DATA`/`WL` session state) and resets on full page refresh unless exported/signed in.
4. **Cloudflare Worker Deploy Decoupling**:
   - Pushing commits to `main` deploys Web PWA + F-Droid Pages, **NOT** `worker/src/index.js`. Always run `cd worker && C:\Program Files\nodejs\npm.cmd run deploy` after editing Worker routes.
5. **Windows PowerShell Execution Policy & Git Workflow Caveats**:
   - Always run `.cmd` binaries (`npm.cmd`, `npx.cmd`) instead of PowerShell `.ps1` shims, and keep `LOGGER-VAULT/.obsidian/appearance.json` unstaged (automatically excluded by `scripts/release-apk.ps1`).
6. **External Game Franchise Collection Coverage**:
   - `#collOverlay` supports full chronological TMDB movie franchise timelines; game series collections depend on IGDB groupings.
