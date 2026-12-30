package com.byamios.millingmaster.domain

import kotlin.math.abs
import kotlin.math.min

enum class MillingCutterKind(val title: String) {
    END_MILL("Концевая"),
    SOLID_THREE_SIDE_DISK("Дисковая цельная трёхсторонняя Р6М5"),
    INDEXABLE_FACE_MILL("Торцевая со сменными пластинами")
}

/**
 * Cutter-specific starting presets. Unsupported geometry/material combinations
 * intentionally return null instead of extrapolating beyond published tables.
 */
object SpecialMillingPresetSelector {
    private data class DiskCell(
        val diameter: Double,
        val teeth: Int,
        val minWidth: Double,
        val maxWidth: Double,
        val depth: Double,
        val feed: Double,
        val cuttingSpeed: Double
    )

    private data class FaceCell(
        val vc: Double,
        val powerKw: Double
    )

    /*
     * Feed: Kosovskiy, 4th ed., 2001, table 6.34.
     * Speed: table 6.38. Only geometries that overlap the two tables are
     * accepted. For D63/ap=8, Vc is the lower of the adjacent ap=5/10 rows;
     * for D100/D125 ap=8, use the deeper ap=10 row. The listed D100/D125
     * ap=5,15,20 values are read directly from table 6.38.
     * Table 6.38 is based on R6M5, steel HB 179..229 and its
     * stated tool-life periods; hardness/material corrections are applied
     * conservatively in selectDisk().
     */
    private val diskCells = listOf(
        DiskCell(63.0, 16, 5.0, 8.0, 8.0, 0.04, 33.0),
        DiskCell(100.0, 20, 10.0, 16.0, 5.0, 0.05, 40.0),
        DiskCell(100.0, 20, 10.0, 16.0, 8.0, 0.04, 33.0),
        DiskCell(100.0, 20, 10.0, 16.0, 15.0, 0.03, 33.0),
        DiskCell(100.0, 20, 10.0, 16.0, 20.0, 0.03, 30.0),
        DiskCell(125.0, 22, 8.0, 25.0, 5.0, 0.05, 40.0),
        DiskCell(125.0, 22, 8.0, 25.0, 8.0, 0.04, 32.0),
        DiskCell(125.0, 22, 8.0, 25.0, 15.0, 0.03, 33.0),
        DiskCell(125.0, 22, 8.0, 25.0, 20.0, 0.03, 30.0)
    )

    // Table 6.11: Vc and N at fz=0.08 mm/tooth for T15K6 on construction steel.
    private val steelFace = mapOf(
        0.4 to mapOf(
            1.5 to FaceCell(382.0, 4.6), 3.0 to FaceCell(356.0, 8.3),
            5.0 to FaceCell(339.0, 13.6), 8.0 to FaceCell(323.0, 20.8)
        ),
        0.6 to mapOf(
            1.5 to FaceCell(352.0, 6.6), 3.0 to FaceCell(328.0, 12.4),
            5.0 to FaceCell(312.0, 19.7), 8.0 to FaceCell(298.0, 30.0)
        ),
        0.8 to mapOf(
            1.5 to FaceCell(332.0, 8.6), 3.0 to FaceCell(310.0, 16.1),
            5.0 to FaceCell(295.0, 25.5), 8.0 to FaceCell(281.0, 38.9)
        )
    )

    // Table 6.12: gray cast iron, Vc and N at fz=0.18 mm/tooth.
    private val grayIronFace = mapOf(
        0.4 to mapOf(
            1.5 to FaceCell(137.0, 1.9), 3.0 to FaceCell(123.0, 3.2),
            5.0 to FaceCell(114.0, 4.7), 8.0 to FaceCell(106.0, 6.7)
        ),
        0.6 to mapOf(
            1.5 to FaceCell(126.0, 2.7), 3.0 to FaceCell(114.0, 4.6),
            5.0 to FaceCell(105.0, 6.8), 8.0 to FaceCell(98.0, 9.7)
        ),
        0.8 to mapOf(
            1.5 to FaceCell(119.0, 3.5), 3.0 to FaceCell(107.0, 6.0),
            5.0 to FaceCell(99.0, 8.8), 8.0 to FaceCell(92.0, 12.6)
        )
    )

