# Logbox

## AI Instructions & Knowledge Base

Before undertaking any development tasks or architectural changes on Logbox (`v2.2.27` / `versionCode 36`), you **MUST** consult the project instructions and Obsidian knowledge base:

1. **[`AGENTS.md`](./AGENTS.md)**: Compact workspace rules, build/release commands, and machine setup invariants.
2. **[`LOGGER-VAULT/AI-START-HERE.md`](./LOGGER-VAULT/AI-START-HERE.md)**: Mandatory 10-step session startup procedure and architectural guardrails.
3. **[`LOGGER-VAULT/LOGGER-CONTEXT.md`](./LOGGER-VAULT/LOGGER-CONTEXT.md)**: Durable project context, tech stack, visual system, and constraints.
4. **[`LOGGER-VAULT/PROJECT-MAP.md`](./LOGGER-VAULT/PROJECT-MAP.md)**: Code topology and verified line anchors for `index.html`, `sw.js`, Android Java files, and `worker/src/*.js`.
5. **[`LOGGER-VAULT/CURRENT-STATE.md`](./LOGGER-VAULT/CURRENT-STATE.md)** & **[`LOGGER-VAULT/CURRENT-TASK.md`](./LOGGER-VAULT/CURRENT-TASK.md)**: Latest shipped feature baseline (`v2.2.27`) and release handoff state.

### Core Rules:
- Source code in `index.html`, `sw.js`, `android/app/src/main/java/com/atomyn/logger/*.java`, and `worker/src/*.js` is the ground truth.
- Keep the single-file frontend architecture (`index.html`); do not introduce frameworks or bundlers unless explicitly instructed by Aditya.
- Always follow the **Dual-Platform Release Rule** (`Web PWA` + `Signed Android APK`) on production updates and keep `LOGGER-VAULT/` + `Patchnotes.txt` synchronized.
