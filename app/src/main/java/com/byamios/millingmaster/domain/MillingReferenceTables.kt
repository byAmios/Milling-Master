package com.byamios.millingmaster.domain

/**
 * Tabulated reference values copied from V. L. Kosovskiy,
 * "Справочник фрезеровщика", 4th ed., 2001, table 6.26.
 *
 * Contains verified end-mill feed matrices from tables 6.24 (cast iron,
 * HSS and carbide) and 6.26 (aluminium alloys, HSS), Kosovskiy, 4th ed., 2001.
 * Rows are the product ap*ae (mm²); diameter column 36 represents D=36..63 mm.
 */
enum class EndMillWorkpieceFamily {
    STEEL_AND_CAST_IRON,
    ALUMINIUM_ALLOY
}

enum class EndMillSubstrate {
    HSS,
    CARBIDE
}

object MillingReferenceTables {
    private data class ReferenceFeedRow(
        val areaProductMm2: Double,
        val feedsByDiameter: List<Double?>
    )

    private val aluminiumDiameters = listOf(8.0, 12.0, 16.0, 20.0, 25.0, 32.0, 36.0)

    private val castIronDiameters = listOf(8.0, 10.0, 12.0, 16.0, 20.0, 25.0, 32.0, 36.0)

    // Kosovskiy, 2001, table 6.24: cast iron. The printed table has
    // separate HSS and carbide halves. Each corresponding cell is identical
    // in the source; the substrate family still controls the minimum fz.
    private val castIronEndMillFeedRows = listOf(
        ReferenceFeedRow(5.0, listOf(0.09, 0.10, 0.12, 0.12, 0.17, 0.21, 0.23, null)),
        ReferenceFeedRow(10.0, listOf(0.08, 0.08, 0.10, 0.11, 0.15, 0.18, 0.19, 0.23)),
        ReferenceFeedRow(15.0, listOf(0.07, 0.07, 0.09, 0.10, 0.13, 0.16, 0.17, 0.21)),
        ReferenceFeedRow(20.0, listOf(0.06, 0.06, 0.08, 0.09, 0.12, 0.14, 0.15, 0.19)),
        ReferenceFeedRow(30.0, listOf(0.05, 0.05, 0.07, 0.08, 0.10, 0.13, 0.15, 0.17)),
        ReferenceFeedRow(40.0, listOf(0.04, 0.04, 0.06, 0.07, 0.08, 0.12, 0.13, 0.15)),
        ReferenceFeedRow(50.0, listOf(null, 0.04, 0.05, 0.06, 0.07, 0.10, 0.11, 0.12)),
        ReferenceFeedRow(65.0, listOf(null, null, 0.04, 0.05, 0.06, 0.08, 0.09, 0.11)),
        ReferenceFeedRow(80.0, listOf(null, null, null, 0.04, 0.05, 0.07, 0.08, 0.10)),
        ReferenceFeedRow(100.0, listOf(null, null, null, null, 0.04, 0.06, 0.07, 0.09)),
        ReferenceFeedRow(140.0, listOf(null, null, null, null, null, 0.05, 0.06, 0.08)),
        ReferenceFeedRow(200.0, listOf(null, null, null, null, null, null, 0.05, 0.07)),
        ReferenceFeedRow(300.0, listOf(null, null, null, null, null, null, null, 0.06)),
        ReferenceFeedRow(400.0, listOf(null, null, null, null, null, null, null, 0.05)),
        ReferenceFeedRow(600.0, listOf(null, null, null, null, null, null, null, null))
    )

