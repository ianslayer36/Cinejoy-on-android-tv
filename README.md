# Cinejoy TV 1.1

## Remote controls
| Button | Action |
|---|---|
| D-pad on the site | Move the green highlight between links, buttons and posters |
| OK | Select |
| Hold OK (0.6 s), or Menu | Pointer on/off |
| D-pad with pointer on | Move the pointer (hold to speed up, push an edge to scroll). Never reaches the player |
| OK with pointer on | Tap at the pointer |
| D-pad during video, no menu | The player's own seek/volume keys, as before |
| D-pad with a detected menu open | Move through the menu; no seeking or audio switching |
| Back | Pointer off, else leave fullscreen, else close menu / leave player, else previous page |

**Subtitles:** hold OK, point at the CC or gear button, press OK, choose the language, press OK, then press Back to hide the pointer.

## Limits
- Menu detection uses common player markup. For an unrecognised menu, use the pointer.
- Detection inside player iframes needs a reasonably recent Android System WebView. Without it, use the pointer.
- Main-page navigation away from cinejoy.pk / cinejoy.to is blocked (ad redirects). This would also block an external login page.
- Resume position depends on the website.

## Build
Android Studio: File > Open > `CinejoyTV`, wait for Gradle Sync (internet needed once to fetch `androidx.webkit`), then Build > Build APK(s).

Command line (Windows): `gradlew.bat assembleDebug` (macOS/Linux: `./gradlew assembleDebug`). Needs SDK Platform 35 and JDK 17 or newer.

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Install with ADB
1. On the TV: Settings > Device Preferences > About, press OK on Build 7 times, then enable USB/network debugging in Developer options.
2. `adb connect TV_IP:5555` and accept the prompt on the TV.
3. `adb install -r app/build/outputs/apk/debug/app-debug.apk`

If it reports a signature mismatch, the old app was signed on another computer: `adb uninstall com.example.cinejoytv` first (this erases the app's data).

## Test on the TV
Browse rows of posters; play a title; seek; turn subtitles on and off; switch audio; enter and leave fullscreen; press Home and return.
