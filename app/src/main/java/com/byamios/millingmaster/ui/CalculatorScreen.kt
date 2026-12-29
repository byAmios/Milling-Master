package com.byamios.millingmaster.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.FilterChip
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
import com.byamios.millingmaster.data.ToolEntity
import com.byamios.millingmaster.data.WorkMaterialEntity
import com.byamios.millingmaster.domain.MillingCalculator
import com.byamios.millingmaster.domain.MillingInput
import com.byamios.millingmaster.domain.MachineStepSelector
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sqrt

private val CalculatorPanel = Color(0xFF1B2228)
private val CalculatorAccent = Color(0xFFFF9B42)
private val CalculatorMuted = Color(0xFF9AA7B1)
private val CalculatorGreen = Color(0xFF74C0A8)

private data class CuttingPreset(
    val vc: Double,
    val fzAt16: Double,
    val sourceLabel: String,
    val note: String
)

@Composable
fun CalculatorScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val database = remember(context) { MillingDatabaseProvider.get(context) }
    val materials by database.workMaterialDao().observeAll().collectAsState(initial = emptyList())
    val machines by database.machineDao().observeAll().collectAsState(initial = emptyList())
    val tools by database.toolDao().observeAll().collectAsState(initial = emptyList())

    var selectedMachine by remember { mutableStateOf<MachineEntity?>(null) }
    var selectedMaterial by remember { mutableStateOf<WorkMaterialEntity?>(null) }
    var selectedTool by remember { mutableStateOf<ToolEntity?>(null) }
    var diameterInput by remember { mutableStateOf<String?>(null) }
    var diameterInputToolId by remember { mutableStateOf<Long?>(null) }
    var teethInput by remember { mutableStateOf<String?>(null) }
    var teethInputToolId by remember { mutableStateOf<Long?>(null) }
    var coolant by remember { mutableStateOf("Без СОЖ") }
    var feedAxis by remember { mutableStateOf("X/Y") }

    // Resolve selected records against the live database lists: a deleted item
    // must not remain silently usable through stale Compose state.
    val machine = selectedMachine?.let { chosen -> machines.firstOrNull { it.id == chosen.id } }
        ?: machines.firstOrNull { MachineStepSelector.isFu400R(it.name, it.model) }
        ?: machines.firstOrNull()
    val material = selectedMaterial?.let { chosen -> materials.firstOrNull { it.id == chosen.id } }
        ?: materials.firstOrNull { it.name.contains("медь", true) }
        ?: materials.firstOrNull()
    val tool = selectedTool?.let { chosen -> tools.firstOrNull { it.id == chosen.id } }
        ?: tools.firstOrNull {
            it.toolMaterial.contains("Р6М5", true) && (it.cuttingEdges ?: it.insertCount) != null
        }
        ?: tools.firstOrNull { it.toolMaterial.contains("Р6М5", true) }
        ?: tools.firstOrNull()
    // Follow the selected tool's catalogue diameter unless the user overrides it.
    val activeDiameterInput = diameterInput.takeIf { diameterInputToolId == tool?.id }
    val diameterText = activeDiameterInput ?: (tool?.diameterMm?.toString() ?: "16")
    val diameterValue = diameterText.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
    // Insert count is not automatically treated as effective teeth Zc.
    // The operator must enter Zc for a face mill/insert head.
    val catalogTeeth = tool?.cuttingEdges
    // null means "use the catalogue value"; an empty string is a deliberate
    // temporary blank while the user edits the field and must not silently restore it.
    val activeTeethInput = teethInput.takeIf { teethInputToolId == tool?.id }
    val effectiveTeeth = if (activeTeethInput == null) catalogTeeth else activeTeethInput.toIntOrNull()
    val preset = material?.let { cuttingPreset(it, tool) }
    val diameterFactor = diameterValue?.let { sqrt(it / 16.0).coerceIn(0.5, 1.5) } ?: 1.0
    // Coolant alone does not provide a defensible universal multiplier for Vc or fz.
    // Keep the selected method visible, but do not alter cutting data without
    // a tool/material-specific manufacturer recommendation.
    val recommendedVc = preset?.vc
    // These are preliminary heuristic values, not verified catalogue data.
    val recommendedFz = preset?.fzAt16?.times(diameterFactor)
    val isFu400R = MachineStepSelector.isFu400R(machine?.name, machine?.model)
    val is6T13 = MachineStepSelector.is6T13_29(machine?.name, machine?.model)
    val rawResult = if (diameterValue != null && effectiveTeeth != null && effectiveTeeth > 0 &&
        recommendedVc != null && recommendedFz != null
    ) {
        MillingCalculator.calculate(
            MillingInput(
                diameterMm = diameterValue,
                effectiveTeeth = effectiveTeeth,
                cuttingSpeedMMin = recommendedVc,
                feedPerToothMm = recommendedFz,
                axialDepthMm = 1.0,
                radialWidthMm = diameterValue
            )
        )
    } else null
    val selectedRpmStep = rawResult?.let { raw ->
        when {
            isFu400R -> MachineStepSelector.selectFu400Rpm(raw.rpmExact)
            is6T13 -> MachineStepSelector.select6T13Rpm(raw.rpmExact)
            else -> raw.rpmExact
        }
    }
    // Feed must be recalculated from the spindle speed actually selected for
    // this machine. Using rawResult.feedMmMin here would mismatch feed and RPM
    // whenever the machine forces a lower spindle-speed step.
    val feedAtSelectedRpm = if (selectedRpmStep != null && effectiveTeeth != null && recommendedFz != null) {
        selectedRpmStep * effectiveTeeth * recommendedFz
    } else null
    val selectedFeedStep = if (is6T13 && feedAxis == "Z") {
        null
    } else {
        feedAtSelectedRpm?.let { feed ->
            when {
                isFu400R -> MachineStepSelector.selectFu400Feed(feed)
                is6T13 -> MachineStepSelector.select6T13Feed(feed)
                else -> feed
            }
        }
    }
    val result = if (rawResult != null && selectedRpmStep != null && selectedFeedStep != null) {
        rawResult.copy(
            rpm = selectedRpmStep,
            actualCuttingSpeedMMin = PI * (diameterValue ?: 1.0) * selectedRpmStep / 1000.0,
            feedMmMin = selectedFeedStep
        )
    } else null
    val machineLimited = rawResult != null && result != null &&
        (rawResult.rpmExact > (selectedRpmStep ?: 0.0) || (feedAtSelectedRpm ?: 0.0) > (selectedFeedStep ?: 0.0))
    val belowMachineMinimum = (isFu400R || is6T13) && rawResult != null &&
        (selectedRpmStep == null || (selectedFeedStep == null && !(is6T13 && feedAxis == "Z")))
    val calculationIssue = when {
        machine == null -> "Добавь станок в каталоге «Станки»."
        is6T13 && feedAxis == "Z" -> "Для оси Z 6Т13-29 известен максимум 530 мм/мин, но точные ступени не подтверждены. Автоматический подбор для Z отключён."
        material == null -> "Добавь материал заготовки в каталоге «Материалы»."
        tool == null -> "Добавь фрезу в каталоге «Инструмент»."
        diameterValue == null -> "Проверь диаметр: нужно положительное число, например 16."
        effectiveTeeth == null -> "Для выбранной фрезы не задано эффективное число зубьев Zc. Введи его вручную в поле ниже."
        effectiveTeeth <= 0 -> "Эффективное число зубьев Zc должно быть целым числом больше нуля."
        preset == null -> "Не указан или не распознан материал инструмента. Укажи Р6М5/Р18 для быстрорежущей стали либо точную марку твёрдого сплава/пластин."
        recommendedVc == null || !recommendedVc.isFinite() || recommendedVc <= 0.0 -> "Не удалось определить скорость резания для выбранного материала."
        recommendedFz == null || !recommendedFz.isFinite() || recommendedFz <= 0.0 -> "Не удалось определить подачу на зуб для выбранной комбинации."
        rawResult == null -> "Расчёт не прошёл проверку входных значений. Проверь диаметр, число зубьев и режим."
        (isFu400R || is6T13) && selectedRpmStep == null -> "Расчётные обороты ниже минимальной ступени ${if (is6T13) "6Т13-29 — 31,5" else "FU 400 R — 28"} об/мин. Подбор не будет завышать обороты автоматически."
        (isFu400R || is6T13) && selectedFeedStep == null -> "Расчётная подача ниже минимальной ступени ${if (is6T13) "6Т13-29 — 12,5" else "FU 400 R — 16"} мм/мин. Подбор не будет завышать подачу автоматически."
        result == null -> "Для выбранного станка не удалось сформировать допустимый режим. Проверь его ограничения."
        else -> null
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Автоподбор режимов", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Выбери материал и фрезу — режимы рассчитаются автоматически", color = CalculatorMuted)
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CalculatorPanel),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text("СТАНОК", color = CalculatorAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Selector(
                    label = "Станок",
                    selected = machine?.name ?: "Список станков пуст",
                    options = machines.map { it to it.name },
                    onSelect = { selectedMachine = it }
                )
                machine?.notes?.takeIf { it.isNotBlank() }?.let {
                    Text(it, color = CalculatorMuted, style = MaterialTheme.typography.bodySmall)
                }
                if (is6T13) {
                    Text("Ось подачи", color = CalculatorMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("X/Y", "Z").forEach { axis ->
                            FilterChip(selected = feedAxis == axis, onClick = { feedAxis = axis }, label = { Text(axis) })
                        }
                    }
                    Text("Для Z известен только максимум 530 мм/мин; точные ступени не подтверждены. При выборе Z расчёт подачи блокируется.", color = CalculatorAccent, style = MaterialTheme.typography.bodySmall)
                }
                Text("ЧТО ОБРАБАТЫВАЕМ", color = CalculatorAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Selector(
                    label = "Материал заготовки",
                    selected = material?.let { listOf(it.name, it.grade).filter(String::isNotBlank).joinToString(" — ") } ?: "Список материалов пуст",
                    options = materials.map { it to listOf(it.name, it.grade).filter(String::isNotBlank).joinToString(" — ") },
                    onSelect = { selectedMaterial = it }
                )
                Selector(
                    label = "Фреза",
                    selected = tool?.name ?: "Список инструмента пуст",
                    options = tools.map { it to it.name },
                    onSelect = {
                        selectedTool = it
                        diameterInput = null
                        diameterInputToolId = it.id
                        teethInput = null
                        teethInputToolId = it.id
                    }
                )
                OutlinedTextField(
                    value = diameterText,
                    onValueChange = {
                        diameterInputToolId = tool?.id
                        diameterInput = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Рабочий диаметр резания Dcap, мм") },
                    supportingText = { Text("Для обычной концевой фрезы обычно равен номинальному диаметру. Для круглых пластин и некоторых торцевых головок используй эффективный диаметр на фактической глубине резания.") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = teethInput ?: catalogTeeth?.toString().orEmpty(),
                    onValueChange = {
                        teethInputToolId = tool?.id
                        teethInput = it.filter(Char::isDigit)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Эффективное число зубьев Zc") },
                    supportingText = { Text("Для концевой фрезы — число режущих зубьев. Для головки со сменными пластинами — эффективное число зубьев в работе, а не автоматически общее количество пластин.") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Text("Охлаждение", color = CalculatorMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Без СОЖ", "СОЖ", "Воздух").forEach { item ->
                        FilterChip(selected = coolant == item, onClick = { coolant = item }, label = { Text(item) })
                    }
                }
            }
        }

        if (result != null && preset != null && recommendedVc != null && recommendedFz != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF202C2A)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        if (isFu400R || is6T13) "ПРЕДВАРИТЕЛЬНЫЙ СТАРТОВЫЙ РЕЖИМ"
                        else "РАСЧЁТНАЯ ОТПРАВНАЯ ТОЧКА — СТАНОК НЕ ПРОВЕРЕН",
                        color = if (isFu400R || is6T13) CalculatorGreen else CalculatorAccent,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    ResultLine("Обороты шпинделя", "${selectedRpmStep?.formatMachineStep()} об/мин", true)
                    ResultLine("Минутная подача", "${result.feedMmMin.formatNumber()} мм/мин", true)
                    ResultLine("Скорость резания Vc", "${recommendedVc.formatNumber()} м/мин")
                    ResultLine("Подача на зуб fz (оценка)", "${recommendedFz.formatNumber()} мм/зуб")
                    ResultLine("Охлаждение", coolant)
                    ResultLine("Эффективное число зубьев Zc", "${effectiveTeeth} шт.")
                    ResultLine("Фактическая скорость резания", "${result.actualCuttingSpeedMMin.formatNumber()} м/мин")
                    ResultLine("Фактическая подача на зуб", "${(result.feedMmMin / ((selectedRpmStep ?: 1.0) * (effectiveTeeth ?: 1))).formatNumber()} мм/зуб")
                    if (machineLimited) {
                        Text(
                            "Режим скорректирован под доступные настройки станка: выбранные обороты и подача не превышают расчётные значения.",
                            color = CalculatorAccent,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(preset.sourceLabel, color = CalculatorMuted, style = MaterialTheme.typography.bodySmall)
                    Text(preset.note, color = CalculatorMuted, style = MaterialTheme.typography.bodySmall)
                    Text("Переключатель охлаждения не меняет численные режимы: универсальной поправки СОЖ для всех сочетаний материала и инструмента нет. Указанные Vc/fz — ориентировочные оценки, их нужно сверять с каталогом изготовителя фрезы.", color = CalculatorMuted, style = MaterialTheme.typography.bodySmall)
                    if (!isFu400R && !is6T13) {
                        Text("Для этого станка в приложении нет подтверждённых ступеней оборотов и подачи. Значения выше — расчётные цели, проверь их по паспорту станка.", color = CalculatorAccent, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = CalculatorPanel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(
                        if (belowMachineMinimum) "НЕТ ПОДХОДЯЩЕЙ СТУПЕНИ СТАНКА" else "РАСЧЁТ НЕ ВЫПОЛНЕН",
                        color = CalculatorAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(calculationIssue ?: "Неизвестная причина отсутствия результата. Проверь выбранные данные.", color = CalculatorMuted)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CalculatorPanel),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("КАК РАБОТАЕТ ПОДБОР", color = CalculatorAccent, fontWeight = FontWeight.Bold)
                Text(
                    "Vc и fz выбираются как предварительные оценки по распознанной группе материала и типу инструмента. После выбора доступных оборотов подача пересчитывается по фактическим оборотам, числу зубьев и fz.",
                    color = CalculatorMuted,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Пока это консервативные стартовые профили, а не паспортные данные производителя. Перед работой сверяй режим с рекомендациями изготовителя фрезы, жёсткостью станка и условиями закрепления. Для безопасного стартового расчёта заложен понижающий коэффициент подачи, соответствующий тяжёлому режиму полного зацепления.",
                    color = CalculatorMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

private fun cuttingPreset(material: WorkMaterialEntity, tool: ToolEntity?): CuttingPreset? {
    val materialText = "${material.name} ${material.grade} ${material.groupName}".lowercase()
    val toolMaterialText = "${tool?.toolMaterial.orEmpty()} ${tool?.insertGrade.orEmpty()}".lowercase()
    val carbide = listOf("твердосплав", "твёрдосплав", "карбид", "пластин", "снп", "смп", "т15к6", "т5к10")
        .any { toolMaterialText.contains(it) } ||
        Regex("""\bвк\d*\b""").containsMatchIn(toolMaterialText)
    val hss = listOf("р6м5", "р18", "быстрореж", "hss", "m2")
        .any { toolMaterialText.contains(it) }
    // Never assume an unknown insert/tool material is HSS: that can select
    // a completely inappropriate cutting-speed and feed profile.
    if (!carbide && !hss) return null
    val base = when {
        listOf("медь", "бронз", "латун").any { materialText.contains(it) } ->
            if (materialText.contains("латун")) if (carbide) CuttingPreset(140.0, 0.05, "Цветной металл • твёрдый сплав", "Для латуни профиль рассчитан как осторожная отправная точка; уточни марку сплава.") else CuttingPreset(45.0, 0.03, "Цветной металл • Р6М5/быстрорежущая сталь", "Медь и бронза сильно различаются по обрабатываемости; при налипании снижай подачу и проверяй геометрию.")
            else if (carbide) CuttingPreset(100.0, 0.05, "Медь/бронза • твёрдый сплав", "Для конкретной марки меди/бронзы и покрытия требуется уточнение по каталогу производителя.")
            else CuttingPreset(28.0, 0.03, "Медь/бронза • Р6М5", "Осторожный стартовый профиль для меди; следи за налипанием и отводом стружки.")
        materialText.contains("алю") ->
            if (carbide) CuttingPreset(180.0, 0.06, "Алюминиевые сплавы • твёрдый сплав", "Для вязких алюминиевых сплавов важны полированные канавки и эффективный отвод стружки.")
            else CuttingPreset(60.0, 0.04, "Алюминиевые сплавы • Р6М5", "Проверь склонность сплава к налипанию; не допускай забивания канавок.")
        materialText.contains("нержав") ->
            if (carbide) CuttingPreset(60.0, 0.025, "Нержавеющая сталь • твёрдый сплав", "Нужны жёсткая система и стабильная подача без задержек в резании.")
            else CuttingPreset(12.0, 0.015, "Нержавеющая сталь • Р6М5", "Низкий стартовый режим; избегай трения и наклёпа.")
        materialText.contains("чуг") ->
            if (carbide) CuttingPreset(80.0, 0.04, "Чугун • твёрдый сплав", "Учитывай абразивность чугуна и пылеудаление.")
            else CuttingPreset(18.0, 0.025, "Чугун • Р6М5", "Сухая обработка допустима не для любой оснастки; защити направляющие от пыли.")
        materialText.contains("сталь") ->
            if (carbide) CuttingPreset(90.0, 0.04, "Конструкционная сталь • твёрдый сплав", "Режим зависит от твёрдости и состояния стали; для легированных марок нужен отдельный профиль.")
            else CuttingPreset(22.0, 0.025, "Конструкционная сталь • Р6М5", "Для закалённых и легированных сталей этот профиль не применять без уточнения.")
        else ->
            if (carbide) CuttingPreset(70.0, 0.03, "Неуточнённая группа • твёрдый сплав", "Материал не распознан: выбрана сниженная отправная точка, уточни группу материала.")
            else CuttingPreset(18.0, 0.02, "Неуточнённая группа • Р6М5", "Материал не распознан: выбрана сниженная отправная точка, уточни группу материала.")
    }
    return base.copy(sourceLabel = "Оценочный профиль приложения • ${base.sourceLabel}")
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

@Composable
private fun ResultLine(label: String, value: String, emphasized: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = CalculatorMuted, modifier = Modifier.weight(1f))
        Text(value, color = if (emphasized) CalculatorGreen else Color.White, fontWeight = FontWeight.SemiBold)
    }
}

private fun Double.formatNumber(): String = String.format(Locale("ru", "RU"), "%.2f", this)

private fun Double.formatMachineStep(): String = if (this % 1.0 == 0.0) this.toInt().toString() else String.format(Locale("ru", "RU"), "%.1f", this)
