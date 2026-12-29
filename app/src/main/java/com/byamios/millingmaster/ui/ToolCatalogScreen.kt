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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.byamios.millingmaster.data.MillingDatabaseProvider
import com.byamios.millingmaster.data.ToolEntity
import kotlinx.coroutines.launch

private val ToolPanel = Color(0xFF1B2228)
private val ToolAccent = Color(0xFFFF9B42)
private val ToolMuted = Color(0xFF9AA7B1)

private val ToolMaterialOptions = listOf(
    // Быстрорежущие стали, перечисленные в справочнике В. Л. Косовского.
    "Р6М5 (HSS)",
    "Р18 (HSS)",
    "10Р6М5 (HSS)",
    "Р6М3 (HSS)",
    "Р9 (HSS)",
    "Р12 (HSS)",
    "Р6М5К5 (HSS-E)",
    "Р9Ф2К10 (HSS-E)",
    "Р9М4К8 (HSS-E)",
    "Р18Ф2К5 (HSS-E)",
    "Р10Ф5К5 (HSS-E)",
    // Твёрдые сплавы: марки ТК и ВК не взаимозаменяемы.
    "Т5К10",
    "Т15К6",
    "Т14К8",
    "ТТ7К12",
    "ТТ20К9",
    "ТТ8К6",
    "Т30К4",
    "Т5К12В",
    "ВК2",
    "ВК4",
    "ВК5М",
    "ВК6",
    "ВК8",
    "ВК10-ОМ",
    "ВК3М",
    "ВК6М",
    "ВК8В",
    // Современные и сверхтвёрдые материалы требуют данных конкретного производителя.
    "Твёрдый сплав с покрытием (марка уточняется)",
    "Минералокерамика ВОК-60",
    "Минералокерамика В-3",
    "Минералокерамика ВШ-75",
    "Сверхтвёрдый материал Композит 01",
    "Сверхтвёрдый материал Композит 02",
    "Сверхтвёрдый материал Композит 05",
    "Сверхтвёрдый материал Композит 10",
    "Сверхтвёрдый материал Композит 10Д",
    "CBN / эльбор",
    "PCD / алмаз"
)

