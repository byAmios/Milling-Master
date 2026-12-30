package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.Assert.assertTrue
import kotlin.math.PI

class SpecialMillingPresetSelectorTest {
    @Test
    fun diskR6m5UsesTable634FeedAndTable638SpeedForD100() {
        val preset = SpecialMillingPresetSelector.select(
            kind = MillingCutterKind.SOLID_THREE_SIDE_DISK,
            workpieceDescription = "Сталь 45",
            cutterGrade = "Р6М5",
            diameterMm = 100.0,
            effectiveTeeth = 20,
            widthMm = 12.0,
            axialDepthMm = 20.0,
            hardnessHB = 200
        )!!

        assertEquals(30.0, preset.cuttingSpeedMMin, 0.0)
        assertEquals(0.03, preset.feedPerToothMm, 0.0)
        assertNotNull(preset.calculationNote)
        assertEquals("Косовский, таблицы 6.34, 6.38 и 6.43", preset.sourceLabel)
    }

    @Test
    fun diskR6m5UsesExactAndConservativeCellsForD100AndD125Only() {
        val d100 = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 12.0, 8.0, 200
        )!!
        val d125 = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 125.0, 22, 12.0, 8.0, 200
        )!!

        assertEquals(33.0, d100.cuttingSpeedMMin, 0.0)
        assertEquals(0.04, d100.feedPerToothMm, 0.0)
        assertEquals(32.0, d125.cuttingSpeedMMin, 0.0)
        assertEquals(0.04, d125.feedPerToothMm, 0.0)
    }
    @Test
    fun diskR6m5AppliesHardnessAndChromiumSteelCorrections() {
        val unknownHardness = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 12.0, 15.0
        )!!
        val carbon200 = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 12.0, 15.0, 200
        )!!
        val d100BoundaryWidthReject = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 9.99, 5.0, 200
        )
        assertNull(d100BoundaryWidthReject)
        val carbon170 = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 12.0, 15.0, 170
        )!!
        val chromium170 = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 40Х", "Р6М5", 100.0, 20, 12.0, 15.0, 170
        )!!
        val chromium200 = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 40Х", "Р6М5", 100.0, 20, 12.0, 15.0, 200
        )!!

        assertEquals(33.0 * 0.81, unknownHardness.cuttingSpeedMMin, 1e-9)
        assertEquals(33.0, carbon200.cuttingSpeedMMin, 0.0)
        assertEquals(33.0 * 1.27, carbon170.cuttingSpeedMMin, 1e-9)
        assertEquals(33.0 * 1.08, chromium170.cuttingSpeedMMin, 1e-9)
        assertEquals(33.0 * 0.85, chromium200.cuttingSpeedMMin, 1e-9)
    }

    @Test
    fun diskR6m5RejectsUnlistedGeometryMaterialsAndHardness() {
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 50.0, 14, 8.0, 5.0, 200
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 18.0, 20.0, 200
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 18, 12.0, 8.0, 200
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 12.0, 7.0, 200
        ))
        val d100Ap5 = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 12.0, 5.0, 200
        )!!
        val d125Ap5 = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 125.0, 22, 12.0, 5.0, 200
        )!!
        assertEquals(40.0, d100Ap5.cuttingSpeedMMin, 0.0)
        assertEquals(0.05, d100Ap5.feedPerToothMm, 0.0)
        assertEquals(40.0, d125Ap5.cuttingSpeedMMin, 0.0)
        assertEquals(0.05, d125Ap5.feedPerToothMm, 0.0)
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 60С2А", "Р6М5", 100.0, 20, 12.0, 20.0, 200
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Медь М1", "Р6М5", 100.0, 20, 12.0, 8.0, 200
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 12.0, 8.0, 250
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 12.0, 15.0, 155
        ))
        val d63 = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 20", "Р6М5", 63.0, 16, 6.0, 8.0, 200
        )!!
        assertEquals(33.0, d63.cuttingSpeedMMin, 0.0)
        assertEquals(0.04, d63.feedPerToothMm, 0.0)
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 20", "Р6М5", 63.0, 16, 10.0, 8.0, 200
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 20", "Р6М5", 63.0, 16, 10.0, 5.0, 200
        ))
    }

    @Test
    fun mpc30UsesUserSuppliedLowerStartingRangesBySteelFamily() {
        val carbon = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 45", "MPC30", 100.0, 6, 30.0, 1.5
        )!!
        val alloy = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 40Х", "MPC30", 100.0, 6, 30.0, 2.0
        )!!
        val toolSteel = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Инструментальная сталь У8", "MPC30", 100.0, 6, 30.0, 2.0, 220
        )!!

        assertEquals(180.0, carbon.cuttingSpeedMMin, 0.0)
        assertEquals(0.10, carbon.feedPerToothMm, 0.0)
        assertEquals(150.0, alloy.cuttingSpeedMMin, 0.0)
        assertEquals(0.10, alloy.feedPerToothMm, 0.0)
        assertEquals(110.0, toolSteel.cuttingSpeedMMin, 0.0)
        assertEquals(0.08, toolSteel.feedPerToothMm, 0.0)
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 40Х", "MPC30", 100.0, 6, 30.0, 2.6
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Инструментальная сталь У8", "MPC30", 100.0, 6, 30.0, 2.1, 220
        ))
        assertNotNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 40Х", "MPC30", 100.0, 6, 30.0, 2.5
        ))
        assertNotNull(carbon.calculationNote)
        assertNotNull(carbon.sourceLabel)
    }

    @Test
    fun mpc30RejectsUnknownSteelHeatTreatmentAndOutOfRangeDepth() {
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Инструментальная сталь У8", "MPC30", 100.0, 6, 30.0, 1.0
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 45", "MPC30", 100.0, 6, 30.0, 3.1
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 45", "MPC30", 100.0, 6, 30.0, 2.0, 250
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Алюминий Д16Т", "MPC30", 100.0, 6, 30.0, 2.0
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Нержавеющая сталь", "MPC30", 100.0, 6, 30.0, 2.0, 200
        ))
    }

    @Test
    fun genericDiskAndMpc30ProfilesRejectSpecialSteelGrades() {
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 60С2А", "Р6М5", 100.0, 20, 12.0, 20.0, 200
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 20Х13", "MPC30", 100.0, 6, 40.0, 2.0
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 60С2А", "MPC30", 100.0, 6, 40.0, 2.0
        ))
    }

    @Test
    fun missingHardnessUsesLowestFactorsWithinSupportedRangeForT15K6AndGrayIron() {
        val t15 = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 45", "Т15К6", 100.0, 8, 40.0, 1.5
        )!!
        val t15Vc = 382.0 * 0.8 * 0.8 * 0.9 * 1.1 * 0.85
        assertEquals(t15Vc, t15.cuttingSpeedMMin, 1e-9)
        assertEquals(4.6 * 0.8 * 0.86 * 0.95 * 0.9, t15.referenceCuttingPowerKw!!, 1e-9)

        val cast = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Чугун СЧ20", "ВК8", 100.0, 8, 40.0, 3.0
        )!!
        assertEquals(123.0 * 0.86 * 0.8 * 0.8 * 1.15, cast.cuttingSpeedMMin, 1e-9)
        assertEquals(3.2 * 0.8 * 0.9 * 0.8, cast.referenceCuttingPowerKw!!, 1e-9)
    }

    @Test
    fun t15k6FaceMillUsesToothAndHardnessCorrectionsFromTable611() {
        val preset = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 45", "Т15К6", 100.0, 8, 40.0, 1.5, 200
        )!!

        val expectedVc = 382.0 * 1.0 * 1.0 * 0.8 * 0.9 * 1.1 * 0.85 * 1.0
        assertEquals(expectedVc, preset.cuttingSpeedMMin, 1e-9)
        assertEquals(0.08, preset.feedPerToothMm, 0.0)
        assertEquals(4.6 * 0.8 * 0.9 * 0.9, preset.referenceCuttingPowerKw!!, 1e-9)
    }

    @Test
    fun t15k6FaceMillUsesTable611ToothCoefficientForPowerOnly() {
        val preset = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 45", "Т15К6", 100.0, 14, 40.0, 1.5, 200
        )!!

        val expectedVc = 382.0 * 1.0 * 1.0 * 0.8 * 0.9 * 1.1 * 0.85
        assertEquals(expectedVc, preset.cuttingSpeedMMin, 1e-9)
        assertEquals(4.6 * 1.4 * 0.9 * 0.9, preset.referenceCuttingPowerKw!!, 1e-9)
    }

    @Test
    fun t15k6LowAlloySteelUsesItsOwnMaterialFactor() {
        val preset = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 09Г2С", "Т15К6", 100.0, 8, 40.0, 1.5, 200
        )!!

        val expectedVc = 382.0 * 0.8 * 1.0 * 0.8 * 0.9 * 1.1 * 0.85 * 1.0
        assertEquals(expectedVc, preset.cuttingSpeedMMin, 1e-9)
        assertEquals(4.6 * 0.8 * 0.9 * 0.9, preset.referenceCuttingPowerKw!!, 1e-9)
    }

    @Test
    fun t15k6FaceMillRejectsZOutsideTheHandbookCorrectionTable() {
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 45", "Т15К6", 100.0, 6, 40.0, 1.5, 200
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 45", "Т15К6", 100.0, 12, 40.0, 1.5, 200
        ))
    }

    @Test
    fun vk8AndVk6FaceProfilesUseGrayIronTableAndToothPowerCorrection() {
        val vk8 = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Чугун СЧ20", "ВК8", 100.0, 8, 40.0, 3.0
        )!!
        val vk6 = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Чугун СЧ20", "ВК6", 100.0, 8, 40.0, 3.0
        )!!

        val expectedVc = 123.0 * 0.86 * 0.8 * 0.8 * 1.15
        assertEquals(expectedVc, vk8.cuttingSpeedMMin, 1e-9)
        assertEquals(expectedVc * 1.2, vk6.cuttingSpeedMMin, 1e-9)
        assertEquals(0.18, vk8.feedPerToothMm, 0.0)
        assertEquals(3.2 * 0.8 * 0.9 * 0.8, vk8.referenceCuttingPowerKw!!, 1e-9)
        assertEquals(3.2 * 0.8 * 0.9 * 0.8, vk6.referenceCuttingPowerKw!!, 1e-9)
    }

    @Test
    fun grayIronCuttingSpeedUsesKvHardnessRowSeparatelyFromKNPower() {
        val preset = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Чугун СЧ20", "ВК8", 100.0, 8, 40.0, 3.0, 200
        )!!

        // HB 200 -> about 1961 MPa; conservative kV is min(1.3, 1.1) = 1.1.
        assertEquals(123.0 * 1.1 * 0.8 * 0.8 * 1.15, preset.cuttingSpeedMMin, 1e-9)
    }

    @Test
    fun grayIronReferencePowerUsesSeparateTableHardnessCorrection() {
        val preset = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Чугун СЧ20", "ВК8", 100.0, 8, 40.0, 3.0, 200
        )!!

        assertEquals(3.2 * 0.8 * 0.93 * 0.8, preset.referenceCuttingPowerKw!!, 1e-9)
    }

    @Test
    fun t15k6ReferencePowerUsesCuttingSpeedBandCorrection() {
        val at200 = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 45", "Т15К6", 100.0, 8, 40.0, 1.5, 200
        )!!
        val below200 = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 09Г2С", "Т15К6", 100.0, 8, 40.0, 3.0, 200
        )!!

        val baseAt200 = 382.0 * 0.8 * 0.9 * 1.1 * 0.85
        val baseBelow200 = 356.0 * 0.8 * 0.8 * 0.9 * 1.1 * 0.85
        assertEquals(baseAt200, at200.cuttingSpeedMMin, 1e-9)
        assertEquals(4.6 * 0.8 * 0.9 * 0.9, at200.referenceCuttingPowerKw!!, 1e-9)
        // The 09Г2С factor brings the corrected Vc below 200 m/min.
        assertEquals(baseBelow200, below200.cuttingSpeedMMin, 1e-9)
        assertEquals(8.3 * 0.8 * 0.95 * 0.9, below200.referenceCuttingPowerKw!!, 1e-9)
    }

    @Test
    fun allSpecialCutterProfilesRespectBothMachineStepTables() {
        data class Scenario(
            val name: String,
            val diameter: Double,
            val teeth: Int,
            val preset: QuickMillingPreset
        )

        val scenarios = listOf(
            Scenario(
                "D63 solid disk",
                63.0, 16,
                SpecialMillingPresetSelector.select(
                    MillingCutterKind.SOLID_THREE_SIDE_DISK,
                    "Сталь 20", "Р6М5", 63.0, 16, 6.0, 8.0, 200
                )!!
            ),
            Scenario(
                "D100 solid disk",
                100.0, 20,
                SpecialMillingPresetSelector.select(
                    MillingCutterKind.SOLID_THREE_SIDE_DISK,
                    "Сталь 45", "Р6М5", 100.0, 20, 12.0, 20.0, 200
                )!!
            ),
            Scenario(
                "T15K6 face head",
                100.0, 8,
                SpecialMillingPresetSelector.select(
                    MillingCutterKind.INDEXABLE_FACE_MILL,
                    "Сталь 45", "Т15К6", 100.0, 8, 40.0, 1.5, 200
                )!!
            ),
            Scenario(
                "VK8 gray-iron face head",
                100.0, 8,
                SpecialMillingPresetSelector.select(
                    MillingCutterKind.INDEXABLE_FACE_MILL,
                    "Чугун СЧ20", "ВК8", 100.0, 8, 40.0, 3.0
                )!!
            ),
            Scenario(
                "VK6 aluminum face head",
                100.0, 8,
                SpecialMillingPresetSelector.select(
                    MillingCutterKind.INDEXABLE_FACE_MILL,
                    "Алюминий Д16Т", "ВК6", 100.0, 8, 40.0, 1.5
                )!!
            ),
            Scenario(
                "MPC30 face head",
                100.0, 6,
                SpecialMillingPresetSelector.select(
                    MillingCutterKind.INDEXABLE_FACE_MILL,
                    "Сталь 45", "MPC30", 100.0, 6, 30.0, 1.5
                )!!
            )
        )

        val machines = listOf(
            MachineStepSelector.fu400RpmSteps to MachineStepSelector.fu400FeedSteps,
            MachineStepSelector.machine6T13RpmSteps to MachineStepSelector.machine6T13FeedSteps
        )

        scenarios.forEach { scenario ->
            machines.forEach { (rpmSteps, feedSteps) ->
                val input = MillingInput(
                    diameterMm = scenario.diameter,
                    effectiveTeeth = scenario.teeth,
                    cuttingSpeedMMin = scenario.preset.cuttingSpeedMMin,
                    feedPerToothMm = scenario.preset.feedPerToothMm
                )
                val operatingPoint = MillingOperatingPointSelector.select(
                    input, rpmSteps, feedSteps
                )!!
                val selectedValue = operatingPoint.selectedResult
                val selectedRpmValue = operatingPoint.selectedSpindleRpm

                assertNotNull("${scenario.name}: selected RPM", selectedRpmValue)
                assertNotNull("${scenario.name}: selected result", selectedValue)
                val selected = selectedValue
                    ?: throw AssertionError("${scenario.name}: result must exist for this machine")
                val selectedRpm = selectedRpmValue
                    ?: throw AssertionError("${scenario.name}: RPM must exist for this machine")

                assertTrue(rpmSteps.contains(selectedRpm))
                assertTrue(selected.rpm <= operatingPoint.theoreticalResult.rpmExact + 1e-9)
                assertTrue(feedSteps.contains(selected.feedMmMin))
                assertTrue(
                    selected.feedMmMin <= operatingPoint.feedTargetAtSelectedRpm!! + 1e-9
                )
                assertEquals(
                    selectedRpm * scenario.teeth * scenario.preset.feedPerToothMm,
                    operatingPoint.feedTargetAtSelectedRpm,
                    1e-9
                )
                assertEquals(
                    PI * scenario.diameter * selectedRpm / 1000.0,
                    selected.actualCuttingSpeedMMin,
                    1e-9
                )
                val actualFz = selected.feedMmMin / (selectedRpm * scenario.teeth)
                assertTrue(
                    "${scenario.name}: actual fz exceeded target",
                    actualFz <= scenario.preset.feedPerToothMm + 1e-12
                )
            }
        }
    }

    @Test
    fun everyT15K6FaceTableCellMatchesBookAtFz008() {
        val cases = listOf(
            Triple(0.4, 1.5, 382.0 to 4.6),
            Triple(0.4, 3.0, 356.0 to 8.3),
            Triple(0.4, 5.0, 339.0 to 13.6),
            Triple(0.4, 8.0, 323.0 to 20.8),
            Triple(0.6, 1.5, 352.0 to 6.6),
            Triple(0.6, 3.0, 328.0 to 12.4),
            Triple(0.6, 5.0, 312.0 to 19.7),
            Triple(0.6, 8.0, 298.0 to 30.0),
            Triple(0.8, 1.5, 332.0 to 8.6),
            Triple(0.8, 3.0, 310.0 to 16.1),
            Triple(0.8, 5.0, 295.0 to 25.5),
            Triple(0.8, 8.0, 281.0 to 38.9)
        )
        cases.forEach { (ratio, ap, cell) ->
            val preset = SpecialMillingPresetSelector.select(
                MillingCutterKind.INDEXABLE_FACE_MILL,
                "Сталь 45", "Т15К6", 100.0, 8, ratio * 100.0, ap, 200
            )!!
            val expectedVc = cell.first * 0.8 * 0.9 * 1.1 * 0.85
            val kNBySpeed = if (expectedVc <= 200.0) 0.95 else 0.90
            val expectedPower = cell.second * 0.8 * 1.0 * kNBySpeed * 0.9
            assertEquals("T15K6 B/D=$ratio ap=$ap Vc", expectedVc, preset.cuttingSpeedMMin, 1e-9)
            assertEquals("T15K6 B/D=$ratio ap=$ap N", expectedPower, preset.referenceCuttingPowerKw!!, 1e-9)
        }
    }

    @Test
    fun everyVk8GrayCastIronFaceTableCellMatchesBookAtFz018() {
        val cases = listOf(
            Triple(0.4, 1.5, 137.0 to 1.9),
            Triple(0.4, 3.0, 123.0 to 3.2),
            Triple(0.4, 5.0, 114.0 to 4.7),
            Triple(0.4, 8.0, 106.0 to 6.7),
            Triple(0.6, 1.5, 126.0 to 2.7),
            Triple(0.6, 3.0, 114.0 to 4.6),
            Triple(0.6, 5.0, 105.0 to 6.8),
            Triple(0.6, 8.0, 98.0 to 9.7),
            Triple(0.8, 1.5, 119.0 to 3.5),
            Triple(0.8, 3.0, 107.0 to 6.0),
            Triple(0.8, 5.0, 99.0 to 8.8),
            Triple(0.8, 8.0, 92.0 to 12.6)
        )
        cases.forEach { (ratio, ap, cell) ->
            val preset = SpecialMillingPresetSelector.select(
                MillingCutterKind.INDEXABLE_FACE_MILL,
                "Чугун СЧ20", "ВК8", 100.0, 8, ratio * 100.0, ap, 200
            )!!
            val expectedVc = cell.first * 1.1 * 0.8 * 0.8 * 1.15
            val expectedPower = cell.second * 0.8 * 0.93 * 0.8
            assertEquals("VK8 cast B/D=$ratio ap=$ap Vc", expectedVc, preset.cuttingSpeedMMin, 1e-9)
            assertEquals("VK8 cast B/D=$ratio ap=$ap N", expectedPower, preset.referenceCuttingPowerKw!!, 1e-9)
        }
    }

    @Test
    fun everyVk8D16FaceTableCellMatchesBookAtFz005() {
        val cases = listOf(
            Triple(0.4, 1.5, 724.0 to 1.9),
            Triple(0.4, 3.0, 676.0 to 3.3),
            Triple(0.4, 5.0, 642.0 to 4.9),
            Triple(0.4, 8.0, 612.0 to 7.1),
            Triple(0.6, 1.5, 668.0 to 3.0),
            Triple(0.6, 3.0, 623.0 to 5.1),
            Triple(0.6, 5.0, 592.0 to 7.6),
            Triple(0.6, 8.0, 565.0 to 11.0),
            Triple(0.8, 1.5, 630.0 to 4.1),
            Triple(0.8, 3.0, 588.0 to 7.0),
            Triple(0.8, 5.0, 559.0 to 10.4),
            Triple(0.8, 8.0, 533.0 to 15.0)
        )
        cases.forEach { (ratio, ap, cell) ->
            val preset = SpecialMillingPresetSelector.select(
                MillingCutterKind.INDEXABLE_FACE_MILL,
                "Алюминий Д16Т", "ВК8", 100.0, 8, ratio * 100.0, ap
            )!!
            val expectedVc = cell.first * 0.85 * 0.8 * 0.95
            val expectedPower = cell.second * 0.8 * 0.95
            assertEquals("VK8 D16 B/D=$ratio ap=$ap Vc", expectedVc, preset.cuttingSpeedMMin, 1e-9)
            assertEquals("VK8 D16 B/D=$ratio ap=$ap N", expectedPower, preset.referenceCuttingPowerKw!!, 1e-9)
        }
    }

    @Test
    fun vk8AndVk6FaceProfilesUseAluminiumTable() {
        val vk8 = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Алюминий Д16Т", "ВК8", 100.0, 8, 40.0, 1.5
        )!!
        val vk6 = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Алюминий Д16Т", "ВК6", 100.0, 8, 40.0, 1.5
        )!!

        val expectedVc = 724.0 * 0.85 * 0.8 * 0.95
        assertEquals(expectedVc, vk8.cuttingSpeedMMin, 1e-9)
        assertEquals(expectedVc * 1.2, vk6.cuttingSpeedMMin, 1e-9)
        assertEquals(0.05, vk8.feedPerToothMm, 0.0)
        assertEquals(1.9 * 0.8 * 0.95, vk8.referenceCuttingPowerKw!!, 1e-9)
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Алюминий", "ВК8", 100.0, 8, 40.0, 1.5
        ))
        val sixTenths = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Алюминий Д16Т", "ВК8", 100.0, 8, 60.0, 1.5
        )!!
        assertEquals(668.0 * 0.85 * 0.8 * 0.95, sixTenths.cuttingSpeedMMin, 1e-9)
        assertEquals(3.0 * 0.8 * 0.95, sixTenths.referenceCuttingPowerKw!!, 1e-9)
    }
}
