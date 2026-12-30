package com.byamios.millingmaster.domain

import kotlin.math.min

/**
 * Family-level starting values for a quick shop-floor estimate.
 *
 * These are not manufacturer recommendations. HSS feed values are capped by
 * published lower-end diameter bands; R6M5 on structural steel and gray iron
 * also uses the lowest feed-per-tooth value in the matching TIZ table row.
 */
data class QuickMillingPreset(
    val cuttingSpeedMMin: Double,
    val feedPerToothMm: Double,
    val workpieceLabel: String,
    val cutterLabel: String,
    val calculationNote: String? = null,
    val sourceLabel: String? = null,
    val referenceCuttingPowerKw: Double? = null
)

object QuickMillingPresetSelector {
    private enum class WorkpieceFamily {
        BRASS,
        COPPER_OR_BRONZE,
        ALUMINIUM,
        STAINLESS_STEEL,
        CAST_IRON,
        STRUCTURAL_STEEL
    }

    private enum class CutterFamily {
        HSS,
        HSS_E,
        VK8,
        T15K6
    }

    fun select(
        workpieceDescription: String,
        cutterDescription: String,
        diameterMm: Double? = null,
        hardnessHB: Int? = null
    ): QuickMillingPreset? {
        // Family-level values do not cover hardened/high-hardness stock.
        // Clarkson's HSS table separates steel above 250 BHN into other bands.
        if (hardnessHB != null && hardnessHB >= 250) return null

        val workpiece = workpieceDescription.lowercase().replace('ё', 'е')
        val cutter = cutterDescription.lowercase().replace('ё', 'е')

        // High-strength aluminium and beryllium bronzes need their own cutting
        // data; the generic bronze value must not be applied to them.
        val unsupportedMaterial = listOf(
            // High-strength aluminium/beryllium and other special bronzes.
            "бра", "брб", "бркмц", "брмц", "алюминиевая бронза", "бериллиевая бронза",
            "aluminium bronze", "beryllium bronze",
            // Heat-resistant, nickel, titanium, bearing/spring and tool steels
            // have different grade/state-specific cutting data.
            "жаропроч", "жаростойк", "никелев", "инконел", "inconel",
            "титан", "вт6", "инструментальн", "пружинн", "подшипник"
        ).any { workpiece.contains(it) } ||
            Regex("(?:^|\\s)(?:у(?:7|8|10|12)[а-я]*|9хс|х6вф|4хв2с|60с2а|65г|шх15|хн\\d+[а-я0-9-]*)(?:$|\\s)").containsMatchIn(workpiece)

        val nonGrayCastIron = listOf("белый чугун", "ковкий чугун", "высокопрочный чугун")
            .any { workpiece.contains(it) } ||
            Regex("(?:^|\\s)(вч|кч)\\s*\\d+").containsMatchIn(workpiece)

        if (unsupportedMaterial || nonGrayCastIron) return null

        val family = classifyWorkpiece(workpiece) ?: return null
        val cutterFamily = classifyCutter(cutter) ?: return null

        val isGrayCastIron = listOf("серый", "серого", "серых", "gray cast", "grey cast")
            .any { workpiece.contains(it) } ||
            Regex("сч\\s*\\d+").containsMatchIn(workpiece)

        val compatible = when (cutterFamily) {
            CutterFamily.HSS, CutterFamily.HSS_E -> true
            CutterFamily.VK8 -> when (family) {
                WorkpieceFamily.BRASS,
                WorkpieceFamily.COPPER_OR_BRONZE,
                WorkpieceFamily.ALUMINIUM -> true
                WorkpieceFamily.CAST_IRON -> isGrayCastIron
                else -> false
            }
            CutterFamily.T15K6 -> family == WorkpieceFamily.STRUCTURAL_STEEL
        }
        if (!compatible) return null

        val carbide = cutterFamily == CutterFamily.VK8 || cutterFamily == CutterFamily.T15K6
        val values = when (family) {
            WorkpieceFamily.BRASS ->
                if (carbide) Triple(140.0, 0.05, "Латунь")
                else Triple(45.0, 0.03, "Латунь")
            WorkpieceFamily.COPPER_OR_BRONZE ->
                if (carbide) Triple(100.0, 0.05, "Медь / обычная бронза")
                else Triple(28.0, 0.03, "Медь / обычная бронза")
            WorkpieceFamily.ALUMINIUM ->
                if (carbide) Triple(180.0, 0.06, "Алюминиевые сплавы")
                else Triple(60.0, 0.04, "Алюминиевые сплавы")
            WorkpieceFamily.STAINLESS_STEEL ->
                Triple(12.0, 0.015, "Нержавеющая сталь")
            WorkpieceFamily.CAST_IRON ->
                if (carbide) Triple(80.0, 0.04, "Серый чугун")
                else Triple(18.0, 0.025, "Чугун")
            WorkpieceFamily.STRUCTURAL_STEEL ->
                if (carbide) Triple(90.0, 0.04, "Конструкционная / легированная сталь")
                else Triple(22.0, 0.025, "Конструкционная сталь")
        }

        val useR6M5LowerCap = cutterFamily == CutterFamily.HSS || cutterFamily == CutterFamily.HSS_E
        val feedPerTooth = diameterMm
            ?.takeIf { it.isFinite() && it > 0.0 }
            ?.let {
                diameterAwareEndMillFeed(
                    family = family,
                    isGrayCastIron = isGrayCastIron,
                    useR6M5LowerCap = useR6M5LowerCap,
                    diameterMm = it,
                    baseFeedPerToothMm = values.second
                )
            }
            ?: values.second

        val cutterLabel = when (cutterFamily) {
            CutterFamily.HSS -> "быстрорежущая сталь Р6М5/HSS"
            CutterFamily.HSS_E -> "Р6М5К5/HSS-E (стартовые значения по профилю HSS)"
            CutterFamily.VK8 -> "твёрдый сплав ВК8"
            CutterFamily.T15K6 -> "твёрдый сплав Т15К6"
        }

        return QuickMillingPreset(
            cuttingSpeedMMin = values.first,
            feedPerToothMm = feedPerTooth,
            workpieceLabel = values.third,
            cutterLabel = cutterLabel
        )
    }

