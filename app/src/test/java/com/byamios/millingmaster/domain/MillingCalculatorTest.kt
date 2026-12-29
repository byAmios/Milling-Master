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
                teeth = 5,
                cuttingSpeedMMin = 28.0,
                feedPerToothMm = 0.03,
                axialDepthMm = 1.0,
                radialWidthMm = 16.0
            )
        )!!

        assertEquals(557.042, result.rpm, 0.01)
        assertEquals(83.55, result.feedMmMin, 0.02)
        assertEquals(27.98, result.actualCuttingSpeedMMin, 0.02)
        assertEquals(1336.8, result.theoreticalRemovalMm3Min, 0.2)
    }

    @Test
    fun rejectsInvalidCuttingDepthAndWidth() {
        val valid = MillingInput(16.0, 5, 28.0, 0.03, 1.0, 16.0)
        assertNull(MillingCalculator.calculate(valid.copy(axialDepthMm = 0.0)))
        assertNull(MillingCalculator.calculate(valid.copy(axialDepthMm = Double.NaN)))
        assertNull(MillingCalculator.calculate(valid.copy(radialWidthMm = 0.0)))
        assertNull(MillingCalculator.calculate(valid.copy(radialWidthMm = Double.POSITIVE_INFINITY)))
    }

    @Test
    fun rejectsNonPositiveAndNonFiniteInputs() {
        val valid = MillingInput(16.0, 5, 28.0, 0.03, 1.0, 16.0)
        assertNull(MillingCalculator.calculate(valid.copy(diameterMm = 0.0)))
        assertNull(MillingCalculator.calculate(valid.copy(diameterMm = Double.POSITIVE_INFINITY)))
        assertNull(MillingCalculator.calculate(valid.copy(effectiveTeeth = 0)))
        assertNull(MillingCalculator.calculate(valid.copy(cuttingSpeedMMin = Double.NaN)))
        assertNull(MillingCalculator.calculate(valid.copy(feedPerToothMm = -0.01)))
    }
}