@Composable
fun ToolCatalogScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val database = remember(context) { MillingDatabaseProvider.get(context) }
    val tools by database.toolDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ToolEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<ToolEntity?>(null) }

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
                            tool.cuttingEdges?.let { add("Эффективное число зубьев Zc: $it") }
                            tool.insertCount?.let { add("Физическое число пластин: $it") }
                            if (tool.insertGrade.isNotBlank()) {
                                add(if (tool.insertCount != null || tool.toolType.contains("пластин", true) || tool.toolType.contains("голов", true))
                                    "Марка пластины: ${tool.insertGrade}"
                                else "Марка режущего материала: ${tool.insertGrade}")
                            }
                            if (tool.holderOrShank.isNotBlank()) add("Хвостовик / оправка: ${tool.holderOrShank}")
                        }
                        if (details.isNotEmpty()) {
                            Spacer(Modifier.height(5.dp))
                            Text(details.joinToString(" • "), color = ToolMuted)
                        }
                        if (tool.notes.isNotBlank()) Text(tool.notes, color = ToolMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { editing = tool; showEditor = true }) { Text("Изменить") }
                            TextButton(onClick = { pendingDelete = tool }) { Text("Удалить", color = Color(0xFFFF8A80)) }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { tool ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить инструмент?") },
            text = { Text("Запись «${tool.name}» будет удалена из каталога.") },
            confirmButton = {
                Button(onClick = {
                    scope.launch { database.toolDao().deleteById(tool.id) }
                    pendingDelete = null
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Отмена") }
            }
        )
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

@OptIn(ExperimentalMaterial3Api::class)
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
    var insertCount by remember(initial) { mutableStateOf(initial?.insertCount?.toString().orEmpty()) }
    var effectiveTeeth by remember(initial) { mutableStateOf(initial?.cuttingEdges?.toString().orEmpty()) }
    var grade by remember(initial) { mutableStateOf(initial?.insertGrade.orEmpty()) }
    var holderOrShank by remember(initial) { mutableStateOf(initial?.holderOrShank.orEmpty()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }
    var materialExpanded by remember(initial) { mutableStateOf(false) }
    val insertTool = initial?.insertCount != null ||
        listOf("голов", "пласт", "корпусн", "с мп", "смп", "снп", "сменными пластинами")
            .any { type.contains(it, ignoreCase = true) }
    val parsedDiameter = diameter.replace(',', '.').toDoubleOrNull()
    val parsedInsertCount = insertCount.toIntOrNull()
    val parsedEffectiveTeeth = effectiveTeeth.toIntOrNull()
    val validNumbers = (diameter.isBlank() || (parsedDiameter != null && parsedDiameter.isFinite() && parsedDiameter > 0.0)) &&
        (insertCount.isBlank() || (parsedInsertCount != null && parsedInsertCount > 0)) &&
        (effectiveTeeth.isBlank() || (parsedEffectiveTeeth != null && parsedEffectiveTeeth > 0))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новый инструмент" else "Изменить инструмент") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Название") }, singleLine = true)
                OutlinedTextField(type, { type = it }, label = { Text("Тип инструмента") }, singleLine = true)
                ExposedDropdownMenuBox(
                    expanded = materialExpanded,
                    onExpandedChange = { materialExpanded = it }
                ) {
                    OutlinedTextField(
                        value = material,
                        onValueChange = { material = it },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        label = { Text("Материал режущей части / марка") },
                        supportingText = {
                            Text("Выбери справочную марку или введи свою вручную. HSS, HSS-E, твёрдый сплав и СТМ имеют разные режимы.")
                        },
                        singleLine = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = materialExpanded)
                        }
                    )
                    ExposedDropdownMenu(
                        expanded = materialExpanded,
                        onDismissRequest = { materialExpanded = false },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        ToolMaterialOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    material = option
                                    materialExpanded = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }
                OutlinedTextField(diameter, { diameter = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } }, label = { Text("Диаметр, мм") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal))
                if (insertTool) {
                    OutlinedTextField(
                        insertCount,
                        { insertCount = it.filter(Char::isDigit) },
                        label = { Text("Физическое количество пластин, шт.") },
                        supportingText = { Text("Общее число пластин на корпусе. Не подменяет эффективное число зубьев Zc.") },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                OutlinedTextField(
                    effectiveTeeth,
                    { effectiveTeeth = it.filter(Char::isDigit) },
                    label = { Text("Эффективное число зубьев Zc") },
                    supportingText = { Text("Для фрезы с пластинами укажи число зубьев, одновременно учитываемое в расчёте подачи по рекомендации изготовителя/технологии.") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    grade,
                    { grade = it },
                    label = {
                        Text(if (insertTool) "Марка сменной пластины" else "Марка режущего материала (если отличается)")
                    },
                    supportingText = {
                        Text(if (insertTool)
                            "Укажи полную марку пластины из маркировки/каталога, например конкретную марку сплава."
                        else
                            "Для HSS/цельного твёрдого сплава можно оставить пустым, если марка уже указана в поле материала.")
                    },
                    singleLine = true
                )
                OutlinedTextField(
                    holderOrShank,
                    { holderOrShank = it },
                    label = { Text("Хвостовик / оправка / держатель") },
                    supportingText = { Text("Например: Weldon Ø16, цилиндрический Ø12, конус Морзе, посадочное отверстие или модель оправки.") },
                    singleLine = true
                )
                OutlinedTextField(notes, { notes = it }, label = { Text("Примечание") })
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && type.isNotBlank() && validNumbers,
                onClick = {
                    onSave(
                        ToolEntity(
                            id = initial?.id ?: 0L,
                            name = name.trim(),
                            toolType = type.trim(),
                            toolMaterial = material.trim(),
                            diameterMm = parsedDiameter,
                            insertCount = if (insertTool) parsedInsertCount else null,
                            cuttingEdges = parsedEffectiveTeeth,
                            insertGrade = grade.trim(),
                            holderOrShank = holderOrShank.trim(),
                            notes = notes.trim()
                        )
                    )
                }
            ) { Text("Сохранить") }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
