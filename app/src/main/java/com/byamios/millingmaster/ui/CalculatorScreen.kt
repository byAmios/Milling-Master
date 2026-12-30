package com.byamios.millingmaster.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.byamios.millingmaster.data.MillingDatabaseProvider
import com.byamios.millingmaster.domain.MachineStepSelector
import com.byamios.millingmaster.domain.MillingInput
import com.byamios.millingmaster.domain.MillingOperatingPointSelector
import com.byamios.millingmaster.domain.MillingCutterKind
import com.byamios.millingmaster.domain.SpecialMillingPresetSelector
import java.util.Locale

@Composable
fun CalculatorScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val database = remember(context) { MillingDatabaseProvider.get(context) }
    val materials by database.workMaterialDao().observeAll().collectAsState(initial = emptyList())
    val machines by database.machineDao().observeAll().collectAsState(initial = emptyList())

    var selectedMachineId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedMaterialId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedCutterKindName by rememberSaveable { mutableStateOf(MillingCutterKind.END_MILL.name) }
    var selectedCutterMaterial by rememberSaveable { mutableStateOf("Р6М5") }
    var diameterText by rememberSaveable { mutableStateOf("") }
    var teethText by rememberSaveable { mutableStateOf("") }
    var widthText by rememberSaveable { mutableStateOf("") }
    var axialDepthText by rememberSaveable { mutableStateOf("") }

    val cutterKind = runCatching { MillingCutterKind.valueOf(selectedCutterKindName) }
        .getOrDefault(MillingCutterKind.END_MILL)
    val cutterGradeOptions = when (cutterKind) {
        MillingCutterKind.END_MILL -> listOf(
            "Р6М5" to "Р6М5 — быстрорежущая сталь",
            "Р6М5К5" to "Р6М5К5 — HSS-E / кобальтовая",
            "ВК8" to "ВК8 — твёрдый сплав",
            "Т15К6" to "Т15К6 — твёрдый сплав"
        )
        MillingCutterKind.SOLID_THREE_SIDE_DISK -> listOf(
            "Р6М5" to "Р6М5 — цельная быстрорежущая сталь"
        )
        MillingCutterKind.INDEXABLE_FACE_MILL -> listOf(
            "MPC30" to "MPC30 — NINZ, P05–P30",
            "Т15К6" to "Т15К6 — твёрдый сплав",
            "ВК8" to "ВК8 — твёрдый сплав",
            "ВК6" to "ВК6 — твёрдый сплав"
        )
    }
    val cutterGrade = cutterGradeOptions.firstOrNull { it.first == selectedCutterMaterial }?.first
        ?: cutterGradeOptions.first().first

    val machine = selectedMachineId?.let { id -> machines.firstOrNull { it.id == id } }
        ?: machines.firstOrNull { MachineStepSelector.isFu400R(it.name, it.model) }
        ?: machines.firstOrNull()

    val material = selectedMaterialId?.let { id -> materials.firstOrNull { it.id == id } }
        ?: materials.firstOrNull { it.name.contains("медь", true) }
        ?: materials.firstOrNull()

    val diameter = diameterText.replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0.0 }
    val teeth = teethText.toIntOrNull()?.takeIf { it > 0 }
    val width = widthText.replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0.0 }
    val axialDepth = axialDepthText.replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0.0 }

    val workpieceDescription = material?.let {
        listOf(it.name, it.grade, it.groupName).filter(String::isNotBlank).joinToString(" ")
    }.orEmpty()
    val preset = if (material == null || diameter == null || teeth == null) null else
        SpecialMillingPresetSelector.select(
            kind = cutterKind,
            workpieceDescription = workpieceDescription,
            cutterGrade = cutterGrade,
            diameterMm = diameter,
            effectiveTeeth = teeth,
            widthMm = width,
            axialDepthMm = axialDepth,
            hardnessHB = material.hardnessHB
        )

    val isFu400R = MachineStepSelector.isFu400R(machine?.name, machine?.model)
    val is6T13 = MachineStepSelector.is6T13_29(machine?.name, machine?.model)
    val hasConfirmedStepTables = isFu400R || is6T13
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
        preset == null && material.hardnessHB != null && material.hardnessHB >= 250 ->
            "Твёрдость 250 HB или выше: общий стартовый профиль отключён. Нужны точные данные марки материала и инструмента."
        diameter == null -> "Введи диаметр фрезы больше нуля."
        teeth == null -> "Введи эффективное число зубьев Zc больше нуля."
        cutterKind != MillingCutterKind.END_MILL && width == null ->
            "Для дисковой и торцевой фрезы введи ширину фрезерования."
        cutterKind != MillingCutterKind.END_MILL && axialDepth == null ->
            "Для дисковой и торцевой фрезы введи глубину ap."
        preset == null && cutterKind == MillingCutterKind.INDEXABLE_FACE_MILL && cutterGrade == "MPC30" ->
            "Для MPC30 нет численной таблицы NINZ в открытом каталоге. Проверь сталь, ширину фрезерования и ap 0,5–3 мм; неподдержанные сочетания не рассчитываются."
        preset == null && cutterKind == MillingCutterKind.SOLID_THREE_SIDE_DISK ->
            "Для цельной дисковой Р6М5 пока поддержаны только отдельные табличные D/Z/B/ap сочетания трёхсторонних фрез по конструкционной стали."
        preset == null ->
            "Для этой пары материала и инструмента нет подтверждённого стартового профиля или введённые B/D и ap не совпадают с таблицей."
        operatingPoint == null -> "Не удалось рассчитать режим. Проверь диаметр, число зубьев и выбранные материалы."
        selectedRpm == null -> "Расчётные обороты ниже минимальной ступени выбранного станка."
        result == null -> "Расчётная подача ниже минимальной ступени выбранного станка."
        else -> null
    }

    val actualFeedPerTooth = if (result != null && selectedRpm != null && teeth != null) {
        result.feedMmMin / (selectedRpm * teeth)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "Режимы резания",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Подбор оборотов и подачи по параметрам фрезы",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Станок и заготовка",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Selector(
                    label = "Станок",
                    selected = machine?.name ?: "Список станков пуст",
                    options = machines.map { it to it.name },
                    onSelect = { selectedMachineId = it.id }
                )
                Selector(
                    label = "Материал заготовки",
                    selected = material?.let {
                        listOf(it.name, it.grade).filter(String::isNotBlank).joinToString(" — ")
                    } ?: "Список материалов пуст",
                    options = materials.map {
                        it to listOf(it.name, it.grade).filter(String::isNotBlank).joinToString(" — ")
                    },
                    onSelect = { selectedMaterialId = it.id }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))

                Text(
                    "Фреза",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Selector(
                    label = "Тип фрезы",
                    selected = cutterKind.title,
                    options = MillingCutterKind.values().map { it to it.title },
                    onSelect = {
                        selectedCutterKindName = it.name
                        selectedCutterMaterial = when (it) {
                            MillingCutterKind.END_MILL -> "Р6М5"
                            MillingCutterKind.SOLID_THREE_SIDE_DISK -> "Р6М5"
                            MillingCutterKind.INDEXABLE_FACE_MILL -> "MPC30"
                        }
                    }
                )
                Selector(
                    label = if (cutterKind == MillingCutterKind.INDEXABLE_FACE_MILL) "Марка сплава пластины" else "Материал фрезы",
                    selected = cutterGradeOptions.firstOrNull { it.first == cutterGrade }?.second
                        ?: cutterGradeOptions.first().second,
                    options = cutterGradeOptions,
                    onSelect = { selectedCutterMaterial = it }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = diameterText,
                        onValueChange = { diameterText = it.filterDecimalInput() },
                        modifier = Modifier.weight(1f),
                        label = { Text("Диаметр D, мм") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = calculatorFieldColors()
                    )
                    OutlinedTextField(
                        value = teethText,
                        onValueChange = { teethText = it.filter(Char::isDigit) },
                        modifier = Modifier.weight(1f),
                        label = { Text("Эффективные зубья Zc") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = calculatorFieldColors()
                    )
                }
                if (cutterKind != MillingCutterKind.END_MILL) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = widthText,
                            onValueChange = { widthText = it.filterDecimalInput() },
                            modifier = Modifier.weight(1f),
                            label = { Text("Ширина B/ae, мм") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = calculatorFieldColors()
                        )
                        OutlinedTextField(
                            value = axialDepthText,
                            onValueChange = { axialDepthText = it.filterDecimalInput() },
                            modifier = Modifier.weight(1f),
                            label = { Text("Глубина ap, мм") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = calculatorFieldColors()
                        )
                    }
                }
                Text(
                    when (cutterKind) {
                        MillingCutterKind.END_MILL ->
                            "Для концевой фрезы Zc обычно равно числу канавок."
                        MillingCutterKind.SOLID_THREE_SIDE_DISK ->
                            "Для дисковой фрезы введи эффективное число зубьев Zc. Профиль пока относится только к цельным трёхсторонним фрезам Р6М5, не к отрезным пилам."
                        MillingCutterKind.INDEXABLE_FACE_MILL ->
                            "Для торцевой головки введи число реально работающих зубьев/пластин по корпусу. Оно используется и в формуле подачи, и в табличной поправке мощности. Для переменного шага без отдельного Z по каталогу мощность будет только ориентиром. MPC30 использует нижние значения присланного диапазона, а не численные данные NINZ."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "В расчёте используется введённый D. Для торцевых головок проверь эффективный диаметр резания по документации корпуса.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (result != null && preset != null && selectedRpm != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (hasConfirmedStepTables) "Результат подбора" else "Теоретический расчёт",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                "Ориентир",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricTile(
                            title = "Обороты",
                            value = selectedRpm.formatMachineStep(),
                            unit = "об/мин",
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            title = "Подача",
                            value = result.feedMmMin.formatMachineStep(),
                            unit = "мм/мин",
                            valueColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))

                    Text(
                        if (hasConfirmedStepTables) {
                            "Фактические значения после выбора ступеней"
                        } else {
                            "Расчётные значения по заданному профилю"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DetailValue(
                            label = "Vc",
                            value = "${result.actualCuttingSpeedMMin.formatNumber()} м/мин",
                            modifier = Modifier.weight(1f)
                        )
                        DetailValue(
                            label = "fz",
                            value = actualFeedPerTooth?.formatPerTooth()?.let { "$it мм/зуб" } ?: "—",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        "Профиль: ${preset.workpieceLabel} · ${preset.cutterLabel}. Vc: ${preset.cuttingSpeedMMin.formatNumber()} м/мин · fz для выбранного D: ${preset.feedPerToothMm.formatPerTooth()} мм/зуб",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    preset.calculationNote?.let { note ->
                        Text(
                            note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    preset.sourceLabel?.let { source ->
                        Text(
                            "Источник: $source",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    preset.referenceCuttingPowerKw?.let { power ->
                        DetailValue(
                            label = "N резания по справочнику",
                            value = "${power.formatNumber()} кВт"
                        )
                        Text(
                            "Это справочная мощность резания для исходной табличной подачи, а не мощность двигателя станка. После выбора ступеней фактическая подача может быть ниже; N автоматически по ней не пересчитывается. Запас мощности, КПД и момент привода отдельно не проверяются.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!hasConfirmedStepTables) {
                        NoticeText(
                            title = "Ступени станка не внесены",
                            message = "Показаны теоретические значения. Это не подтверждённые положения рукояток: проверь доступные обороты и подачи на выбранном станке."
                        )
                    }
                    if (machineLimited) {
                        NoticeText(
                            title = "Учтены ступени станка",
                            message = "Обороты и/или подача уменьшены до ближайших доступных ступеней. Значения округляются только вниз."
                        )
                    }
                    if (is6T13) {
                        Text(
                            "Для 6Т13-29 подача рассчитана по X/Y. Точные ступени оси Z пока не подтверждены.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        "Стартовая оценка, не паспортный режим. D используется как эффективный диаметр; Zc — эффективное число зубьев. Для цельных дисковых и торцевых головок применяются только явно указанные таблицы/диапазоны. Реальная мощность, момент, вылет, биение, геометрия пластины и жёсткость установки автоматически не проверяются. Для MPC30 числа Vc/fz взяты из диапазонов, переданных пользователем, а не из численной таблицы NINZ. При HB 250 и выше общий профиль отключён.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Расчёт появится здесь",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        calculationIssue ?: "Выбери станок и материалы, затем введи диаметр и число зубьев.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    unit: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        shape = RoundedCornerShape(17.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = valueColor,
                maxLines = 1
            )
            Text(
                unit,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DetailValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun NoticeText(title: String, message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun calculatorFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = MaterialTheme.colorScheme.primary
)

private fun String.filterDecimalInput(): String {
    val separatorIndex = indexOfFirst { it == ',' || it == '.' }
    return filterIndexed { index, char ->
        char.isDigit() || ((char == ',' || char == '.') && index == separatorIndex)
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
            },
            colors = calculatorFieldColors()
        )
        ExposedDropdownMenu(
            expanded = expanded && options.isNotEmpty(),
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            options.forEach { (value, title) ->
                DropdownMenuItem(
                    text = { Text(title, color = MaterialTheme.colorScheme.onSurface) },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
