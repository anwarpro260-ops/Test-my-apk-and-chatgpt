# AETHER — by COMMUNITY ONE

AETHER is being prepared as an **Android application (APK)** for private testing with friends. It is not being presented as a finished product until the APK build and on-device checks pass.

## Current app features in the source
- Firebase Authentication account creation and username/password login.
- Feed post creation (currently saved locally on the device).
- Demo friends list and local demo conversations.
- Local two-player Tic-Tac-Toe.
- Local two-player Checkers.
- Local two-player Chess (basic movement and captures; check/checkmate, castling and en passant are not implemented).
- Local four-player Ludo (dice, tokens, captures, safe squares and home finish).
- Profile summary and logout.

## Android APK build
The repository now includes Capacitor Android packaging and a GitHub Actions workflow at `.github/workflows/android-apk.yml`.
- Every relevant push to `main` starts an Android debug APK build.
- A manual build can also be started from GitHub Actions using **Build AETHER Android APK → Run workflow**.
- When a run succeeds, download the **AETHER-Android-debug** artifact from that workflow run. It contains the installable debug APK.
- The workflow build has to complete successfully before an APK is available. This repository update alone does not mean an APK has already been built or tested.

## Temporary test limitations
Feed, friends, and messages are currently stored in the current browser/app installation only. They do not sync between phones or accounts. Online friend requests, real-time chat, and online multiplayer are not connected yet. Microphone and voice features are intentionally deferred.

## Authentication
Email/Password must be enabled in Firebase Authentication. Usernames are mapped internally to synthetic addresses at `aether.one`; these are not real mailboxes and cannot receive password-reset emails. The Firebase project must authorize the app's local WebView host if authentication reports an unauthorized-domain error.

Do not use real private conversations or sensitive passwords in this test build.
