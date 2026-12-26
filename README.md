# Cinejoy TV – Cinejoy on Android TV

Cinejoy TV is a lightweight Android TV application that allows you to access [Cinejoy.pk](https://cinejoy.pk/) directly from your TV.

It uses Android WebView to display the website in fullscreen and is designed for devices such as the Xiaomi Mi Box, Mi TV Stick and other Android TV devices.

## Features
- Fullscreen experience
- TV remote navigation + pointer
- HTML5 video playback support
- Back-button navigation
- Lightweight WebView-based application
- Performance

## Installation

### Build it yourself
1. Download [Android Studio](https://developer.android.com/studio).
2. Clone or download this repository.
3. Open the project in Android Studio.
4. Build the APK using **Build → Build APK(s)**.
5. Find the APK in `app/build/outputs/apk/debug/`.

### Install a prebuilt APK
You can also download a prebuilt APK from the [GitHub Releases](https://github.com/ianslayer36/Cinejoy-on-android-tv/releases).

## Install the APK on your TV

### Method 1: USB
1. Copy the `.apk` file to a USB drive.
2. Connect the USB drive to your TV.
3. Open a file manager on your TV and locate the APK.
4. Open the APK and follow the installation instructions.

*You may need to allow installation from unknown sources in your TV settings.*

### Method 2: ADB
1. Enable Developer Options on your TV.
2. Enable USB debugging or network debugging.
3. Connect your PC to your TV using ADB.
4. Install the APK using this command:

```bash
adb install -r app-debug.apk
```

## Using the app

After installation, Cinejoy TV should appear on your TV's home screen or in your app list.

Open the app and wait for the website to load. The first launch may take a little longer.

### Navigation

You have two ways to navigate:

- **Remote control:** Use the arrow buttons and OK button to navigate normally.
- **Pointer mode:** Hold the OK button for approximately 0.6 seconds to show the pointer. Move it using the arrow buttons.

Pointer mode is useful for interacting with elements that are harder to select with normal remote navigation, such as subtitles and captions.

That's it! Enjoy Cinejoy TV.


## Compatibility
Designed for Android TV devices, including:
- Xiaomi Mi TV Stick
- Xiaomi TV Stick 4K
- Xiaomi Mi Box
- Other Android TV boxes

## Disclaimer
If your Android tv is slow you should go in the appearance settings and enable reduce motion 

Cinejoy TV is an unofficial, independent project and is not affiliated with or endorsed by Cinejoy.pk.

The application only displays the Cinejoy.pk website. All website content belongs to its respective owners.

*This app is vibe-coded there could be allot of faults*