    // The 50 mm² row is cross-checked against the 1992 edition of the same
    // handbook, which preserves the complete row in searchable text.
    private val aluminiumHssFeedRows = listOf(
        ReferenceFeedRow(5.0, listOf(0.10, 0.16, 0.22, 0.32, null, null, null)),
        ReferenceFeedRow(10.0, listOf(0.09, 0.13, 0.19, 0.30, null, null, null)),
        ReferenceFeedRow(15.0, listOf(0.08, 0.11, 0.17, 0.23, 0.29, 0.31, null)),
        ReferenceFeedRow(20.0, listOf(0.07, 0.10, 0.16, 0.22, 0.27, 0.30, 0.31)),
        ReferenceFeedRow(30.0, listOf(0.06, 0.09, 0.14, 0.21, 0.23, 0.27, 0.29)),
        ReferenceFeedRow(40.0, listOf(0.05, 0.08, 0.13, 0.17, 0.21, 0.23, 0.26)),
        ReferenceFeedRow(50.0, listOf(0.07, 0.07, 0.12, 0.14, 0.18, 0.21, 0.23)),
        ReferenceFeedRow(65.0, listOf(0.03, 0.06, 0.10, 0.13, 0.16, 0.18, 0.21)),
        ReferenceFeedRow(80.0, listOf(null, null, 0.09, 0.12, 0.14, 0.18, 0.19)),
        ReferenceFeedRow(100.0, listOf(null, 0.05, 0.08, 0.10, 0.13, 0.14, 0.17)),
        ReferenceFeedRow(140.0, listOf(null, 0.04, 0.05, 0.09, 0.12, 0.13, 0.16)),
        ReferenceFeedRow(200.0, listOf(null, null, 0.04, 0.08, 0.10, 0.12, 0.13)),
        ReferenceFeedRow(300.0, listOf(null, null, null, 0.06, 0.08, 0.10, 0.12)),
        ReferenceFeedRow(400.0, listOf(null, null, null, null, 0.06, 0.08, 0.09)),
        ReferenceFeedRow(600.0, listOf(null, null, null, null, null, 0.05, 0.08)),
        ReferenceFeedRow(1000.0, listOf(null, null, null, null, null, null, 0.04))
    )

    /**
     * Kosovskiy, 2001, table 6.23: maximum permissible ap*ae, mm².
     * The first material column covers structural steels and cast irons.
     * Aluminium values are listed only for HSS cutters; there is no
     * aluminium/carbide column. D=36 is the printed 36...63 mm band.
     */
    fun maximumEndMillAreaProduct(
        diameterMm: Double,
        workpieceFamily: EndMillWorkpieceFamily,
        substrate: EndMillSubstrate
    ): Double? {
        val diameters = listOf(8.0, 12.0, 16.0, 20.0, 25.0, 32.0, 36.0)
        if (!diameterMm.isFinite() || diameterMm < 8.0 || diameterMm > 63.0) return null
        val index = diameters.indexOfLast { it <= diameterMm }
        if (index < 0) return null

        val values = when (workpieceFamily) {
            EndMillWorkpieceFamily.STEEL_AND_CAST_IRON -> when (substrate) {
                EndMillSubstrate.HSS -> listOf(65.0, 100.0, 140.0, 200.0, 300.0, 400.0, 600.0)
                EndMillSubstrate.CARBIDE -> listOf(null, 65.0, 100.0, 140.0, 200.0, 300.0, 400.0)
            }
            EndMillWorkpieceFamily.ALUMINIUM_ALLOY -> when (substrate) {
                EndMillSubstrate.HSS -> listOf(100.0, 140.0, 200.0, 300.0, 400.0, 600.0, 1000.0)
                EndMillSubstrate.CARBIDE -> return null
            }
        }
        return values[index]
    }

    /**
     * Table 6.28 is specified for HSS milling of constructional steel with
     * cutting fluid. Dry cutting and air-only cooling are outside that table's
     * stated reference condition.
     */
    fun isTable628CoolantSupported(coolant: String): Boolean = coolant == "СОЖ"

    /**
     * Conservative bounded lookup shared by the handbook feed tables.
     * Exact area rows use the exact cell. Between two rows both cells must
     * exist; the smaller feed is selected. Missing cells are never bridged.
     */
    private fun conservativeLookup(
        diameterMm: Double,
        areaProductMm2: Double,
        diameters: List<Double>,
        rows: List<ReferenceFeedRow>,
        maximumDiameterMm: Double = diameters.last()
    ): Double? {
        if (!diameterMm.isFinite() || diameterMm < diameters.first() ||
            diameterMm > maximumDiameterMm
        ) return null
        if (!areaProductMm2.isFinite() || areaProductMm2 < rows.first().areaProductMm2 ||
            areaProductMm2 > rows.last().areaProductMm2
        ) return null

        val diameterIndex = diameters.indexOfLast { it <= diameterMm }
        val exactRow = rows.firstOrNull { it.areaProductMm2 == areaProductMm2 }
        if (exactRow != null) return exactRow.feedsByDiameter.getOrNull(diameterIndex)

        val lowerRow = rows.lastOrNull { it.areaProductMm2 < areaProductMm2 } ?: return null
        val upperRow = rows.firstOrNull { it.areaProductMm2 > areaProductMm2 } ?: return null
        val lowerFeed = lowerRow.feedsByDiameter.getOrNull(diameterIndex) ?: return null
        val upperFeed = upperRow.feedsByDiameter.getOrNull(diameterIndex) ?: return null
        return minOf(lowerFeed, upperFeed)
    }