    // Table 6.13: aluminum alloys, Vc and N at fz=0.05 mm/tooth.
    private val aluminiumFace = mapOf(
        0.4 to mapOf(
            1.5 to FaceCell(724.0, 1.9), 3.0 to FaceCell(676.0, 3.3),
            5.0 to FaceCell(642.0, 4.9), 8.0 to FaceCell(612.0, 7.1)
        ),
        0.6 to mapOf(
            1.5 to FaceCell(668.0, 3.0),
            3.0 to FaceCell(623.0, 5.1),
            5.0 to FaceCell(592.0, 7.6), 8.0 to FaceCell(565.0, 11.0)
        ),
        0.8 to mapOf(
            1.5 to FaceCell(630.0, 4.1), 3.0 to FaceCell(588.0, 7.0),
            5.0 to FaceCell(559.0, 10.4), 8.0 to FaceCell(533.0, 15.0)
        )
    )

    // Table 6.11 contains a single cutter-tooth correction for reference
    // cutting power (kN). The separate Vc-by-Z row belongs to adjacent table
    // 6.10 and must not be applied to this face-milling profile.
    private val steelFacePowerByTeeth = mapOf(
        5 to 0.5, 8 to 0.8, 10 to 1.0, 14 to 1.4, 16 to 1.6,
        20 to 2.0, 24 to 2.4, 26 to 2.6, 30 to 3.0
    )

    // Table 6.12 power correction by number of face-mill teeth.
    private val carbideCastPowerByTeeth = mapOf(
        5 to 0.5, 8 to 0.8, 10 to 1.0, 12 to 1.2, 16 to 1.6,
        20 to 2.0, 24 to 2.4, 30 to 3.0, 36 to 3.6, 44 to 4.4, 52 to 5.2
    )

    // Table 6.13 power correction by number of face-mill teeth.
    private val aluminiumPowerByTeeth = mapOf(
        6 to 0.6, 8 to 0.8, 10 to 1.0, 12 to 1.2
    )

    fun select(
        kind: MillingCutterKind,
        workpieceDescription: String,
        cutterGrade: String,
        diameterMm: Double,
        effectiveTeeth: Int,
        widthMm: Double? = null,
        axialDepthMm: Double? = null,
        hardnessHB: Int? = null
    ): QuickMillingPreset? {
        if (!diameterMm.isFinite() || diameterMm <= 0.0 ||
            effectiveTeeth <= 0 || (hardnessHB != null && hardnessHB >= 250)
        ) return null

        return when (kind) {
            MillingCutterKind.END_MILL ->
                QuickMillingPresetSelector.select(
                    workpieceDescription, cutterGrade, diameterMm, hardnessHB
                )
            MillingCutterKind.SOLID_THREE_SIDE_DISK ->
                selectDisk(
                    workpieceDescription, cutterGrade, diameterMm,
                    effectiveTeeth, widthMm, axialDepthMm, hardnessHB
                )
            MillingCutterKind.INDEXABLE_FACE_MILL ->
                selectFace(
                    workpieceDescription, cutterGrade, diameterMm,
                    effectiveTeeth, widthMm, axialDepthMm, hardnessHB
                )
        }
    }

