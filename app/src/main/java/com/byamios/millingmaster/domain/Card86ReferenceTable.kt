package com.byamios.millingmaster.domain

/**
 * Card 86, "Общемашиностроительные нормативы времени и режимов резания",
 * Part II (1990), pages 224–227.
 *
 * The table is specifically for HSS end mills on copper/aluminium alloy
 * groups. It provides reference cutting speed and cutting power. Feed per
 * tooth is an input taken separately from card 79/80 or the tool maker.
 *
 * Rows are strict: diameter band, nominal tooth count, axial width B and
 * radial depth t must match the printed table. No extrapolation is performed.
 */
enum class Card86ToolGrade(val factor: Double) {
    R6M5_OR_R12(1.0),
    R6M3(0.90)
}

data class Card86Input(
    val diameterMm: Double,
    val effectiveTeeth: Int,
    /** Width B, measured parallel to the cutter axis, mm. */
    val widthMm: Double,
    /** Depth t, measured perpendicular to the cutter axis, mm. */
    val depthMm: Double,
    /** Verified feed per tooth from card 79/80 or the cutter maker, mm/tooth. */
    val feedPerToothMm: Double,
    /** Exact workpiece alloy grade printed in the card 86 material groups. */
    val workpieceGrade: String,
    /** Tool material must be R6M5, R12 or R6M3 as listed by card 86. */
    val toolGrade: String,
    val toolLifeMinutes: Int = 60,
    val surfaceHasCrust: Boolean = false,
    val coolantUsed: Boolean = true
)

data class Card86Result(
    val position: Int,
    val diameterBandMm: Double,
    val normativeTeeth: Int,
    val normativeWidthMm: Double,
    val normativeDepthMm: Double,
    val feedLimitMm: Double,
    val baseCuttingSpeedMMin: Double,
    val baseCuttingPowerKw: Double,
    val materialFactor: Double,
    val toolFactor: Double,
    val toolLifeFactor: Double,
    val widthFactor: Double,
    val surfaceFactor: Double,
    val coolantFactor: Double,
    val cuttingSpeedMMin: Double,
    val cuttingPowerKw: Double
)

object Card86ReferenceTable {
    private data class AlloyGroup(
        val factor: Double,
        val grades: List<String>
    )

    private data class Cell(
        val cuttingSpeedMMin: Double,
        val cuttingPowerKw: Double
    )

    private data class Row(
        val position: Int,
        val diameterLimitMm: Double,
        val teeth: Int,
        val widthLimitMm: Double,
        val depthLimitMm: Double,
        val cells: List<Cell>
    )

    private val alloyGroups = listOf(
        AlloyGroup(0.80, listOf("БРАЖН1044", "БРОС1010", "АК4", "АК6", "АК8")),
        AlloyGroup(1.00, listOf("АЛ2", "АЛ4", "АЛ5")),
        AlloyGroup(1.25, listOf("Д1", "Д20", "АЛ9", "Д16")),
        AlloyGroup(1.40, listOf("В93", "В95", "АЛ8", "АЛ19")),
        AlloyGroup(1.70, listOf("МЛ5", "МА14", "АМЦ")),
        AlloyGroup(2.20, listOf("АМГ", "АМГ6", "МА2"))
    )

    private fun normalized(value: String): String =
        value.uppercase().filter(Char::isLetterOrDigit)

    /** Returns null for pure copper and alloy grades not listed in card 86. */
    fun materialFactor(workpieceGrade: String): Double? {
        val grade = normalized(workpieceGrade)
        if (grade.isBlank()) return null
        return alloyGroups.firstOrNull { group ->
            group.grades.any { grade == normalized(it) }
        }?.factor
    }