    /**
     * Kosovskiy, 2001, table 6.24: cast iron, HSS and carbide end mills.
     * HSS and carbide halves are transcribed separately in source, but their
     * numerical cells match. Pass the cutter family separately for the
     * minimum-feed check in applyEndMillFeedCorrections().
     */
    fun castIronEndMillFeedPerTooth(
        diameterMm: Double,
        areaProductMm2: Double
    ): Double? = conservativeLookup(
        diameterMm,
        areaProductMm2,
        castIronDiameters,
        castIronEndMillFeedRows,
        maximumDiameterMm = 63.0
    )

    /** Kosovskiy, 2001, table 6.26: HSS end mills on aluminium alloys. */
    fun aluminiumHssEndMillFeedPerTooth(
        diameterMm: Double,
        areaProductMm2: Double
    ): Double? = conservativeLookup(
        diameterMm,
        areaProductMm2,
        aluminiumDiameters,
        aluminiumHssFeedRows,
        maximumDiameterMm = 63.0
    )


    private data class HssSteelSpeedRow(
        val depthToDiameter: Double,
        val speedsByFeed: List<Double>
    )

    private val hssSteelFeedColumns = listOf(0.02, 0.04, 0.06, 0.08, 0.10, 0.16, 0.20, 0.25)

    // Kosovskiy, 2001, table 6.28: base Vc for HSS end mills,
    // construction steels, reference tool life T=40...60 min.
    private val hssSteelSpeedRows = listOf(
        HssSteelSpeedRow(0.10, listOf(54.0, 47.0, 43.0, 41.0, 39.0, 35.0, 34.0, 32.0)),
        HssSteelSpeedRow(0.25, listOf(44.0, 38.0, 35.0, 33.0, 32.0, 29.0, 28.0, 26.0)),
        HssSteelSpeedRow(0.50, listOf(38.0, 33.0, 30.0, 29.0, 27.0, 25.0, 24.0, 23.0)),
        HssSteelSpeedRow(0.75, listOf(34.0, 30.0, 28.0, 26.0, 25.0, 23.0, 22.0, 21.0)),
        HssSteelSpeedRow(1.00, listOf(26.0, 22.0, 21.0, 20.0, 19.0, 17.0, 16.0, 16.0))
    )

    /**
     * Conservative lookup of base Vc from table 6.28.
     * For intermediate t/D and fz, the minimum of the surrounding cells
     * is selected. Values outside the printed table are not extrapolated.
     */
    fun hssEndMillStructuralSteelBaseVc(
        depthToDiameter: Double,
        feedPerTooth: Double
    ): Double? {
        if (!depthToDiameter.isFinite() || !feedPerTooth.isFinite()) return null
        if (depthToDiameter !in hssSteelSpeedRows.first().depthToDiameter..hssSteelSpeedRows.last().depthToDiameter) return null
        if (feedPerTooth !in hssSteelFeedColumns.first()..hssSteelFeedColumns.last()) return null

        val exactRow = hssSteelSpeedRows.firstOrNull { it.depthToDiameter == depthToDiameter }
        val exactColumn = hssSteelFeedColumns.indexOf(feedPerTooth)
        if (exactRow != null && exactColumn >= 0) return exactRow.speedsByFeed[exactColumn]

        val lowerRow = hssSteelSpeedRows.lastOrNull { it.depthToDiameter < depthToDiameter }
        val upperRow = hssSteelSpeedRows.firstOrNull { it.depthToDiameter > depthToDiameter }
        val lowerColumnIndex = hssSteelFeedColumns.indexOfLast { it < feedPerTooth }
        val upperColumnIndex = hssSteelFeedColumns.indexOfFirst { it > feedPerTooth }

        val rowCandidates = when {
            exactRow != null -> listOf(exactRow)
            lowerRow != null && upperRow != null -> listOf(lowerRow, upperRow)
            else -> return null
        }
        val columnCandidates = when {
            exactColumn >= 0 -> listOf(exactColumn)
            lowerColumnIndex >= 0 && upperColumnIndex >= 0 -> listOf(lowerColumnIndex, upperColumnIndex)
            else -> return null
        }
        return rowCandidates.flatMap { row -> columnCandidates.map { row.speedsByFeed[it] } }.minOrNull()
    }

