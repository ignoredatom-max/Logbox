# 🧭 Logbox Second Brain — Knowledge Base Dashboard

Welcome to the technical knowledge base and architecture vault for **Logbox** (`com.atomyn.logger`), a personal media diary Web PWA & Native Android application created by **Aditya Kachare (Logbox)**.

This Obsidian vault serves as the permanent architectural blueprint, system documentation, and living memory for Logbox (`v2.2.27` / `versionCode 36`).

---

## ⚡ Quick Navigation

### 🤖 For AI Coding Assistants
> If you are an AI assistant starting a new pair-programming session (including after switching machines), **START HERE**:
> 👉 **[[AI-START-HERE]]** — Orientation, 10-step session startup procedure, and guardrails (`v2.2.27`).
> 👉 **[[LOGGER-CONTEXT]]** — Durable project context, tech stack, visual rules, and invariants.
> 👉 **[[PROJECT-MAP]]** — Physical repository layout and verified line-number anchors.
> 👉 **[[CURRENT-STATE]]** — Verified feature status (`v2.2.25`), known limitations, and environment health.
> 👉 **[[CURRENT-TASK]]** — Active release baseline and cross-session handoff.

---

### 📚 Knowledge Base Map

```text
[[HOME]]
├── 00 - Project Overview
│   ├── [[Project Overview]] · [[Product Vision]] · [[Feature Inventory]]
│   └── [[Technology Stack]] · [[Glossary]]
├── 01 - Architecture
│   ├── [[System Architecture]] · [[Frontend Architecture]] · [[Backend Architecture]]
│   ├── [[Data Flow]] · [[Routing Architecture]] · [[State Management]]
│   ├── [[Component Relationships]] · [[Design System]]
│   └── Architecture Decisions: [[Decision Index]]
├── 02 - Features
│   ├── [[Media Logging]] · [[Movies]] · [[TV Series]] · [[Games]]
│   ├── [[Universal Search]] · [[Watchlist]] · [[Ratings and Reviews]]
│   ├── [[User Profiles]] · [[Favorites and Top Picks]] · [[Calendar View]]
│   └── [[Movie Wall]] · [[Sharing and Snapshots]] · [[Authentication]]
├── 03 - Frontend
│   ├── [[Application Shell]] · [[Navigation System]] · [[Styling and Design Tokens]]
│   ├── Pages: [[Diary Log Page]] · [[Watchlist Page]] · [[Favourites Page]] · [[Calendar Page]] · [[Profile Page]]
│   └── Components: [[Add and Edit Entry Modal]] · [[Deep Media Info Card]] · [[Movie Wall Overlay]] · [[Universal Search Overlay]]
├── 04 - Backend and Integrations
│   ├── [[Backend Overview]] · [[Cloudflare Worker Proxy]] · [[TMDB Integration]] · [[IGDB Integration]]
│   └── Firebase: [[Firebase Authentication]] · [[Firestore Database]] · [[Security Rules]]
├── 05 - Data and Database
│   ├── [[Database Overview]] · [[Data Models]] · [[Firestore Collections]]
│   └── [[Local Storage Schemas]] · [[Data Lifecycle and Synchronization]]
├── 06 - Infrastructure & Deployment
│   ├── [[Development Environment]] · [[Build and Execution Process]] · [[Deployment Workflows]]
│   ├── [[Android APK and F-Droid]] · [[Environment Variables and Secrets]] · [[PWA Configuration]]
├── 07 - Quality & Performance
│   ├── [[Testing Strategy]] · [[Performance Optimizations]] · [[Accessibility]]
│   └── [[Known Issues]] · [[Technical Debt]]
├── 08 - Development History
│   ├── [[Feature Evolution]] · [[Bug Fix History]] · [[Key Design Decisions]] · [[Lessons Learned]]
├── 09 - Development Workflow
│   ├── [[AI Development Rules]] · [[How to Add a Feature]] · [[How to Modify a Component]]
│   └── [[How to Debug Logger]] · [[How to Test Changes]] · [[How to Release Changes]]
├── 10 - Templates
│   └── [[Feature Template]] · [[Component Template]] · [[Architecture Decision Template]]
└── 99 - Archive
    └── [[Archive Index]] · [[Obsidian Graph View Sunset]]
```

---

## 🔍 How to Explore in Obsidian

1. **Graph View (`Ctrl/Cmd + G`)**: Visualize relationships across frontend views, native Android classes, Worker routes, and Firebase collections.
2. **Quick Switcher (`Ctrl/Cmd + O`)**: Jump directly to any feature, component, or ADR by name.
3. **Rule of Ground Truth**: Start from [[CURRENT-STATE]] + [[PROJECT-MAP]], and verify specifics directly against `../index.html`, `../worker/src/*.js`, and `../android/app/src/main/java/com/atomyn/logger/*.java`.

---

## 📌 Document Metadata
- **Project**: Logbox (`com.atomyn.logger`)
- **Author**: Aditya Kachare (Logbox)
- **Vault Location**: `LOGGER-VAULT/` inside repository root
- **Primary Indexes**: [[DOCUMENTATION-INDEX]], [[CHANGELOG]], `../Patchnotes.txt`
