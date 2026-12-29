package com.byamios.millingmaster.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import com.byamios.millingmaster.data.MachineEntity
import com.byamios.millingmaster.data.MillingDatabaseProvider
import com.byamios.millingmaster.data.ToolEntity
import com.byamios.millingmaster.data.WorkMaterialEntity
import com.byamios.millingmaster.domain.MachineStepSelector
import kotlinx.coroutines.flow.first

@Composable
fun DatabaseInitializer() {
    val context = LocalContext.current
    val database = remember(context) { MillingDatabaseProvider.get(context) }

    LaunchedEffect(database) {
        val preferences = context.getSharedPreferences("milling_master", Context.MODE_PRIVATE)
        if (!preferences.getBoolean("default_catalogs_initialized", false)) {
        val existingMachines = database.machineDao().observeAll().first()
        val fuMachine = existingMachines.firstOrNull {
            MachineStepSelector.isFu400R(it.name, it.model) ||
                it.name.contains("FSS", ignoreCase = true)
        }
        if (fuMachine == null) {
            database.machineDao().insert(
                MachineEntity(
                    name = "FU 400 R",
                    model = "FU 400 R",
                    notes = "Горизонтально-фрезерный. 18 ступеней шпинделя: 28–1400 об/мин; 18 ступеней подачи: 16–800 мм/мин."
                )
            )
        } else if (fuMachine.name.contains("FSS", ignoreCase = true) ||
            fuMachine.model.contains("FSS", ignoreCase = true)) {
            // Migrate the old alias once, but preserve user-entered notes.
            database.machineDao().update(
                fuMachine.copy(
                    name = "FU 400 R",
                    model = "FU 400 R"
                )
            )
        }
        val machine6T13 = existingMachines.firstOrNull {
            MachineStepSelector.is6T13_29(it.name, it.model)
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
        // Earlier development builds seeded guessed insert counts. Remove only
        // those exact untouched defaults; keep any values the user has edited.
        existingTools.forEach { tool ->
            val oldUnverified200 = tool.name.equals("Торцевая головка Ø200", true) &&
                tool.diameterMm == 200.0 && tool.insertCount == 12 &&
                tool.cuttingEdges == null && tool.toolMaterial.isBlank() &&
                tool.insertGrade.isBlank() && tool.notes.isBlank()
            val oldUnverified100 = tool.name.equals("Торцевая головка Ø100", true) &&
                tool.diameterMm == 100.0 && tool.insertCount == 8 &&
                tool.cuttingEdges == null &&
                tool.notes == "Количество пластин требует подтверждения"
            if (oldUnverified200 || oldUnverified100) {
                database.toolDao().update(
                    tool.copy(
                        insertCount = null,
                        notes = "Количество пластин не подтверждено. Укажи фактическое число по корпусу."
                    )
                )
            }
        }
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
            // Mark only after all seed/migration operations completed successfully.
            preferences.edit().putBoolean("default_catalogs_initialized", true).apply()
        }
    }
}
