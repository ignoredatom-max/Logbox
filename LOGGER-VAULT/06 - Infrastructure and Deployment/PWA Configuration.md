# 📱 PWA Configuration, Manifest & Service Worker (`../sw.js`)

> **Tag**: `#pwa` `#mobile` `#manifest` `#service-worker`
> **Updated For**: `v2.1.8` (`sw.js`: `SW_CACHE = 'logger-cache-v218'`)
> **Related Notes**: [[Application Shell]], [[Performance Optimizations]], [[Android APK and F-Droid]]

---

## 1. Web App Manifest (`../manifest.json`)
- **Display**: `standalone` (full-screen chrome-free launch on Android/iOS).
- **Theme Color**: `#0d0d0f` (matches `--bg` AMOLED dark surface).
- **Icons**: `icon-192.png` (`192×192`, maskable) and `icon-512.png` (`512×512`).
- **Dismissible Install Prompt**: Stored via `INSTALL_DISMISSED_KEY = 'lgr_install_dismissed'`.

---

## 2. Service Worker Architecture (`../sw.js`, `99` lines)

Registered synchronously inside `<head>` (`index.html:32-36`):

1. **Versioned Cache (`SW_CACHE = 'logger-cache-v218'`)**:
   - Bump `SW_CACHE` cleanly alongside APK/PWA releases so `activate` purges stale caches automatically (`skipWaiting()` + `clients.claim()`).
   - Pre-caches `SHELL_ASSETS` (`./`, `./index.html`, `./manifest.json`, `./icon-192.png`, `./icon-512.png`, `./logo.png`) and `IMMUTABLE_CDN_ASSETS` (`firebase-app.js`, `firebase-auth.js`, `firebase-firestore.js` `@10.12.0` + `html2canvas 1.4.1`).
2. **Cache-First Immutable SDK Acceleration (`isImmutableCdnUrl`)**:
   - Requests to `www.gstatic.com/firebasejs/10.12.0/*` and `cdnjs.cloudflare.com/.../html2canvas/1.4.1/*` resolve straight from Cache Storage, eliminating multi-hundred-millisecond cold-boot network waits on Web PWA reloads.
3. **Capacitor Native Bypass**:
   - `if (url.origin === self.location.origin && url.hostname === 'localhost' && !url.port) return;` — inside Capacitor Android (`https://localhost`), static bundle files already live locally inside the APK's `assets/public`, so `sw.js` passes through without overhead.
4. **External APIs, Proxy & F-Droid Exclusions**:
   - Cross-origin requests (Firestore REST/WebChannel, Worker, TMDB, IGDB), `/api/*`, and `/fdroid/*` are never intercepted.
5. **Network-First App HTML Shell (`navigate` / `index.html`) + Cache-First Static Images**:
   - Keeps Web PWA releases fresh online while still booting completely offline from Cache Storage.
