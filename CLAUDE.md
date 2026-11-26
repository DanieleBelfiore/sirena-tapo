# Sirena Tapo

Minimal Android app: turns the Tapo intrusion notification into a looping alarm with a red screen.

## Stack

- Plain Java plus the bare Android SDK tools (`aapt2`, `javac`, `d8`, `apksigner`), no Gradle.
  - Why: the owner's stack standard covers web projects only. Five small classes need no build system or dependencies.
- minSdk 34, targetSdk 36 (Pixel 10 Pro, Android 16+).

## Commands

- `./test.sh`: filter self-check, runs on the Mac with no Android device.
- `./build.sh`: builds `build/sirena-tapo.apk`, signed with `~/.android/debug.keystore` (created if missing).

## Rules

- The app only reads notifications: never cancel or modify the Tapo one.
- The match logic lives in `AlarmFilter` (pure Java, tested). Any change starts with a test in `test/AlarmFilterTest.java`.
- Keep it minimal: no settings, no log screen (owner's choice, 2026-11-26).
- Release APKs are built locally and signed with the debug key of the owner's Mac (`~/.android/debug.keystore`).
  - Keep that file: an APK signed with another key cannot update the installed app.
  - CI builds with a throwaway key only to check the build.

## Tests and coverage (deviation)

- No coverage gate, unlike the usual 80% floor.
  - Why: the only pure logic is `AlarmFilter`, and `test/AlarmFilterTest.java` covers all of its branches.
  - The rest (`Siren`, the activities, the listener) only calls Android APIs. Testing it needs a device or an emulator, which is not worth it at this size.
- Android behaviour is checked by hand on a phone: "Prova la sirena", then a real Tapo intrusion with the phone locked.
