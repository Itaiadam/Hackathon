# SeeingU

A family-awareness Android app with two sides, built from one codebase. **First
version — everything runs on mock data.**

- **Child side** — runs in the background on the child's phone, collects activity
  (WhatsApp + phone notifications in v1; Instagram/Facebook/etc. later), hides its
  launcher icon, and is locked behind a parent PIN. The only actions available on
  the device are *Stop monitoring* and *Delete & wipe all data*.
- **Parent side** — pair with a child device using a code, then view a dashboard
  of collected messages, notifications, and flagged alerts.

> SeeingU is a parental-monitoring tool intended for a parent monitoring their own
> minor child. No real message/notification capture is wired up yet — v1 is a
> skeleton over mock data.

## See it on your PC (no Android install needed)

The fastest way to click through the whole app is the HTML prototype in
[`prototype/index.html`](prototype/index.html). It mirrors every screen with mock
data. Open it directly in a browser, or serve it:

```powershell
npx --yes serve -l 5173 prototype
```

Then open http://localhost:5173. Demo parent PIN: **4321**.

## Run the real Android app

See [`DEBUG.md`](DEBUG.md) for the full setup (Android Studio + emulator + `adb
logcat`). In short: install Android Studio, open this folder, let it sync Gradle,
pick an emulator, and press Run.

### Mock vs. real: two versions, not a setting

The app comes in two Gradle product flavors — pick one from Android Studio's
**Build Variants** panel (or `./gradlew assembleMockDebug` /
`./gradlew assembleRealDebug`):

- **mock** (e.g. `mockDebug`) — always shows the canned demo data. Safe to
  install and demo with no permissions granted. This is what you get by default.
- **real** (e.g. `realDebug`) — reads actual on-device sources where they're
  wired up. Today that's just the call log (needs the "Call log access"
  permission on the child-setup screen); messages, notifications, and the
  wellbeing signals are still mock-backed pending a real capture/sync pipeline.

There's no in-app switch between them — which one you're running shows up as a
read-only "Mock version" / "Real version" chip on the parent dashboard.

## Project layout

```
app/                         Android app (Kotlin + Jetpack Compose)
  src/main/java/com/seeingu/app/
    MainActivity.kt           entry point
    ui/onboarding/            mode selection (child vs parent)
    ui/child/                 setup, permissions, PIN lock, control/wipe
    ui/parent/                pairing + dashboard
    data/model/               data classes
    data/mock/MockData.kt     ALL demo content lives here
    data/repository/          single source of truth (returns mock for now)
    service/                  notification listener + foreground service
    prefs/AppPreferences.kt   mode, parent PIN, wipe (DataStore)
prototype/index.html          interactive HTML prototype (PC preview)
DEBUG.md                      how to run & debug on a PC
```

## What to build next

- Replace `MockData` / `SeeingURepository` with real capture + a sync backend.
- Map notification packages to `Source` in `SeeingUNotificationListener`.
- Hash the parent PIN instead of storing it in plaintext DataStore.
- Real pairing (QR/code exchange) between parent and child devices.
