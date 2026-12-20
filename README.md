# Bagha 3D — Mobile Survival
A mobile-first 3D survival prototype using Three.js/WebGL. Android packages the same game in a landscape WebView.

## Controls
- Left virtual stick: move.
- FIRE: shoot.
- Desktop: WASD + Space.
- Survive enemy waves, score points and protect your health.

## Builds
GitHub Actions runs on pushes to main and manually from Actions:
- bagha-3d-html5: ZIP of the browser game.
- bagha-3d-android-debug: installable debug APK (not Play Store release-signed).

The game uses Three.js from jsDelivr, so an internet connection is required to load the 3D engine. This is a first playable slice with procedural low-poly characters and scenery; sound, saves, multiplayer and release signing are not included yet.
