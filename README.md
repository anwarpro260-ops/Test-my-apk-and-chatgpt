# AETHER — by COMMUNITY ONE

Private testing build.

## Currently implemented
- Firebase Authentication account creation and username/password login.
- Feed post creation (local browser storage).
- Demo friends list and local demo conversations.
- Local two-player Tic-Tac-Toe.
- Local two-player Checkers.
- Local two-player Chess (basic movement and captures; castling/en passant not included).
- Local four-player Ludo (dice, tokens, captures, safe squares and home finish).
- Profile summary and logout.

## Temporary mode limitation
Feed, friends, and messages are stored in the current browser/device only. They do not sync between phones or accounts. This is a temporary demo, not live social networking. Real-time chat, friend requests, and online multiplayer still need the Firebase Realtime Database URL and validated database rules. Microphone and voice features are deferred and are not part of this test build.

## Authentication
Email/Password must be enabled in Firebase Authentication. Usernames are mapped internally to synthetic addresses at aether.one; these are not real mailboxes and cannot receive password-reset emails. Serve the app over HTTP(S), not file://.

Do not use real private conversations or sensitive passwords in this test build.