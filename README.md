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
- Materials: construction and stainless steels, cast iron, copper, brass, bronze, aluminium; titanium and heat-resistant alloys are catalogued but have no automatic preset
- User-managed tool catalogue templates: HSS R6M5/R6M5K5 end mills, keyseat, slitting, three-sided disk, cylindrical, angular, T-slot and dovetail cutters; solid-carbide and replaceable-insert face/end/disk cutters
- User-managed catalog data and offline reference materials
- Reference information must identify its source and must not present unverified values as safe machine settings
- Cutter taxonomy, materials and data-entry rules: [docs/TOOL_CATALOG.md](docs/TOOL_CATALOG.md)

## Quick calculator
The main calculator intentionally asks only for the machine, workpiece material, cutter material, cutter diameter and effective tooth count. It uses broad family-level starting values for R6M5 HSS, R6M5K5 HSS-E, VK8 carbide and T15K6 carbide, then selects the available spindle/feed steps for FU 400 R or 6Т13-29. It does not require ap, ae, overhang or tooth geometry for this quick estimate.

These are averaged preliminary values, not manufacturer cutting data. The quick calculator does not validate cutter geometry, coating, exact alloy/temper, engagement, overhang, power or torque. Check the tool maker's data and machine limits before machining.

## Safety boundary
This app is a reference and record-keeping aid. It does not issue unattended, ready-to-run cutting parameters. Any machining data must be checked against the tool manufacturer's documentation, workpiece material specification, machine documentation and competent shop practice before use.

## Build
The GitHub Actions workflow builds a debug APK on pushes and pull requests.

For a local Android Studio build, install Gradle 8.9 and Android SDK Platform 35. This repository currently does not include the Gradle wrapper; configure Android Studio to use the local Gradle 8.9 installation (Settings → Build, Execution, Deployment → Build Tools → Gradle) before syncing.
