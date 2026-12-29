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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.byamios.millingmaster.data.MachineEntity
import com.byamios.millingmaster.data.MillingDatabaseProvider
import com.byamios.millingmaster.data.WorkMaterialEntity
import com.byamios.millingmaster.domain.MachineStepSelector
import com.byamios.millingmaster.domain.MillingInput
import com.byamios.millingmaster.domain.MillingOperatingPointSelector
import com.byamios.millingmaster.domain.QuickMillingPresetSelector
import java.util.Locale

private val CalculatorPanel = Color(0xFF1B2228)
private val CalculatorAccent = Color(0xFFFF9B42)
private val CalculatorMuted = Color(0xFF9AA7B1)
private val CalculatorGreen = Color(0xFF74C0A8)

private val cutterMaterialOptions = listOf(
    "Р6М5" to "Р6М5 — быстрорежущая сталь",
    "Р6М5К5" to "Р6М5К5 — HSS-E / кобальтовая",
    "ВК8" to "ВК8 — твёрдый сплав ВК",
    "Т15К6" to "Т15К6 — твёрдый сплав ТК"
)

@Composable
fun CalculatorScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val database = remember(context) { MillingDatabaseProvider.get(context) }
    val materials by database.workMaterialDao().observeAll().collectAsState(initial = emptyList())
    val machines by database.machineDao().observeAll().collectAsState(initial = emptyList())

    var selectedMachine by remember { mutableStateOf<MachineEntity?>(null) }
    var selectedMaterial by remember { mutableStateOf<WorkMaterialEntity?>(null) }
    var selectedCutterMaterial by remember { mutableStateOf("Р6М5") }
    var diameterText by remember { mutableStateOf("") }
    var teethText by remember { mutableStateOf("") }

    val machine = selectedMachine?.let { chosen -> machines.firstOrNull { it.id == chosen.id } }
        ?: machines.firstOrNull { MachineStepSelector.isFu400R(it.name, it.model) }
        ?: machines.firstOrNull()

    val material = selectedMaterial?.let { chosen -> materials.firstOrNull { it.id == chosen.id } }
        ?: materials.firstOrNull { it.name.contains("медь", true) }
        ?: materials.firstOrNull()

    val diameter = diameterText.replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0.0 }
    val teeth = teethText.toIntOrNull()?.takeIf { it > 0 }

    val workpieceDescription = material?.let {
        listOf(it.name, it.grade, it.groupName).filter(String::isNotBlank).joinToString(" ")
    }.orEmpty()
    val preset = if (material == null) null else
        QuickMillingPresetSelector.select(workpieceDescription, selectedCutterMaterial)

    val isFu400R = MachineStepSelector.isFu400R(machine?.name, machine?.model)
    val is6T13 = MachineStepSelector.is6T13_29(machine?.name, machine?.model)
    val spindleSteps = when {
        isFu400R -> MachineStepSelector.fu400RpmSteps
        is6T13 -> MachineStepSelector.machine6T13RpmSteps
        else -> null
    }
    val feedSteps = when {
        isFu400R -> MachineStepSelector.fu400FeedSteps
        is6T13 -> MachineStepSelector.machine6T13FeedSteps
        else -> null
    }

    val millingInput = if (diameter != null && teeth != null && preset != null) {
        MillingInput(
            diameterMm = diameter,
            effectiveTeeth = teeth,
            cuttingSpeedMMin = preset.cuttingSpeedMMin,
            feedPerToothMm = preset.feedPerToothMm
        )
    } else null

    val operatingPoint = millingInput?.let {
        MillingOperatingPointSelector.select(
            input = it,
            spindleRpmSteps = spindleSteps,
            feedMmMinSteps = feedSteps
        )
    }
    val result = operatingPoint?.selectedResult
    val selectedRpm = operatingPoint?.selectedSpindleRpm
    val machineLimited = operatingPoint?.machineLimited == true

    val calculationIssue = when {
        machine == null -> "Добавь станок в каталоге «Станки»."
        material == null -> "Добавь материал заготовки в каталоге «Материалы»."
        preset == null -> "Для этого материала пока нет усреднённого профиля. Выбери сталь, чугун, медь, бронзу, латунь, алюминий или нержавеющую сталь."
        diameter == null -> "Введи диаметр фрезы больше нуля."
        teeth == null -> "Введи число режущих зубьев больше нуля."
        operatingPoint == null -> "Не удалось рассчитать режим. Проверь диаметр, число зубьев и выбранные материалы."
        selectedRpm == null -> "Расчётные обороты ниже минимальной ступени выбранного станка."
        result == null -> "Расчётная подача ниже минимальной ступени выбранного станка."
        else -> null
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Калькулятор режимов", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Пять параметров — готовые обороты и подача", color = CalculatorMuted)
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CalculatorPanel),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Selector(
                    label = "Станок",
                    selected = machine?.name ?: "Список станков пуст",
                    options = machines.map { it to it.name },
                    onSelect = { selectedMachine = it }
                )
                Selector(
                    label = "Материал заготовки",
                    selected = material?.let {
                        listOf(it.name, it.grade).filter(String::isNotBlank).joinToString(" — ")
                    } ?: "Список материалов пуст",
                    options = materials.map {
                        it to listOf(it.name, it.grade).filter(String::isNotBlank).joinToString(" — ")
                    },
                    onSelect = { selectedMaterial = it }
                )
                Selector(
                    label = "Материал фрезы",
                    selected = cutterMaterialOptions.firstOrNull { it.first == selectedCutterMaterial }?.second
                        ?: selectedCutterMaterial,
                    options = cutterMaterialOptions.map { it.first to it.second },
                    onSelect = { selectedCutterMaterial = it }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = diameterText,
                        onValueChange = { diameterText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                        modifier = Modifier.weight(1f),
                        label = { Text("Диаметр D, мм") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = teethText,
                        onValueChange = { teethText = it.filter(Char::isDigit) },
                        modifier = Modifier.weight(1f),
                        label = { Text("Число зубьев Z") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                if (is6T13) {
                    Text(
                        "Для 6Т13-29 подача рассчитана по X/Y. Точные ступени оси Z пока не подтверждены.",
                        color = CalculatorMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (result != null && preset != null && selectedRpm != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = CalculatorPanel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "УСРЕДНЁННЫЙ СТАРТОВЫЙ РЕЖИМ",
                        color = CalculatorAccent,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("ОБОРОТЫ", color = CalculatorMuted, style = MaterialTheme.typography.labelSmall)
                            Text(
                                selectedRpm.formatMachineStep(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text("об/мин", color = CalculatorMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("ПОДАЧА", color = CalculatorMuted, style = MaterialTheme.typography.labelSmall)
                            Text(
                                result.feedMmMin.formatMachineStep(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = CalculatorGreen
                            )
                            Text("мм/мин", color = CalculatorMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(
                        "Базовый усреднённый профиль: Vc ${preset.cuttingSpeedMMin.formatNumber()} м/мин  •  fz ${preset.feedPerToothMm.formatPerTooth()} мм/зуб",
                        color = CalculatorMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Фактически на ступенях станка: Vc ${result.actualCuttingSpeedMMin.formatNumber()} м/мин  •  fz ${(result.feedMmMin / (selectedRpm * teeth!!)).formatPerTooth()} мм/зуб",
                        color = CalculatorMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (machineLimited) {
                        Text(
                            "Обороты и/или подача округлены вниз до ближайших ступеней станка.",
                            color = CalculatorMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        "Профиль: ${preset.workpieceLabel} • ${preset.cutterLabel}. Значения усреднённые; тип геометрии, покрытие, вылет и глубина резания отдельно не учитываются.",
                        color = CalculatorMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Это ориентир для начала настройки, не паспортный режим изготовителя. При сомнении снизь нагрузку и проверь пробным проходом.",
                        color = CalculatorAccent,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = CalculatorPanel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ЧТО НУЖНО ДЛЯ РАСЧЁТА", color = CalculatorAccent, fontWeight = FontWeight.Bold)
                    Text(
                        calculationIssue ?: "Выбери материалы и введи диаметр с числом зубьев.",
                        color = CalculatorMuted
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

private fun Double.formatNumber(): String = String.format(Locale("ru", "RU"), "%.2f", this)

private fun Double.formatPerTooth(): String = String.format(Locale("ru", "RU"), "%.3f", this)

private fun Double.formatMachineStep(): String = if (this % 1.0 == 0.0) {
    this.toInt().toString()
} else {
    String.format(Locale("ru", "RU"), "%.1f", this)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> Selector(
    label: String,
    selected: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && options.isNotEmpty(),
        onExpandedChange = { expanded = if (options.isNotEmpty()) it else false }
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            label = { Text(label) },
            readOnly = true,
            singleLine = true,
            enabled = options.isNotEmpty(),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && options.isNotEmpty())
            }
        )
        ExposedDropdownMenu(
            expanded = expanded && options.isNotEmpty(),
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            options.forEach { (value, title) ->
                DropdownMenuItem(
                    text = { Text(title, color = MaterialTheme.colorScheme.onSurface) },
                    onClick = {
                        // Close the popup before changing calculator state to avoid
                        // keeping a stale menu anchor during recomposition.
                        expanded = false
                        onSelect(value)
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