    private fun selectDisk(
        workpiece: String,
        grade: String,
        diameter: Double,
        teeth: Int,
        width: Double?,
        depth: Double?,
        hardness: Int?
    ): QuickMillingPreset? {
        if (!grade.equals("Р6М5", ignoreCase = true)) return null
        if (!isCarbonSteel(workpiece) && !isChromiumSteel(workpiece)) return null
        if (width == null || !width.isFinite() || width <= 0.0) return null
        if (depth == null || !depth.isFinite() || depth <= 0.0) return null

        val cell = diskCells.firstOrNull {
            closeTo(diameter, it.diameter) &&
                teeth == it.teeth &&
                width >= it.minWidth &&
                width <= it.maxWidth &&
                closeTo(depth, it.depth)
        } ?: return null

        val materialFactor = hssDiskSteelFactor(workpiece, hardness) ?: return null
        val vc = cell.cuttingSpeed * materialFactor
        val materialLabel = if (isChromiumSteel(workpiece)) {
            "Хромистая конструкционная сталь"
        } else {
            "Углеродистая конструкционная сталь"
        }

        return QuickMillingPreset(
            cuttingSpeedMMin = vc,
            feedPerToothMm = cell.feed,
            workpieceLabel = materialLabel,
            cutterLabel = "цельная трёхсторонняя дисковая фреза Р6М5",
            calculationNote = "fz взята по нижней границе таблицы 6.34; Vc — по таблице 6.38 для паза при встречном фрезеровании. Для D63 поддерживается только ap=8 мм (базовая стойкость T=100 мин), Vc выбрана как меньшая из соседних строк ap=5 и 10 мм. Для D100/D125 поддерживаются ap=5/8/15/20 мм; для ap=8 взята более глубокая строка ap=10 мм таблицы 6.38 (консервативно), остальные скорости взяты из соответствующих строк. База скорости относится к стали HB 179–229; применён единый коэффициент материала/твёрдости из таблицы 6.43: $materialFactor. При неизвестной твёрдости взята более низкая полоса HB 229–269. Для плоских уступов этот профиль не рассчитан. Не применять к прорезным/отрезным дискам.",
            sourceLabel = "Косовский, таблицы 6.34, 6.38 и 6.43"
        )
    }

