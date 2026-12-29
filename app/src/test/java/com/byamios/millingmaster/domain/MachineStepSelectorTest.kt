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
}
