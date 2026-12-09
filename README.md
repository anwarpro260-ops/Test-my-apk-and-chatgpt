# AI Decryptor Core

Standalone offline Android file-analysis and cryptography-learning assistant.

## First milestone
- Native Android APK (Kotlin + Jetpack Compose).
- No INTERNET permission and no server dependency.
- File picker with a 64 MiB input limit.
- Magic-byte identification, Shannon entropy, basic ELF header inspection, bounded ZIP/APK entry listing.
- Text Base64 and Hex decoding.
- Files are parsed as data and never executed.

## Honest limits
This is a forensic/file-format analysis assistant, not a universal decryptor. Modern encryption such as AES requires the correct key. Entropy alone cannot distinguish encryption from compression. The initial version does not attempt password cracking, bypass application protections, or execute imported files.

## Build
Use Gradle 8.9, JDK 17, Android SDK platform 35:
`gradle --no-daemon :app:assembleDebug`

The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.