    private fun selectFace(
        workpiece: String,
        grade: String,
        diameter: Double,
        teeth: Int,
        width: Double?,
        depth: Double?,
        hardness: Int?
    ): QuickMillingPreset? {
        if (width == null || !width.isFinite() || width <= 0.0) return null
        if (depth == null || !depth.isFinite() || depth <= 0.0) return null

        val ratio = width / diameter
        val normalized = workpiece.lowercase().replace('ё', 'е')

        if (grade.equals("MPC30", ignoreCase = true)) {
            return selectMpc30(workpiece, normalized, depth, hardness)
        }
        val ratioKey = listOf(0.4, 0.6, 0.8).firstOrNull { closeTo(ratio, it) } ?: return null

        return when {
            grade.equals("Т15К6", ignoreCase = true) -> {
                if (!isCarbonSteel(workpiece) && !isChromiumSteel(workpiece) && !isLowAlloySteel(workpiece)) return null
                if (QuickMillingPresetSelector.select(workpiece, "Т15К6", diameter, hardness) == null) return null
                val cell = steelFace[ratioKey]?.get(depth) ?: return null
                val powerByTeeth = steelFacePowerByTeeth[teeth] ?: return null
                val materialFactor = when {
                    isCarbonSteel(workpiece) -> 1.0
                    isChromiumSteel(workpiece) -> 0.9
                    isLowAlloySteel(workpiece) -> 0.8
                    else -> return null
                }
                val hardnessFactor = hssFaceHardnessFactor(hardness) ?: return null
                // Table 6.11: semi-finishing 0.8, 90-degree entry 0.9,
                // insert-mounted head 1.1, dry cutting 0.85, T=120 min = 1.0.
                // Table 6.11 does not apply the adjacent table 6.10 Vc-by-Z
                // factor. Its printed Z factor is used for cutting power only.
                val vc = cell.vc * materialFactor * hardnessFactor *
                    0.8 * 0.9 * 1.1 * 0.85
                val powerHardnessFactor = steelFacePowerHardnessFactor(hardness) ?: return null
                val powerSpeedFactor = steelFacePowerSpeedFactor(vc) ?: return null
                val referencePower = cell.powerKw * powerByTeeth *
                    powerHardnessFactor * powerSpeedFactor * 0.9
                QuickMillingPreset(
                    cuttingSpeedMMin = vc,
                    feedPerToothMm = 0.08,
                    workpieceLabel = when {
                        isChromiumSteel(workpiece) -> "Хромистая конструкционная сталь"
                        isLowAlloySteel(workpiece) -> "Низколегированная конструкционная сталь"
                        else -> "Углеродистая конструкционная сталь"
                    },
                    cutterLabel = "торцевая головка со сменными пластинами Т15К6",
                    calculationNote = "Основа — таблица 6.11 Косовского, колонка fz=0,08. Для Vc учтены материал стали " +
                        materialFactor + ", твёрдость kV " + hardnessFactor +
                        ", получистовая обработка 0,8, угол 90° — 0,9, головка с МНП — 1,1, сухое резание — 0,85, стойкость 120 мин — 1,0. Для мощности применены kN по твёрдости, Z, фактической Vc и угол 90° (kNφ=0,9). Коэффициент Vc по Z из соседней таблицы 6.10 здесь не применяется. " +
                        "Мощность по таблице с поправкой на Z=" + teeth + " составляет около " +
                        String.format(java.util.Locale.US, "%.2f", referencePower) +
                        " кВт после поправок kN по HB, Z и фактической Vc (" + powerSpeedFactor +
                        ") и kNφ=0,9; это мощность резания, а не проверка двигателя станка.",
                    sourceLabel = "Косовский, таблица 6.11 и поправочные коэффициенты"
                ).copy(referenceCuttingPowerKw = referencePower)
            }
            grade.equals("ВК8", ignoreCase = true) && isGrayCastIron(normalized) -> {
                val cell = grayIronFace[ratioKey]?.get(depth) ?: return null
                val powerByTeeth = carbideCastPowerByTeeth[teeth] ?: return null
                val hardnessFactor = grayIronHardnessFactor(hardness) ?: return null
                val vc = cell.vc * hardnessFactor * 0.8 * 0.8 * 1.15
                val powerHardnessFactor = grayIronHardnessPowerFactor(hardness) ?: return null
                val referencePower = cell.powerKw * powerByTeeth * powerHardnessFactor * 0.8
                QuickMillingPreset(
                    cuttingSpeedMMin = vc,
                    feedPerToothMm = 0.18,
                    workpieceLabel = "Серый чугун",
                    cutterLabel = "торцевая головка со сменными пластинами ВК8",
                    calculationNote = "Основа — таблица 6.12 Косовского, fz=0,18. Применены коэффициенты твёрдости " +
                        hardnessFactor + ", получистовой обработки 0,8, угла 90° — 0,8, головки с МНП — 1,15; без СОЖ — 1,0; стойкость 120 мин — 1,0. " +
                        "Табличная оценка мощности после поправок kN по HB и числу зубьев Z=" + teeth + ": " +
                        String.format(java.util.Locale.US, "%.2f", referencePower) +
                        " кВт. Принята поверхность без корки; это не проверка мощности двигателя станка.",
                    sourceLabel = "Косовский, таблица 6.12 и поправочные коэффициенты"
                ).copy(referenceCuttingPowerKw = referencePower)
            }
            grade.equals("ВК6", ignoreCase = true) && isGrayCastIron(normalized) -> {
                val cell = grayIronFace[ratioKey]?.get(depth) ?: return null
                val powerByTeeth = carbideCastPowerByTeeth[teeth] ?: return null
                val hardnessFactor = grayIronHardnessFactor(hardness) ?: return null
                val vc = cell.vc * hardnessFactor * 0.8 * 0.8 * 1.15 * 1.2
                val powerHardnessFactor = grayIronHardnessPowerFactor(hardness) ?: return null
                val referencePower = cell.powerKw * powerByTeeth * powerHardnessFactor * 0.8
                QuickMillingPreset(
                    cuttingSpeedMMin = vc,
                    feedPerToothMm = 0.18,
                    workpieceLabel = "Серый чугун",
                    cutterLabel = "торцевая головка со сменными пластинами ВК6",
                    calculationNote = "Основа — таблица 6.12 Косовского, fz=0,18. Применены коэффициенты твёрдости " +
                        hardnessFactor + ", получистовой обработки 0,8, угла 90° — 0,8, головки с МНП — 1,15, ВК6 — 1,2; без СОЖ и стойкость 120 мин — 1,0. " +
                        "Табличная оценка мощности после поправок kN по HB, числу зубьев Z=" + teeth + " и углу 90° (kNφ=0,8): " +
                        String.format(java.util.Locale.US, "%.2f", referencePower) +
                        " кВт. Принята поверхность без корки; это не проверка мощности двигателя станка.",
                    sourceLabel = "Косовский, таблица 6.12 и поправочные коэффициенты"
                ).copy(referenceCuttingPowerKw = referencePower)
            }
            (grade.equals("ВК8", ignoreCase = true) || grade.equals("ВК6", ignoreCase = true)) &&
                isSupportedD16Aluminium(normalized) -> {
                val cell = aluminiumFace[ratioKey]?.get(depth) ?: return null
                val powerByTeeth = aluminiumPowerByTeeth[teeth] ?: return null
                val gradeFactor = if (grade.equals("ВК6", ignoreCase = true)) 1.2 else 1.0
                val vc = cell.vc * 0.85 * 0.8 * 0.95 * gradeFactor
                val referencePower = cell.powerKw * powerByTeeth * 0.95
                QuickMillingPreset(
                    cuttingSpeedMMin = vc,
                    feedPerToothMm = 0.05,
                    workpieceLabel = "Алюминиевый сплав",
                    cutterLabel = "торцевая головка со сменными пластинами из " + grade.uppercase(),
                    calculationNote = "Основа — таблица 6.13 Косовского, fz=0,05. Использованы консервативные условия: коэффициент сплава 0,85, получистовая обработка 0,8, угол 90° — 0,95, " +
                        grade.uppercase() + " — " + gradeFactor + ", стойкость 120 мин — 1,0. Мощность по таблице с поправкой на Z=" +
                        teeth + " около " + String.format(java.util.Locale.US, "%.2f", referencePower) +
                        " кВт после kNφ=0,95 для угла 90°. Принята поверхность без корки; мощность двигателя станка отдельно не проверяется.",
                    sourceLabel = "Косовский, таблица 6.13 и поправочные коэффициенты"
                ).copy(referenceCuttingPowerKw = referencePower)
            }
            else -> null
        }
    }

