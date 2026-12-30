package com.byamios.millingmaster.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class MillingScenarioMatrixTest {
    private data class Scenario(val material: String, val cutter: String)

    private val scenarios = listOf(
        Scenario("Сталь 45", "Р6М5"),
        Scenario("Сталь 45", "Р6М5К5"),
        Scenario("Сталь 45", "Т15К6"),
        Scenario("Чугун СЧ20", "Р6М5"),
        Scenario("Чугун СЧ20", "Р6М5К5"),
        Scenario("Чугун СЧ20", "ВК8"),
        Scenario("Чугун", "Р6М5"),
        Scenario("Медь М1", "Р6М5"),
        Scenario("Медь М1", "Р6М5К5"),
        Scenario("Медь М1", "ВК8"),
        Scenario("Бронза БрОФ10-1", "Р6М5"),
        Scenario("Латунь Л63", "Р6М5"),
        Scenario("Латунь Л63", "ВК8"),
        Scenario("Алюминий Д16Т", "Р6М5"),
        Scenario("Алюминий Д16Т", "ВК8"),
        Scenario("Нержавеющая сталь AISI 304", "Р6М5")
    )

    @Test
    fun selectedOperatingPointsNeverExceedTargetsAcrossInputMatrix() {
        val diameters = listOf(0.5, 1.0, 1.5, 2.0, 3.0, 4.0, 6.0, 8.0, 10.0, 12.0, 16.0, 20.0, 25.0, 32.0, 50.0, 80.0, 100.0, 160.0, 200.0)
        val toothCounts = listOf(1, 2, 3, 4, 5, 6, 8, 10, 12, 16, 24)
        val machines = listOf(
            MachineStepSelector.fu400RpmSteps to MachineStepSelector.fu400FeedSteps,
            MachineStepSelector.machine6T13RpmSteps to MachineStepSelector.machine6T13FeedSteps
        )

        var checkedResults = 0

        scenarios.forEach { scenario ->
            diameters.forEach diameterLoop@{ diameter ->
                val preset = QuickMillingPresetSelector.select(
                    scenario.material,
                    scenario.cutter,
                    diameter
                ) ?: return@diameterLoop

                toothCounts.forEach { teeth ->
                    val input = MillingInput(
                        diameterMm = diameter,
                        effectiveTeeth = teeth,
                        cuttingSpeedMMin = preset.cuttingSpeedMMin,
                        feedPerToothMm = preset.feedPerToothMm
                    )

                    machines.forEach machineLoop@{ (rpmSteps, feedSteps) ->
                        val point = MillingOperatingPointSelector.select(input, rpmSteps, feedSteps)
                        assertNotNull(point)
                        val selectedRpm = point!!.selectedSpindleRpm
                        val selected = point.selectedResult

                        if (selectedRpm == null) {
                            assertNull(selected)
                            assertNull(point.feedTargetAtSelectedRpm)
                            return@machineLoop
                        }
                        if (selected == null) {
                            val feedTarget = point.feedTargetAtSelectedRpm!!
                            assertTrue(feedTarget < feedSteps.first())
                            return@machineLoop
                        }

                        assertTrue(rpmSteps.contains(selectedRpm))
                        assertTrue(feedSteps.contains(selected.feedMmMin))
                        assertTrue(selectedRpm <= point.theoreticalResult.rpmExact + 1e-9)
                        val feedTarget = point.feedTargetAtSelectedRpm!!
                        assertEquals(selectedRpm * teeth * preset.feedPerToothMm, feedTarget, 1e-9)
                        assertTrue(selected.feedMmMin <= feedTarget + 1e-9)
                        assertEquals(PI * diameter * selectedRpm / 1000.0, selected.actualCuttingSpeedMMin, 1e-9)

                        val actualFz = selected.feedMmMin / (selectedRpm * teeth)
                        assertTrue(actualFz <= preset.feedPerToothMm + 1e-12)
                        checkedResults++
                    }
                }
            }
        }

        assertTrue("Expected a broad matrix of valid operating points", checkedResults > 1000)
    }
}
