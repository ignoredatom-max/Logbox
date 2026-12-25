# 🧠 Logbox Context — Durable Project Knowledge

> **Tag**: `#context` `#architecture` `#overview`
> **Last Updated**: December 2026 (`v2.2.26` / `versionCode 35`)
> **Related Notes**: [[HOME]], [[AI-START-HERE]], [[PROJECT-MAP]], [[CURRENT-STATE]], [[Technology Stack]], [[System Architecture]]

---

## 1. Project Purpose & Background

**Logbox** (repo: `Logbox`, Android package ID: `com.atomyn.logger`) is an independent personal media diary Web PWA + Native Android app built by **Aditya Kachare (Logbox)**.

Users track **films**, **TV series** (per-season progress + upcoming season release tracking), and **video games** (with Start/Finish journeys) under a fast, editorial, monochrome-first interface:
- **Editorial Logging & Ratings**: Full-screen log/edit sheet (`#overlay.is-fullscreen-log`) with optional rating (`skip`, `decent`, `excellent`, `peak`, or `Unrated`), shimmer season skeleton, centered `Like`, **Single-Rating Rewatch Rule** (one canonical rating/review on the first watch; subsequent rewatches/replays show `Rewatched`/`Replayed` and jump back cleanly), and `04:00 AM` diary day rollover (`toDiaryDate()`).
- **Watchlist, Upcoming & Planned Dates**: Flat borderless rows appended bottom-up with green/red swipe actions (`Log It` / `Remove`), touch drag-to-reorder, `10px`-rounded Upcoming countdown cards (`TBA` sorted last, full-height bottom gradient blur), planned watch dates (`#calPlanOverlay`), and native Android notifications (`LogboxReminderManager`).
- **Full-Screen One-Swipe Calendar**: Vertical 1-month-per-swipe grid displaying logged posters (larger on mixed days) alongside upcoming releases & planned dates, game journey poster-accent bookends, adaptive `2×2` / `3×2` + `+N` multi-poster day cells, `#calDayOverlay`, and `#calPickerOverlay`.
- **Stats, Profile & Public Profiles (`?u=<uid>`)**: Borderless 7-section Stats page (`All`/`Films`/`Series`/`Games` filter, summary + type split bar, Peak poster shelf synced with Profile via `countUniquePeakMedia()`, rated-share bars + `"unrated, rate now"`, stacked 6M/12M/All Activity chart, aligned Top Genres, Best Week/Month records), 5 single-row Top Picks, editable bio, and read-only public profiles.
- **Deep Info Cards, Cast/Director & Collections**: Edge-to-edge full-screen Media, Cast/Director (`#personOverlay`), and Collection (`#collOverlay`) pages with status-bar cover bleed, collapsing single-line dark `.deep-sticky-hdr`, inline YouTube trailers + screenshot lightbox, India (`IN`) streaming links opening native OTT apps (`openAppOrUrl()`), 1-tap Google & Moctale links, and per-movie collection Watchlist pruning (`excludedIds`).
- **Media Wall & Android 2:3 Poster Widget**: Headerless fullscreen mosaic (`#movieWallOverlay`) with cascade wave reveal + `1080px` Canvas snapshot share, alongside a resizable `2:3` Android home-screen widget cycling through a non-repeating shuffled full deck of diary posters (`PosterWidgetManager`).

---

## 2. Technology Stack & Architectural Mapping

| Subsystem | Technology Choice | Rationale & Production Reality |
|---|---|---|
| **Frontend Runtime** | Single-file HTML / CSS / ES Module JS (`../index.html`, `28,242` lines) | Zero build tooling, instant edits, trivial copy to Capacitor `www/` & GitHub Pages |
| **Typography & Theme** | Google Fonts (`Playfair Display` + `Source Serif 4`), `#191C20` canvas / `#111318` chrome | Classic editorial serif hierarchy (`--font-sans` & `--font-mono` both map to `Source Serif 4`) cached offline in `sw.js` |
| **Offline Cache** | Service Worker (`../sw.js`, `116` lines, `logbox-cache-v2226`) | Cache-First Firebase `10.12.0`, `html2canvas` `1.4.1`, and Google Fonts; Network-First HTML shell; skips Capacitor `https://localhost` |
| **Auth & Cloud Sync** | Firebase Auth (`signInWithPopup` on Web; `@capacitor-firebase/authentication` -> `signInWithCredential` on APK) + Firestore `persistentLocalCache` | Syncs per-user `users/{uid}/entries` and `users/{uid}/meta/*` on top of synchronous `localStorage` (`lgr_last_uid`, `lgr_cache_<uid>`) |
| **Edge Proxy & Fuzzy Search** | Cloudflare Worker (`../worker/src/index.js` `926` lines + `../worker/src/search-engine.js` `1,351` lines + `SEARCH_INDEX` KV + daily cron) | Bypasses ISP DNS blocks on TMDB & IGDB; blends local/KV popularity index + acronyms + trigrams/Jaro-Winkler + Indian phonetic matching + live fallback |
| **Motion & Micro-UX** | GPU `scaleX` + `translate3d` `animateBoundSpringPill()` (`300 / 21.0`), WAAPI `playPageSwitchAnim()` (`195ms`), FLIP cover open, `:active` press shrink, `.poster-fade`, `triggerLightHaptic()`, 5s Undo delete toast, `_tabScrollY` scroll memory | 60–144Hz butter-smooth responsiveness without layout thrash inside `backdrop-filter: blur(24px)` frosted glass |
| **Android Native Shell** | Capacitor 8 (`com.atomyn.logger`, SDK 36) + 7 Java classes (`MainActivity.java` `767` lines, `PosterWidget*`, `LogboxReminder*`) | Edge-to-edge cutout status-bar bleed, `PixelCopy` long-background resume veil, `90–144Hz` ARR, IME visibility/single-back bridge, cycling `2:3` poster widget, AlarmManager release & plan reminders |
| **CI/CD & Distribution** | `.github/workflows/pages-and-fdroid.yml` + `prune-releases.yml` + `scripts/release-apk.ps1` | Single GitHub Pages deploy serves Web PWA (`/`) and signed F-Droid repo (`/fdroid/repo`), plus GitHub Releases, Obtainium, and In-App Updater |

