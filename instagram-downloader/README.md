# InstaSave

A small Persian RTL Android Instagram media downloader client, built with a WebView UI and a native Android DownloadManager bridge.

## Build

GitHub Actions builds a debug APK automatically on pushes to `main`.

Open **Actions → Build Bagha 3D → latest run → Artifacts → instasave-android-debug** and download the ZIP. Extract `app-debug.apk` and install it on Android.

## Download service setup

The app is a client for a Cobalt API instance. It intentionally does not hard-code or abuse a public third-party instance. The Cobalt project states that its hosted API is protected and not intended for use by third-party projects without explicit permission. Configure an instance that you host yourself or have permission to use in the app's settings.

Cobalt API documentation: https://github.com/imputnet/cobalt/blob/main/docs/api.md

The first version accepts Instagram post and Reel URLs and handles Cobalt `tunnel`, `redirect`, and `picker` responses. It supports publicly accessible content only. It does not ask for Instagram credentials or bypass private-account restrictions.

## Notes

- This is a debug APK for testing, not a Play Store release.
- The API instance must allow requests from the app's WebView origin (CORS).
- Downloads are handed to Android DownloadManager and saved in the Downloads folder.
- Respect copyright and the creator's rights when saving or reusing media.