    /**
     * Corrects table 6.28 base Vc for steel group, hardness, surface crust,
     * cutter diameter and desired tool life.
     *
     * HB is the measured Brinell hardness number. The handbook hardness row
     * is expressed in MPa; 1 HB is converted using 9.80665 MPa.
     * For intermediate hardness the lower (more conservative) Kv2 is used.
     */
    fun correctHssStructuralSteelVc(
        baseVc: Double,
        steelGroupFactor: Double,
        hardnessHB: Int,
        surfaceHasCrust: Boolean,
        cutterDiameterMm: Double,
        toolLifeMinutes: Int
    ): Double? {
        if (!baseVc.isFinite() || baseVc <= 0.0 ||
            steelGroupFactor !in listOf(0.5, 0.6, 0.7, 0.8, 1.0) ||
            hardnessHB <= 0 ||
            !cutterDiameterMm.isFinite()
        ) return null

        val hardnessMpa = hardnessHB * 9.80665
        val hardnessPoints = listOf(1400.0, 1700.0, 2030.0, 2250.0, 2600.0, 2800.0, 3150.0)
        val hardnessFactors = listOf(1.5, 1.2, 1.0, 0.9, 0.7, 0.6, 0.5)
        if (hardnessMpa < hardnessPoints.first() || hardnessMpa > hardnessPoints.last()) return null
        val exactHardnessIndex = hardnessPoints.indexOf(hardnessMpa)
        val hardnessFactor = if (exactHardnessIndex >= 0) {
            hardnessFactors[exactHardnessIndex]
        } else {
            val lowerIndex = hardnessPoints.indexOfLast { it < hardnessMpa }
            val upperIndex = hardnessPoints.indexOfFirst { it > hardnessMpa }
            if (lowerIndex < 0 || upperIndex < 0) return null
            minOf(hardnessFactors[lowerIndex], hardnessFactors[upperIndex])
        }

        // Exact diameter bands printed beside table 6.28.
        // Do not fill the gaps (9, 13...15, 26...31 mm) by inference.
        val diameterFactor = when {
            cutterDiameterMm in 4.0..5.0 -> 0.85
            cutterDiameterMm in 6.0..8.0 -> 1.0
            cutterDiameterMm in 10.0..12.0 -> 1.0
            cutterDiameterMm in 16.0..25.0 -> 1.0
            cutterDiameterMm in 32.0..36.0 -> 1.1
            else -> return null
        }
        val lifeFactor = when (toolLifeMinutes) {
            20 -> 1.6
            35 -> 1.25
            60 -> 1.0
            100 -> 0.8
            150 -> 0.7
            200 -> 0.6
            300 -> 0.5
            else -> return null
        }
        val surfaceFactor = if (surfaceHasCrust) 0.8 else 1.0
        return baseVc * steelGroupFactor * hardnessFactor * surfaceFactor * diameterFactor * lifeFactor
    }

    /**
     * Applies the correction factors printed beside Kosovskiy's tables
     * 6.24–6.26. This is applied only after a supported table lookup.
     * Returns null for a missing/invalid overhang ratio outside the table.
     */
    fun applyEndMillFeedCorrections(
        baseFeedPerTooth: Double,
        overhangToDiameter: Double,
        coarseTeeth: Boolean,
        slotMilling: Boolean,
        minimumFeedPerTooth: Double = 0.02
    ): Double? {
        if (!baseFeedPerTooth.isFinite() || baseFeedPerTooth <= 0.0 ||
            !overhangToDiameter.isFinite() || overhangToDiameter <= 0.0 ||
            !minimumFeedPerTooth.isFinite() || minimumFeedPerTooth <= 0.0
        ) return null
        val overhangFactor = when {
            overhangToDiameter <= 2.0 -> 1.0
            overhangToDiameter <= 3.0 -> 0.9
            overhangToDiameter <= 5.0 -> 0.8
            else -> return null
        }
        val toothFactor = if (coarseTeeth) 1.0 else 0.7
        // Handbook correction table: plane/step/contour = 1.0, slot = 0.8.
        val operationFactor = if (slotMilling) 0.8 else 1.0
        val corrected = baseFeedPerTooth * overhangFactor * toothFactor * operationFactor
        // Kosovskiy states a minimum recommended Sz of 0.02 mm/tooth for
        // HSS end mills and 0.03 mm/tooth for carbide end mills. Callers
        // must pass the appropriate floor for the cutter substrate family.
        return maxOf(corrected, minimumFeedPerTooth)
    }

}
