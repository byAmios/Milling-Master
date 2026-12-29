package com.byamios.millingmaster.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import com.byamios.millingmaster.data.MachineEntity
import com.byamios.millingmaster.data.MillingDatabaseProvider
import com.byamios.millingmaster.data.ToolEntity
import com.byamios.millingmaster.data.WorkMaterialEntity
import kotlinx.coroutines.flow.first

@Composable
fun DatabaseInitializer() {
    val context = LocalContext.current
    val database = remember(context) { MillingDatabaseProvider.get(context) }

    LaunchedEffect(database) {
        val existingMachines = database.machineDao().observeAll().first()
        val fuMachine = existingMachines.firstOrNull {
            it.name.contains("FSS", ignoreCase = true) || it.name.contains("FU 400", ignoreCase = true)
        }
        if (fuMachine == null) {
            database.machineDao().insert(
                MachineEntity(
                    name = "FU 400 R",
                    model = "FU 400 R",
                    notes = "Горизонтально-фрезерный. 18 ступеней шпинделя: 28–1400 об/мин; 18 ступеней подачи X/Y: 16–800 мм/мин."
                )
            )
        } else {
            database.machineDao().update(
                fuMachine.copy(
                    name = "FU 400 R",
                    model = "FU 400 R",
                    notes = "Горизонтально-фрезерный. 18 ступеней шпинделя: 28–1400 об/мин; 18 ступеней подачи X/Y: 16–800 мм/мин."
                )
            )
        }
        val machine6T13 = existingMachines.firstOrNull {
            it.name.contains("6Т13-29", ignoreCase = true) || it.model.contains("6Т13-29", ignoreCase = true)
        }
        if (machine6T13 == null) {
            database.machineDao().insert(
                MachineEntity(
                    name = "6Т13-29",
                    model = "6Т13-29",
                    notes = "Вертикально-фрезерный. Подтверждённые ступени шпинделя: 31,5–1600 об/мин; подачи X/Y: 12,5–1600 мм/мин. Для Z известен максимум 530 мм/мин, точные ступени не заданы."
                )
            )
        } else if (machine6T13.notes.contains("Точные ступени требуют проверки", ignoreCase = true)) {
            database.machineDao().update(
                machine6T13.copy(
                    notes = "Вертикально-фрезерный. Подтверждённые ступени шпинделя: 31,5–1600 об/мин; подачи X/Y: 12,5–1600 мм/мин. Для Z известен максимум 530 мм/мин, точные ступени не заданы."
                )
            )
        }
        // Seed missing defaults individually. A partially populated database must
        // still receive the other built-in records without duplicating user entries.
        val existingMaterials = database.workMaterialDao().observeAll().first()
        listOf("Сталь", "Чугун", "Медь", "Бронза", "Алюминий").forEach { name ->
            if (existingMaterials.none { it.name.equals(name, ignoreCase = true) }) {
                database.workMaterialDao().insert(WorkMaterialEntity(name = name, groupName = "Материал"))
            }
        }

        val existingTools = database.toolDao().observeAll().first()
        val defaultTools = listOf(
            ToolEntity(name = "Концевая фреза Р6М5", toolType = "Концевая фреза", toolMaterial = "Р6М5", cuttingEdges = 5),
            ToolEntity(name = "Дисковая фреза Р6М5", toolType = "Дисковая фреза", toolMaterial = "Р6М5"),
            ToolEntity(name = "Торцевая головка Ø200", toolType = "Торцевая головка", diameterMm = 200.0, notes = "Укажи фактическое количество пластин по корпусу"),
            ToolEntity(name = "Торцевая головка Ø100", toolType = "Торцевая головка", diameterMm = 100.0, notes = "Укажи фактическое количество пластин по корпусу")
        )
        defaultTools.forEach { defaultTool ->
            if (existingTools.none { it.name.equals(defaultTool.name, ignoreCase = true) }) {
                database.toolDao().insert(defaultTool)
            }
        }
    }
}
