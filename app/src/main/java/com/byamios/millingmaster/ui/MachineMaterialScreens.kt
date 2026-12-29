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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.byamios.millingmaster.data.WorkMaterialEntity
import kotlinx.coroutines.launch

private val CatalogPanel = Color(0xFF1B2228)
private val CatalogMuted = Color(0xFF9AA7B1)

@Composable
fun MachineCatalogScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val database = remember(context) { MillingDatabaseProvider.get(context) }
    val machines by database.machineDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editorOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<MachineEntity?>(null) }
    var search by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<MachineEntity?>(null) }

    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Станки", fontWeight = FontWeight.Bold)
                Text("Локальные профили оборудования", color = CatalogMuted)
            }
            Button(onClick = { editing = null; editorOpen = true }) { Text("Добавить") }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(search, { search = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Поиск по станкам") }, singleLine = true)
        Spacer(Modifier.height(10.dp))
        val filteredMachines = machines.filter { (it.name + " " + it.model + " " + it.notes).contains(search, ignoreCase = true) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(filteredMachines, key = { it.id }) { machine ->
                Card(colors = CardDefaults.cardColors(containerColor = CatalogPanel), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                        Text(machine.name, fontWeight = FontWeight.SemiBold)
                        if (machine.model.isNotBlank()) Text(machine.model, color = CatalogMuted)
                        if (machine.notes.isNotBlank()) Text(machine.notes, color = CatalogMuted)
                        Row {
                            TextButton(onClick = { editing = machine; editorOpen = true }) { Text("Изменить") }
                            TextButton(onClick = { pendingDelete = machine }) {
                                Text("Удалить", color = Color(0xFFFF8A80))
                            }
                        }
                    }
                }
            }
        }
    }


    pendingDelete?.let { machine ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить станок?") },
            text = { Text("Профиль «${machine.name}» будет удалён из каталога.") },
            confirmButton = { Button(onClick = { scope.launch { database.machineDao().deleteById(machine.id) }; pendingDelete = null }) { Text("Удалить") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Отмена") } }
        )
    }

    if (editorOpen) {
        var name by remember(editing) { mutableStateOf(editing?.name.orEmpty()) }
        var model by remember(editing) { mutableStateOf(editing?.model.orEmpty()) }
        var notes by remember(editing) { mutableStateOf(editing?.notes.orEmpty()) }
        AlertDialog(
            onDismissRequest = { editorOpen = false },
            title = { Text(if (editing == null) "Новый станок" else "Изменить станок") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Название") }, singleLine = true)
                    OutlinedTextField(model, { model = it }, label = { Text("Модель") }, singleLine = true)
                    OutlinedTextField(notes, { notes = it }, label = { Text("Примечания") })
                }
            },
            confirmButton = {
                Button(enabled = name.isNotBlank(), onClick = {
                    val item = MachineEntity(editing?.id ?: 0L, name.trim(), model.trim(), notes.trim())
                    scope.launch {
                        if (item.id == 0L) database.machineDao().insert(item) else database.machineDao().update(item)
                    }
                    editorOpen = false
                }) { Text("Сохранить") }
            },
            dismissButton = { OutlinedButton(onClick = { editorOpen = false }) { Text("Отмена") } }
        )
    }
}

