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
The main calculator asks only for the machine, workpiece material, cutter material, cutter diameter and effective tooth count. It then selects spindle/feed steps for FU 400 R or 6Т13-29. It intentionally does not ask for ap, ae, overhang or tooth geometry.

The calculation formulas are:
- spindle speed: n = 1000 × Vc / (π × D)
- table feed: Vf = n × Zc × fz

The arithmetic and step-selection logic are unit-tested. A requested value is never rounded up: the nearest available spindle/feed setting at or below the calculated target is selected. Feed is recalculated from the selected spindle RPM before the feed step is chosen.

## Limits of the quick estimate
- Material/tool values are preliminary family-level starting points, not manufacturer-specific cutting data.
- T15K6 is only paired with the generic carbon/alloy-steel profile. VK8 is limited to non-ferrous materials and specifically identified gray cast iron. Unsupported combinations produce no automatic preset.
- High-strength/special bronzes, heat-resistant/nickel/titanium alloys, tool/spring/bearing steels and non-gray cast irons are not assigned the generic family profiles.
- HSS and carbide end-mill feed per tooth is capped by the published lower-end diameter bands. For HSS/HSS-E on structural steel and identified gray cast iron, the R6M5 TIZ table's lowest feed value per diameter is also used as an additional conservative cap. These end-mill bands do not constitute insert-head or disk-mill maker data.
- HSS-E currently uses conservative HSS starting values; there is no separate HSS-E table in this quick profile.
- The calculator still does not determine the exact alloy/temper, cutter geometry/coating, effective cutting diameter (Dcap), radial/axial engagement, full-slot/axial-plunge reduction, tool overhang, power or torque. For ball-nose/round-insert cutters, Dcap can differ from nominal D. Use the actual effective tooth count Zc and verify maker data and machine limits before machining.

## Safety boundary
This app is a reference and record-keeping aid. It does not issue unattended, ready-to-run cutting parameters. Any machining data must be checked against the tool manufacturer's documentation, workpiece material specification, machine documentation and competent shop practice before use.

## Build
The GitHub Actions workflow builds a debug APK on pushes and pull requests.

For a local Android Studio build, install Gradle 8.9 and Android SDK Platform 35. This repository currently does not include the Gradle wrapper; configure Android Studio to use the local Gradle 8.9 installation (Settings → Build, Execution, Deployment → Build Tools → Gradle) before syncing.
