package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MillingOperatingPointSelectorTest {
    private val copperExample = MillingInput(
        diameterMm = 16.0,
        effectiveTeeth = 5,
        cuttingSpeedMMin = 28.0,
        feedPerToothMm = 0.03
    )

    @Test
    fun recalculatesFeedFromSelectedFu400RpmBeforeSelectingFeedStep() {
        val point = MillingOperatingPointSelector.select(
            input = copperExample,
            spindleRpmSteps = MachineStepSelector.fu400RpmSteps,
            feedMmMinSteps = MachineStepSelector.fu400FeedSteps
        )!!

        assertEquals(557.042, point.theoreticalResult.rpmExact, 0.01)
        assertEquals(450.0, point.selectedSpindleRpm!!, 0.0)
        assertEquals(67.5, point.feedTargetAtSelectedRpm!!, 0.0001)
        assertEquals(63.0, point.selectedResult!!.feedMmMin, 0.0)
        assertEquals(22.619, point.selectedResult.actualCuttingSpeedMMin, 0.01)
        assertEquals(0.028, point.selectedResult.feedMmMin / (point.selectedResult.rpm * 5), 0.000001)
        assertTrue(point.machineLimited)
    }

    @Test
    fun recalculatesFeedFromSelected6T13RpmBeforeSelectingFeedStep() {
        val point = MillingOperatingPointSelector.select(
            input = copperExample,
            spindleRpmSteps = MachineStepSelector.machine6T13RpmSteps,
            feedMmMinSteps = MachineStepSelector.machine6T13FeedSteps
        )!!

        assertEquals(500.0, point.selectedSpindleRpm!!, 0.0)
        assertEquals(75.0, point.feedTargetAtSelectedRpm!!, 0.0001)
        assertEquals(63.0, point.selectedResult!!.feedMmMin, 0.0)
        assertEquals(25.133, point.selectedResult.actualCuttingSpeedMMin, 0.01)
        assertEquals(0.0252, point.selectedResult.feedMmMin / (point.selectedResult.rpm * 5), 0.000001)
        assertTrue(point.machineLimited)
    }

    @Test
    fun blocksWhenNoSpindleStepIsLowEnough() {
        val point = MillingOperatingPointSelector.select(
            input = copperExample.copy(cuttingSpeedMMin = 1.0),
            spindleRpmSteps = MachineStepSelector.fu400RpmSteps,
            feedMmMinSteps = MachineStepSelector.fu400FeedSteps
        )!!

        assertNotNull(point.theoreticalResult)
        assertNull(point.selectedSpindleRpm)
        assertNull(point.selectedResult)
    }

    @Test
    fun blocksWhenNoFeedStepIsLowEnoughAtSelectedSpindleSpeed() {
        val point = MillingOperatingPointSelector.select(
            input = copperExample.copy(feedPerToothMm = 0.0001),
            spindleRpmSteps = MachineStepSelector.fu400RpmSteps,
            feedMmMinSteps = MachineStepSelector.fu400FeedSteps
        )!!

        assertEquals(450.0, point.selectedSpindleRpm!!, 0.0)
        assertTrue(point.feedTargetAtSelectedRpm!! < MachineStepSelector.fu400FeedSteps.first())
        assertNull(point.selectedResult)
    }

    @Test
    fun leavesTargetsUnchangedWhenMachineHasNoConfirmedStepTables() {
        val point = MillingOperatingPointSelector.select(
            input = copperExample,
            spindleRpmSteps = null,
            feedMmMinSteps = null
        )!!

        assertEquals(point.theoreticalResult.rpmExact, point.selectedSpindleRpm!!, 0.000001)
        assertEquals(point.theoreticalResult.feedMmMin, point.selectedResult!!.feedMmMin, 0.000001)
        assertFalse(point.machineLimited)
    }

    @Test
    fun rejectsInvalidMillingInput() {
        assertNull(
            MillingOperatingPointSelector.select(
                input = copperExample.copy(diameterMm = 0.0),
                spindleRpmSteps = MachineStepSelector.fu400RpmSteps,
                feedMmMinSteps = MachineStepSelector.fu400FeedSteps
            )
        )
    }
}
