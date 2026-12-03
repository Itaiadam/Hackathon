# SeeingU

A family-awareness Android app with two sides, built from one codebase. **First
version — everything runs on mock data.**

- **Child side** — runs in the background on the child's phone, collects activity
  (WhatsApp + phone notifications in v1; Instagram/Facebook/etc. later), hides its
  launcher icon, and is locked behind a parent PIN. The only actions available on
  the device are *Stop monitoring* and *Delete & wipe all data*.
- **Parent side** — the parent flow:
  1. Short intro → 2. detailed explanation → 3. registration (phone verification,
  child details, privacy consent) → 4. waiting for the child to approve pairing
  (code / QR) → 5. child home screen with links to everything below.
  6. **Flags / traffic light** — today's flags from the weighted rule engine
  (`FlagRules.kt`), split into concerning and reassuring, with the stage, trend,
  careful wording and a "the light isn't accurate" feedback form.
  7. **Tailored tips** — opens at yellow or red.
  8–10. **At red only:** hobby/profile questionnaire → up to 3 swipeable mentor
  (volunteer) suggestions with match reasons → time slot + safe place → invite
  status → the mentor's post-meeting conclusions and the parent's 2 questions.
  The home screen has a demo switcher (today / green / yellow / red) that replays
  canned days through the same engine, so every screen is reachable.
  The original message/call dashboard is kept as a debug-only "raw data" screen,
  linked from the flags screen.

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
    ui/parent/                parent flow (onboarding, home, flags, tips,
                              questionnaire, mentors, meeting summary) + debug dashboard
    ui/ParentState.kt         parent-side state (derives stage from the flag engine)
    data/model/               data classes, FlagRules.kt, ParentModels.kt
    data/mock/MockData.kt     child-side demo content + today's activity signals
    data/mock/ParentMockData.kt  parent-side copy, tips, mentors, questionnaire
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
