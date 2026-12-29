package com.byamios.millingmaster.domain

/**
 * Broad starting values for a quick shop-floor estimate.
 *
 * These are intentionally family-level averages, not manufacturer data and
 * not a substitute for tool-specific cutting recommendations.
 */
data class QuickMillingPreset(
    val cuttingSpeedMMin: Double,
    val feedPerToothMm: Double,
    val workpieceLabel: String,
    val cutterLabel: String
)

object QuickMillingPresetSelector {
    fun select(workpieceDescription: String, cutterDescription: String): QuickMillingPreset? {
        val workpiece = workpieceDescription.lowercase()
        val cutter = cutterDescription.lowercase()

        val carbide = listOf(
            "твердосплав", "твёрдосплав", "твердый сплав", "твёрдый сплав",
            "карбид", "вк", "т15к6", "т14к8", "т5к10", "т5к12", "т30к4"
        ).any { cutter.contains(it) }
        val hss = carbide || listOf(
            "р6м5", "р18", "р9", "р12", "hss", "быстрореж", "m2"
        ).any { cutter.contains(it) }
        if (!hss) return null

        val cutterLabel = when {
            carbide && ("вк" in cutter) -> "твёрдый сплав ВК"
            carbide -> "твёрдый сплав ТК"
            listOf("к5", "к8", "к10", "hss-e", "кобальт").any { cutter.contains(it) } ->
                "кобальтовая быстрорежущая сталь HSS-E"
            else -> "быстрорежущая сталь HSS"
        }

        val values = when {
            "латун" in workpiece ->
                if (carbide) Triple(140.0, 0.05, "Латунь") else Triple(45.0, 0.03, "Латунь")
            listOf("медь", "бронз").any { workpiece.contains(it) } ->
                if (carbide) Triple(100.0, 0.05, "Медь / бронза") else Triple(28.0, 0.03, "Медь / бронза")
            "алю" in workpiece ->
                if (carbide) Triple(180.0, 0.06, "Алюминиевые сплавы") else Triple(60.0, 0.04, "Алюминиевые сплавы")
            "нержав" in workpiece ->
                if (carbide) Triple(60.0, 0.025, "Нержавеющая сталь") else Triple(12.0, 0.015, "Нержавеющая сталь")
            "чуг" in workpiece ->
                if (carbide) Triple(80.0, 0.04, "Чугун") else Triple(18.0, 0.025, "Чугун")
            "сталь" in workpiece ->
                if (carbide) Triple(90.0, 0.04, "Конструкционная сталь") else Triple(22.0, 0.025, "Конструкционная сталь")
            else -> return null
        }

        return QuickMillingPreset(
            cuttingSpeedMMin = values.first,
            feedPerToothMm = values.second,
            workpieceLabel = values.third,
            cutterLabel = cutterLabel
        )
    }
}
