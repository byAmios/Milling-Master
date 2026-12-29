package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MillingCalculatorTest {
    @Test
    fun calculatesExampleMillingValues() {
        val result = MillingCalculator.calculate(
            MillingInput(
                diameterMm = 16.0,
                effectiveTeeth = 5,
                cuttingSpeedMMin = 28.0,
                feedPerToothMm = 0.03
            )
        )!!

        assertEquals(557.042, result.rpm, 0.01)
        assertEquals(83.55, result.feedMmMin, 0.02)
        assertEquals(28.0, result.actualCuttingSpeedMMin, 0.001)
    }

    @Test
    fun rejectsNonPositiveAndNonFiniteInputs() {
        val valid = MillingInput(16.0, 5, 28.0, 0.03)
        assertNull(MillingCalculator.calculate(valid.copy(diameterMm = 0.0)))
        assertNull(MillingCalculator.calculate(valid.copy(diameterMm = Double.POSITIVE_INFINITY)))
        assertNull(MillingCalculator.calculate(valid.copy(effectiveTeeth = 0)))
        assertNull(MillingCalculator.calculate(valid.copy(cuttingSpeedMMin = Double.NaN)))
        assertNull(MillingCalculator.calculate(valid.copy(feedPerToothMm = -0.01)))
        assertNull(MillingCalculator.calculate(valid.copy(feedPerToothMm = Double.POSITIVE_INFINITY)))
    }
}
