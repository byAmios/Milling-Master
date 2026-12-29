package com.byamios.millingmaster.domain

/**
 * Tabulated reference values copied from V. L. Kosovskiy,
 * "Справочник фрезеровщика", 4th ed., 2001, table 6.26.
 *
 * Includes end-mill tooth-feed tables 6.24 (cast iron) and 6.26
 * (aluminium alloys), Kosovskiy, 4th ed., 2001.
 * Rows are the product ap*ae (mm²); diameter column 36 represents D=36..63 mm.
 */
object MillingReferenceTables {
    private data class AluminiumHssFeedRow(
        val areaProductMm2: Double,
        val feedsByDiameter: List<Double?>
    )

    private val aluminiumDiameters = listOf(8.0, 12.0, 16.0, 20.0, 25.0, 32.0, 36.0)

    private val castIronDiameters = listOf(8.0, 10.0, 12.0, 16.0, 20.0, 25.0, 32.0, 36.0)

    // Kosovskiy, 2001, table 6.24: cast iron, solid end mills.
    // The printed table contains separate HSS and carbide groups; the
    // values in the source are identical in the two groups.
    private val castIronFeedRows = listOf(
        AluminiumHssFeedRow(5.0, listOf(0.09, 0.10, 0.12, 0.12, 0.17, 0.21, 0.23, null)),
        AluminiumHssFeedRow(10.0, listOf(0.08, 0.08, 0.10, 0.11, 0.15, 0.18, 0.19, 0.23)),
        AluminiumHssFeedRow(15.0, listOf(0.07, 0.07, 0.09, 0.10, 0.13, 0.16, 0.17, 0.21)),
        AluminiumHssFeedRow(20.0, listOf(0.06, 0.06, 0.08, 0.09, 0.12, 0.14, 0.15, 0.19)),
        AluminiumHssFeedRow(30.0, listOf(0.05, 0.05, 0.07, 0.08, 0.10, 0.13, 0.15, 0.17)),
        AluminiumHssFeedRow(40.0, listOf(0.04, 0.04, 0.06, 0.07, 0.08, 0.12, 0.13, 0.15)),
        AluminiumHssFeedRow(50.0, listOf(null, 0.04, 0.05, 0.06, 0.07, 0.10, 0.11, 0.12)),
        AluminiumHssFeedRow(65.0, listOf(null, null, 0.04, 0.05, 0.06, 0.08, 0.09, 0.11)),
        AluminiumHssFeedRow(80.0, listOf(null, null, null, 0.04, 0.05, 0.07, 0.08, 0.10)),
        AluminiumHssFeedRow(100.0, listOf(null, null, null, null, 0.04, 0.06, 0.07, 0.09)),
        AluminiumHssFeedRow(140.0, listOf(null, null, null, null, null, 0.05, 0.06, 0.08)),
        AluminiumHssFeedRow(200.0, listOf(null, null, null, null, null, null, 0.05, 0.07)),
        AluminiumHssFeedRow(300.0, listOf(null, null, null, null, null, null, null, 0.06)),
        AluminiumHssFeedRow(400.0, listOf(null, null, null, null, null, null, null, 0.05)),
        AluminiumHssFeedRow(600.0, listOf(null, null, null, null, null, null, null, null))
    )

    // The 50 mm² row is cross-checked against the 1992 edition of the same
    // handbook, which preserves the complete row in searchable text.
    private val aluminiumHssFeedRows = listOf(
        AluminiumHssFeedRow(5.0, listOf(0.10, 0.16, 0.22, 0.32, null, null, null)),
        AluminiumHssFeedRow(10.0, listOf(0.09, 0.13, 0.19, 0.30, null, null, null)),
        AluminiumHssFeedRow(15.0, listOf(0.08, 0.11, 0.17, 0.23, 0.29, 0.31, null)),
        AluminiumHssFeedRow(20.0, listOf(0.07, 0.10, 0.16, 0.22, 0.27, 0.30, 0.31)),
        AluminiumHssFeedRow(30.0, listOf(0.06, 0.09, 0.14, 0.21, 0.23, 0.27, 0.29)),
        AluminiumHssFeedRow(40.0, listOf(0.05, 0.08, 0.13, 0.17, 0.21, 0.23, 0.26)),
        AluminiumHssFeedRow(50.0, listOf(0.07, 0.07, 0.12, 0.14, 0.18, 0.21, 0.23)),
        AluminiumHssFeedRow(65.0, listOf(0.03, 0.06, 0.10, 0.13, 0.16, 0.18, 0.21)),
        AluminiumHssFeedRow(80.0, listOf(null, null, 0.09, 0.12, 0.14, 0.18, 0.19)),
        AluminiumHssFeedRow(100.0, listOf(null, 0.05, 0.08, 0.10, 0.13, 0.14, 0.17)),
        AluminiumHssFeedRow(140.0, listOf(null, null, 0.05, 0.09, 0.12, 0.13, 0.16)),
        AluminiumHssFeedRow(200.0, listOf(null, null, 0.04, 0.08, 0.10, 0.12, 0.13)),
        AluminiumHssFeedRow(300.0, listOf(null, null, null, 0.06, 0.08, 0.10, 0.12)),
        AluminiumHssFeedRow(400.0, listOf(null, null, null, null, 0.06, 0.08, 0.09)),
        AluminiumHssFeedRow(600.0, listOf(null, null, null, null, null, 0.05, 0.08)),
        AluminiumHssFeedRow(1000.0, listOf(null, null, null, null, null, null, 0.04))
    )

    /**
     * Conservative bounded lookup shared by the handbook feed tables.
     * Exact area rows use the exact cell. Between two rows both cells must
     * exist; the smaller feed is selected. Missing cells are never bridged.
     */
    private fun conservativeLookup(
        diameterMm: Double,
        areaProductMm2: Double,
        diameters: List<Double>,
        rows: List<AluminiumHssFeedRow>,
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

    /** Kosovskiy, 2001, table 6.24: HSS or carbide end mills on cast iron. */
    fun castIronEndMillFeedPerTooth(
        diameterMm: Double,
        areaProductMm2: Double
    ): Double? = conservativeLookup(
        diameterMm,
        areaProductMm2,
        castIronDiameters,
        castIronFeedRows,
        maximumDiameterMm = 63.0
    )
}
