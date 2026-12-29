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
        if (database.machineDao().observeAll().first().isEmpty()) {
            database.machineDao().insert(MachineEntity(name = "FSS 400R", model = "FSS 400R"))
            database.machineDao().insert(MachineEntity(name = "6Т13-29", model = "6Т13-29"))
        }
        if (database.workMaterialDao().observeAll().first().isEmpty()) {
            listOf("Сталь", "Чугун", "Медь", "Бронза", "Алюминий").forEach { name ->
                database.workMaterialDao().insert(WorkMaterialEntity(name = name, groupName = "Материал"))
            }
        }
        if (database.toolDao().observeAll().first().isEmpty()) {
            database.toolDao().insert(ToolEntity(name = "Концевая фреза Р6М5", toolType = "Концевая фреза", toolMaterial = "Р6М5", cuttingEdges = 5))
            database.toolDao().insert(ToolEntity(name = "Дисковая фреза Р6М5", toolType = "Дисковая фреза", toolMaterial = "Р6М5"))
            database.toolDao().insert(ToolEntity(name = "Торцевая головка Ø200", toolType = "Торцевая головка", diameterMm = 200.0, insertCount = 12))
            database.toolDao().insert(ToolEntity(name = "Торцевая головка Ø100", toolType = "Торцевая головка", diameterMm = 100.0, insertCount = 8, notes = "Количество пластин требует подтверждения"))
        }
    }
}
