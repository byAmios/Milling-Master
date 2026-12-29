# Milling Master

Offline Android application for a machinist's reference workflow.

## Target
- Android phone: Xiaomi 14
- UI language: Russian
- Offline-first; no network permission or runtime internet dependency
- Kotlin, Jetpack Compose, Material 3
- Local data persistence uses Room

## Initial scope
- Machine profiles: FSS 400R and 6Т13-29 (editable user records; no unverified technical limits)
- Materials: steel, cast iron, copper, bronze, aluminium
- User-managed tool catalogue: HSS end mills and disk cutters, plus carbide-insert face-milling heads
- User-managed catalog data and offline reference materials
- Reference information must identify its source and must not present unverified values as safe machine settings

## Safety boundary
This app is a reference and record-keeping aid. It does not issue unattended, ready-to-run cutting parameters. Any machining data must be checked against the tool manufacturer's documentation, workpiece material specification, machine documentation and competent shop practice before use.

## Build
Open the project in Android Studio (Hedgehog or newer) and allow Gradle sync. The GitHub Actions workflow builds a debug APK on pushes and pull requests.
