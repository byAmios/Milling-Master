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
    STRUCTURAL_STEEL_OR_CAST_IRON,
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
     * "Structural steels and cast irons" share columns but are distinct
     * from the aluminium-alloy column. The table has no aluminium/carbide
     * column. D=36 is the printed 36...63 mm band.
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
            EndMillWorkpieceFamily.STRUCTURAL_STEEL_OR_CAST_IRON -> when (substrate) {
                EndMillSubstrate.HSS -> listOf(65.0, 100.0, 140.0, 200.0, 300.0, 400.0, 600.0)
                EndMillSubstrate.CARBIDE -> listOf(null, 65.0, 100.0, 140.0, 200.0, 300.0, 400.0)
            }
            EndMillWorkpieceFamily.ALUМINIUM_ALLOY -> when (substrate) {
                EndMillSubstrate.HSS -> listOf(100.0, 140.0, 200.0, 300.0, 400.0, 600.0, 1000.0)
                EndMillSubstrate.CARBIDE -> return null
            }
        }
        return values[index]
    }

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
