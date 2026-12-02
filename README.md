# Paws 🐾

A small, native Android pill journal made for someone you love. Soft pink cards, a smiling cat, confetti, and real-life treats make daily check-ins feel like collecting a trail of little paws.

## Open in Android Studio

Open this directory as a project, let Gradle sync, then run **app** on an emulator or Android phone (Android 8.0 / API 26 or newer). Use Android Studio's bundled JDK 17 or newer. The project compiles against Android SDK 35.

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

The installable debug APK is `app/build/outputs/apk/debug/app-debug.apk`.

## How it works

- **Today:** the current Monday–Sunday week and its progress bar, plus a countdown to 7 pm in the phone's local time.
- **7 pm–midnight:** “I've taken my pill” saves one check-in for that local calendar date, with confetti and a paw. Repeated check-ins are disabled.
- **Mistaken check-in:** a red paw appears in the header when today's pill is logged. Tap it and confirm “Undo check-in” to remove that day's entry and recalculate progress. “Keep it” leaves everything saved. A reward that becomes locked again also loses its enjoyed marker.
- **Rewards:** each seven recorded days unlocks a treat. Missed days don't remove progress. Only the next reward is revealed on the trail; later rewards appear as mystery chests.
- **My paw trail:** lifetime paw count, unlocked treats, the upcoming reward, and dated check-in history. Unlocked treats can be marked as enjoyed.
- **Prizes:** customize upcoming treats. Editing a mystery chest reveals its contents to the person editing it; this is a personal app, not a password-protected surprise vault.

The first three treats are **15min oil massage**, **a bouteille de grenadine**, and **a book of your choice**. Later defaults are a surprise date, breakfast in bed, and a sweet little adventure; additional milestones use “A surprise just for you” until customized.

There is no sign-in, backend, internet permission, or notification service. Opening the app is the daily login experience. History and prize settings are saved privately on the device; uninstalling or clearing app data removes them. Cloud backup and device transfer are disabled. The clock follows the phone's timezone and date settings. No retroactive check-ins or automatic dose recommendations are provided.

## Verification

Unit tests cover the exact 7 pm opening, midnight closing, duplicate prevention, next-day eligibility, local countdown, and week/year boundaries. Android lint and a debug APK build can be run with the command above.
