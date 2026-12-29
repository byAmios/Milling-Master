package com.byamios.millingmaster.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.byamios.millingmaster.data.MachineEntity
import com.byamios.millingmaster.data.MillingDatabaseProvider
import com.byamios.millingmaster.data.ToolEntity
import com.byamios.millingmaster.data.WorkMaterialEntity
import kotlinx.coroutines.launch

private val ToolPanel = Color(0xFF1B2228)
private val ToolAccent = Color(0xFFFF9B42)
private val ToolMuted = Color(0xFF9AA7B1)

@Composable
fun ToolCatalogScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val database = remember(context) { MillingDatabaseProvider.get(context) }
    val tools by database.toolDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ToolEntity?>(null) }

    LaunchedEffect(database) {
        if (database.machineDao().observeAll().let { flow ->
                var isEmpty = true
                flow.collect { machines ->
                    isEmpty = machines.isEmpty()
                    return@collect
                }
                isEmpty
            }) {
            database.machineDao().insert(MachineEntity(name = "FSS 400R", model = "FSS 400R"))
            database.machineDao().insert(MachineEntity(name = "6Т13-29", model = "6Т13-29"))
        }
        if (database.workMaterialDao().observeAll().let { flow ->
                var isEmpty = true
                flow.collect { materials ->
                    isEmpty = materials.isEmpty()
                    return@collect
                }
                isEmpty
            }) {
            listOf("Сталь", "Чугун", "Медь", "Бронза", "Алюминий").forEach { name ->
                database.workMaterialDao().insert(WorkMaterialEntity(name = name, groupName = "Материал"))
            }
        }
        if (database.toolDao().observeAll().let { flow ->
                var isEmpty = true
                flow.collect { existing ->
                    isEmpty = existing.isEmpty()
                    return@collect
                }
                isEmpty
            }) {
            database.toolDao().insert(ToolEntity(name = "Концевая фреза Р6М5", toolType = "Концевая фреза", toolMaterial = "Р6М5"))
            database.toolDao().insert(ToolEntity(name = "Дисковая фреза Р6М5", toolType = "Дисковая фреза", toolMaterial = "Р6М5"))
            database.toolDao().insert(ToolEntity(name = "Торцевая головка Ø200", toolType = "Торцевая головка", diameterMm = 200.0, insertCount = 12))
            database.toolDao().insert(ToolEntity(name = "Торцевая головка Ø100", toolType = "Торцевая головка", diameterMm = 100.0, insertCount = 8, notes = "Количество пластин требует подтверждения"))
        }
    }

    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Каталог инструмента", fontWeight = FontWeight.Bold)
                Text("Локальная база данных", color = ToolMuted)
            }
            Button(onClick = { editing = null; showEditor = true }) { Text("Добавить") }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(tools, key = { it.id }) { tool ->
                Card(colors = CardDefaults.cardColors(containerColor = ToolPanel), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                        Text(tool.name, fontWeight = FontWeight.SemiBold)
                        val details = buildList {
                            if (tool.toolMaterial.isNotBlank()) add("Материал инструмента: ${tool.toolMaterial}")
                            tool.diameterMm?.let { add("Диаметр: ${it} мм") }
                            tool.cuttingEdges?.let { add("Зубьев: $it") }
                            tool.insertCount?.let { add("Пластин: $it") }
                            if (tool.insertGrade.isNotBlank()) add("Марка пластин: ${tool.insertGrade}")
                        }
                        if (details.isNotEmpty()) {
                            Spacer(Modifier.height(5.dp))
                            Text(details.joinToString(" • "), color = ToolMuted)
                        }
                        if (tool.notes.isNotBlank()) Text(tool.notes, color = ToolMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { editing = tool; showEditor = true }) { Text("Изменить") }
                            TextButton(onClick = { scope.launch { database.toolDao().deleteById(tool.id) } }) { Text("Удалить", color = Color(0xFFFF8A80)) }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        ToolEditorDialog(
            initial = editing,
            onDismiss = { showEditor = false },
            onSave = { item ->
                scope.launch {
                    if (item.id == 0L) database.toolDao().insert(item) else database.toolDao().update(item)
                }
                showEditor = false
            }
        )
    }
}

@Composable
private fun ToolEditorDialog(
    initial: ToolEntity?,
    onDismiss: () -> Unit,
    onSave: (ToolEntity) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var type by remember(initial) { mutableStateOf(initial?.toolType.orEmpty()) }
    var material by remember(initial) { mutableStateOf(initial?.toolMaterial.orEmpty()) }
    var diameter by remember(initial) { mutableStateOf(initial?.diameterMm?.toString().orEmpty()) }
    var count by remember(initial) { mutableStateOf((initial?.insertCount ?: initial?.cuttingEdges)?.toString().orEmpty()) }
    var grade by remember(initial) { mutableStateOf(initial?.insertGrade.orEmpty()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новый инструмент" else "Изменить инструмент") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Название") }, singleLine = true)
                OutlinedTextField(type, { type = it }, label = { Text("Тип инструмента") }, singleLine = true)
                OutlinedTextField(material, { material = it }, label = { Text("Материал инструмента") }, singleLine = true)
                OutlinedTextField(diameter, { diameter = it }, label = { Text("Диаметр, мм") }, singleLine = true)
                OutlinedTextField(count, { count = it }, label = { Text("Зубья / пластины, шт.") }, singleLine = true)
                OutlinedTextField(grade, { grade = it }, label = { Text("Марка пластин") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Примечание") })
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && type.isNotBlank(),
                onClick = {
                    onSave(
                        ToolEntity(
                            id = initial?.id ?: 0L,
                            name = name.trim(),
                            toolType = type.trim(),
                            toolMaterial = material.trim(),
                            diameterMm = diameter.replace(',', '.').toDoubleOrNull(),
                            insertCount = count.toIntOrNull(),
                            insertGrade = grade.trim(),
                            notes = notes.trim()
                        )
                    )
                }
            ) { Text("Сохранить") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
