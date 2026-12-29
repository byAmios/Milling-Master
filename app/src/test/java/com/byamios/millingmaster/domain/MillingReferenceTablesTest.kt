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
        // Between diameters, choose the next smaller diameter column.
        assertEquals(
            0.13,
            MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(19.0, 10.0)!!,
            0.0001
        )
    }

    @Test
    fun returnsNullOutsideReferenceTableDomain() {
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(7.0, 10.0))
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(16.0, 4.0))
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(16.0, 1200.0))
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(8.0, 80.0))
        assertNull(MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(Double.NaN, 10.0))
    }
}
