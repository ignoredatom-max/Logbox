# 🧪 How to Test Changes (Web PWA, Headless Chromium & Android)

> **Tag**: `#workflow` `#testing` `#verification`
> **Updated For**: `v2.1.8`
> **Related Notes**: [[Testing Strategy]], [[How to Debug Logger]], [[Development Environment]]

---

## Pre-Release Verification Checklist

1. **JavaScript Syntax Validation (ALL 4 Inline `<script>` Tags + `sw.js`)**:
   In PowerShell (using single-quoted here-string so quotes survive):
   ```powershell
   @'
   const fs = require('fs'), vm = require('vm');
   const html = fs.readFileSync('index.html', 'utf8');
   const scripts = [...html.matchAll(/<script(?![^>]*src=)[^>]*>([\s\S]*?)<\/script>/gi)].map(m => m[1]);
   scripts.forEach((s, i) => {
     const code = s.replace(/^\s*import\s[\s\S]*?from\s+['"][^'"]+['"];?/gm, '');
     new vm.Script(code, { filename: 'inline-' + i + '.js' });
   });
   new vm.Script(fs.readFileSync('sw.js', 'utf8'), { filename: 'sw.js' });
   console.log('SYNTAX_OK', scripts.length, 'inline scripts + sw.js');
   '@ | node
   ```
2. **Android Java Compilation (Whenever `android/` Changed)**:
   ```powershell
   Push-Location android; .\gradlew.bat compileReleaseJavaWithJavac; Pop-Location
   ```
3. **Browser / Mobile Responsive & Console Verification (`390×844` + `1440×900`)**:
   - Ensure `node server.js` is serving `http://localhost:8080`.
   - Verify **Splash & Warm-Up** at `http://localhost:8080/?guest=1` (`#launchSplash` visible through `>= 820ms`, `.is-done`, removed cleanly; background poster requests decoded; `0` console errors).
   - Verify **Interactive Pages & Modals** at `http://localhost:8080/?guest=1&test=1`:
     - Diary Log (`overflow-x: clip`, `0px` sticky header seam under scroll).
     - Calendar (`Month`, `Year` `3×4` heatmap with transparent `.is-empty` spacers, `All Time` archive + streak).
     - Watchlist (drag reorder, swipe-to-log/delete, pill glide).
     - Movie Wall (posters loaded cleanly with fallbacks, `Share` snapshot renders without canvas taint).
     - Settings Sheet (`2×2` SVG tile grid, high-contrast white TMDB/IGDB cards).
     - Add/Search Modal open -> close (`document.activeElement` resets to `body` with zero stuck focus).
   - Verify **Public Profile** at `http://localhost:8080/?u=kFMRmHi4hzakOaQFx7ccanUsIbl1` (no splash/nav flash, grid posters intact, read-only banner shown/styled properly).
4. **Live Production Post-Release Verification**:
   - Confirm CI workflow `.github/workflows/pages-and-fdroid.yml` finishes `success`.
   - Confirm `https://api.github.com/repos/ignoredatom-max/Project-FlickShelft/releases/latest` -> new tag & `.apk`.
   - Confirm `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo/index-v2.json` -> new `versionCode`.
   - Confirm live `index.html` & `sw.js` return HTTP `200` with matching `NATIVE_APP_VERSION` and `SW_CACHE`.
