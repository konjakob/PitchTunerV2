# PitchTuner

An Android tuner app. It listens to the microphone, finds the pitch of the
sound you play or sing and shows how far it is from the nearest note in
cents. It works for any instrument or voice.

## Features

- **Live pitch detection** from the device microphone (TarsosDSP, FFT-YIN algorithm).
- **Needle display**: a pointer swings left or right across a dial depending
  on how sharp or flat you are (range −50 to +50 cents).
- **Frequency scale**: the dial is labelled with the frequencies (Hz) at
  −50, −25, 0, +25 and +50 cents around the current note.
- **Target rings**: 1 to 5 concentric rings show how close you are. When you
  are inside the tightest tolerance the centre turns green.
- **Note bar**: a horizontal strip of the 12 note names that scrolls to the
  detected note and highlights it.
- **Frequency readout** of the detected pitch in Hz.
- **Settings**:
    - Note naming: German or French names, each with sharps or flats.
    - Reference pitch for A4 (default 440 Hz).
    - The four cent thresholds of the target rings.
- Keeps the screen on while the tuner is open.

## How it works

1. `MainActivity` opens the microphone at 22 050 Hz through TarsosDSP's
   `AudioDispatcher` (see `Microphone.kt`) and attaches a `PitchProcessor`.
2. For every detected pitch, `SoundDetectionHandler` creates a `SoundNote`
   and posts it to the main thread.
3. `SoundNote` computes, relative to the reference pitch `f0`:
    - `n`: the nearest semitone (A4 = 0),
    - `cents`: the deviation from that semitone,
    - `norm`: the note index 0–11 used for the note name.
4. `MainActivity` updates the views:

| View | Purpose |
|------|---------|
| `BackgroundView` | Draws the tick marks of the dial |
| `CentView` | Draws the frequency labels along the dial |
| `DrawView` | The needle; rotated according to the cents |
| `TargetCircle` | The target rings and the green "in tune" dot |
| Note bar (`HorizontalScrollView`) | Scrolls to and highlights the current note |

Detection starts in `onResume` and stops in `onPause`.

### Target rings

How many rings are shown depends on the absolute deviation in cents and the
four thresholds set in the settings (defaults in brackets):

| Deviation | Rings |
|-----------|-------|
| > Ring 1 threshold (40) | 1 |
| > Ring 2 threshold (30) | 2 |
| > Ring 3 threshold (20) | 3 |
| > Ring 4 threshold (10) | 4 |
| ≤ Ring 4 threshold | 5, centre filled green |

## Project structure

```
app/src/main/java/de/envire/jwankel/pitchtuner/
├── MainActivity.kt                         Main screen, audio lifecycle, UI updates
├── UserSettingActivity.kt                  Settings screen
├── NumberPickerPreference.kt               Number picker (1–50) for the ring thresholds
├── PermissionDeclarationDialogFragment.kt  Explains why microphone access is needed
├── Microphone.kt                           Opens the microphone, tries several buffer sizes
├── SoundDetectionHandler.kt                Forwards detected pitches to the UI thread
├── SoundNote.kt                            Pitch → note / cents calculation
├── BackgroundView.kt                       Dial tick marks
├── CentView.kt                             Dial frequency labels
├── DrawView.kt                             Needle
├── TargetCircle.kt                         Target rings
└── AudioProcessing.kt                      Retained-fragment audio approach (currently unused)
```

Resources needed: `layout/activity_main.xml`, `xml/settings.xml`, the note
name arrays (`notes_de_sharp`, `notes_de_flat`, `notes_fr_sharp`,
`notes_fr_flat`) and the strings `need_permission_audio` and
`audio_unavailable`.

## Settings

| Key | Type | Default | Meaning |
|-----|------|---------|---------|
| `prefNoteSystem` | String `"0"`–`"3"` | `"0"` | 0 = German sharp, 1 = German flat, 2 = French sharp, 3 = French flat |
| `prefRefNote` | String (number) | `440` | Reference pitch of A4 in Hz |
| `prefRing1` … `prefRing4` | Int | 40 / 30 / 20 / 10 | Cent thresholds of the target rings |

Changes take effect immediately, without restarting the app.

## Requirements

- Android 8.0 (API 26) or later
- Microphone; the app asks for the `RECORD_AUDIO` permission at runtime

## Building

The app is written in Kotlin and built with Gradle (Kotlin DSL).

| Setting | Value |
|---------|-------|
| `minSdk` | 26 |
| `targetSdk` / `compileSdk` | 36 |
| Android Gradle Plugin | 8.13 |
| Java / JVM target | 11 |

### TarsosDSP

TarsosDSP is not on Maven Central in the version used here. It is included as
a local JAR: put `TarsosDSP-Android-2.4.jar` into `app/libs/` and add this to
`app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(files("libs/TarsosDSP-Android-2.4.jar"))
}
```

Use the **Android** build of TarsosDSP. Only that build contains
`be.tarsos.dsp.io.android.AudioDispatcherFactory`.

### Library versions

With AGP 8.13 and `compileSdk` 36, keep the AndroidX libraries at versions
that support this setup. In `gradle/libs.versions.toml`:

```toml
coreKtx = "1.17.0"
lifecycleRuntimeKtx = "2.9.4"
```

Newer releases (e.g. `core` 1.19) require `compileSdk` 37 and AGP 9.1.

### Theme

`MainActivity` extends `AppCompatActivity`, so the app theme must be an
AppCompat theme, for example:

```xml
<style name="Theme.PitchTuner" parent="Theme.AppCompat.NoActionBar" />
```

### Manifest

```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />

<application android:theme="@style/Theme.PitchTuner" ...>
    <activity android:name=".MainActivity" android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>
    <activity android:name=".UserSettingActivity" />
</application>
```

## Known issues and to-dos

- **Permission loop:** if the user denies the microphone permission, the app
  asks again on every `onResume`. Moving to the Activity Result API would fix
  this.
- **Deprecated APIs:** the code still uses `android.preference.*`,
  `android.app.DialogFragment` and `Display.getMetrics()`. These were kept so
  the Java-to-Kotlin migration needed no other changes. Planned replacements:
  AndroidX Preference, AndroidX Fragment, `WindowMetrics`.
- **Layout from display size:** the custom views compute their geometry from
  the full display size, not from their own size. On edge-to-edge screens
  (target SDK 35+) or in split-screen mode the dial can be slightly off.
- **`AudioProcessing`** is unused and can be removed.

## History

Originally written in Java (2016), migrated to Kotlin in 2026.
