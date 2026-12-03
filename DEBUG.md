# Running & debugging SeeingU on your PC

There are two ways to see the app on a PC. Use the prototype for fast UI
feedback; use the emulator when you need the real Android build.

---

## A. Instant UI preview (zero install)

The HTML prototype reproduces every screen with mock data.

```powershell
# from the repo root
npx --yes serve -l 5173 prototype
```

Open **http://localhost:5173**. Or just double-click `prototype/index.html`.

- Demo parent PIN: **4321**
- Debug it like any web page: open DevTools (F12) → Console / Elements.

This is **not** the real app — it's a faithful mock so you can review flows and
design without the Android toolchain.

---

## B. The real Android app (emulator)

> This PC currently has **no** Android toolchain installed (no Android Studio,
> SDK, emulator, adb, or JDK). Steps 1–2 are a one-time setup.

### 1. Install Android Studio
Download from https://developer.android.com/studio and install. It bundles the
Android SDK, an emulator, and a JDK — you do **not** need to install Java
separately.

### 2. Open the project
- Launch Android Studio → **Open** → select this `Hackathon` folder.
- Let it finish the **Gradle sync** (first run downloads Gradle 8.11 + the SDK
  packages; this can take several minutes).
- If prompted, install the requested SDK platform (**API 35**) and build tools.

### 3. Create an emulator
- **Device Manager** (right toolbar) → **Add a virtual device** → pick e.g.
  *Pixel 7* → system image **API 34 or 35** → Finish.

### 4. Run
- Pick the emulator in the top device dropdown → press **Run ▶** (Shift+F10).
- The app launches on the "Welcome to SeeingU" mode-selection screen.

### 5. Debug
- **Logcat** (bottom toolbar) shows live logs. Filter by tag:
  - `SeeingU/Service` — foreground service
  - `SeeingU/Listener` — captured notifications
- Set breakpoints in Kotlin and press **Debug 🐞** (Shift+F9).
- Compose previews: open any `*Screen.kt` and use the split/preview pane.

### Command-line / adb (optional)
Android Studio adds `adb` under `%LOCALAPPDATA%\Android\Sdk\platform-tools`. Add
that to PATH, then from the repo root:

```powershell
# build a debug APK (or use ./gradlew.bat if you generate the wrapper)
.\gradlew.bat assembleDebug

# install to the running emulator/device
adb install -r app\build\outputs\apk\debug\app-debug.apk

# stream logs for just this app's tags
adb logcat -s SeeingU/Service SeeingU/Listener

# grant notification access to the child listener (debug build id)
adb shell cmd notification allow_listener com.seeingu.app.debug/com.seeingu.app.service.SeeingUNotificationListener
```

> **Gradle wrapper note:** the wrapper JAR is not committed. Android Studio
> generates it on first sync. To use `gradlew` from the terminal without Studio,
> run `gradle wrapper` once (needs a system Gradle), or build through Studio.

---

## Mode map (what to tap)

| Screen | How to reach it |
|---|---|
| Mode selection | app launch |
| Child setup → PIN | tap *This is my child's phone* |
| Child lock (keypad) | after setup → *Finish & hide app* |
| Child control (stop/wipe) | enter the PIN you set |
| Parent dashboard | *This is my phone* → *Use demo device* |
