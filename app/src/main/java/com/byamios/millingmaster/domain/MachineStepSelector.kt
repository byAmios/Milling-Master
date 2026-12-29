package com.byamios.millingmaster.domain

/**
 * Discrete mechanical settings for FU 400 R.
 * Selection never rounds upward: the returned setting must not exceed the calculated target.
 */
object MachineStepSelector {
    val fu400RpmSteps: List<Double> = listOf(
        28.0, 35.5, 45.0, 56.0, 71.0, 90.0, 112.0, 140.0, 180.0,
        224.0, 280.0, 355.0, 450.0, 560.0, 710.0, 900.0, 1120.0, 1400.0
    )

    val fu400FeedSteps: List<Double> = listOf(
        16.0, 20.0, 25.0, 31.5, 40.0, 50.0, 63.0, 80.0, 100.0,
        125.0, 160.0, 200.0, 250.0, 315.0, 400.0, 500.0, 630.0, 800.0
    )


    /** Confirmed by the user for the 6Т13-29 machine. */
    val machine6T13RpmSteps: List<Double> = listOf(
        31.5, 40.0, 50.0, 63.0, 80.0, 100.0, 125.0, 160.0, 200.0,
        250.0, 315.0, 400.0, 500.0, 630.0, 800.0, 1000.0, 1250.0, 1600.0
    )

    /** Confirmed X/Y feed steps for the 6Т13-29 machine, mm/min. */
    val machine6T13FeedSteps: List<Double> = listOf(
        12.5, 16.0, 20.0, 25.0, 31.5, 40.0, 50.0, 63.0, 80.0, 100.0,
        125.0, 160.0, 200.0, 250.0, 315.0, 400.0, 500.0, 630.0,
        800.0, 1000.0, 1250.0, 1600.0
    )

    /** Normalize Latin/Cyrillic spelling and punctuation before identifying built-in machines. */
    private fun normalizedMachineCode(vararg values: String?): String = values
        .filterNotNull()
        .joinToString(" ")
        .uppercase()
        .replace('Ф', 'F')
        .replace('У', 'U')
        .replace('Т', 'T')
        .replace('Р', 'R')
        .filter(Char::isLetterOrDigit)

    fun isFu400R(name: String?, model: String? = null): Boolean {
        val code = normalizedMachineCode(name, model)
        return code.contains("FU400R") || code.contains("FU400")
    }

    fun is6T13_29(name: String?, model: String? = null): Boolean {
        val code = normalizedMachineCode(name, model)
        return code.contains("6T1329") || code.contains("6T13")
    }

    fun select6T13Rpm(target: Double): Double? =
        selectAtOrBelow(target, machine6T13RpmSteps)

    fun select6T13Feed(target: Double): Double? =
        selectAtOrBelow(target, machine6T13FeedSteps)

    fun selectAtOrBelow(target: Double, steps: List<Double>): Double? {
        if (!target.isFinite() || target <= 0.0 || steps.isEmpty()) return null
        return steps.asSequence()
            .filter { it.isFinite() && it > 0.0 && it <= target }
            .maxOrNull()
    }

    fun selectFu400Rpm(target: Double): Double? =
        selectAtOrBelow(target, fu400RpmSteps)

    fun selectFu400Feed(target: Double): Double? =
        selectAtOrBelow(target, fu400FeedSteps)
}
