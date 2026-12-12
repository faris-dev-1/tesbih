# Tasbih

A native Kotlin and Jetpack Compose dhikr counter for Android 8.0 and later. The counter, library, themes, feedback, and activity history work offline.

## Build and test

Open this directory in Android Studio. Install Android SDK Platform 35 and Build Tools 35.0.0. Use a JDK 17 or 21 Gradle runtime. On Windows, run:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest assembleDebugAndroidTest
.\gradlew.bat connectedDebugAndroidTest
```

The second command requires an API 26+ emulator or test device. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. For a Play release, generate a signed app bundle using your upload key.

The project uses compile and target SDK 35. The December 2026 Compose BOM selects Compose UI 1.13.1, whose AAR declares a minimum compile SDK of 37.1 and AGP 9.1.0. The project pins BOM 2025.06.01 for SDK 35 compatibility.

## Service configuration

- **Firebase** — Register `com.tasbihpro.app` with Firebase. Add the SHA-1 and SHA-256 fingerprints for each sign-in build, including the Play app-signing certificate. Enable Google sign-in, create a Firestore database, and deploy [the included owner-only rules](firestore.rules). Download the updated `google-services.json` to `app/google-services.json`. The Google Services plugin supplies `default_web_client_id` from the web OAuth client.
- **AdMob** — The default app ID and banner ID are Google's Android test IDs. Supply `ADMOB_APP_ID` and `ADMOB_BANNER_ID` as Gradle properties for distribution. Configure the privacy messages in AdMob. The app uses UMP consent status before requesting a banner.
- **Google Play Billing** — Activate a one-time, non-consumable product with ID `remove_ads_forever` and an available purchase option. Upload a signed build to an internal track and test purchase, acknowledgement, and restore with a license tester.
- **Sound assets** — Four original Ogg Vorbis samples are bundled in `app/src/main/res/raw/`: `bead_wood.ogg`, `soft_click.ogg`, `water_drop.ogg`, and `bell_chime.ogg`. Replace those files under the same names to change the sound set.

## Counter and sync behavior

An accepted tap commits the counter, lap state, and dated log entry in one Room transaction. A paused target ignores additional taps until **Next lap** or **Undo**. In auto-loop mode, Undo immediately after completion restores the previous lap at target minus one. Archiving keeps historical activity.

Private mode hides identifying details and exact counts on the counter. Focus mode removes navigation and secondary controls. Choose a wallpaper and adjust its dimmer in **Settings → Appearance**. Counter text over photos has a separate contrast backing.

Sync runs on demand and periodically when connected. The signed-in user's Firestore documents live under `users/{uid}/dhikrs` and `users/{uid}/logs`. Dhikr state uses last-write-wins timestamps and immutable log entries use UUIDs for deduplication. Concurrent offline edits to the same dhikr can therefore yield a winning counter snapshot alongside a history containing taps from both devices. Device clocks determine the winner. Daily totals use the local calendar date recorded at tap or undo time. Weekly bars begin on Monday.
