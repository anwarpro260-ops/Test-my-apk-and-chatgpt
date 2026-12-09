# AETHER — by COMMUNITY ONE

First web starter for public member registration and username/password login.

## Included
- Welcome screen with Create Account and Log In.
- Registration with username, password, and confirm password.
- After registration, the user is signed out and returned to the login screen.
- Login with the same username and password.
- Authenticated home screen and logout.
- Firebase Authentication using the project's Firebase Web SDK 13.4.0.

## Firebase setup
1. Open Firebase Console for project `community-one-cd3cc`.
2. Go to Authentication → Sign-in method.
3. Enable Email/Password.
4. Open `firebase-config.js` and replace `YOUR_FIREBASE_WEB_API_KEY` with the project's Web API key.
5. Serve this folder using a local web server or deploy it to a supported hosting service. Do not open `index.html` as a file URL.

## Username-only login note
To support the requested username + password form without asking for an email, the app maps each normalized username to an internal synthetic email at `aether.one` for Firebase Authentication. This is not a real mailbox, so password recovery by email is not available in this first version. Add a verified email or another recovery method before a public launch.

## Current scope
This starter implements authentication only. Private messages, online presence, profiles in Realtime Database, and multiplayer rooms are not connected yet. They will be added after the Realtime Database URL and data structure are confirmed and tested.

Never add Firebase Admin SDK service-account credentials to this client-side repository.