---

## 3. High-Level System Architecture

```mermaid
graph TD
    User["📱 User (Web Browser PWA / Android APK WebView / 2:3 Home Widget)"]

    subgraph Client["index.html (28,242 lines) + sw.js (logbox-cache-v2226)"]
        Splash["Launch Splash (#launchSplash + doodles) + 48-poster warm-up"]
        Pages["Diary, Watchlist, Calendar, Profile (Stats), Favourites, Public (?u=)"]
        Overlays["Fullscreen Deep/Person/Collection Info, Fullscreen Log, Frosted Universal Search, Media Wall"]
        Motion["GPU animateBoundSpringPill() + playPageSwitchAnim() + FLIP + Undo + Scroll Memory"]
        State["DATA / WL / _tabDirty / _tabScrollY / Deduplicated Counters"]
        Bridge["IS_NATIVE_APP + LoggerNativeBridge"]
    end

    subgraph NativeAndroid["Android Native Layer (com.atomyn.logger)"]
        Main["MainActivity.java: Cutout Bleed, 90-144Hz ARR, PixelCopy Veil, IME Bridge"]
        Widget["PosterWidgetProvider / Manager / JobService / ContentProvider (2:3 Cyclic Deck)"]
        Reminders["LogboxReminderManager / Receiver (10 AM Plans, 3-Slot Releases, Dismiss)"]
    end

    subgraph Persistence["Storage & Auth"]
        LS["localStorage (lgr_last_uid, lgr_cache_UID, dismissed keys)"]
        IDB["Firestore IndexedDB persistentLocalCache"]
        Cloud["Cloud Firestore (users/{uid}/entries & meta/*)"]
    end

    subgraph Edge["API Proxy & Search"]
        Worker["Cloudflare Worker + SEARCH_INDEX KV (index.js + search-engine.js)"]
        Local["server.js (:8080, non-native localhost/LAN dev only)"]
    end

    User --> Splash --> Pages
    Pages <--> Overlays
    Pages <--> Motion
    Pages <--> State
    State <--> Bridge
    Bridge <--> Main
    Main --> Widget
    Main --> Reminders
    State <--> LS
    State <--> IDB <--> Cloud
    State -- "Production Web + ALL APK Calls" --> Worker
    State -- "Local Browser Dev" --> Local
    Worker -->|"TMDB + IGDB + Phonetic Search + /api/image"| Pages
```

---

## 4. Critical Architectural Constraints & Hard-Won Invariants

1. **Single-File Client Architecture**: All HTML, CSS, and client JS stay in `index.html`.
2. **`API_BASE` `!IS_NATIVE_APP` Guard**: Capacitor WebView loads `https://localhost`. `!IS_NATIVE_APP` keeps APK network calls on `https://logger-proxy.ignoredatom.workers.dev`.
3. **Sticky Chrome, Frosted Glass & GPU Motion**:
   - `body` sets `overflow-x: hidden; overflow-x: clip;`. Active pages never retain CSS `transform` (`playPageSwitchAnim()` uses `fill: 'none'`).
   - Sliding indicators (`#navIndicator`, `.seg-indicator`, `#ratingIndicator`, `.stats-filter-indicator`, `.act-range-indicator`) use pure-GPU `scaleX` + `translate3d` inside `animateBoundSpringPill()`. Never animate `width` frame-by-frame inside frosted `backdrop-filter` elements.
4. **Movie Wall Poster Loading Contract**: Keep `crossorigin="anonymous"` and `loading="lazy"` OFF visible Movie Wall DOM `<img>` tiles (`onWallPosterError()` handles 3-stage fallback; `notaint=1` is used only inside `shareMovieWall()`).
5. **Android Cutout Bleed, IME & Resume Safety**:
   - `SystemBars` stays `insetsHandling: "disable"`, `style: "DARK"`. Edge-to-edge hero artwork paints behind white status icons while `.deep-sticky-hdr` (`#0d0f13`) protects scrolled content.
   - `dismissKeyboardUnified(el)` always runs **before** adding `inert`; `__onNativeImeVisibility` hides `.nav` when IME opens.
6. **Worker Route Order**: `/api/movie/collection/:id` MUST precede `/api/movie/:id` in `worker/src/index.js`.
7. **Unified Counters, Edit Safety & 4:00 AM Cutoff**:
   - Profile (`renderProfile()`) and Stats (`buildDetailedStatsHtml()`) must share `countUniquePeakMedia()` and `getUniqueMediaCounts()` so counters never diverge.
   - Editing an entry (`editId != null`) never forces a Rewatch lock unless explicitly marked `rewatched` / `started`.
   - `toDiaryDate()` / `getDiaryNow()` apply the `04:00 AM` day rollover consistently.
8. **Dual-Platform Release & Local Keystore Custody**:
   - Production releases ALWAYS update both Web PWA and Android APK (`npm run apk:publish` + `Patchnotes.txt` + `LOGGER-VAULT/`).
   - Worker updates require separate `cd worker && npm.cmd run deploy`.
   - Keystores (`android/logger-release.jks`, `android/keystore.properties`, `fdroid/repo-keystore.p12`) and `worker/.dev.vars` are gitignored — copy them manually when changing machines.
