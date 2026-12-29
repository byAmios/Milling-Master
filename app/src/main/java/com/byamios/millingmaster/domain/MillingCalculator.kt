package com.byamios.millingmaster.domain

import kotlin.math.PI

/**
 * Pure milling calculations. Cutting data selection is intentionally separate:
 * this class only converts user-supplied parameters into spindle/feed values.
 */
data class MillingInput(
    val diameterMm: Double,
    val effectiveTeeth: Int,
    val cuttingSpeedMMin: Double,
    val feedPerToothMm: Double
)

data class MillingResult(
    val rpmExact: Double,
    val rpm: Double,
    val actualCuttingSpeedMMin: Double,
    val feedMmMin: Double
)

object MillingCalculator {
    fun calculate(input: MillingInput): MillingResult? {
        if (!input.diameterMm.isFinite() || input.diameterMm <= 0.0) return null
        if (input.effectiveTeeth <= 0) return null
        if (!input.cuttingSpeedMMin.isFinite() || input.cuttingSpeedMMin <= 0.0) return null
        if (!input.feedPerToothMm.isFinite() || input.feedPerToothMm <= 0.0) return null
        val rpmExact = 1000.0 * input.cuttingSpeedMMin / (PI * input.diameterMm)
        if (!rpmExact.isFinite() || rpmExact <= 0.0) return null
        val rpm = rpmExact
        val feed = rpm * input.effectiveTeeth * input.feedPerToothMm
        val actualVc = PI * input.diameterMm * rpm / 1000.0
        if (!feed.isFinite() || !actualVc.isFinite()) return null
        return MillingResult(rpmExact, rpm, actualVc, feed)
    }
}
