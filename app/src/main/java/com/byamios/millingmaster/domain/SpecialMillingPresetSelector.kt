package com.byamios.millingmaster.domain

import kotlin.math.abs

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
        val feed: Double
    )

    private data class FaceCell(val vc: Double)

    // Kosovskiy, "Справочник фрезеровщика", 4th ed., 2001, table 6.34.
    // The lower edge of the printed fz range is used.
    private val diskCells = listOf(
        DiskCell(50.0, 14, 4.0, 10.0, 5.0, 0.05),
        DiskCell(63.0, 16, 4.0, 16.0, 8.0, 0.04),
        DiskCell(100.0, 20, 6.0, 28.0, 5.0, 0.05),
        DiskCell(100.0, 20, 6.0, 28.0, 8.0, 0.04),
        DiskCell(100.0, 20, 6.0, 28.0, 15.0, 0.03),
        DiskCell(100.0, 20, 6.0, 28.0, 20.0, 0.03),
        DiskCell(125.0, 22, 8.0, 32.0, 5.0, 0.05),
        DiskCell(125.0, 22, 8.0, 32.0, 8.0, 0.04),
        DiskCell(125.0, 22, 8.0, 32.0, 15.0, 0.03),
        DiskCell(125.0, 22, 8.0, 32.0, 20.0, 0.03)
    )

    // Kosovskiy, table 6.11. Construction steel, fz = 0.08 mm/tooth.
    private val steelFace = mapOf(
        0.4 to mapOf(
            1.5 to FaceCell(382.0), 3.0 to FaceCell(356.0),
            5.0 to FaceCell(339.0), 8.0 to FaceCell(323.0)
        ),
        0.6 to mapOf(
            1.5 to FaceCell(352.0), 3.0 to FaceCell(328.0),
            5.0 to FaceCell(312.0), 8.0 to FaceCell(298.0)
        ),
        0.8 to mapOf(
            1.5 to FaceCell(332.0), 3.0 to FaceCell(310.0),
            5.0 to FaceCell(295.0), 8.0 to FaceCell(281.0)
        )
    )

    // Kosovskiy, table 6.12. Gray cast iron, fz = 0.18 mm/tooth.
    private val grayIronFace = mapOf(
        0.4 to mapOf(
            1.5 to FaceCell(137.0), 3.0 to FaceCell(123.0),
            5.0 to FaceCell(114.0), 8.0 to FaceCell(106.0)
        ),
        0.6 to mapOf(
            1.5 to FaceCell(126.0), 3.0 to FaceCell(114.0),
            5.0 to FaceCell(105.0), 8.0 to FaceCell(98.0)
        ),
        0.8 to mapOf(
            1.5 to FaceCell(119.0), 3.0 to FaceCell(107.0),
            5.0 to FaceCell(99.0), 8.0 to FaceCell(92.0)
        )
    )

    // Kosovskiy, table 6.13. Aluminum alloys, fz = 0.05 mm/tooth.
    private val aluminiumFace = mapOf(
        0.4 to mapOf(
            1.5 to FaceCell(724.0), 3.0 to FaceCell(676.0),
            5.0 to FaceCell(642.0), 8.0 to FaceCell(612.0)
        ),
        0.6 to mapOf(
            1.5 to FaceCell(668.0), 3.0 to FaceCell(623.0),
            5.0 to FaceCell(592.0), 8.0 to FaceCell(565.0)
        ),
        0.8 to mapOf(
            1.5 to FaceCell(630.0), 3.0 to FaceCell(588.0),
            5.0 to FaceCell(559.0), 8.0 to FaceCell(533.0)
        )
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
                    widthMm, axialDepthMm, hardnessHB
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
        if (!isPlainOrLowAlloySteel(workpiece)) return null
        if (hardness != null && hardness >= 250) return null
        if (width == null || !width.isFinite() || width <= 0.0) return null
        if (depth == null || !depth.isFinite() || depth <= 0.0) return null

        val cell = diskCells.firstOrNull {
            closeTo(diameter, it.diameter) &&
                teeth == it.teeth &&
                width >= it.minWidth &&
                width <= it.maxWidth &&
                closeTo(depth, it.depth)
        } ?: return null

        val vc = if (isLowAlloySteel(workpiece)) 30.0 else 40.0
        val materialLabel = if (isLowAlloySteel(workpiece)) {
            "Низколегированная конструкционная сталь"
        } else {
            "Углеродистая конструкционная сталь"
        }
        return QuickMillingPreset(
            cuttingSpeedMMin = vc,
            feedPerToothMm = cell.feed,
            workpieceLabel = materialLabel,
            cutterLabel = "цельная трёхсторонняя дисковая фреза Р6М5",
            calculationNote = "Подача взята по нижней границе таблицы 6.34 Косовского для подходящих диаметра, числа зубьев, ширины и глубины. Vc выбрана по нижней границе общих рекомендаций для HSS-дисковых фрез по стали. Поддержаны только табличные сочетания; для прорезных/отрезных дисков эта таблица не подходит.",
            sourceLabel = "Косовский, таблица 6.34; APT, рекомендации для дисковых HSS-фрез"
        )
    }

    private fun selectFace(
        workpiece: String,
        grade: String,
        diameter: Double,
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
            grade.equals("Т15К6", ignoreCase = true) && isPlainOrLowAlloySteel(workpiece) -> {
                if (QuickMillingPresetSelector.select(workpiece, "Т15К6", diameter, hardness) == null) return null
                val cell = steelFace[ratioKey]?.get(depth) ?: return null
                val materialFactor = if (isLowAlloySteel(workpiece)) 0.8 else 1.0
                // Conservative table-6.11 assumptions: hardness factor 0.8
                // (upper end of the app's generic hardness window), semi-finish
                // 0.8, 90-degree entering angle 0.9, insert-mounted head 1.1,
                // 120-min tool life 1.0 and dry cutting 0.85.
                val vc = cell.vc * materialFactor * 0.8 * 0.8 * 0.9 * 1.1 * 1.0 * 0.85
                QuickMillingPreset(
                    cuttingSpeedMMin = vc,
                    feedPerToothMm = 0.08,
                    workpieceLabel = "Конструкционная сталь",
                    cutterLabel = "торцевая головка со сменными пластинами Т15К6",
                    calculationNote = "Основа — таблица 6.11 Косовского для заданного B/D и ap, колонка fz=0,08. Скорость умножена на консервативные коэффициенты таблицы: твёрдость 0,8; получистовая обработка 0,8; угол 90° — 0,9; головка с МНП — 1,1; стойкость 120 мин — 1,0; сухое резание — 0,85. Для низколегированной стали дополнительно 0,8. Угол, охлаждение и фактическую марку стали необходимо сверить; это не паспорт пластины.",
                    sourceLabel = "Косовский, таблица 6.11 и поправочные коэффициенты"
                )
            }
            grade.equals("ВК8", ignoreCase = true) && isGrayCastIron(normalized) -> {
                val cell = grayIronFace[ratioKey]?.get(depth) ?: return null
                QuickMillingPreset(
                    cuttingSpeedMMin = cell.vc * 0.86 * 0.8 * 0.8 * 1.15,
                    feedPerToothMm = 0.18,
                    workpieceLabel = "Серый чугун",
                    cutterLabel = "торцевая головка со сменными пластинами ВК8",
                    calculationNote = "Основа — таблица 6.12 Косовского, B/D и ap заданы точно, fz=0,18. Скорость снижена консервативными коэффициентами: твёрдость около верхней границы профиля 0,86; получистовая обработка 0,8; угол 90° — 0,8; головка с МНП — 1,15; без СОЖ — 1,0. Мощность/момент не проверяются.",
                    sourceLabel = "Косовский, таблица 6.12"
                )
            }
            grade.equals("ВК6", ignoreCase = true) && isGrayCastIron(normalized) -> {
                val cell = grayIronFace[ratioKey]?.get(depth) ?: return null
                QuickMillingPreset(
                    cuttingSpeedMMin = cell.vc * 0.86 * 0.8 * 0.8 * 1.15 * 1.2,
                    feedPerToothMm = 0.18,
                    workpieceLabel = "Серый чугун",
                    cutterLabel = "торцевая головка со сменными пластинами ВК6",
                    calculationNote = "Основа — таблица 6.12 Косовского, B/D и ap заданы точно, fz=0,18. Скорость снижена по твёрдости около верхней границы профиля (0,86), получистовой обработке (0,8), углу 90° (0,8), головке с МНП (1,15), без СОЖ (1,0); затем применён табличный коэффициент ВК6 1,2. Мощность/момент не проверяются.",
                    sourceLabel = "Косовский, таблица 6.12 и коэффициент марки ВК6"
                )
            }
            (grade.equals("ВК8", ignoreCase = true) || grade.equals("ВК6", ignoreCase = true)) &&
                isAluminium(normalized) -> {
                val cell = aluminiumFace[ratioKey]?.get(depth) ?: return null
                val gradeFactor = if (grade.equals("ВК6", ignoreCase = true)) 1.2 else 1.0
                QuickMillingPreset(
                    cuttingSpeedMMin = cell.vc * 0.85 * 0.8 * 0.95 * gradeFactor,
                    feedPerToothMm = 0.05,
                    workpieceLabel = "Алюминиевый сплав",
                    cutterLabel = "торцевая головка со сменными пластинами из ВК6/ВК8",
                    calculationNote = "Основа — таблица 6.13 Косовского, B/D и ap заданы точно, fz=0,05. Применены коэффициенты распространённого алюминиевого сплава 0,85, получистовой обработки 0,8, угла 90° — 0,95; для ВК6 дополнительно табличный коэффициент 1,2. Это предварительная оценка без проверки мощности/момента.",
                    sourceLabel = "Косовский, таблица 6.13"
                )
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
        return QuickMillingPreset(
            cuttingSpeedMMin = group.first,
            feedPerToothMm = group.second,
            workpieceLabel = group.third,
            cutterLabel = "торцевая головка PNEA 110408, сплав MPC30 (NINZ)",
            calculationNote = "Предварительный старт по нижней границе присланных диапазонов: Vc, fz и ap. NINZ относит MPC30 к P05–P30 и описывает её как сплав для получерновой обработки стали, но численные Vc/fz/ap на найденной странице NINZ не публикует. Не считать эти числа рекомендацией производителя; фактический режим уточняется по паспорту пластины и жёсткости станка.",
            sourceLabel = "NINZ: назначение MPC30; численный старт — диапазон пользователя"
        )
    }

    private fun isSteel(text: String): Boolean =
        text.contains("сталь") || isCarbonSteel(text) || isLowAlloySteel(text) ||
            isToolOrHighAlloySteel(text)

    private fun isCarbonSteel(text: String): Boolean {
        val value = text.lowercase().replace('ё', 'е')
        if (hasSpecialSteelToken(value)) return false
        return Regex("""(?:^|\\s)(?:ст\\s*[356]|сталь\\s*(?:10|20|35|45|50|60)|углеродистая)(?:$|\\s|[,;])""")
            .containsMatchIn(value)
    }

    private fun isLowAlloySteel(text: String): Boolean {
        val value = text.lowercase().replace('ё', 'е')
        if (hasSpecialSteelToken(value)) return false
        return listOf("40х", "09г2с", "30хгса").any { value.contains(it) }
    }

    private fun isToolOrHighAlloySteel(text: String): Boolean {
        val value = text.lowercase().replace('ё', 'е')
        return listOf("х12мф", "у8", "9хс").any { value.contains(it) }
    }

    private fun isPlainOrLowAlloySteel(text: String): Boolean =
        !hasSpecialSteelToken(text.lowercase().replace('ё', 'е')) &&
            (isCarbonSteel(text) || isLowAlloySteel(text))

    private fun hasSpecialSteelToken(value: String): Boolean =
        listOf(
            "нержав", "60с2а", "65г", "шх", "хн", "20х13", "12х18",
            "инструментальн", "пружинн", "подшипник", "жаропроч",
            "жаростойк", "никелев", "инконел", "титан"
        ).any { value.contains(it) }

    private fun isGrayCastIron(text: String): Boolean =
        text.contains("сер") || Regex("""сч\s*\d+""").containsMatchIn(text)

    private fun isAluminium(text: String): Boolean =
        text.contains("алю") && !text.contains("бронза")

    private fun closeTo(left: Double, right: Double): Boolean = abs(left - right) <= 0.01
}
