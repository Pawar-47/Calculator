# Calculator — AgeMaster

An age and date calculator for Android, kept in two separate folders: the app's code, and the
UI it was designed from.

```
Calc_Code/   native Android app — Kotlin, Jetpack Compose, Room, DataStore
Ui/          the HTML screens and the design system they follow
```

## Ui/

The screens as they were designed, one folder each, plus `agemaster_oem_design_system.md`
(colours, type, spacing, components) and the reference screenshots.

| Folder              | Screen                                        |
| ------------------- | --------------------------------------------- |
| `agemaster_home/`   | Home — exact age, lifetime stats, quick tools  |
| `agemaster_tools/`  | Advanced tools and calculators                |
| `agemaster_people/` | Saved profiles and birthdays                  |
| `agemaster_settings/` | Settings and preferences                    |

## Calc_Code/

A single-module Gradle project (`:app`), package `com.example`, application id
`com.aistudio.agemaster.kxzq`.

- `engine/AgeCalculatorEngine.kt` — the calculations: exact age, date difference, add/subtract,
  working days, planetary ages, life stats, milestones, zodiac and generation.
- `ui/screens/` — Compose screens mirroring the HTML in `Ui/`.
- `data/` — Room database for saved profiles, DataStore for preferences.
- `ui/viewmodel/AgeMasterViewModel.kt` — state for the screens.

### Build

Locally, open `Calc_Code/` in Android Studio. On a machine, create `debug.keystore` in
`Calc_Code/` first (AI Studio keeps one locally and it is git-ignored):

```sh
keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"

cd Calc_Code
./gradlew assembleDebug testDebugUnitTest
```

The debug APK is written to `Calc_Code/app/build/outputs/apk/debug/`.

### CI

`.github/workflows/android.yml` builds the debug APK and runs the unit tests on every push to
`main` and every pull request. It creates the debug keystore itself, so nothing key-shaped is
committed. The APK is attached to the run as the `agemaster-debug-apk` artifact; when the build
fails, `agemaster-build-log` holds the log and the job repeats the compiler errors and failing
tests at its end.
