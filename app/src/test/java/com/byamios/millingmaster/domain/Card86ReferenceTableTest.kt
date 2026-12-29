package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Card86ReferenceTableTest {
    @Test
    fun calculatesD16ThreeToothBronzeModeFromPrintedCard86() {
        val result = Card86ReferenceTable.calculate(
            Card86Input(
                diameterMm = 16.0,
                effectiveTeeth = 3,
                widthMm = 5.0,
                depthMm = 6.0,
                feedPerToothMm = 0.06,
                workpieceGrade = "Бр.ОС 10-10",
                toolGrade = "Р6М5",
                toolLifeMinutes = 60,
                surfaceHasCrust = false,
                coolantUsed = true
            )
        )!!

        // Card 86, position 14, feed column up to 0.06 mm/tooth:
        // Vt=103 m/min, Nt=0.64 kW. Bf/Bn=0.5 gives KvB=KNb=1.10.
        assertEquals(14, result.position)
        assertEquals(0.06, result.feedLimitMm, 0.0)
        assertEquals(103.0, result.baseCuttingSpeedMMin, 0.0)
        assertEquals(0.64, result.baseCuttingPowerKw, 0.0001)
        assertEquals(1.10, result.widthFactor, 0.0)
        assertEquals(90.64, result.cuttingSpeedMMin, 0.0001)
        assertEquals(0.5632, result.cuttingPowerKw, 0.0001)
    }

    @Test
    fun appliesAllCard86CorrectionFactors() {
        val result = Card86ReferenceTable.calculate(
            Card86Input(
                diameterMm = 16.0,
                effectiveTeeth = 3,
                widthMm = 5.0,
                depthMm = 6.0,
                feedPerToothMm = 0.06,
                workpieceGrade = "Бр.АЖН10-4-4",
                toolGrade = "Р6М3",
                toolLifeMinutes = 45,
                surfaceHasCrust = true,
                coolantUsed = false
            )
        )!!

        // 0.80 * 0.90 * 1.10 * 1.10 * 0.85 * 0.80 = 0.592416
        assertEquals(0.80, result.materialFactor, 0.0)
        assertEquals(0.90, result.toolFactor, 0.0)
        assertEquals(1.10, result.toolLifeFactor, 0.0)
        assertEquals(1.10, result.widthFactor, 0.0)
        assertEquals(0.85, result.surfaceFactor, 0.0)
        assertEquals(0.80, result.coolantFactor, 0.0)
        assertEquals(61.018848, result.cuttingSpeedMMin, 0.0001)
        assertEquals(0.37914624, result.cuttingPowerKw, 0.0001)
    }

    @Test
    fun acceptsTheExactBronzeGradePrintedInCard86() {
        assertEquals(0.80, Card86ReferenceTable.materialFactor("Бр.АЖН10-4-4")!!, 0.0)
    }

    @Test
    fun rejectsPureCopperUnknownAlloysAndUnsupportedToolGrades() {
        assertNull(Card86ReferenceTable.materialFactor("Медь"))
        assertNull(Card86ReferenceTable.materialFactor("М0"))
        assertNull(Card86ReferenceTable.materialFactor("Л63"))
        assertNull(Card86ReferenceTable.toolGradeFactor("Р6М5К5"))
        assertNull(Card86ReferenceTable.toolGradeFactor("ВК8"))
    }

    @Test
    fun appliesTheMaximumWidthCorrectionForVeryNarrowEngagement() {
        val result = Card86ReferenceTable.calculate(
            Card86Input(
                diameterMm = 16.0,
                effectiveTeeth = 3,
                widthMm = 1.0,
                depthMm = 6.0,
                feedPerToothMm = 0.06,
                workpieceGrade = "Бр.ОС 10-10",
                toolGrade = "Р6М5"
            )
        )!!
        assertEquals(1.20, result.widthFactor, 0.0)
    }

    @Test
    fun rejectsD16FiveToothToolBecauseCard86DefinesThreeTeethInThisDiameterBand() {
        assertNull(
            Card86ReferenceTable.calculate(
                Card86Input(
                    diameterMm = 16.0,
                    effectiveTeeth = 5,
                    widthMm = 5.0,
                    depthMm = 6.0,
                    feedPerToothMm = 0.06,
                    workpieceGrade = "Бр.ОС 10-10",
                    toolGrade = "Р6М5"
                )
            )
        )
    }

    @Test
    fun rejectsGeometryOutsideTheSelectedPrintedRow() {
        val base = Card86Input(
            diameterMm = 16.0,
            effectiveTeeth = 3,
            widthMm = 5.0,
            depthMm = 6.0,
            feedPerToothMm = 0.06,
            workpieceGrade = "Бр.ОС 10-10",
            toolGrade = "Р6М5"
        )
        assertNull(Card86ReferenceTable.calculate(base.copy(widthMm = 10.1)))
        val nextDepthRow = Card86ReferenceTable.calculate(base.copy(depthMm = 6.1))!!
        assertEquals(15, nextDepthRow.position)
        assertNull(Card86ReferenceTable.calculate(base.copy(feedPerToothMm = 0.16)))
        assertNull(Card86ReferenceTable.calculate(base.copy(toolLifeMinutes = 75)))
    }

    @Test
    fun selectsPrintedDiameterBandAndFeedCeilingConservatively() {
        val result = Card86ReferenceTable.calculate(
            Card86Input(
                diameterMm = 15.0,
                effectiveTeeth = 3,
                widthMm = 10.0,
                depthMm = 6.0,
                feedPerToothMm = 0.07,
                workpieceGrade = "Д16",
                toolGrade = "Р12"
            )
        )!!

        assertEquals(14, result.position)
        assertEquals(0.10, result.feedLimitMm, 0.0)
        assertEquals(93.0, result.baseCuttingSpeedMMin, 0.0)
    }
}