    private fun selectMpc30(
        workpiece: String,
        normalized: String,
        depth: Double,
        hardness: Int?
    ): QuickMillingPreset? {
        if (!isSteel(normalized)) return null
        if (depth !in 0.5..3.0) return null

        val group = when {
            isToolOrHighAlloySteel(normalized) -> {
                if (hardness == null) return null
                Triple(110.0, 0.08, "Высоколегированная / инструментальная сталь")
            }
            isLowAlloySteel(workpiece) -> Triple(150.0, 0.10, "Низколегированная сталь")
            isCarbonSteel(workpiece) -> Triple(180.0, 0.10, "Углеродистая сталь")
            else -> return null
        }
        // Depth limits are different in the user's supplied material groups.
        val maximumAp = when {
            isToolOrHighAlloySteel(normalized) -> 2.0
            isLowAlloySteel(workpiece) -> 2.5
            else -> 3.0
        }
        if (depth > maximumAp) return null
        return QuickMillingPreset(
            cuttingSpeedMMin = group.first,
            feedPerToothMm = group.second,
            workpieceLabel = group.third,
            cutterLabel = "торцевая головка PNEA 110408, сплав MPC30 (NINZ)",
            calculationNote = "Предварительный старт по нижней границе диапазонов пользователя: Vc и fz. Максимальная ap зависит от группы стали: углеродистая 3,0 мм, низколегированная 2,5 мм, высоколегированная/инструментальная 2,0 мм. Ширина B/ae не входит в исходный диапазон и не корректирует Vc/fz; мощность и нагрузка не рассчитываются. NINZ относит MPC30 к P05–P30 и описывает её как сплав для получерновой обработки стали, но численные Vc/fz/ap на найденной странице NINZ не публикует. Это не рекомендация производителя; фактический режим уточняется по паспорту пластины и жёсткости станка.",
            sourceLabel = "NINZ: назначение MPC30; численный старт — диапазон пользователя"
        )
    }

