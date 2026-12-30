package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MachineStepSelectorTest {
    @Test
    fun selectsNearestRpmStepWithoutRoundingUp() {
        assertEquals(35.5, MachineStepSelector.selectFu400Rpm(36.0)!!, 0.0)
        assertEquals(28.0, MachineStepSelector.selectFu400Rpm(35.4)!!, 0.0)
        assertEquals(1400.0, MachineStepSelector.selectFu400Rpm(1400.0)!!, 0.0)
        assertEquals(1400.0, MachineStepSelector.selectFu400Rpm(1800.0)!!, 0.0)
        assertNull(MachineStepSelector.selectFu400Rpm(27.9))
    }

    @Test
    fun selectsNearestFeedStepWithoutRoundingUp() {
        assertEquals(125.0, MachineStepSelector.selectFu400Feed(126.0)!!, 0.0)
        assertEquals(125.0, MachineStepSelector.selectFu400Feed(125.0)!!, 0.0)
        assertEquals(800.0, MachineStepSelector.selectFu400Feed(900.0)!!, 0.0)
        assertNull(MachineStepSelector.selectFu400Feed(15.0))
    }

    @Test
    fun rejectsInvalidTargets() {
        assertNull(MachineStepSelector.selectFu400Rpm(Double.NaN))
        assertNull(MachineStepSelector.selectFu400Feed(Double.POSITIVE_INFINITY))
        assertNull(MachineStepSelector.selectAtOrBelow(10.0, emptyList()))
    }

    @Test
    fun selectsConfirmed6T13RpmStepsIncludingHalfRpm() {
        assertEquals(31.5, MachineStepSelector.select6T13Rpm(31.5)!!, 0.0)
        assertEquals(31.5, MachineStepSelector.select6T13Rpm(39.0)!!, 0.0)
        assertEquals(1600.0, MachineStepSelector.select6T13Rpm(1700.0)!!, 0.0)
        assertNull(MachineStepSelector.select6T13Rpm(31.4))
    }

    @Test
    fun selectsConfirmed6T13XYFeedStepsWithoutRoundingUp() {
        assertEquals(12.5, MachineStepSelector.select6T13Feed(12.5)!!, 0.0)
        assertEquals(12.5, MachineStepSelector.select6T13Feed(15.0)!!, 0.0)
        assertEquals(125.0, MachineStepSelector.select6T13Feed(126.0)!!, 0.0)
        assertEquals(1600.0, MachineStepSelector.select6T13Feed(1700.0)!!, 0.0)
        assertNull(MachineStepSelector.select6T13Feed(12.4))
    }

    @Test
    fun containsAllConfirmedGearboxStepsInOrder() {
        assertEquals(
            listOf(28.0, 35.5, 45.0, 56.0, 71.0, 90.0, 112.0, 140.0, 180.0, 224.0, 280.0, 355.0, 450.0, 560.0, 710.0, 900.0, 1120.0, 1400.0),
            MachineStepSelector.fu400RpmSteps
        )
        assertEquals(
            listOf(16.0, 20.0, 25.0, 31.5, 40.0, 50.0, 63.0, 80.0, 100.0, 125.0, 160.0, 200.0, 250.0, 315.0, 400.0, 500.0, 630.0, 800.0),
            MachineStepSelector.fu400FeedSteps
        )
        assertEquals(
            listOf(31.5, 40.0, 50.0, 63.0, 80.0, 100.0, 125.0, 160.0, 200.0, 250.0, 315.0, 400.0, 500.0, 630.0, 800.0, 1000.0, 1250.0, 1600.0),
            MachineStepSelector.machine6T13RpmSteps
        )
        assertEquals(
            listOf(12.5, 16.0, 20.0, 25.0, 31.5, 40.0, 50.0, 63.0, 80.0, 100.0, 125.0, 160.0, 200.0, 250.0, 315.0, 400.0, 500.0, 630.0, 800.0, 1000.0, 1250.0, 1600.0),
            MachineStepSelector.machine6T13FeedSteps
        )
    }

    @Test
    fun respectsEveryStepBoundaryForAllFourTables() {
        val tables = listOf(
            MachineStepSelector.fu400RpmSteps,
            MachineStepSelector.fu400FeedSteps,
            MachineStepSelector.machine6T13RpmSteps,
            MachineStepSelector.machine6T13FeedSteps
        )

        tables.forEach { steps ->
            steps.forEachIndexed { index, step ->
                assertEquals(step, MachineStepSelector.selectAtOrBelow(step, steps)!!, 0.0)
                assertEquals(step, MachineStepSelector.selectAtOrBelow(step + 0.01, steps)!!, 0.0)
                if (index == 0) {
                    assertNull(MachineStepSelector.selectAtOrBelow(step - 0.01, steps))
                } else {
                    assertEquals(steps[index - 1], MachineStepSelector.selectAtOrBelow(step - 0.01, steps)!!, 0.0)
                }
            }
        }
    }

    @Test
    fun recognizesMachineNamesInLatinAndCyrillicVariants() {
        assertEquals(true, MachineStepSelector.isFu400R("FU 400 R"))
        assertEquals(true, MachineStepSelector.isFu400R("ФУ-400 Р"))
        assertEquals(true, MachineStepSelector.is6T13_29("6Т13-29"))
        assertEquals(true, MachineStepSelector.is6T13_29("6T13 29"))
        assertEquals(false, MachineStepSelector.is6T13_29("6Т12-29"))
    }
}
