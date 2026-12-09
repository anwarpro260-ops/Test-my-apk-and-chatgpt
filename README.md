# AETHER — by COMMUNITY ONE

Private testing build.

## Currently implemented
- Firebase Authentication account creation and username/password login.
- Feed post creation (local browser storage).
- Demo friends list and local demo conversations.
- Local two-player Tic-Tac-Toe.
- Profile summary and logout.

## Temporary mode limitation
Feed, friends, and messages are stored in the current browser/device only. They do not sync between phones or accounts. This is a temporary demo, not live social networking. Real-time chat, friend requests, multiplayer rooms, online presence, and voice calls need the Firebase Realtime Database URL, validated database rules, and WebRTC signaling for voice. Voice is intentionally not shown as active.

## Authentication
Email/Password must be enabled in Firebase Authentication. Usernames are mapped internally to synthetic addresses at aether.one; these are not real mailboxes and cannot receive password-reset emails. Serve the app over HTTP(S), not file://.

Do not use real private conversations or sensitive passwords in this test build.