# App Updater – Android update checker for Google Play, Cafe Bazaar, Myket, GitHub & F-Droid

**English** · [فارسی](README.fa.md) · [العربية](README.ar.md) · [Español](README.es.md)

[![Download APK](https://img.shields.io/badge/Download-APK-2ea44f?logo=android)](https://github.com/amirkhorasani08/app-updater/releases/latest/download/app-updater.apk)
[![Latest release](https://img.shields.io/github/v/release/amirkhorasani08/app-updater)](https://github.com/amirkhorasani08/app-updater/releases/latest)

**App Updater** is a lightweight, free Android app that scans every app installed on your phone, finds where each one came from (Google Play, Cafe Bazaar, Myket, Xiaomi GetApps or a manual APK) and checks for newer versions on **Google Play, Cafe Bazaar, Myket, GitHub Releases, F-Droid and IzzyOnDroid** – all in one list. Update sideloaded and open-source apps with one tap, without visiting each store.

## ⬇️ Download

**[Download App Updater APK](https://github.com/amirkhorasani08/app-updater/releases/latest/download/app-updater.apk)** (Android 7.0+, about 75 KB) – or see all versions on the [Releases page](https://github.com/amirkhorasani08/app-updater/releases).

## Features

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

No Gradle needed: `aapt → javac → d8 → zipalign → apksigner`. See `build.sh` for the required environment variables (JDK 17, Android API 34 `android.jar`, `d8.jar`, `apksigner.jar`, your keystore).

## Author

- GitHub: [@amirkhorasani08](https://github.com/amirkhorasani08)
- X (Twitter): [@amirkhorasani63](https://x.com/amirkhorasani63)

**Keywords:** android app updater, update checker, apk updater, github releases updater, f-droid, izzyondroid, cafe bazaar, myket, google play, check app updates, sideloaded apps, open source android apps
