package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MillingReferenceTablesTest {
    @Test
    fun returnsTable623LimitsByWorkpieceAndCutterSubstrate() {
        assertEquals(
            65.0,
            MillingReferenceTables.maximumEndMillAreaProduct(
                8.0,
                EndMillWorkpieceFamily.STEEL_AND_CAST_IRON,
                EndMillSubstrate.HSS
            )!!,
            0.0
        )
        assertNull(
            MillingReferenceTables.maximumEndMillAreaProduct(
                8.0,
                EndMillWorkpieceFamily.STEEL_AND_CAST_IRON,
                EndMillSubstrate.CARBIDE
            )
        )
        assertEquals(
            100.0,
            MillingReferenceTables.maximumEndMillAreaProduct(
                16.0,
                EndMillWorkpieceFamily.STEEL_AND_CAST_IRON,
                EndMillSubstrate.CARBIDE
            )!!,
            0.0
        )
        assertEquals(
            140.0,
            MillingReferenceTables.maximumEndMillAreaProduct(
                16.0,
                EndMillWorkpieceFamily.STEEL_AND_CAST_IRON,
                EndMillSubstrate.HSS
            )!!,
            0.0
        )
        assertEquals(
            1000.0,
            MillingReferenceTables.maximumEndMillAreaProduct(
                63.0,
                EndMillWorkpieceFamily.ALUMINIUM_ALLOY,
                EndMillSubstrate.HSS
            )!!,
            0.0
        )
        assertNull(
            MillingReferenceTables.maximumEndMillAreaProduct(
                16.0,
                EndMillWorkpieceFamily.ALUMINIUM_ALLOY,
                EndMillSubstrate.CARBIDE
            )
        )
        assertNull(
            MillingReferenceTables.maximumEndMillAreaProduct(
                64.0,
                EndMillWorkpieceFamily.ALUMINIUM_ALLOY,
                EndMillSubstrate.HSS
            )
        )
    }

    @Test
    fun selectsConservativeHssAluminiumFeedFromTable626() {
        assertEquals(
            0.19,
            MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(16.0, 10.0)!!,
            0.0001
        )
        // The 50 mm² row is present and cross-checked against the 1992 edition.
        assertEquals(
            0.12,
            MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(16.0, 50.0)!!,
            0.0001
        )
        // Between area rows with a non-monotonic source cell, take the lower
        // feed from the neighboring rows rather than assuming monotonicity.
        assertEquals(
            0.05,
            MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(8.0, 45.0)!!,
            0.0001
        )
        // The D=8 and D=12 cells are 0.03 and 0.06 mm/tooth at ap×ae=65;
        // those cells are blank at 80 and must not be shifted to the next row.
        assertEquals(
            0.03,
            MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(8.0, 65.0)!!,
            0.0001
        )
        assertEquals(
            0.06,
            MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(12.0, 65.0)!!,
            0.0001
        )
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(8.0, 80.0))
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(12.0, 80.0))
        // Restored the D=12 cell at 140 mm².
        assertEquals(
            0.04,
            MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(12.0, 140.0)!!,
            0.0001
        )
        // D=40 and D=63 both use the printed 36...63 mm column.
        assertEquals(
            0.17,
            MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(40.0, 100.0)!!,
            0.0001
        )
        assertEquals(
            0.17,
            MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(63.0, 100.0)!!,
            0.0001
        )
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(64.0, 100.0))
        // Between diameters, use the lower D=16 column for D=19.
        assertEquals(
            0.19,
            MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(19.0, 10.0)!!,
            0.0001
        )
    }

    @Test
    fun appliesKosovskiyFeedCorrectionFactors() {
        // Plane/step/contour: k = 1.0; slot: k = 0.8.
        assertEquals(
            0.10,
            MillingReferenceTables.applyEndMillFeedCorrections(0.10, 2.0, true, false)!!,
            0.0001
        )
        assertEquals(
            0.0448,
            MillingReferenceTables.applyEndMillFeedCorrections(0.10, 4.0, false, true)!!,
            0.0001
        )
        assertEquals(
            0.072,
            MillingReferenceTables.applyEndMillFeedCorrections(0.10, 2.5, true, true)!!,
            0.0001
        )
        assertNull(MillingReferenceTables.applyEndMillFeedCorrections(0.10, 5.01, true, false))
        // Apply the 0.02 HSS minimum when all handbook factors would
        // otherwise reduce fz below the minimum recommendation.
        assertEquals(
            0.02,
            MillingReferenceTables.applyEndMillFeedCorrections(0.03, 5.0, false, true)!!,
            0.0001
        )
        // Carbide callers can supply the separate 0.03 mm/tooth minimum.
        assertEquals(
            0.03,
            MillingReferenceTables.applyEndMillFeedCorrections(0.04, 5.0, false, true, 0.03)!!,
            0.0001
        )
        assertNull(MillingReferenceTables.applyEndMillFeedCorrections(0.10, Double.NaN, true, false))
    }

    @Test
    fun selectsCastIronFeedFromTable624ForBothToolFamilies() {
        // The printed HSS and carbide matrices have matching numeric cells.
        assertEquals(
            0.12,
            MillingReferenceTables.castIronEndMillFeedPerTooth(16.0, 5.0)!!,
            0.0001
        )
        assertEquals(
            0.06,
            MillingReferenceTables.castIronEndMillFeedPerTooth(12.0, 35.0)!!,
            0.0001
        )
        assertEquals(
            0.12,
            MillingReferenceTables.castIronEndMillFeedPerTooth(40.0, 50.0)!!,
            0.0001
        )
        assertNull(MillingReferenceTables.castIronEndMillFeedPerTooth(8.0, 50.0))
        assertEquals(
            0.04,
            MillingReferenceTables.castIronEndMillFeedPerTooth(10.0, 50.0)!!,
            0.0001
        )
        assertNull(MillingReferenceTables.castIronEndMillFeedPerTooth(64.0, 10.0))
    }

    @Test
    fun table628RequiresTheSpecifiedCoolantCondition() {
        assertEquals(true, MillingReferenceTables.isTable628CoolantSupported("СОЖ"))
        assertEquals(false, MillingReferenceTables.isTable628CoolantSupported("Без СОЖ"))
        assertEquals(false, MillingReferenceTables.isTable628CoolantSupported("Воздух"))
    }

    @Test
    fun looksUpHssStructuralSteelSpeedFromTable628Conservatively() {
        assertEquals(
            54.0,
            MillingReferenceTables.hssEndMillStructuralSteelBaseVc(0.10, 0.02)!!,
            0.0001
        )
        assertEquals(
            30.0,
            MillingReferenceTables.hssEndMillStructuralSteelBaseVc(0.30, 0.05)!!,
            0.0001
        )
        assertNull(MillingReferenceTables.hssEndMillStructuralSteelBaseVc(0.05, 0.04))
        assertNull(MillingReferenceTables.hssEndMillStructuralSteelBaseVc(1.1, 0.10))
        assertNull(MillingReferenceTables.hssEndMillStructuralSteelBaseVc(0.5, 0.30))
    }

    @Test
    fun appliesTable628SteelGroupHardnessCrustDiameterAndToolLifeFactors() {
        assertEquals(
            100.0,
            MillingReferenceTables.correctHssStructuralSteelVc(
                baseVc = 100.0,
                steelGroupFactor = 1.0,
                hardnessHB = 207,
                surfaceHasCrust = false,
                cutterDiameterMm = 16.0,
                toolLifeMinutes = 60
            )!!,
            0.0001
        )
        assertEquals(
            23.5008,
            MillingReferenceTables.correctHssStructuralSteelVc(
                baseVc = 54.0,
                steelGroupFactor = 0.8,
                hardnessHB = 207,
                surfaceHasCrust = true,
                cutterDiameterMm = 5.0,
                toolLifeMinutes = 100
            )!!,
            0.0001
        )
        assertNull(MillingReferenceTables.correctHssStructuralSteelVc(
            50.0, 1.0, 100, false, 16.0, 60
        ))
        assertNull(MillingReferenceTables.correctHssStructuralSteelVc(
            50.0, 1.0, 207, false, 40.0, 60
        ))
        assertNull(MillingReferenceTables.correctHssStructuralSteelVc(
            50.0, 1.0, 207, false, 9.0, 60
        ))
        assertNull(MillingReferenceTables.correctHssStructuralSteelVc(
            50.0, 1.0, 207, false, 14.0, 60
        ))
        assertNull(MillingReferenceTables.correctHssStructuralSteelVc(
            50.0, 1.0, 207, false, 28.0, 60
        ))
        assertEquals(
            50.0,
            MillingReferenceTables.correctHssStructuralSteelVc(
                50.0, 1.0, 207, false, 10.0, 60
            )!!,
            0.0001
        )
        assertEquals(
            55.0,
            MillingReferenceTables.correctHssStructuralSteelVc(
                50.0, 1.0, 207, false, 32.0, 60
            )!!,
            0.0001
        )
        assertNull(MillingReferenceTables.correctHssStructuralSteelVc(
            50.0, 1.0, 207, false, 16.0, 45
        ))
    }

    @Test
    fun returnsNullOutsideReferenceTableDomain() {
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(7.0, 10.0))
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(16.0, 4.0))
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(16.0, 1200.0))
        // At D=8, the 65 mm² cell exists but the adjacent 80 mm² cell is
        // blank. The lookup must not bridge that missing reference value.
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(8.0, 75.0))
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(Double.NaN, 10.0))
    }
}
