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
The end-mill quick path asks only for the machine, workpiece material, cutter material, cutter diameter and effective tooth count. The disk and indexable face-mill paths additionally require the cutting width B/ae and axial depth ap because the reference tables depend on engagement. All paths select spindle/feed steps for FU 400 R or 6Т13-29. Tool overhang and detailed tooth geometry are not inputs.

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
- The calculator still does not determine the exact alloy/temper, cutter geometry/coating, effective cutting diameter (Dcap), full-slot/axial-plunge reduction, tool overhang, machine drive power or torque. Special face-mill profiles can display handbook reference cutting power, but this is not a motor/drive capacity calculation. For ball-nose/round-insert cutters, Dcap can differ from nominal D. Use the actual effective tooth count Zc and verify maker data and machine limits before machining.

## Disk and face milling presets

The quick calculator also has a cutter-kind selector:
- Solid three-sided HSS R6M5 disk cutters use intersecting data from Kosovskiy tables 6.34 (fz) and 6.38 (Vc), with material/hardness correction from table 6.43. Automatic lookup is restricted to D63/Z16 (only ap=8, B=5–8 mm, T=100 min), D100/Z20 (B=10–16 mm) and D125/Z22 (B=8–25 mm), using the overlap of tables 6.34 and 6.38. D100/D125 support ap=5/8/15/20 mm. For ap=8, the speed basis uses the deeper ap=10 row; for D63 ap=8 it uses the lower speed from the adjacent ap=5/10 rows. Feed is taken from the lower edge of the corresponding table 6.34 range. D50 is excluded because table 6.38 has no corresponding speed row. The profile is for solid three-sided disks in groove milling against feed, not slitting or cut-off saws.
- Indexable face heads with T15K6 use Kosovskiy table 6.11 at fz=0.08 mm/tooth and exact tabulated B/D and ap cells. Vc and reference cutting power use separate hardness corrections (kV and kN). The tooth-count correction from table 6.11 applies to reference cutting power; the Vc-by-tooth factor from adjacent table 6.10 is not applied. The handbook also gives a separate power correction by corrected cutting-speed band; that factor is applied after Vc is corrected. Assumptions for semi-finishing, 90-degree entry, insert-mounted head, dry cutting and 120-minute tool life are displayed in the result note. The entered Zc is assumed to match the actual working tooth count used by the handbook power correction table.
- VK8/VK6 face-head profiles are limited to gray cast iron table cells from Kosovskiy table 6.12 and the listed D16/V95-family aluminum alloys in table 6.13. Generic or unspecified aluminum grades do not receive this preset. For gray iron, speed and reference power use separate hardness factors, with a separate effective-tooth correction for power; the 90-degree angle correction is applied to both. For the listed aluminum group, the alloy, finishing, angle and insert-grade corrections are applied to speed; reference power uses the tabulated tooth-count and 90-degree-angle factors. The aluminum table's B/D=0.6, ap=1.5 cell is included; other unsupported combinations are rejected. The entered Zc is assumed to match the handbook's physical tooth count.
- NINZ identifies MPC30 as ISO P05–P30 for semi-rough steel milling and describes it as suitable for high cutting speeds with low/moderate feeds. The public NINZ page does not publish numerical Vc/fz/ap values. The MPC30 starting point therefore uses only the lower bounds from ranges explicitly supplied by the user (carbon steel 180 m/min and 0.10 mm/tooth, ap 0.5–3.0 mm; low-alloy steel 150 and 0.10, ap 0.5–2.5 mm; tool/high-alloy steel 110 and 0.08, ap 0.5–2.0 mm). It is explicitly marked in the UI as user-provided preliminary data, not an NINZ recommendation.
- The user must enter D, effective Zc, width B/ae and axial depth ap for disk and face cutters. The calculator does not automatically infer tooth count from physical insert pockets. Where handbook tooth-count corrections are used, it assumes entered Zc is also the physical tooth count; variable-pitch heads may need a distinct actual-tooth input before their reference power can be treated as reliable.

When hardness is not present in the material record, T15K6 and VK6/VK8 face profiles use the lowest speed/power hardness factors in the applicable handbook correction tables; this deliberately gives a lower starting estimate, not a substitute for measuring HB. Disk HSS uses the conservative last supported material/hardness band in table 6.43; grades outside that table's range are not inferred. 

These presets are starting references only. The actual cutter maker's data, insert geometry/chipbreaker, workpiece grade and hardness, coolant, engagement, overhang, machine power/torque and clamping must be checked before cutting. For MPC30, use the NINZ insert/cutter documentation when available.

## Safety boundary
This app is a reference and record-keeping aid. It does not issue unattended, ready-to-run cutting parameters. Any machining data must be checked against the tool manufacturer's documentation, workpiece material specification, machine documentation and competent shop practice before use.

## Build
The GitHub Actions workflow builds a debug APK on pushes and pull requests.

For a local Android Studio build, install Gradle 8.9 and Android SDK Platform 35. This repository currently does not include the Gradle wrapper; configure Android Studio to use the local Gradle 8.9 installation (Settings → Build, Execution, Deployment → Build Tools → Gradle) before syncing.
