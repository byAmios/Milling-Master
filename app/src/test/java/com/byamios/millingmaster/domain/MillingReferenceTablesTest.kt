package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MillingReferenceTablesTest {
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