    /**
     * Table 6.43 gives a combined material-and-hardness coefficient relative
     * to the table 6.38 baseline (steel HB 179..229). Do not multiply a
     * separate "hardness" factor by a second material factor: the matrix
     * already combines both.
     */
    private fun hssDiskSteelFactor(workpiece: String, hardnessHB: Int?): Double? {
        val chromium = isChromiumSteel(workpiece)
        if (!chromium && !isCarbonSteel(workpiece)) return null
        return when {
            hardnessHB == null -> if (chromium) 0.69 else 0.81
            hardnessHB in 156..178 -> if (chromium) 1.08 else 1.27
            hardnessHB in 179..228 -> if (chromium) 0.85 else 1.0
            hardnessHB in 229..249 -> if (chromium) 0.69 else 0.81
            else -> null
        }
    }

    /**
     * Table 6.11's second hardness row is the power correction kN.
     * With unknown hardness use the lowest factor within the app's supported
     * 1600..2500 MPa range. Do not use the 2800/3100 MPa rows: those hardnesses
     * are rejected by select() and would make the default internally inconsistent.
     */
    private fun steelFacePowerHardnessFactor(hardnessHB: Int?): Double? {
        if (hardnessHB == null) return 0.86
        val hardnessMpa = hardnessHB * 9.80665
        if (hardnessMpa < 1600.0 || hardnessMpa > 2500.0) return null
        val points = listOf(1600.0, 2030.0, 2250.0, 2500.0)
        val factors = listOf(1.17, 1.0, 0.93, 0.86)
        val exact = points.indexOf(hardnessMpa)
        if (exact >= 0) return factors[exact]
        val lower = points.indexOfLast { it < hardnessMpa }
        val upper = points.indexOfFirst { it > hardnessMpa }
        if (lower < 0 || upper < 0) return null
        return min(factors[lower], factors[upper])
    }

    /**
     * Table 6.12's second hardness row is the power correction kN.
     */
    private fun grayIronHardnessPowerFactor(hardnessHB: Int?): Double? {
        // Lowest kN within the same 1200..2500 MPa range accepted below.
        if (hardnessHB == null) return 0.9
        val hardnessMpa = hardnessHB * 9.80665
        if (hardnessMpa < 1200.0 || hardnessMpa > 2500.0) return null
        val points = listOf(1200.0, 1400.0, 1700.0, 2030.0, 2250.0, 2500.0)
        val factors = listOf(1.5, 1.33, 1.17, 0.93, 1.0, 0.9)
        val exact = points.indexOf(hardnessMpa)
        if (exact >= 0) return factors[exact]
        val lower = points.indexOfLast { it < hardnessMpa }
        val upper = points.indexOfFirst { it > hardnessMpa }
        if (lower < 0 || upper < 0) return null
        return min(factors[lower], factors[upper])
    }

    /**
     * Table 6.11 has a separate power correction by cutting-speed band.
     * This factor changes the reference N value, not the selected Vc.
     */
    private fun steelFacePowerSpeedFactor(vc: Double): Double? = when {
        !vc.isFinite() || vc <= 0.0 -> null
        vc <= 150.0 -> 1.0
        vc <= 200.0 -> 0.95
        vc <= 300.0 -> 0.90
        vc <= 400.0 -> 0.85
        else -> null
    }