    fun toolGradeFactor(toolGrade: String): Double? {
        // Require a complete grade token: Р6М5К5 is not the Р6М5 grade
        // listed in card 86 and must not be accepted by substring matching.
        val value = toolGrade.uppercase()
        val r6m5OrR12 = Regex("""(^|[^А-ЯЁA-Z0-9])(Р6М5|Р12)(?=$|[^А-ЯЁA-Z0-9])""")
        val r6m3 = Regex("""(^|[^А-ЯЁA-Z0-9])Р6М3(?=$|[^А-ЯЁA-Z0-9])""")
        return when {
            r6m5OrR12.containsMatchIn(value) -> 1.0
            r6m3.containsMatchIn(value) -> 0.90
            else -> null
        }
    }

    private val feedLimitsSmallDiameter = listOf(0.02, 0.06, 0.10, 0.15)
    private val feedLimitsLargeDiameter = listOf(0.04, 0.08, 0.15, 0.25)

    private fun row(
        position: Int,
        diameterLimit: Double,
        teeth: Int,
        widthLimit: Double,
        depthLimit: Double,
        vararg values: Double
    ): Row {
        require(values.size == 8) { "Card 86 row must contain four speed/power pairs" }
        return Row(
            position = position,
            diameterLimitMm = diameterLimit,
            teeth = teeth,
            widthLimitMm = widthLimit,
            depthLimitMm = depthLimit,
            cells = (0 until 4).map { index ->
                Cell(values[index * 2], values[index * 2 + 1])
            }
        )
    }

