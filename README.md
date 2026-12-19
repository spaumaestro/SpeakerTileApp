# Speaker Tile (HyperOS 4 workaround)

Quick Settings tile: tap once -> audio forced to phone speaker (BT/wired stay connected), tap again -> back to auto/BT.

No background service, no polling, no wakelock. Only `AudioManager` calls on tap.

## Build on GitHub
Upload this zip's contents to a repo, push to `main`. `.github/workflows/build.yml` builds Debug+Release APK -> Actions -> Artifacts -> `app`.

Or local: `./gradlew assembleDebug` (wrapper not included to keep zip small; GitHub Action uses Gradle 8.7 directly).

## Install (one-time, adb)
```bash
adb install -r app-debug.apk
adb shell pm grant com.example.speakertile android.permission.MODIFY_AUDIO_SETTINGS
adb shell pm grant com.example.speakertile android.permission.BLUETOOTH_CONNECT
# Optional: allow tile binding / foreground (not required)
adb shell appops set com.example.speakertile MANAGE_EXTERNAL_STORAGE ignore
```
`MODIFY_AUDIO_SETTINGS` is a normal permission but granting via adb above guarantees it without prompts. `BLUETOOTH_CONNECT` is granted one-time; the tile itself needs no runtime prompt after that.

Add tile: swipe down twice -> pencil -> + -> **Speaker / Bluetooth**.

## Notes / limits
Uses `MODE_IN_CALL + isSpeakerphoneOn` (widely works on Xiaomi/HyperOS to bypass BT SCO/A2DP routing) + `setCommunicationDevice(null)` on Android 12+. If your device ignores that, fallback: disconnect BT SCO via Settings -> still BT stays paired. Report model/firmware.
