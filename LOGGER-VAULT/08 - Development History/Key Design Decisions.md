# 🔑 Key Design Decisions

> **Tag**: `#decisions` `#history`
> **Updated For**: `v2.1.8` (`v2.1.8` / `versionCode 7`)
> **Related Notes**: [[Decision Index]], [[Feature Evolution]], [[Lessons Learned]]

- Retaining single-file HTML architecture (`index.html`, `17,457` lines) to avoid bundler fragility and simplify Web PWA + Capacitor APK parity.
- Bypassing mobile ISP DNS blocks via a Cloudflare Worker edge proxy (`logger-proxy.ignoredatom.workers.dev`) and routing native APK requests via `!IS_NATIVE_APP`.
- Replacing the heavy 2D canvas Universe Graph View with a zero-lag native DOM Movie Wall + offscreen `1080px` Canvas snapshot exporter (`notaint=1` Worker proxy).
- Using emotive **4-tier ratings** (`skip`, `decent`, `excellent`, `peak`) with the Single-Rating Rewatch Rule instead of decimal star scores.
- Packaging via Capacitor 8 (`com.atomyn.logger`) with unified Web + Android APK releases, `WindowInsetsCompat`, `90–144Hz` ARR, `LoggerNativeBridge.hideKeyboard()`, F-Droid GitHub Pages repo, and auto-pruned GitHub Releases.
- Choosing custom `rAF` bounded spring physics (`animateBoundSpringPill()`) and `210ms` WAAPI `fill: 'none'` slides (`switchAppPage()` + `body overflow-x: clip`) to guarantee smooth motion without ever breaking `position: sticky`.