    private val rows = listOf(
        row(1, 6.0, 3, 5.0, 1.5, 77.0, 0.08, 62.0, 0.14, 56.0, 0.18, 51.0, 0.22),
        row(2, 6.0, 3, 5.0, 3.0, 60.0, 0.11, 48.0, 0.19, 44.0, 0.25, 40.0, 0.31),
        row(3, 6.0, 3, 5.0, 5.0, 50.0, 0.14, 40.0, 0.25, 37.0, 0.33, 34.0, 0.40),

        row(4, 8.0, 3, 5.0, 1.5, 125.0, 0.10, 100.0, 0.17, 91.0, 0.22, 84.0, 0.28),
        row(5, 8.0, 3, 5.0, 4.0, 89.0, 0.16, 71.0, 0.28, 64.0, 0.37, 59.0, 0.46),
        row(6, 8.0, 3, 5.0, 6.0, 77.0, 0.20, 62.0, 0.35, 56.0, 0.46, 51.0, 0.56),

        row(7, 10.0, 3, 10.0, 2.0, 144.0, 0.24, 116.0, 0.42, 104.0, 0.55, 96.0, 0.68),
        row(8, 10.0, 3, 10.0, 5.0, 109.0, 0.40, 88.0, 0.70, 79.0, 0.91, 73.0, 1.13),
        row(9, 10.0, 3, 10.0, 8.0, 95.0, 0.51, 76.0, 0.91, 69.0, 1.19, 63.0, 1.47),

        row(10, 12.0, 3, 10.0, 2.0, 146.0, 0.25, 117.0, 0.44, 106.0, 0.58, 98.0, 0.71),
        row(11, 12.0, 3, 10.0, 5.0, 119.0, 0.37, 95.0, 0.65, 86.0, 0.85, 79.0, 1.05),
        row(12, 12.0, 3, 10.0, 10.0, 96.0, 0.54, 77.0, 0.96, 70.0, 1.25, 64.0, 1.54),

        row(13, 16.0, 3, 10.0, 3.0, 157.0, 0.25, 126.0, 0.43, 114.0, 0.57, 105.0, 0.70),
        row(14, 16.0, 3, 10.0, 6.0, 128.0, 0.36, 103.0, 0.64, 93.0, 0.83, 85.0, 1.03),
        row(15, 16.0, 3, 10.0, 10.0, 110.0, 0.48, 88.0, 0.85, 80.0, 1.11, 73.0, 1.37),
        row(16, 16.0, 3, 10.0, 14.0, 99.0, 0.58, 80.0, 1.03, 72.0, 1.34, 66.0, 1.66),

        row(17, 20.0, 3, 20.0, 4.0, 149.0, 0.49, 120.0, 0.87, 108.0, 1.12, 100.0, 1.40),
        row(18, 20.0, 3, 20.0, 8.0, 121.0, 0.72, 97.0, 1.28, 88.0, 1.67, 81.0, 2.06),
        row(19, 20.0, 3, 20.0, 12.0, 107.0, 0.91, 86.0, 1.61, 78.0, 2.09, 72.0, 2.59),
        row(20, 20.0, 3, 20.0, 18.0, 95.0, 1.14, 76.0, 2.02, 69.0, 2.63, 63.0, 3.35),

        row(21, 25.0, 3, 20.0, 5.0, 134.0, 0.73, 117.0, 1.04, 103.0, 1.45, 93.0, 1.89),
        row(22, 25.0, 3, 20.0, 10.0, 109.0, 1.07, 95.0, 1.54, 84.0, 2.13, 76.0, 2.78),
        row(23, 25.0, 3, 20.0, 15.0, 96.0, 1.35, 84.0, 1.93, 74.0, 2.67, 67.0, 3.49),
        row(24, 25.0, 3, 20.0, 20.0, 88.0, 1.58, 77.0, 2.27, 68.0, 3.14, 61.0, 4.10),

        row(25, 32.0, 4, 20.0, 6.0, 138.0, 0.94, 120.0, 1.35, 106.0, 1.87, 96.0, 2.44),
        row(26, 32.0, 4, 20.0, 13.0, 109.0, 1.45, 95.0, 2.08, 84.0, 2.89, 76.0, 3.77),
        row(27, 32.0, 4, 20.0, 20.0, 96.0, 1.85, 84.0, 2.65, 74.0, 3.68, 67.0, 4.80),
        row(28, 32.0, 4, 20.0, 28.0, 87.0, 2.23, 76.0, 3.20, 67.0, 4.44, 60.0, 5.79),

        row(29, 40.0, 4, 30.0, 7.0, 140.0, 1.35, 122.0, 1.94, 107.0, 2.69, 97.0, 3.50),
        row(30, 40.0, 4, 30.0, 15.0, 111.0, 2.07, 97.0, 2.97, 85.0, 4.12, 77.0, 5.37),
        row(31, 40.0, 4, 30.0, 25.0, 95.0, 2.76, 83.0, 3.95, 73.0, 5.48, 66.0, 7.15),
        row(32, 40.0, 4, 30.0, 36.0, 86.0, 3.38, 74.0, 4.85, 66.0, 6.72, 59.0, 8.77),

        row(33, 50.0, 4, 30.0, 10.0, 139.0, 1.51, 121.0, 2.16, 107.0, 2.99, 96.0, 3.90),
        row(34, 50.0, 4, 30.0, 20.0, 113.0, 2.22, 98.0, 3.18, 87.0, 4.41, 78.0, 5.76),
        row(35, 50.0, 4, 30.0, 30.0, 100.0, 2.79, 87.0, 3.99, 77.0, 5.54, 69.0, 7.22),
        row(36, 50.0, 4, 30.0, 45.0, 88.0, 3.49, 77.0, 5.01, 68.0, 6.95, 61.0, 9.06),

        row(37, 63.0, 5, 30.0, 10.0, 151.0, 1.67, 131.0, 2.40, 116.0, 3.33, 104.0, 4.34),
        row(38, 63.0, 5, 30.0, 22.0, 119.0, 2.60, 104.0, 3.73, 91.0, 5.18, 82.0, 6.75),
        row(39, 63.0, 5, 30.0, 36.0, 103.0, 3.43, 89.0, 4.92, 79.0, 6.82, 71.0, 8.89),
        row(40, 63.0, 5, 30.0, 55.0, 90.0, 4.35, 79.0, 6.24, 69.0, 8.65, 63.0, 11.20)
    )

    private fun toolLifeFactor(minutes: Int): Double? = when (minutes) {
        30 -> 1.25
        45 -> 1.10
        60 -> 1.00
        90 -> 0.85
        120 -> 0.75
        180 -> 0.65
        else -> null
    }

