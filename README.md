# Milling Master

Offline Android application for a machinist's reference workflow.

## Target
- Android phone: Xiaomi 14
- UI language: Russian
- Offline-first; no network permission or runtime internet dependency
- Kotlin, Jetpack Compose, Material 3
- Local data persistence uses Room

## Initial scope
- Machine profiles: FU 400 R and 6Т13-29 (editable user records; no unverified technical limits)
- Materials: steel, cast iron, copper, bronze, aluminium
- User-managed tool catalogue: HSS end mills and disk cutters, plus carbide-insert face-milling heads
- User-managed catalog data and offline reference materials
- Reference information must identify its source and must not present unverified values as safe machine settings

## Safety boundary
This app is a reference and record-keeping aid. It does not issue unattended, ready-to-run cutting parameters. Any machining data must be checked against the tool manufacturer's documentation, workpiece material specification, machine documentation and competent shop practice before use.

## Build
The GitHub Actions workflow builds a debug APK on pushes and pull requests.

For a local Android Studio build, install Gradle 8.9 and Android SDK Platform 35. This repository currently does not include the Gradle wrapper; configure Android Studio to use the local Gradle 8.9 installation (Settings → Build, Execution, Deployment → Build Tools → Gradle) before syncing.
