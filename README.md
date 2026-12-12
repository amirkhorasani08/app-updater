# App Updater – update checker for Android & Windows (Google Play, Cafe Bazaar, Myket, GitHub, F-Droid, Soft98, YasDL)

**English** · [فارسی](README.fa.md) · [العربية](README.ar.md) · [Español](README.es.md)

[![Download APK](https://img.shields.io/badge/Download-APK-2ea44f?logo=android)](https://github.com/amirkhorasani08/app-updater/releases/latest/download/app-updater.apk)
[![Download Windows EXE](https://img.shields.io/badge/Download-Windows%20EXE-0078D6?logo=windows)](https://github.com/amirkhorasani08/app-updater/releases/latest/download/app-updater-windows.exe)
[![Latest release](https://img.shields.io/github/v/release/amirkhorasani08/app-updater)](https://github.com/amirkhorasani08/app-updater/releases/latest)

**App Updater** is a lightweight, free Android app that scans every app installed on your phone, finds where each one came from (Google Play, Cafe Bazaar, Myket, Xiaomi GetApps or a manual APK) and checks for newer versions on **Google Play, Cafe Bazaar, Myket, GitHub Releases, F-Droid and IzzyOnDroid** – all in one list. Update sideloaded and open-source apps with one tap, without visiting each store.

## ⬇️ Download

- 📱 **Android:** [app-updater.apk](https://github.com/amirkhorasani08/app-updater/releases/latest/download/app-updater.apk) (Android 7.0+, about 75 KB)
- 🪟 **Windows 10/11:** [app-updater-windows.exe](https://github.com/amirkhorasani08/app-updater/releases/latest/download/app-updater-windows.exe) (portable, no install needed)

All versions: [Releases page](https://github.com/amirkhorasani08/app-updater/releases).

## 🪟 Windows version

A portable `.exe` for Windows 10/11 with a **Persian (RTL) interface**. It reads every installed program (name and version) from the registry – HKLM and HKCU `Uninstall` keys, including `WOW6432Node` – and looks for a newer version in this fixed order, stopping at the first source that has one:

1. **Soft98** (soft98.ir)
2. **YasDL** (yasdl.com)
3. **Mihan Download** (mihandownload.com)
4. **GitHub Releases**

An option in Settings searches all four sources instead.

- Each program shows the four source icons: colored = that source has a newer version, grey = not newer / not found.
- **Update button:** for Soft98, YasDL and Mihan Download it opens that site's download page in your browser. For GitHub you can **download inside the app**: it picks the Windows file of the release (exe, msi or zip, x64 preferred), lets you choose when there are several, saves it to your *Downloads* folder with a progress bar and opens the folder – it never runs the installer by itself. "Open release page" is always there too.
- Rescan button, search box, "updates only" filter, right-click to set a program's GitHub repo (`owner/repo`).
- Settings: sources on/off, search all sources, system components, parallel checks, optional GitHub token. Guide and About included.
- Soft98 and YasDL show a captcha page to IPs outside Iran; if you use a VPN and see that note, turn it off for those two sources.
- Built automatically by GitHub Actions (`.github/workflows/windows.yml`, Python + PySide6 + PyInstaller on `windows-latest`). Source: [`windows/`](windows/).

## Android features

- 🔎 **One scan for all apps** – detects the install source of every installed app.
- 🏪 **Six sources** – Google Play, Cafe Bazaar, Myket, GitHub Releases, F-Droid, IzzyOnDroid.
- 🎨 **Clear icons** – each app shows the icons of the sources it is on: colored = update available, grey = up to date.
- ⚡ **Smart order** – checks Google Play, then Cafe Bazaar and Myket; only if the app is in none of them, it checks GitHub, F-Droid and IzzyOnDroid.
- 📦 **One-tap install** – downloads and installs APKs from GitHub, F-Droid and IzzyOnDroid; opens Play, Bazaar or Myket for store apps.
- 🆕 **New-app detection** – rescan flags apps installed since the last scan.
- 💾 **Keeps results** – no full rescan after changing language or returning from an install; only changed apps are re-checked.
- 🗂️ **~5,000 open-source apps mapped** to their GitHub repos (from F-Droid and IzzyOnDroid metadata); set any repo yourself with a long press.
- 🌐 **4 languages** – Persian (default), Arabic, English, Spanish, with RTL support.
- 🔒 **Private** – no account, no ads, no tracking.

## How to use

1. Install the APK and open App Updater; the first scan starts automatically.
2. Look at the icons next to each app – a colored icon means a newer version is on that source.
3. Tap the icon to update: GitHub/F-Droid/Izzy download and install directly; Play/Bazaar/Myket open the store page.
4. Use the filters: All, Updates, On GitHub, Sideloaded, New.
5. Long-press an app to set or fix its GitHub repo (`owner/repo`).
6. Settings: search all sources (on by default), show system apps, optional GitHub token, Guide and About.
7. The 🌐 button at the top changes the language.

> A "signature" error means the app was installed from a different source; update it from that same source.

## How it works

- **Google Play**: listing read through a small Cloudflare Worker (`worker/play.js`) so it works where Google blocks the phone's IP; direct fallback.
- **Cafe Bazaar / Myket**: `softwareVersion` from the public app page.
- **GitHub**: latest release via the `/releases/latest` redirect (no API rate limit) and its APK assets.
- **F-Droid / IzzyOnDroid**: their public package APIs.

## Build

Android – no Gradle needed: `aapt → javac → d8 → zipalign → apksigner`. See `build.sh` for the required environment variables (JDK 17, Android API 34 `android.jar`, `d8.jar`, `apksigner.jar`, your keystore).

Windows – `pip install -r windows/requirements.txt`, then `pyinstaller --onefile --windowed --icon windows/assets/icon.ico windows/app_updater.py` (or just push: the workflow builds the EXE and attaches it to each release).

## Author

- GitHub: [@amirkhorasani08](https://github.com/amirkhorasani08)
- X (Twitter): [@amirkhorasani63](https://x.com/amirkhorasani63)

**Keywords:** windows app updater, windows software update checker, soft98, yasdl, mihandownload, portable exe updater, github releases downloader, android app updater, update checker, apk updater, github releases updater, f-droid, izzyondroid, cafe bazaar, myket, google play, check app updates, sideloaded apps, open source android apps
