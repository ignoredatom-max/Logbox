<div align="center">
  <img src="icon-192.png" alt="Logger" width="76" height="76" />
  <h1>Logger</h1>
  <p><strong>Personal media diary for films, TV series &amp; video games</strong> — by <strong>ATOMYN</strong></p>

  <p>
    <a href="https://ignoredatom-max.github.io/Project-FlickShelft/">
      <img src="https://img.shields.io/badge/Web_App-Live-3b82f6?style=for-the-badge&logo=googlechrome&logoColor=white" alt="Open Web App" />
    </a>
    <a href="https://github.com/ignoredatom-max/Project-FlickShelft/releases/latest">
      <img src="https://img.shields.io/github/v/release/ignoredatom-max/Project-FlickShelft?style=for-the-badge&label=Android_APK&color=16a34a&logo=android&logoColor=white" alt="Latest Android APK" />
    </a>
    <a href="https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/">
      <img src="https://img.shields.io/badge/F--Droid-Custom_Repo-1976d2?style=for-the-badge&logo=f-droid&logoColor=white" alt="F-Droid Repo" />
    </a>
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/License-MIT-71717a?style=for-the-badge" alt="MIT License" />
    </a>
  </p>
</div>

---

## Install & Updates

| Method | Best For | How to Install / Update |
|---|---|---|
| 📦 **Direct APK** *(with in-app updater)* | Quick standalone install | Download the latest `.apk` from [**GitHub Releases**](https://github.com/ignoredatom-max/Project-FlickShelft/releases/latest) and open to install. Built-in Settings update checker notifies on new releases. |
| 🛡️ **Custom F-Droid Repo** | Auto-updates in **F-Droid / Droid-ify / Neo Store** | Open [**Logger F-Droid Repo**](https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/) on Android and tap **Add to F-Droid Client** *(keeps Google Sign-In intact)*. |
| 🔄 **Obtainium** | Zero-clutter GitHub Release tracking | Install [**Obtainium**](https://github.com/ImranR98/Obtainium/releases/latest) → **Add App** → paste `https://github.com/ignoredatom-max/Project-FlickShelft`. |
| 🌐 **Web App (PWA)** | Any browser / iOS / Desktop | Open [**Logger Live**](https://ignoredatom-max.github.io/Project-FlickShelft/) → browser menu → **Add to Home Screen**. |

<details>
<summary>🔑 Manual F-Droid Repository URL &amp; SHA-256 Fingerprint</summary>

- **Repo URL**: `https://ignoredatom-max.github.io/Project-FlickShelft/fdroid/repo`
- **SHA-256**: `A645081C216FB21B849AD6F3FFE66E638C536DFD74842C9B81B046E211796916`

</details>

---

## Features

- 📝 **Chronological Diary** — Month-grouped log for **Films**, **Series**, and **Games** with season & rewatch tracking
- 🎯 **4-Tier Rating Scale** — *Skip · Decent · Excellent · Peak* with single-rating enforcement per title and instant jump from rewatches to first-watch reviews
- 🔎 **Universal Search** — Live parallel lookup across **TMDB** (movies, TV series, franchise timelines), **IGDB** (games), and your personal diary
- ⏳ **Watchlist & Upcoming** — Release countdowns, swipe actions, and touch drag-to-reorder
- 📅 **Calendar, Wall & Share Cards** — Monthly poster calendar, zero-lag Movie Wall mosaic export, and 1-tap Share Cards
- ☁️ **Firebase Sync & Public Profiles** — Real-time Google Sign-In + Firestore backup, JSON export/import, and read-only `?u=<uid>` sharing

---

## Tech Stack

- **Frontend & Mobile**: Single-file HTML / CSS / JS ([index.html](index.html)) + **Capacitor 8** (`com.atomyn.logger`)
- **Backend & Auth**: **Firebase** Authentication + Cloud Firestore
- **Media APIs**: **TMDB** (movies, TV, collections, certifications) & **IGDB** (games via Twitch OAuth), proxied through a **Cloudflare Worker**
- **License**: [MIT](LICENSE)