    private fun classifyWorkpiece(text: String): WorkpieceFamily? = when {
        "латун" in text -> WorkpieceFamily.BRASS
        listOf("медь", "бронз").any { text.contains(it) } -> WorkpieceFamily.COPPER_OR_BRONZE
        "алю" in text -> WorkpieceFamily.ALUMINIUM
        "нержав" in text -> WorkpieceFamily.STAINLESS_STEEL
        "чуг" in text -> WorkpieceFamily.CAST_IRON
        "сталь" in text -> WorkpieceFamily.STRUCTURAL_STEEL
        else -> null
    }

    private fun classifyCutter(text: String): CutterFamily? = when {
        listOf("р6м5к5", "hss-e", "hsse").any { text.contains(it) } -> CutterFamily.HSS_E
        listOf("вк8", "vk8").any { text.contains(it) } -> CutterFamily.VK8
        listOf("т15к6", "t15k6").any { text.contains(it) } -> CutterFamily.T15K6
        listOf("р6м5", "hss").any { text.contains(it) } -> CutterFamily.HSS
        else -> null
    }

    /**
     * Clarkson-Osborn publishes lower-end feed bands by diameter for both
     * HSS and carbide end mills. For R6M5/HSS-E on structural steel and gray
     * iron, TIZ gives a more conservative engagement-dependent table; the
     * minimum value across its four h/t columns is used as an additional cap.
     */
    private fun diameterAwareEndMillFeed(
        family: WorkpieceFamily,
        isGrayCastIron: Boolean,
        useR6M5LowerCap: Boolean,
        diameterMm: Double,
        baseFeedPerToothMm: Double
    ): Double {
        val diameterBandMinimum = when {
            diameterMm <= 3.175 -> 0.0127
            diameterMm <= 4.7625 -> 0.0178
            diameterMm <= 6.35 -> 0.0254
            diameterMm <= 12.7 -> 0.0381
            diameterMm <= 25.4 -> 0.0508
            else -> 0.0635
        }

        val tizMinimum = if (useR6M5LowerCap) {
            when {
                family == WorkpieceFamily.STRUCTURAL_STEEL -> when {
                    diameterMm < 4.0 -> 0.003
                    diameterMm < 6.0 -> 0.008
                    diameterMm < 8.0 -> 0.010
                    diameterMm < 10.0 -> 0.015
                    diameterMm < 12.0 -> 0.025
                    diameterMm <= 12.0 -> 0.030
                    else -> null
                }
                family == WorkpieceFamily.CAST_IRON && isGrayCastIron -> when {
                    diameterMm < 4.0 -> 0.006
                    diameterMm < 6.0 -> 0.010
                    diameterMm < 8.0 -> 0.015
                    diameterMm < 10.0 -> 0.020
                    diameterMm < 12.0 -> 0.025
                    diameterMm <= 12.0 -> 0.035
                    else -> null
                }
                else -> null
            }
        } else {
            null
        }

        return min(baseFeedPerToothMm, min(diameterBandMinimum, tizMinimum ?: Double.POSITIVE_INFINITY))
    }
}