@Composable
fun MaterialCatalogScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val database = remember(context) { MillingDatabaseProvider.get(context) }
    val materials by database.workMaterialDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editorOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<WorkMaterialEntity?>(null) }
    var search by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<WorkMaterialEntity?>(null) }

    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Материалы", fontWeight = FontWeight.Bold)
                Text("Заготовки и марки материалов", color = CatalogMuted)
            }
            Button(onClick = { editing = null; editorOpen = true }) { Text("Добавить") }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(search, { search = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Поиск по материалам") }, singleLine = true)
        Spacer(Modifier.height(10.dp))
        val filteredMaterials = materials.filter { (it.name + " " + it.grade + " " + it.groupName + " " + it.hardnessHB?.toString().orEmpty() + " " + it.notes).contains(search, ignoreCase = true) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(filteredMaterials, key = { it.id }) { material ->
                Card(colors = CardDefaults.cardColors(containerColor = CatalogPanel), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                        Text(material.name, fontWeight = FontWeight.SemiBold)
                        if (material.grade.isNotBlank()) Text("Марка: ${material.grade}", color = CatalogMuted)
                        if (material.groupName.isNotBlank()) Text("Группа: ${material.groupName}", color = CatalogMuted)
                        material.hardnessHB?.let { Text("Твёрдость: ${it} HB", color = CatalogMuted) }
                        if (material.notes.isNotBlank()) Text(material.notes, color = CatalogMuted)
                        Row {
                            TextButton(onClick = { editing = material; editorOpen = true }) { Text("Изменить") }
                            TextButton(onClick = { pendingDelete = material }) {
                                Text("Удалить", color = Color(0xFFFF8A80))
                            }
                        }
                    }
                }
            }
        }
    }


    pendingDelete?.let { material ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Удалить материал?") },
            text = { Text("Запись «${material.name}» будет удалена из каталога.") },
            confirmButton = { Button(onClick = { scope.launch { database.workMaterialDao().deleteById(material.id) }; pendingDelete = null }) { Text("Удалить") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Отмена") } }
        )
    }

    if (editorOpen) {
        var name by remember(editing) { mutableStateOf(editing?.name.orEmpty()) }
        var grade by remember(editing) { mutableStateOf(editing?.grade.orEmpty()) }
        var group by remember(editing) { mutableStateOf(editing?.groupName.orEmpty()) }
        var hardnessText by remember(editing) { mutableStateOf(editing?.hardnessHB?.toString().orEmpty()) }
        var notes by remember(editing) { mutableStateOf(editing?.notes.orEmpty()) }
        val hardnessValue = hardnessText.toIntOrNull()
        val hardnessValid = hardnessText.isBlank() || (hardnessValue != null && hardnessValue in 1..1000)
        AlertDialog(
            onDismissRequest = { editorOpen = false },
            title = { Text(if (editing == null) "Новый материал" else "Изменить материал") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Материал") }, singleLine = true)
                    OutlinedTextField(grade, { grade = it }, label = { Text("Марка / обозначение") }, singleLine = true)
                    OutlinedTextField(
                        group,
                        { group = it },
                        label = { Text("Группа материала") },
                        supportingText = {
                            Text("Для стали по таблице 6.28 укажи группу: углеродистая; хромистая/хромоникелевая/хромованадиевая; прочая легированная; инструментальная углеродистая/легированная; подшипниковая.")
                        },
                        singleLine = true
                    )
                    OutlinedTextField(
                        hardnessText,
                        { hardnessText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Твёрдость по Бринеллю HB") },
                        supportingText = { Text("Заполняй только по сертификату, паспорту или фактическим данным. Не подставляй твёрдость по названию марки.") },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        isError = !hardnessValid
                    )
                    OutlinedTextField(notes, { notes = it }, label = { Text("Состояние / термообработка / примечания") })
                }
            },
            confirmButton = {
                Button(enabled = name.isNotBlank() && hardnessValid, onClick = {
                    val item = WorkMaterialEntity(
                        id = editing?.id ?: 0L,
                        name = name.trim(),
                        grade = grade.trim(),
                        groupName = group.trim(),
                        notes = notes.trim(),
                        hardnessHB = hardnessValue
                    )
                    scope.launch {
                        if (item.id == 0L) database.workMaterialDao().insert(item) else database.workMaterialDao().update(item)
                    }
                    editorOpen = false
                }) { Text("Сохранить") }
            },
            dismissButton = { OutlinedButton(onClick = { editorOpen = false }) { Text("Отмена") } }
        )
    }
}