    private fun hssFaceHardnessFactor(hardnessHB: Int?): Double? {
        if (hardnessHB == null) return 0.8
        val hardnessMpa = hardnessHB * 9.80665
        if (hardnessMpa < 1600.0 || hardnessMpa > 2500.0) return null
        val points = listOf(1600.0, 2030.0, 2250.0, 2500.0)
        val factors = listOf(1.26, 1.0, 0.9, 0.8)
        val exact = points.indexOf(hardnessMpa)
        if (exact >= 0) return factors[exact]
        val lower = points.indexOfLast { it < hardnessMpa }
        val upper = points.indexOfFirst { it > hardnessMpa }
        if (lower < 0 || upper < 0) return null
        return min(factors[lower], factors[upper])
    }

    private fun grayIronHardnessFactor(hardnessHB: Int?): Double? {
        // Lowest kV within the same 1200..2500 MPa range accepted below.
        if (hardnessHB == null) return 0.86
        val hardnessMpa = hardnessHB * 9.80665
        if (hardnessMpa < 1200.0 || hardnessMpa > 2500.0) return null
        val points = listOf(1200.0, 1400.0, 1700.0, 2030.0, 2250.0, 2500.0)
        val factors = listOf(1.9, 1.6, 1.3, 1.1, 1.0, 0.86)
        val exact = points.indexOf(hardnessMpa)
        if (exact >= 0) return factors[exact]
        val lower = points.indexOfLast { it < hardnessMpa }
        val upper = points.indexOfFirst { it > hardnessMpa }
        if (lower < 0 || upper < 0) return null
        return min(factors[lower], factors[upper])
    }

    private fun isSteel(text: String): Boolean =
        text.contains("сталь") || isCarbonSteel(text) || isLowAlloySteel(text) ||
            isToolOrHighAlloySteel(text)

    private fun isCarbonSteel(text: String): Boolean {
        val value = text.lowercase().replace('ё', 'е')
        if (hasSpecialSteelToken(value)) return false
        return Regex("""(?:^|\s)(?:ст\s*[356]|сталь\s*(?:10|20|35|45|50|60)|углеродистая)(?:$|\s|[,;])""")
            .containsMatchIn(value)
    }

    private fun isLowAlloySteel(text: String): Boolean {
        val value = text.lowercase().replace('ё', 'е')
        if (hasSpecialSteelToken(value)) return false
        return listOf("40х", "09г2с", "30хгса").any { value.contains(it) }
    }

    private fun isChromiumSteel(text: String): Boolean {
        val value = text.lowercase().replace('ё', 'е')
        return !hasSpecialSteelToken(value) && listOf("15х", "20х", "40х").any { value.contains(it) }
    }

    private fun isToolOrHighAlloySteel(text: String): Boolean {
        val value = text.lowercase().replace('ё', 'е')
        return listOf("х12мф", "у8", "9хс").any { value.contains(it) }
    }

    private fun isPlainOrLowAlloySteel(text: String): Boolean =
        isCarbonSteel(text) || isChromiumSteel(text)

    private fun hasSpecialSteelToken(value: String): Boolean =
        listOf(
            "нержав", "60с2а", "65г", "шх", "хн", "20х13", "12х18",
            "инструментальн", "пружинн", "подшипник", "жаропроч",
            "жаростойк", "никелев", "инконел", "титан"
        ).any { value.contains(it) }

    private fun isGrayCastIron(text: String): Boolean =
        text.contains("сер") || Regex("""сч\s*\d+""").containsMatchIn(text)

    /**
     * Table 6.13's 0.85 alloy correction is only valid for its listed
     * alloy group (including D16/D16T and V95). Generic "aluminum" entries
     * must not silently inherit D16 cutting data.
     */
    private fun isSupportedD16Aluminium(text: String): Boolean {
        val value = text.lowercase().replace('ё', 'е')
        if (!value.contains("алю") || value.contains("бронза")) return false
        return listOf(
            "д16", "d16", "в95", "в93", "ал7", "ал8", "ал10",
            "ак5м7", "ак4", "ак8"
        ).any { value.contains(it) }
    }

    private fun closeTo(left: Double, right: Double): Boolean = abs(left - right) <= 0.01
}
