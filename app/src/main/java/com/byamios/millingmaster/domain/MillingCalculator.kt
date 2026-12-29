package com.byamios.millingmaster.domain

import kotlin.math.PI
import kotlin.math.roundToInt

/**
 * Pure milling calculations. Cutting data selection is intentionally separate:
 * this class only converts user-supplied parameters into spindle/feed values.
 */
data class MillingInput(
    val diameterMm: Double,
    val teeth: Int,
    val cuttingSpeedMMin: Double,
    val feedPerToothMm: Double,
    val axialDepthMm: Double,
    val radialWidthMm: Double
)

data class MillingResult(
    val rpmExact: Double,
    val rpm: Int,
    val actualCuttingSpeedMMin: Double,
    val feedMmMin: Double,
    val theoreticalRemovalMm3Min: Double
)

object MillingCalculator {
    fun calculate(input: MillingInput): MillingResult? {
        if (!input.diameterMm.isFinite() || input.diameterMm <= 0.0) return null
        if (input.teeth <= 0) return null
        if (!input.cuttingSpeedMMin.isFinite() || input.cuttingSpeedMMin <= 0.0) return null
        if (!input.feedPerToothMm.isFinite() || input.feedPerToothMm <= 0.0) return null
        if (!input.axialDepthMm.isFinite() || input.axialDepthMm <= 0.0) return null
        if (!input.radialWidthMm.isFinite() || input.radialWidthMm <= 0.0) return null

        val rpmExact = 1000.0 * input.cuttingSpeedMMin / (PI * input.diameterMm)
        if (!rpmExact.isFinite() || rpmExact > Int.MAX_VALUE) return null
        val rpm = rpmExact.roundToInt().coerceAtLeast(1)
        val feed = rpm * input.teeth * input.feedPerToothMm
        val actualVc = PI * input.diameterMm * rpm / 1000.0
        val removal = input.radialWidthMm * input.axialDepthMm * feed

        if (!feed.isFinite() || !actualVc.isFinite() || !removal.isFinite()) return null
        return MillingResult(rpmExact, rpm, actualVc, feed, removal)
    }
}
