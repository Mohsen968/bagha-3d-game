# Bagha 3D

A mobile-first survival game prototype targeting **HTML5** and **Android APK**.

## Current repository status

- Defold project skeleton is in place.
- Main collection and initial input/controller scripts are added.
- GitHub Actions workflow is configured to build HTML5 and Android artifacts.
- The first playable 3D scene, player model, touch joystick, enemies, and combat are the next development milestone.

## Build targets

| Target | Defold platform | Artifact |
|---|---|---|
| Mobile browser | `wasm-web` | HTML5 bundle |
| Android phones | `armv7-android` | Android bundle (APK if packaging/signing configuration permits) |

## Controls planned

- WASD: movement during desktop testing
- Mouse click / Space: fire during desktop testing
- On-screen touch joystick and fire control: mobile

## Cloud builds

Open the **Actions** tab and select **Build Bagha 3D**. The workflow runs on pushes to `main` and can also be started manually with **Run workflow**. Successful builds are uploaded as workflow artifacts.

## Important

This is an early project foundation, not a finished playable game yet. Android signing and the final APK packaging will be verified from the first CI run.