package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuickMillingPresetTest {
    @Test
    fun selectsHssCopperPresetWithoutExtraGeometry() {
        val preset = QuickMillingPresetSelector.select("Медь М1", "Р6М5")!!

        assertEquals(28.0, preset.cuttingSpeedMMin, 0.0)
        assertEquals(0.03, preset.feedPerToothMm, 0.0)
        assertEquals("Медь / бронза", preset.workpieceLabel)
        assertEquals("быстрорежущая сталь HSS", preset.cutterLabel)
    }

    @Test
    fun distinguishesCarbideFromHssForSteel() {
        val hss = QuickMillingPresetSelector.select("Сталь 45", "Р6М5")!!
        val carbide = QuickMillingPresetSelector.select("Сталь 45", "Т15К6")!!

        assertEquals(22.0, hss.cuttingSpeedMMin, 0.0)
        assertEquals(90.0, carbide.cuttingSpeedMMin, 0.0)
    }

    @Test
    fun supportsHssEAndBronzeFamily() {
        val preset = QuickMillingPresetSelector.select("Бронза БрАЖ", "Р6М5К5")!!

        assertEquals(28.0, preset.cuttingSpeedMMin, 0.0)
        assertEquals("кобальтовая быстрорежущая сталь HSS-E", preset.cutterLabel)
    }

    @Test
    fun supportsBrassAndAluminium() {
        assertEquals(
            45.0,
            QuickMillingPresetSelector.select("Латунь Л63", "Р6М5")!!.cuttingSpeedMMin,
            0.0
        )
        assertEquals(
            180.0,
            QuickMillingPresetSelector.select("Алюминий", "ВК8")!!.cuttingSpeedMMin,
            0.0
        )
    }

    @Test
    fun supportsStainlessAndCastIronProfiles() {
        assertEquals(
            12.0,
            QuickMillingPresetSelector.select("Нержавеющая сталь 12Х18Н10Т", "Р6М5")!!.cuttingSpeedMMin,
            0.0
        )
        assertEquals(
            60.0,
            QuickMillingPresetSelector.select("Нержавеющая сталь", "ВК8")!!.cuttingSpeedMMin,
            0.0
        )
        assertEquals(
            18.0,
            QuickMillingPresetSelector.select("Чугун СЧ20", "Р6М5")!!.cuttingSpeedMMin,
            0.0
        )
        assertEquals(
            80.0,
            QuickMillingPresetSelector.select("Чугун", "Т15К6")!!.cuttingSpeedMMin,
            0.0
        )
    }

    @Test
    fun returnsNoPresetForUnknownMaterialOrCutterMaterial() {
        assertNull(QuickMillingPresetSelector.select("Титан ВТ6", "Р6М5"))
        assertNull(QuickMillingPresetSelector.select("Сталь 45", "Неизвестная марка"))
    }
}
