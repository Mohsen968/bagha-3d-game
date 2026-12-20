# InstaSave

A Persian RTL Android Instagram media downloader. The Python runtime and yt-dlp are bundled inside the APK using Chaquopy; no separate server or API key is required.

## Build

GitHub Actions builds a debug APK automatically on pushes to `main`.

Open **Actions → Build Bagha 3D → latest run → Artifacts → instasave-android-debug** and download the ZIP. Extract `app-debug.apk` and install it on Android.

## How downloads work

- yt-dlp runs locally inside the Android app through Chaquopy.
- The app extracts a direct HTTPS media URL and passes it to Android DownloadManager.
- No Instagram password, external downloader server, or API key is requested.
- Supports publicly accessible Instagram posts/Reels when Instagram allows unauthenticated extraction.
- Instagram may rate-limit or block anonymous requests. Private content and login challenges are not bypassed.
- Some multi-part or HLS media may not be downloadable by Android DownloadManager; the app selects a direct HTTP(S) media format when available.

## Build details

- Chaquopy 17.2.0 with Python 3.11
- yt-dlp installed from PyPI at build time
- Android minSdk 24; arm64-v8a and armeabi-v7a

Respect copyright and the creator's rights when saving or reusing media.
