# tuner

A simple Android guitar tuner. It listens to the microphone, finds the pitch of the string being played, and shows how far it is from the target note with an analog-style needle.

- Tunings: Standard, Drop D, Eb Standard, D Standard, Drop C, Open G, DADGAD (pick one in Settings)
- Tap a string button at the bottom to choose the string you are tuning
- The needle covers ±50 cents; centered means in tune

## Build & run

Requirements: Android SDK (compileSdk 35), JDK 17+.

```sh
./gradlew assembleDebug          # build
./gradlew testDebugUnitTest      # unit tests
./gradlew installDebug           # install on a connected device/emulator
```

The app asks for microphone permission on first launch.
