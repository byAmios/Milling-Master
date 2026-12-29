package com.byamios.millingmaster.domain

/**
 * Tabulated reference values copied from V. L. Kosovskiy,
 * "Справочник фрезеровщика", 4th ed., 2001, table 6.26.
 *
 * The table is for HSS end mills cutting aluminium alloys.
 * Rows are the product ap*ae (mm²); columns are cutter diameter (mm).
 * For values between rows/columns, the lookup deliberately chooses the
 * next larger ap*ae row and next smaller diameter column.
 */
object MillingReferenceTables {
    private data class AluminiumHssFeedRow(
        val areaProductMm2: Double,
        val feedsByDiameter: List<Double?>
    )

    private val aluminiumDiameters = listOf(8.0, 12.0, 16.0, 20.0, 25.0, 32.0, 63.0)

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
     * Returns a tabulated fz in mm/tooth, or null outside the table domain.
     *
     * Exact area rows use their exact cell. Between area rows, the lower
     * feed of the two neighboring cells is used. Between diameter columns,
     * the lower-diameter column is selected. No extrapolation or interpolation
     * is performed.
     */
    fun aluminiumHssEndMillFeedPerTooth(
        diameterMm: Double,
        areaProductMm2: Double
    ): Double? {
        if (!diameterMm.isFinite() || diameterMm < aluminiumDiameters.first() ||
            diameterMm > aluminiumDiameters.last()
        ) return null
        if (!areaProductMm2.isFinite() ||
            areaProductMm2 < aluminiumHssFeedRows.first().areaProductMm2 ||
            areaProductMm2 > aluminiumHssFeedRows.last().areaProductMm2
        ) return null

        val diameterIndex = aluminiumDiameters.indexOfLast { it <= diameterMm }
        val exactRow = aluminiumHssFeedRows.firstOrNull { it.areaProductMm2 == areaProductMm2 }
        if (exactRow != null) return exactRow.feedsByDiameter.getOrNull(diameterIndex)

        val lowerRow = aluminiumHssFeedRows.lastOrNull { it.areaProductMm2 < areaProductMm2 }
        val upperRow = aluminiumHssFeedRows.firstOrNull { it.areaProductMm2 > areaProductMm2 }
        val lowerFeed = lowerRow?.feedsByDiameter?.getOrNull(diameterIndex)
        val upperFeed = upperRow?.feedsByDiameter?.getOrNull(diameterIndex)
        return listOfNotNull(lowerFeed, upperFeed).minOrNull()
    }
}
