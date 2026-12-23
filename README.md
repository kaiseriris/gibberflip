# Gibberflip

A voice-powered reverse-word party game for Android, built with Kotlin and Jetpack Compose.

Build status is published automatically in GitHub Actions.

## Build the APK

Every push to `main` runs the **Build Gibberflip APK** GitHub Actions workflow.

1. Open the repository's **Actions** tab.
2. Open the latest successful **Build Gibberflip APK** run.
3. Download the **Gibberflip-APK** artifact.
4. Extract the ZIP to get `app-debug.apk`, then install it on an Android device.

You can also start a build manually from **Actions → Build Gibberflip APK → Run workflow**.

## Gameplay

- Choose Classic or 60-second Time Attack.
- Tap **Play Pronunciation** to hear the current word.
- Say the spelling backwards using the microphone.
- Earn a point for each correctly recognized reversed word.
- Tap **How to Play** in the app for the quick tutorial.

The app uses Android's system speech-recognition provider when available. Speech recognition may require an internet connection depending on the device and provider.
