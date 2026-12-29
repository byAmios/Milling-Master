package com.byamios.millingmaster.domain

import kotlin.math.PI

/**
 * Separates the requested cutting data from the operating point available on
 * the selected machine. Feed is recalculated from the spindle step actually
 * selected before the machine's feed steps are applied.
 */
data class MillingOperatingPoint(
    val theoreticalResult: MillingResult,
    val selectedSpindleRpm: Double?,
    val feedTargetAtSelectedRpm: Double?,
    val selectedResult: MillingResult?
) {
    val machineLimited: Boolean
        get() = selectedResult != null && (
            selectedResult.rpm < theoreticalResult.rpmExact ||
                (feedTargetAtSelectedRpm != null &&
                    selectedResult.feedMmMin < feedTargetAtSelectedRpm)
            )
}

object MillingOperatingPointSelector {
    /**
     * A null step list means that the machine has no confirmed step table, so
     * the mathematical target is returned unchanged. An empty list means a
     * known table with no usable step below the target, and therefore blocks
     * the operating point.
     */
    fun select(
        input: MillingInput,
        spindleRpmSteps: List<Double>?,
        feedMmMinSteps: List<Double>?
    ): MillingOperatingPoint? {
        val theoretical = MillingCalculator.calculate(input) ?: return null

        val selectedRpm = if (spindleRpmSteps == null) {
            theoretical.rpmExact
        } else {
            MachineStepSelector.selectAtOrBelow(theoretical.rpmExact, spindleRpmSteps)
        }

        val feedTargetAtSelectedRpm = selectedRpm
            ?.let { it * input.effectiveTeeth * input.feedPerToothMm }
            ?.takeIf { it.isFinite() && it > 0.0 }

        val selectedFeed = when {
            feedTargetAtSelectedRpm == null -> null
            feedMmMinSteps == null -> feedTargetAtSelectedRpm
            else -> MachineStepSelector.selectAtOrBelow(feedTargetAtSelectedRpm, feedMmMinSteps)
        }

        val selectedResult = if (selectedRpm != null && selectedFeed != null) {
            val actualVc = PI * input.diameterMm * selectedRpm / 1000.0
            if (actualVc.isFinite() && actualVc > 0.0) {
                theoretical.copy(
                    rpm = selectedRpm,
                    actualCuttingSpeedMMin = actualVc,
                    feedMmMin = selectedFeed
                )
            } else {
                null
            }
        } else {
            null
        }

        return MillingOperatingPoint(
            theoreticalResult = theoretical,
            selectedSpindleRpm = selectedRpm,
            feedTargetAtSelectedRpm = feedTargetAtSelectedRpm,
            selectedResult = selectedResult
        )
    }
}
