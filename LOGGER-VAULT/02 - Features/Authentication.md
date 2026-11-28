# 🔐 Feature: Authentication & Sessions

> **Tag**: `#feature` `#auth` `#firebase` `#capacitor`
> **Updated For**: `v2.1.8` (`index.html` `L7472–L7541`, `L7915–L7998`, `MainActivity.java` `L98–L118`)
> **Related Notes**: [[Firebase Authentication]], [[Android APK and F-Droid]], [[User Profiles]]

## Purpose
Unified Google OAuth identity and Firestore session management working identically across Web PWA browsers and the native Android APK WebView (`com.atomyn.logger`).

---

## Dual-Platform Sign-In Architecture (`performGoogleSignIn()`, `L7499`)

- **Web Browser (`!IS_NATIVE_APP`)**:
  - Uses `signInWithPopup(auth, new GoogleAuthProvider())`.
- **Android APK (`IS_NATIVE_APP`)**:
  - Android WebView blocks Google's popup OAuth (`disallowed_useragent`).
  - `performGoogleSignIn()` invokes `Capacitor.Plugins.FirebaseAuthentication.signInWithGoogle()` (automatically falling back to `{ useCredentialManager: false }` on `NoCredentialException` / code `16` for older Google Play Services devices).
  - Extracts `result.credential.idToken` and signs into the Web Firebase Auth SDK cleanly via `signInWithCredential(auth, GoogleAuthProvider.credential(idToken))`.
  - Surfaces clear actionable toast feedback on code `10` / `DEVELOPER_ERROR` (SHA-1 fingerprint mismatch).
- All 3 UI sign-in triggers (`#authBtn`, `#guestSignInInstead`, `#tutorialSignInBtn`) share `performGoogleSignIn()`.
- **Programmatic Native Safety (`MainActivity.ensureFirebaseInitialized()`)**: Runs before `super.onCreate()` to register `FirebaseApp` cleanly even on builds where `google-services.json` is omitted.

---

## Sign-Out, Session Lifecycle & Guest Mode

1. **`signOutUnified()` (`L7535`)**: Clears `lgr_last_uid`, signs out of Web Firebase (`signOut(auth)`), and signs out of native `FirebaseAuthentication?.signOut?.()` on APK so account switching works cleanly.
2. **Returning User Instant Boot (`lgr_last_uid`)**: On signed-in load, `onAuthStateChanged` persists `setLastUid(user.uid)`. Next launch uses `lgr_last_uid` in `bootCacheRead()` to hydrate cached entries synchronously and hide `#tutorialOverlay` without flashing sign-in prompts while auth initializes asynchronously.
3. **Cloud Data Hydration (`L7973`)**: Signed-in sessions execute `await Promise.all([loadUserProfile(), fsLoad()])` in parallel.
4. **Guest & QA Bypass Modes**:
   - Tapping `Continue as guest` or visiting `?guest=1` / `?dev=1` dismisses `#tutorialOverlay` for in-memory exploration (unsaved on page reload).
5. **Permanent Owner Fallback UID**:
   - `OWNER_UID = 'kFMRmHi4hzakOaQFx7ccanUsIbl1'` (Aditya's permanent UID).