    /**
     * Conservative interpretation of the width-ratio correction:
     * use the first printed ratio limit at or above the actual Bf/Bn.
     */
    private fun widthFactor(actualToNormativeRatio: Double): Double? {
        if (!actualToNormativeRatio.isFinite() || actualToNormativeRatio <= 0.0 ||
            actualToNormativeRatio > 3.0
        ) return null
        if (actualToNormativeRatio <= 0.20) return 1.20
        val limits = listOf(
            0.20 to 1.20,
            0.50 to 1.10,
            1.00 to 1.00,
            2.00 to 0.93,
            3.00 to 0.90
        )
        return limits.firstOrNull { actualToNormativeRatio <= it.first }?.second
    }

    fun calculate(input: Card86Input): Card86Result? {
        if (!input.diameterMm.isFinite() || input.diameterMm <= 0.0 ||
            input.effectiveTeeth <= 0 ||
            !input.widthMm.isFinite() || input.widthMm <= 0.0 ||
            !input.depthMm.isFinite() || input.depthMm <= 0.0 ||
            !input.feedPerToothMm.isFinite() || input.feedPerToothMm <= 0.0
        ) return null

        val materialFactor = materialFactor(input.workpieceGrade) ?: return null
        val toolFactor = toolGradeFactor(input.toolGrade) ?: return null
        val lifeFactor = toolLifeFactor(input.toolLifeMinutes) ?: return null

        // First select the printed diameter band, then require its nominal Z.
        // Do not borrow the Z=5 row for a smaller-diameter tool.
        val diameterBand = rows.map { it.diameterLimitMm }.distinct().sorted()
            .firstOrNull { input.diameterMm <= it } ?: return null
        val bandRows = rows.filter { it.diameterLimitMm == diameterBand }
        if (bandRows.firstOrNull()?.teeth != input.effectiveTeeth) return null

        val row = bandRows
            .filter { input.widthMm <= it.widthLimitMm && input.depthMm <= it.depthLimitMm }
            .minByOrNull { it.depthLimitMm } ?: return null

        val feedLimits = if (diameterBand <= 20.0) {
            feedLimitsSmallDiameter
        } else {
            feedLimitsLargeDiameter
        }
        val feedIndex = feedLimits.indexOfFirst { input.feedPerToothMm <= it }
        if (feedIndex < 0) return null
        val feedLimit = feedLimits[feedIndex]
        val cell = row.cells[feedIndex]

        val widthRatio = input.widthMm / row.widthLimitMm
        val widthCorrection = widthFactor(widthRatio) ?: return null
        val surfaceCorrection = if (input.surfaceHasCrust) 0.85 else 1.0
        val coolantCorrection = if (input.coolantUsed) 1.0 else 0.80
        val totalFactor = materialFactor * toolFactor * lifeFactor *
            widthCorrection * surfaceCorrection * coolantCorrection

        val correctedSpeed = cell.cuttingSpeedMMin * totalFactor
        val correctedPower = cell.cuttingPowerKw * totalFactor
        if (!correctedSpeed.isFinite() || correctedSpeed <= 0.0 ||
            !correctedPower.isFinite() || correctedPower <= 0.0
        ) return null

        return Card86Result(
            position = row.position,
            diameterBandMm = row.diameterLimitMm,
            normativeTeeth = row.teeth,
            normativeWidthMm = row.widthLimitMm,
            normativeDepthMm = row.depthLimitMm,
            feedLimitMm = feedLimit,
            baseCuttingSpeedMMin = cell.cuttingSpeedMMin,
            baseCuttingPowerKw = cell.cuttingPowerKw,
            materialFactor = materialFactor,
            toolFactor = toolFactor,
            toolLifeFactor = lifeFactor,
            widthFactor = widthCorrection,
            surfaceFactor = surfaceCorrection,
            coolantFactor = coolantCorrection,
            cuttingSpeedMMin = correctedSpeed,
            cuttingPowerKw = correctedPower
        )
    }
}
