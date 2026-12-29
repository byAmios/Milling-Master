package com.byamios.millingmaster.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.widget.Toast
import com.byamios.millingmaster.data.MachineEntity
import com.byamios.millingmaster.data.MillingDatabaseProvider
import com.byamios.millingmaster.data.ToolEntity
import com.byamios.millingmaster.data.WorkMaterialEntity
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun BackupScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { MillingDatabaseProvider.get(context) }
    var showRestoreConfirmation by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    val json = withContext(Dispatchers.IO) { createBackupJson(database) }
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Не удалось открыть файл для записи")
                    }
                }
                Toast.makeText(
                    context,
                    if (result.isSuccess) "Резервная копия сохранена" else "Ошибка экспорта: ${result.exceptionOrNull()?.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                            ?: error("Не удалось прочитать файл")
                    }
                }
                result.onSuccess {
                    pendingImport = it
                    showRestoreConfirmation = true
                }.onFailure {
                    Toast.makeText(context, "Ошибка чтения: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    if (showRestoreConfirmation && pendingImport != null) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirmation = false; pendingImport = null },
            title = { Text("Заменить текущие данные?") },
            text = { Text("Импорт полностью заменит списки станков, инструмента и материалов данными из файла. Перед продолжением убедитесь, что текущая база сохранена.") },
            confirmButton = {
                TextButton(onClick = {
                    val raw = pendingImport
                    showRestoreConfirmation = false
                    pendingImport = null
                    if (raw != null) scope.launch {
                        val result = runCatching {
                            val parsed = parseBackup(raw)
                            withContext(Dispatchers.IO) {
                                database.withTransaction {
                                    database.machineDao().deleteAll()
                                    database.toolDao().deleteAll()
                                    database.workMaterialDao().deleteAll()
                                    database.machineDao().insertAll(parsed.machines)
                                    database.toolDao().insertAll(parsed.tools)
                                    database.workMaterialDao().insertAll(parsed.materials)
                                }
                            }
                        }
                        Toast.makeText(
                            context,
                            if (result.isSuccess) "Данные восстановлены" else "Импорт не выполнен: ${result.exceptionOrNull()?.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }) { Text("Заменить данные") }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirmation = false; pendingImport = null }) { Text("Отмена") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Резервное копирование", style = MaterialTheme.typography.headlineSmall)
            Text("Сохраните свою базу перед сменой телефона или восстановите её из ранее созданного файла.")
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Экспорт", style = MaterialTheme.typography.titleMedium)
                    Text("Создаёт JSON-файл со всеми станками, инструментами и материалами. Файл можно перенести на другое устройство.")
                    Button(
                        onClick = { exportLauncher.launch("milling_master_backup.json") },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Сохранить резервную копию") }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Восстановление", style = MaterialTheme.typography.titleMedium)
                    Text("Выберите ранее сохранённый JSON-файл. Текущие списки будут заменены содержимым копии.")
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Выбрать файл для восстановления") }
                }
            }
        }
        item {
            Text(
                "Резервная копия содержит только данные каталогов приложения. Настройки телефона и другие файлы не затрагиваются.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class BackupData(
    val machines: List<MachineEntity>,
    val tools: List<ToolEntity>,
    val materials: List<WorkMaterialEntity>
)

private suspend fun createBackupJson(database: com.byamios.millingmaster.data.MillingDatabase): String {
    val machines = database.machineDao().getAllForBackup()
    val tools = database.toolDao().getAllForBackup()
    val materials = database.workMaterialDao().getAllForBackup()

    return JSONObject().apply {
        put("format", "MILLING_MASTER_BACKUP")
        put("schemaVersion", 2)
        put("exportedAt", System.currentTimeMillis())
        put("machines", JSONArray().apply {
            machines.forEach { item -> put(JSONObject().apply {
                put("id", item.id); put("name", item.name); put("model", item.model); put("notes", item.notes)
            }) }
        })
        put("tools", JSONArray().apply {
            tools.forEach { item -> put(JSONObject().apply {
                put("id", item.id); put("name", item.name); put("toolType", item.toolType)
                put("toolMaterial", item.toolMaterial)
                put("diameterMm", item.diameterMm ?: JSONObject.NULL)
                put("cuttingEdges", item.cuttingEdges ?: JSONObject.NULL)
                put("insertCount", item.insertCount ?: JSONObject.NULL)
                put("insertGrade", item.insertGrade); put("holderOrShank", item.holderOrShank); put("notes", item.notes)
            }) }
        })
        put("materials", JSONArray().apply {
            materials.forEach { item -> put(JSONObject().apply {
                put("id", item.id); put("name", item.name); put("grade", item.grade)
                put("groupName", item.groupName); put("notes", item.notes)
                put("hardnessHB", item.hardnessHB ?: JSONObject.NULL)
            }) }
        })
    }.toString(2)
}

private fun parseBackup(raw: String): BackupData {
    val root = JSONObject(raw)
    require(root.optString("format") == "MILLING_MASTER_BACKUP") { "Это не файл резервной копии MILLING MASTER" }
    val schemaVersion = root.optInt("schemaVersion", -1)
    require(schemaVersion in 1..2) { "Версия файла не поддерживается" }
    require(root.has("machines") && root.has("tools") && root.has("materials")) { "В файле отсутствуют обязательные разделы" }

    val machines = root.getJSONArray("machines").let { array ->
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            MachineEntity(id = o.getLong("id"), name = o.getString("name"), model = o.optString("model"), notes = o.optString("notes"))
        }
    }
    val tools = root.getJSONArray("tools").let { array ->
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            ToolEntity(
                id = o.getLong("id"), name = o.getString("name"), toolType = o.getString("toolType"),
                toolMaterial = o.optString("toolMaterial"),
                diameterMm = if (o.isNull("diameterMm")) null else o.getDouble("diameterMm"),
                cuttingEdges = if (o.isNull("cuttingEdges")) null else o.getInt("cuttingEdges"),
                insertCount = if (o.isNull("insertCount")) null else o.getInt("insertCount"),
                insertGrade = o.optString("insertGrade"), holderOrShank = o.optString("holderOrShank"), notes = o.optString("notes")
            )
        }
    }
    val materials = root.getJSONArray("materials").let { array ->
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            WorkMaterialEntity(
                id = o.getLong("id"),
                name = o.getString("name"),
                grade = o.optString("grade"),
                groupName = o.optString("groupName"),
                notes = o.optString("notes"),
                hardnessHB = if (schemaVersion >= 2 && o.has("hardnessHB") && !o.isNull("hardnessHB"))
                    o.getInt("hardnessHB") else null
            )
        }
    }
    require(machines.all { it.id > 0 } && tools.all { it.id > 0 } && materials.all { it.id > 0 }) { "В файле обнаружены некорректные идентификаторы" }
    require(machines.map { it.id }.distinct().size == machines.size &&
        tools.map { it.id }.distinct().size == tools.size &&
        materials.map { it.id }.distinct().size == materials.size) {
        "В файле обнаружены повторяющиеся идентификаторы"
    }
    require(machines.all { it.name.isNotBlank() } && tools.all { it.name.isNotBlank() && it.toolType.isNotBlank() } && materials.all { it.name.isNotBlank() }) {
        "В файле есть записи без обязательного названия"
    }
    require(tools.all { tool ->
        (tool.diameterMm == null || (tool.diameterMm.isFinite() && tool.diameterMm > 0.0)) &&
            (tool.cuttingEdges == null || tool.cuttingEdges > 0) &&
            (tool.insertCount == null || tool.insertCount > 0)
    }) { "В файле есть инструмент с некорректным диаметром, эффективным числом зубьев или количеством пластин" }
    require(materials.all { it.hardnessHB == null || it.hardnessHB in 1..1000 }) {
        "В файле есть материал с некорректной твёрдостью HB"
    }
    return BackupData(machines, tools, materials)
}
