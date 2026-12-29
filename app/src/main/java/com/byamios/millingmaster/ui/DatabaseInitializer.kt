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
            ToolEntity(
                name = "Концевая фреза Р6М5",
                toolType = "Концевая фреза",
                toolMaterial = "Р6М5",
                notes = "Шаблон. Внеси фактический диаметр, число зубьев Zc и хвостовик по маркировке фрезы."
            ),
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

        // Versioned tool/material templates: existing users receive the expanded
        // catalogue once, while later user deletions remain respected.
        if (!preferences.getBoolean("catalog_templates_v2_initialized", false)) {
            val currentMaterials = database.workMaterialDao().observeAll().first()
            val additionalMaterials = listOf(
                WorkMaterialEntity(
                    name = "Нержавеющая сталь",
                    groupName = "M — Нержавеющие стали",
                    notes = "Укажи точную марку (например, AISI/EN/ГОСТ), состояние и твёрдость. Не все нержавеющие стали обрабатываются одинаково."
                ),
                WorkMaterialEntity(
                    name = "Латунь",
                    groupName = "N — Цветные металлы",
                    notes = "Укажи марку латуни и состояние; свинцовистые и малосвинцовистые латуни режутся по-разному."
                ),
                WorkMaterialEntity(
                    name = "Титановые сплавы",
                    groupName = "S — Титановые сплавы",
                    notes = "Численный автоподбор пока не задан: требуется конкретная марка сплава и каталог изготовителя инструмента."
                ),
                WorkMaterialEntity(
                    name = "Жаропрочные сплавы",
                    groupName = "S — Жаропрочные сплавы",
                    notes = "Численный автоподбор пока не задан: требуется конкретная марка сплава и каталог изготовителя инструмента."
                )
            )
            additionalMaterials.forEach { item ->
                if (currentMaterials.none { it.name.equals(item.name, ignoreCase = true) }) {
                    database.workMaterialDao().insert(item)
                }
            }

            val currentTools = database.toolDao().observeAll().first()
            // Remove only untouched legacy placeholders that contained invented
            // dimensions/counts. Any edited/user-owned record is preserved.
            currentTools.forEach { tool ->
                if (tool.name.equals("Концевая фреза Р6М5", ignoreCase = true) &&
                    tool.diameterMm == null && tool.cuttingEdges == 5 && tool.insertCount == null &&
                    tool.toolMaterial.equals("Р6М5", true) && tool.insertGrade.isBlank() &&
                    tool.holderOrShank.isBlank() && tool.notes.isBlank()
                ) {
                    database.toolDao().update(tool.copy(
                        cuttingEdges = null,
                        notes = "Шаблон. Внеси фактический диаметр, число зубьев Zc и хвостовик по маркировке фрезы."
                    ))
                }
                val unverifiedHead = tool.name.equals("Торцевая головка Ø200", true) ||
                    tool.name.equals("Торцевая головка Ø100", true)
                if (unverifiedHead && tool.toolMaterial.isBlank() && tool.cuttingEdges == null &&
                    tool.insertCount == null && tool.insertGrade.isBlank() && tool.holderOrShank.isBlank() &&
                    (tool.notes.isBlank() ||
                        tool.notes == "Укажи фактическое количество пластин по корпусу" ||
                        tool.notes == "Количество пластин требует подтверждения")
                ) {
                    database.toolDao().deleteById(tool.id)
                }
            }

            val templates = listOf(
                ToolEntity(
                    name = "Концевая фреза Р6М5",
                    toolType = "Концевая фреза",
                    toolMaterial = "Р6М5",
                    notes = "Быстрорежущая сталь. Типовой инструмент для пазов, уступов и контуров. Диаметр и Zc внеси по конкретной фрезе."
                ),
                ToolEntity(
                    name = "Концевая фреза Р6М5К5 (HSS-E)",
                    toolType = "Концевая фреза",
                    toolMaterial = "Р6М5К5",
                    notes = "Кобальтовая быстрорежущая сталь. Диаметр и Zc внеси по конкретной фрезе."
                ),
                ToolEntity(
                    name = "Шпоночная фреза Р6М5",
                    toolType = "Шпоночная фреза",
                    toolMaterial = "Р6М5",
                    notes = "Для шпоночных пазов и продольных канавок. Обычно двухзубая геометрия встречается часто, но Zc обязательно проверь по своей фрезе."
                ),
                ToolEntity(
                    name = "Дисковая отрезная фреза Р6М5",
                    toolType = "Дисковая отрезная фреза",
                    toolMaterial = "Р6М5",
                    notes = "Для узких пазов и отрезных работ. Внеси наружный диаметр, ширину, число зубьев и посадку по маркировке."
                ),
                ToolEntity(
                    name = "Дисковая трёхсторонняя фреза Р6М5",
                    toolType = "Дисковая фреза",
                    toolMaterial = "Р6М5",
                    notes = "Для пазов, уступов и обработки боковых поверхностей на горизонтальном станке. Укажи фактические D и Zc."
                ),
                ToolEntity(
                    name = "Цилиндрическая насадная фреза Р6М5",
                    toolType = "Цилиндрическая фреза",
                    toolMaterial = "Р6М5",
                    notes = "Для обработки плоскостей на горизонтальном шпинделе. Укажи фактические D и Zc."
                ),
                ToolEntity(
                    name = "Угловая фреза Р6М5",
                    toolType = "Угловая фреза",
                    toolMaterial = "Р6М5",
                    notes = "Для угловых канавок и наклонных поверхностей. Укажи угол, D и Zc."
                ),
                ToolEntity(
                    name = "Фреза Т-образная Р6М5",
                    toolType = "Т-образная фреза",
                    toolMaterial = "Р6М5",
                    notes = "Для Т-образных пазов. Укажи ширину шейки, диаметр головки и Zc."
                ),
                ToolEntity(
                    name = "Фреза «ласточкин хвост» Р6М5",
                    toolType = "Фреза типа ласточкин хвост",
                    toolMaterial = "Р6М5",
                    notes = "Для пазов типа «ласточкин хвост». Укажи угол, D и Zc."
                ),
                ToolEntity(
                    name = "Концевая цельнотвердосплавная фреза",
                    toolType = "Концевая фреза",
                    notes = "Твёрдый сплав. Внеси точную марку/серии, покрытие, геометрию, диаметр и Zc по паспорту изготовителя."
                ),
                ToolEntity(
                    name = "Торцевая головка со сменными пластинами",
                    toolType = "Торцевая головка со сменными пластинами",
                    notes = "Внеси модель корпуса, эффективный диаметр Dcap, число пластин и эффективное Zc. Марку пластины укажи отдельно."
                ),
                ToolEntity(
                    name = "Концевая корпусная фреза со сменными пластинами",
                    toolType = "Концевая корпусная фреза со сменными пластинами",
                    notes = "Внеси модель корпуса, Dcap, число пластин и эффективное Zc. Число пластин не подменяет Zc."
                ),
                ToolEntity(
                    name = "Дисковая фреза со сменными пластинами",
                    toolType = "Дисковая фреза со сменными пластинами",
                    notes = "Внеси модель корпуса, ширину резания, эффективный диаметр, число пластин и Zc по каталогу изготовителя."
                )
            )
            // Re-read after the cleanup above. The original snapshot is stale:
            // a legacy placeholder may have just been deleted, and the matching
            // replacement template must then be inserted.
            val toolsAfterCleanup = database.toolDao().observeAll().first()
            templates.forEach { template ->
                if (toolsAfterCleanup.none { it.name.equals(template.name, ignoreCase = true) }) {
                    database.toolDao().insert(template)
                }
            }
            preferences.edit().putBoolean("catalog_templates_v2_initialized", true).apply()
        }
    }
}
