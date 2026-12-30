package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SpecialMillingPresetSelectorTest {
    @Test
    fun diskR6m5UsesTable634LowerFeedAtExactGeometry() {
        val preset = SpecialMillingPresetSelector.select(
            kind = MillingCutterKind.SOLID_THREE_SIDE_DISK,
            workpieceDescription = "Сталь 45",
            cutterGrade = "Р6М5",
            diameterMm = 100.0,
            effectiveTeeth = 20,
            widthMm = 18.0,
            axialDepthMm = 20.0
        )!!

        assertEquals(40.0, preset.cuttingSpeedMMin, 0.0)
        assertEquals(0.03, preset.feedPerToothMm, 0.0)
        assertNotNull(preset.calculationNote)
    }

    @Test
    fun diskR6m5AcceptsAnotherExactTableCell() {
        val preset = SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 20", "Р6М5", 63.0, 16, 10.0, 8.0
        )!!

        assertEquals(40.0, preset.cuttingSpeedMMin, 0.0)
        assertEquals(0.04, preset.feedPerToothMm, 0.0)
    }

    @Test
    fun diskR6m5RejectsUnlistedDiameterToothCountAndOperationType() {
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 80.0, 18, 12.0, 8.0
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 18, 12.0, 8.0
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 45", "Р6М5", 100.0, 20, 12.0, 7.0
        ))
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Медь М1", "Р6М5", 100.0, 20, 12.0, 8.0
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
    }

    @Test
    fun genericDiskAndMpc30ProfilesRejectSpecialSteelGrades() {
        assertNull(SpecialMillingPresetSelector.select(
            MillingCutterKind.SOLID_THREE_SIDE_DISK,
            "Сталь 60С2А", "Р6М5", 100.0, 20, 18.0, 20.0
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
    fun t15k6FaceMillUsesTable611AndConservativeCorrections() {
        val preset = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Сталь 45", "Т15К6", 100.0, 6, 40.0, 1.5
        )!!

        val expectedVc = 382.0 * 0.8 * 0.8 * 0.9 * 1.1 * 0.85
        assertEquals(expectedVc, preset.cuttingSpeedMMin, 1e-9)
        assertEquals(0.08, preset.feedPerToothMm, 0.0)
    }

    @Test
    fun vk8AndVk6FaceProfilesUseGrayIronTable() {
        val vk8 = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Чугун СЧ20", "ВК8", 100.0, 8, 40.0, 3.0
        )!!
        val vk6 = SpecialMillingPresetSelector.select(
            MillingCutterKind.INDEXABLE_FACE_MILL,
            "Чугун СЧ20", "ВК6", 100.0, 8, 40.0, 3.0
        )!!

        assertEquals(123.0 * 0.86 * 0.8 * 0.8 * 1.15, vk8.cuttingSpeedMMin, 1e-9)
        assertEquals(123.0 * 0.86 * 0.8 * 0.8 * 1.15 * 1.2, vk6.cuttingSpeedMMin, 1e-9)
        assertEquals(0.18, vk8.feedPerToothMm, 0.0)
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

        assertEquals(724.0 * 0.85 * 0.8 * 0.95, vk8.cuttingSpeedMMin, 1e-9)
        assertEquals(724.0 * 0.85 * 0.8 * 0.95 * 1.2, vk6.cuttingSpeedMMin, 1e-9)
        assertEquals(0.05, vk8.feedPerToothMm, 0.0)
    }
}
