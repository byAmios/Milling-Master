package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuickMillingPresetTest {
    @Test
    fun selectsHssCopperPresetWithoutExtraGeometry() {
        val preset = QuickMillingPresetSelector.select("Медь М1", "Р6М5", 16.0)!!

        assertEquals(28.0, preset.cuttingSpeedMMin, 0.0)
        assertEquals(0.03, preset.feedPerToothMm, 0.0)
        assertEquals("Медь / обычная бронза", preset.workpieceLabel)
        assertEquals("быстрорежущая сталь Р6М5/HSS", preset.cutterLabel)
    }

    @Test
    fun keepsT15K6ForSteelAndVk8ForNonFerrousOrGrayIron() {
        val hss = QuickMillingPresetSelector.select("Сталь 45", "Р6М5", 16.0)!!
        val tk = QuickMillingPresetSelector.select("Сталь 45", "Т15К6", 16.0)!!
        val vkBrass = QuickMillingPresetSelector.select("Латунь Л63", "ВК8", 16.0)!!
        val vkIron = QuickMillingPresetSelector.select("Чугун СЧ20", "ВК8", 16.0)!!

        assertEquals(22.0, hss.cuttingSpeedMMin, 0.0)
        assertEquals(90.0, tk.cuttingSpeedMMin, 0.0)
        assertEquals(140.0, vkBrass.cuttingSpeedMMin, 0.0)
        assertEquals(80.0, vkIron.cuttingSpeedMMin, 0.0)
    }

    @Test
    fun supportsHssEAndOrdinaryBronzeButMarksItsApproximation() {
        val preset = QuickMillingPresetSelector.select("Бронза БрОФ10-1", "Р6М5К5", 16.0)!!

        assertEquals(28.0, preset.cuttingSpeedMMin, 0.0)
        assertEquals(0.03, preset.feedPerToothMm, 0.0)
        assertEquals("Р6М5К5/HSS-E (стартовые значения по профилю HSS)", preset.cutterLabel)
    }

    @Test
    fun rejectsHighStrengthBronzeUntilGradeSpecificDataExists() {
        assertNull(QuickMillingPresetSelector.select("Бронза БрАЖ9-4", "Р6М5", 16.0))
        assertNull(QuickMillingPresetSelector.select("Бронза БрБ2", "ВК8", 16.0))
        assertNull(QuickMillingPresetSelector.select("Алюминиевая бронза", "Р6М5К5", 16.0))
    }

    @Test
    fun rejectsSpecialSteelAndNonGrayCastIronWithoutDedicatedProfiles() {
        assertNull(QuickMillingPresetSelector.select("Сталь ХН77ТЮР", "Р6М5", 16.0))
        assertNull(QuickMillingPresetSelector.select("Сталь ШХ15", "Р6М5", 16.0))
        assertNull(QuickMillingPresetSelector.select("Сталь У8А", "Р6М5", 16.0))
        assertNull(QuickMillingPresetSelector.select("Жаропрочная сталь", "Т15К6", 16.0))
        assertNull(QuickMillingPresetSelector.select("Инструментальная сталь У8", "Р6М5", 16.0))
        assertNull(QuickMillingPresetSelector.select("Сталь 60С2А", "Р6М5", 16.0))
        assertNull(QuickMillingPresetSelector.select("Чугун ВЧ60", "Р6М5", 16.0))
        assertNull(QuickMillingPresetSelector.select("Ковкий чугун КЧ35", "Р6М5", 16.0))
        assertNull(QuickMillingPresetSelector.select("Белый чугун", "ВК8", 16.0))
    }

    @Test
    fun rejectsUnsupportedCarbideMaterialPairs() {
        assertNull(QuickMillingPresetSelector.select("Медь М1", "Т15К6", 16.0))
        assertNull(QuickMillingPresetSelector.select("Алюминий", "Т15К6", 16.0))
        assertNull(QuickMillingPresetSelector.select("Сталь 45", "ВК8", 16.0))
        assertNull(QuickMillingPresetSelector.select("Нержавеющая сталь AISI 304", "ВК8", 16.0))
        assertNull(QuickMillingPresetSelector.select("Чугун", "ВК8", 16.0))
        assertNull(QuickMillingPresetSelector.select("Чугун СЧ20", "Т15К6", 16.0))
    }

    @Test
    fun supportsBrassAluminiumStainlessAndGrayCastIronHssProfiles() {
        assertEquals(45.0, QuickMillingPresetSelector.select("Латунь Л63", "Р6М5", 16.0)!!.cuttingSpeedMMin, 0.0)
        assertEquals(60.0, QuickMillingPresetSelector.select("Алюминий", "Р6М5", 16.0)!!.cuttingSpeedMMin, 0.0)
        assertEquals(12.0, QuickMillingPresetSelector.select("Нержавеющая сталь 12Х18Н10Т", "Р6М5", 16.0)!!.cuttingSpeedMMin, 0.0)
        assertEquals(18.0, QuickMillingPresetSelector.select("Чугун СЧ20", "Р6М5", 16.0)!!.cuttingSpeedMMin, 0.0)
    }

    @Test
    fun adjustsHssFeedForToolDiameter() {
        val copper2 = QuickMillingPresetSelector.select("Медь М1", "Р6М5", 2.0)!!
        val copper3 = QuickMillingPresetSelector.select("Медь М1", "Р6М5", 3.0)!!
        val copper4 = QuickMillingPresetSelector.select("Медь М1", "Р6М5", 4.0)!!
        val aluminium6 = QuickMillingPresetSelector.select("Алюминий", "Р6М5", 6.0)!!
        val steel2 = QuickMillingPresetSelector.select("Сталь 45", "Р6М5", 2.0)!!
        val steel2HssE = QuickMillingPresetSelector.select("Сталь 45", "Р6М5К5", 2.0)!!
        val steel3 = QuickMillingPresetSelector.select("Сталь 45", "Р6М5", 3.0)!!
        val steel4 = QuickMillingPresetSelector.select("Сталь 45", "Р6М5", 4.0)!!
        val steel8 = QuickMillingPresetSelector.select("Сталь 45", "Р6М5", 8.0)!!
        val steel16 = QuickMillingPresetSelector.select("Сталь 45", "Р6М5", 16.0)!!
        val vk8Copper2 = QuickMillingPresetSelector.select("Медь М1", "ВК8", 2.0)!!
        val vk8Aluminium8 = QuickMillingPresetSelector.select("Алюминий", "ВК8", 8.0)!!
        val tkSteel8 = QuickMillingPresetSelector.select("Сталь 45", "Т15К6", 8.0)!!
        val grayIron8 = QuickMillingPresetSelector.select("Чугун СЧ20", "Р6М5", 8.0)!!

        assertEquals(0.0127, copper2.feedPerToothMm, 0.0000001)
        assertEquals(0.0127, copper3.feedPerToothMm, 0.0000001)
        assertEquals(0.0178, copper4.feedPerToothMm, 0.0000001)
        assertEquals(0.0254, aluminium6.feedPerToothMm, 0.0000001)
        assertEquals(0.003, steel2.feedPerToothMm, 0.0000001)
        assertEquals(0.003, steel2HssE.feedPerToothMm, 0.0000001)
        assertEquals(0.003, steel3.feedPerToothMm, 0.0000001)
        assertEquals(0.008, steel4.feedPerToothMm, 0.0000001)
        assertEquals(0.015, steel8.feedPerToothMm, 0.0000001)
        assertEquals(0.025, steel16.feedPerToothMm, 0.0000001)
        assertEquals(0.0127, vk8Copper2.feedPerToothMm, 0.0000001)
        assertEquals(0.0381, vk8Aluminium8.feedPerToothMm, 0.0000001)
        assertEquals(0.0381, tkSteel8.feedPerToothMm, 0.0000001)
        assertEquals(0.020, grayIron8.feedPerToothMm, 0.0000001)
    }

    @Test
    fun leavesBaseFeedUnchangedWhenDiameterIsMissing() {
        val preset = QuickMillingPresetSelector.select("Медь М1", "Р6М5")!!
        assertEquals(0.03, preset.feedPerToothMm, 0.0)
    }

    @Test
    fun blocksGenericPresetForHighHardnessMaterial() {
        assertNull(QuickMillingPresetSelector.select("Сталь 45", "Р6М5", 16.0, 250))
        assertNull(QuickMillingPresetSelector.select("Сталь 45", "Р6М5", 16.0, 280))
        assertNull(QuickMillingPresetSelector.select("Нержавеющая сталь", "Р6М5", 16.0, 300))
        assertEquals(
            22.0,
            QuickMillingPresetSelector.select("Сталь 45", "Р6М5", 16.0, 249)!!.cuttingSpeedMMin,
            0.0
        )
    }

    @Test
    fun returnsNoPresetForUnknownMaterialOrCutterMaterial() {
        assertNull(QuickMillingPresetSelector.select("Титан ВТ6", "Р6М5", 16.0))
        assertNull(QuickMillingPresetSelector.select("Сталь 45", "Неизвестная марка", 16.0))
    }
}
