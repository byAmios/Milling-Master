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
import com.byamios.millingmaster.domain.Card86Input
import com.byamios.millingmaster.domain.Card86ReferenceTable
import com.byamios.millingmaster.domain.MillingCalculator
import com.byamios.millingmaster.domain.MillingInput
import com.byamios.millingmaster.domain.MillingReferenceTables
import com.byamios.millingmaster.domain.EndMillWorkpieceFamily
import com.byamios.millingmaster.domain.EndMillSubstrate
import com.byamios.millingmaster.domain.MachineStepSelector
import java.util.Locale
import kotlin.math.PI

private val CalculatorPanel = Color(0xFF1B2228)
private val CalculatorAccent = Color(0xFFFF9B42)
private val CalculatorMuted = Color(0xFF9AA7B1)
private val CalculatorGreen = Color(0xFF74C0A8)

private data class CuttingPreset(
    val vc: Double,
    val baseFz: Double,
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
    var operationType by remember { mutableStateOf("Плоскость / уступ / контур") }
    var axialDepthText by remember { mutableStateOf("") }
    var radialWidthText by remember { mutableStateOf("") }
    var overhangText by remember { mutableStateOf("") }
    var millingDirection by remember { mutableStateOf("Не задано") }
    var toothConstruction by remember { mutableStateOf("Не указано") }
    var cuttingPass by remember { mutableStateOf("Черновая") }
    var showAdvancedInputs by remember { mutableStateOf(false) }
    var allowEstimatedProfiles by remember { mutableStateOf(false) }
    var manualMode by remember { mutableStateOf(false) }
    var manualVcText by remember { mutableStateOf("") }
    var manualFzText by remember { mutableStateOf("") }
    var table628Mode by remember { mutableStateOf(false) }
    var table628FzText by remember { mutableStateOf("") }
    var table628ToolLifeMinutes by remember { mutableStateOf(60) }
    var table628SurfaceHasCrust by remember { mutableStateOf(false) }
    var table86Mode by remember { mutableStateOf(false) }
    var table86FzText by remember { mutableStateOf("") }
    var table86ToolLifeMinutes by remember { mutableStateOf(60) }
    var table86SurfaceHasCrust by remember { mutableStateOf(false) }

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
    val diameterText = activeDiameterInput ?: (tool?.diameterMm?.toString() ?: "")
    val diameterValue = diameterText.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
    // Insert count is not automatically treated as effective teeth Zc.
    // The operator must enter Zc for a face mill/insert head.
    val catalogTeeth = tool?.cuttingEdges
    // null means "use the catalogue value"; an empty string is a deliberate
    // temporary blank while the user edits the field and must not silently restore it.
    val activeTeethInput = teethInput.takeIf { teethInputToolId == tool?.id }
    val effectiveTeeth = if (activeTeethInput == null) catalogTeeth else activeTeethInput.toIntOrNull()
    val preset = material?.let { cuttingPreset(it, tool) }
    val axialDepth = axialDepthText.replace(',', '.').toDoubleOrNull()
    val radialWidth = radialWidthText.replace(',', '.').toDoubleOrNull()
    val overhang = overhangText.replace(',', '.').toDoubleOrNull()
    val isEndMill = tool?.toolType?.contains("концев", ignoreCase = true) == true
    val isSolidEndMill = isEndMill &&
        tool?.toolType?.contains("корпус", ignoreCase = true) != true &&
        tool?.toolType?.contains("пластин", ignoreCase = true) != true
    val isHssTool = isHssCutterMaterial(tool)
    val isCarbideTool = isCarbideCutterMaterial(tool)
    val workMaterialText = "${material?.name.orEmpty()} ${material?.grade.orEmpty()} ${material?.groupName.orEmpty()}".lowercase()
    val isCastIronWorkpiece = workMaterialText.contains("чуг")
    val isAluminiumWorkpiece = workMaterialText.contains("алю")
    val isStructuralSteelWorkpiece = workMaterialText.contains("сталь") &&
        !workMaterialText.contains("нержав")
    val isStandardHssTool = isStandardHssCutterMaterial(tool)
    val card86ToolGradeText = "${tool?.toolMaterial.orEmpty()} ${tool?.insertGrade.orEmpty()}"
    val card86MaterialGrade = material?.grade.orEmpty()
    val isCard86MaterialCandidate = listOf("медь", "бронз", "алюм", "ак").any {
        workMaterialText.contains(it)
    } || Card86ReferenceTable.materialFactor(card86MaterialGrade) != null
    val table628SteelGroupFactor = material?.groupName?.let(::structuralSteelGroupVcFactor)
    val areaProduct = if (axialDepth != null && radialWidth != null) axialDepth * radialWidth else null
    val overhangRatio = if (overhang != null && diameterValue != null) overhang / diameterValue else null

    // Verified end-mill feed tables: 6.24 for cast iron (separate HSS/carbide
    // blocks have matching numeric cells) and 6.26 for HSS on aluminium.
    val referenceTable = when {
        isSolidEndMill && isCastIronWorkpiece && (isHssTool || isCarbideTool) -> "6.24"
        isSolidEndMill && isAluminiumWorkpiece && isHssTool -> "6.26"
        else -> null
    }
    val referenceFzCandidate = referenceTable != null
    val advancedInputsRequired =
        (referenceFzCandidate && !allowEstimatedProfiles && !manualMode) ||
            table628Mode || table86Mode
    val advancedInputsVisible = showAdvancedInputs || advancedInputsRequired

    // Table 6.23's steel column covers both constructional steels and cast irons.
    val workpieceFamily = when {
        isAluminiumWorkpiece -> EndMillWorkpieceFamily.ALUMINIUM_ALLOY
        isStructuralSteelWorkpiece || isCastIronWorkpiece ->
            EndMillWorkpieceFamily.STEEL_AND_CAST_IRON
        else -> null
    }
    val cutterSubstrate = when {
        isHssTool -> EndMillSubstrate.HSS
        isCarbideTool -> EndMillSubstrate.CARBIDE
        else -> null
    }
    val referenceMaxArea = if (
        isSolidEndMill && diameterValue != null &&
        workpieceFamily != null && cutterSubstrate != null
    ) {
        MillingReferenceTables.maximumEndMillAreaProduct(
            diameterMm = diameterValue,
            workpieceFamily = workpieceFamily,
            substrate = cutterSubstrate
        )
    } else null

    // The correction factors printed beside tables 6.24–6.26 are applied
    // only after a supported table 6.24 or 6.26 feed lookup.
    val overhangCorrection = when {
        !isSolidEndMill -> 1.0
        overhangRatio == null -> 1.0
        overhangRatio <= 2.0 -> 1.0
        overhangRatio <= 3.0 -> 0.9
        overhangRatio <= 5.0 -> 0.8
        else -> null
    }

    // Table 6.23: reduce the ap*ae limit by 25% for counter-milling OR
    // extended cutters (L/D > 3...4); reduce it by a further factor 2 for slots.
    // Unknown direction is treated as counter-milling. If L/D is unknown,
    // apply the 25% reduction conservatively rather than assuming a short tool.
    val limitCorrection25 = if (
        isSolidEndMill &&
        (millingDirection != "Попутное" || overhangRatio == null || overhangRatio > 3.0)
    ) 0.75 else 1.0

    val tableGeometryIssue = when {
        !isSolidEndMill -> null
        operationType == "Вертикальное врезание" -> null // separately blocked below
        referenceFzCandidate && (axialDepth == null || radialWidth == null) ->
            "Для справочной таблицы $referenceTable обязательно введи глубину ap и ширину ae."
        referenceFzCandidate && overhangRatio == null ->
            "Для справочной подачи по таблице $referenceTable обязательно введи вылет L от держателя."
        referenceFzCandidate && toothConstruction == "Не указано" ->
            "Для табличной подачи выбери конструкцию зубьев: крупные или мелкие."
        referenceFzCandidate && cuttingPass != "Черновая" ->
            "Таблицы 6.24–6.26 относятся к черновому фрезерованию. Для чистовой обработки нужна отдельная таблица/данные изготовителя."
        referenceFzCandidate && axialDepth != null && diameterValue != null && axialDepth >= diameterValue ->
            "Таблица для концевых фрез требует глубину ap меньше диаметра D."
        isSolidEndMill && overhangCorrection == null ->
            "Отношение вылета L/D больше 5. Для такого вылета справочные поправки не заданы — автоматический подбор остановлен."
        areaProduct != null && referenceMaxArea != null &&
            areaProduct > referenceMaxArea * limitCorrection25 *
                (if (operationType == "Паз") 0.5 else 1.0) ->
            "Произведение ap×ae превышает предел таблицы 6.23. Раздели обработку на несколько проходов."
        else -> null
    }

    val referenceFzBase = when {
        tableGeometryIssue != null || areaProduct == null || diameterValue == null -> null
        referenceTable == "6.24" -> MillingReferenceTables.castIronEndMillFeedPerTooth(
            diameterMm = diameterValue,
            areaProductMm2 = areaProduct
        )
        referenceTable == "6.26" -> MillingReferenceTables.aluminiumHssEndMillFeedPerTooth(
            diameterMm = diameterValue,
            areaProductMm2 = areaProduct
        )
        else -> null
    }
    val referenceFz = referenceFzBase?.let { base ->
        MillingReferenceTables.applyEndMillFeedCorrections(
            baseFeedPerTooth = base,
            overhangToDiameter = overhangRatio ?: return@let null,
            coarseTeeth = toothConstruction == "Крупные",
            slotMilling = operationType == "Паз",
            minimumFeedPerTooth = if (isCarbideTool) 0.03 else 0.02
        )
    }
    val referenceFzIssue = when {
        referenceTable == null -> null
        tableGeometryIssue != null -> tableGeometryIssue
        referenceFzBase == null ->
            "Для этих D и ap×ae в таблице $referenceTable нет числовой ячейки. Приложение не будет подменять отсутствующие данные."
        referenceFz == null ->
            "Для заданного вылета L/D отсутствует применимая поправка подачи в справочнике."
        else -> null
    }

    // Vc has not yet been transcribed from handbook tables 6.28–6.32.
    // A reference fz alone is not enough to call the whole mode tabulated:
    // the user must explicitly enable the estimate before Vc can be used.
    val manualVc = manualVcText.replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0.0 }
    val manualFz = manualFzText.replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0.0 }
    val manualInputIssue = if (manualMode) when {
        manualVc == null -> "В ручном режиме введи положительную скорость резания Vc в м/мин."
        manualFz == null -> "В ручном режиме введи положительную подачу на зуб fz в мм/зуб."
        else -> null
    } else null

    val table86Fz = table86FzText.replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0.0 }
    val table86Result = if (
        table86Mode && diameterValue != null && effectiveTeeth != null &&
        effectiveTeeth > 0 && axialDepth != null && radialWidth != null && table86Fz != null
    ) {
        Card86ReferenceTable.calculate(
            Card86Input(
                diameterMm = diameterValue,
                effectiveTeeth = effectiveTeeth,
                widthMm = axialDepth,
                depthMm = radialWidth,
                feedPerToothMm = table86Fz,
                workpieceGrade = card86MaterialGrade,
                toolGrade = card86ToolGradeText,
                toolLifeMinutes = table86ToolLifeMinutes,
                surfaceHasCrust = table86SurfaceHasCrust,
                coolantUsed = coolant == "СОЖ"
            )
        )
    } else null
    val table86Issue = if (!table86Mode) null else when {
        !isSolidEndMill -> "Карта 86 предназначена для цельных концевых HSS-фрез."
        !isHssTool -> "Карта 86 предназначена только для HSS-фрез."
        operationType == "Паз" ->
            "Карта 86 относится к плоскостям, уступам и контурам. Для пазов нужна отдельная карта 87; она пока не подключена."
        operationType == "Вертикальное врезание" ->
            "Карта 86 не предназначена для вертикального врезания."
        Card86ReferenceTable.materialFactor(card86MaterialGrade) == null ->
            "Карта 86 не содержит чистую медь и произвольные марки сплавов. Укажи точную марку из перечня карты: Бр.АЖН10-10-4-4, Бр.ОС10-10, АК4/АК6/АК8, АЛ2/АЛ4/АЛ5, Д1/Д20/АЛ9/Д16, В93/В95/АЛ8/АЛ19, МЛ5/МА14/АМц или АМг/АМг6/МА2."
        Card86ReferenceTable.toolGradeFactor(card86ToolGradeText) == null ->
            "Карта 86 содержит только Р6М5, Р12 и Р6М3. Для HSS-E/кобальтовой стали или другой марки нужен отдельный источник."
        axialDepth == null || radialWidth == null ->
            "Для карты 86 введи ширину B вдоль оси фрезы и глубину t поперёк оси."
        table86Fz == null ->
            "Введи подтверждённую подачу Sz на зуб из карты 79/80 или паспорта фрезы."
        diameterValue == null || effectiveTeeth == null || effectiveTeeth <= 0 ->
            "Для карты 86 нужны диаметр D и фактическое число зубьев Z."
        table86Result == null ->
            "Для сочетания D, Z, B, t и Sz нет подходящей строки карты 86. Не используй строку с другим числом зубьев или за пределами таблицы."
        else -> null
    }

    val table628Fz = table628FzText.replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it in 0.02..0.25 }
    val table628BaseVc = if (
        table628Mode && axialDepth != null && diameterValue != null && table628Fz != null
    ) {
        MillingReferenceTables.hssEndMillStructuralSteelBaseVc(
            depthToDiameter = axialDepth / diameterValue,
            feedPerTooth = table628Fz
        )
    } else null
    val table628Vc = if (
        table628BaseVc != null && table628SteelGroupFactor != null &&
        material?.hardnessHB != null && diameterValue != null
    ) {
        MillingReferenceTables.correctHssStructuralSteelVc(
            baseVc = table628BaseVc,
            steelGroupFactor = table628SteelGroupFactor,
            hardnessHB = material.hardnessHB,
            surfaceHasCrust = table628SurfaceHasCrust,
            cutterDiameterMm = diameterValue,
            toolLifeMinutes = table628ToolLifeMinutes
        )
    } else null
    val table628Issue = if (!table628Mode) null else when {
        !isSolidEndMill -> "Таблица 6.28 предназначена для цельных концевых фрез, а не для дисковых, торцевых или корпусных фрез."
        !isStandardHssTool -> "Таблица 6.28 предназначена для стандартных быстрорежущих фрез. Для HSS-E/кобальтовых и твердосплавных инструментов нужен отдельный источник."
        !isStructuralSteelWorkpiece -> "Таблица 6.28 относится к конструкционным сталям. Для чугуна, меди, алюминия и нержавеющих сталей используются другие таблицы."
        !MillingReferenceTables.isTable628CoolantSupported(coolant) ->
            "Таблица 6.28 для HSS по конструкционной стали задана при обработке с СОЖ. Выбери «СОЖ» либо используй подтверждённые паспортные Vc/fz в ручном режиме."
        cuttingPass != "Черновая" -> "Таблица 6.28 не используется для чистового режима без отдельной рекомендации."
        material?.hardnessHB == null -> "Для таблицы 6.28 укажи фактическую твёрдость стали HB в карточке материала."
        table628SteelGroupFactor == null -> "В карточке материала укажи группу стали: углеродистая, хромистая/хромоникелевая/хромованадиевая, прочая легированная, инструментальная или подшипниковая."
        axialDepth == null || diameterValue == null -> "Для таблицы 6.28 нужно заполнить диаметр D и осевую глубину ap: используется отношение t/D."
        table628Fz == null -> "Введи fz от 0,02 до 0,25 мм/зуб. Это значение должно быть взято из таблицы 6.25 или паспорта фрезы."
        table628BaseVc == null -> "Для отношения ap/D и fz нет ячейки таблицы 6.28. За пределы таблицы не экстраполируем."
        table628Vc == null -> "Для этой твёрдости HB, диаметра или периода стойкости нет подтверждённой поправки таблицы 6.28."
        else -> null
    }

    // Manual manufacturer data, then table 6.28, then explicit estimates.
    val recommendedVc = when {
        manualMode -> manualVc
        table628Mode -> table628Vc
        table86Mode -> table86Result?.cuttingSpeedMMin
        allowEstimatedProfiles -> preset?.vc
        else -> null
    }
    val estimatedFz = if (allowEstimatedProfiles) preset?.baseFz else null
    val recommendedFz = when {
        manualMode -> manualFz
        table628Mode -> table628Fz
        table86Mode -> table86Fz
        referenceFz != null -> referenceFz
        allowEstimatedProfiles -> estimatedFz
        else -> null
    }

    val hardGeometryIssue = when {
        !manualMode && !table86Mode && isSolidEndMill && overhangCorrection == null ->
            "Отношение вылета L/D больше 5. Для справочной поправки такой вылет не предусмотрен."
        referenceMaxArea != null && areaProduct != null &&
            areaProduct > referenceMaxArea * limitCorrection25 *
                (if (operationType == "Паз") 0.5 else 1.0) ->
            "Произведение ap×ae превышает предел таблицы 6.23 для выбранных материала и диаметра. Раздели обработку на несколько проходов либо проверь паспорт/технологию."
        else -> null
    }
    val geometryInputIssue = when {
        (axialDepthText.isNotBlank() && (axialDepth == null || !axialDepth.isFinite() || axialDepth <= 0.0)) ->
            "Глубина ap должна быть положительным числом."
        (radialWidthText.isNotBlank() && (radialWidth == null || !radialWidth.isFinite() || radialWidth <= 0.0)) ->
            "Ширина ae должна быть положительным числом."
        (axialDepth != null) != (radialWidth != null) ->
            "Для проверки нагрузки введи и глубину ap, и ширину ae."
        (overhangText.isNotBlank() && (overhang == null || !overhang.isFinite() || overhang <= 0.0)) ->
            "Вылет L должен быть положительным числом."
        hardGeometryIssue != null -> hardGeometryIssue
        manualMode && manualInputIssue != null -> manualInputIssue
        table628Mode && table628Issue != null -> table628Issue
        table86Mode && table86Issue != null -> table86Issue
        !manualMode && !table628Mode && !table86Mode && referenceFzIssue != null && !allowEstimatedProfiles -> referenceFzIssue
        !manualMode && !table628Mode && !table86Mode && tableGeometryIssue != null && referenceFzCandidate && !allowEstimatedProfiles -> tableGeometryIssue
        isSolidEndMill && !allowEstimatedProfiles && !manualMode && !table628Mode && !table86Mode && referenceTable == null ->
            "Для выбранного сочетания пока нет подключённой табличной подачи. Включи оценочный профиль только для приблизительного расчёта."
        else -> null
    }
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
                feedPerToothMm = recommendedFz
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
    val selectedFeedStep = if ((is6T13 && feedAxis == "Z") ||
        (isEndMill && operationType == "Вертикальное врезание") ||
        geometryInputIssue != null || (referenceFzIssue != null && !allowEstimatedProfiles && !manualMode && !table628Mode && !table86Mode)
    ) {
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
        geometryInputIssue == null && !(isEndMill && operationType == "Вертикальное врезание") &&
        (selectedRpmStep == null || (selectedFeedStep == null && !(is6T13 && feedAxis == "Z")) )
    val calculationIssue = when {
        machine == null -> "Добавь станок в каталоге «Станки»."
        geometryInputIssue != null -> geometryInputIssue
        referenceFzIssue != null && !allowEstimatedProfiles && !manualMode && !table628Mode -> referenceFzIssue
        table628Mode && table628Issue != null -> table628Issue
        table86Mode && table86Issue != null -> table86Issue
        isEndMill && operationType == "Вертикальное врезание" && !manualMode -> "Для вертикального врезания нужна отдельная табличная подача SBP из таблицы 6.27. В ручном режиме можно ввести паспортные Vc/fz, но геометрия и ограничения станка всё равно проверяются."
        is6T13 && feedAxis == "Z" -> "Для оси Z 6Т13-29 известен максимум 530 мм/мин, но точные ступени не подтверждены. Автоматический подбор для Z отключён."
        material == null -> "Добавь материал заготовки в каталоге «Материалы»."
        tool == null -> "Добавь фрезу в каталоге «Инструмент»."
        diameterValue == null -> "Проверь диаметр: нужно положительное число, например 16."
        effectiveTeeth == null -> "Для выбранной фрезы не задано эффективное число зубьев Zc. Введи его вручную в поле ниже."
        effectiveTeeth <= 0 -> "Эффективное число зубьев Zc должно быть целым числом больше нуля."
        !isSolidEndMill && !manualMode -> "Для дисковых, торцевых, цилиндрических, угловых и корпусных фрез нужны отдельные таблицы. Универсальный профиль концевой фрезы к ним не применяется."
        referenceTable == null && !allowEstimatedProfiles && !manualMode && !table628Mode ->
            "Для этой комбинации пока нет полностью оцифрованной таблицы. Сталь HB 179–229 имеет отдельную таблицу 6.25, но она ещё не подключена. Включи оценочный профиль только если согласен на приблизительные Vc и fz."
        preset == null && !manualMode && !table628Mode -> "Не удалось определить профиль. Проверь материал заготовки и точную марку режущей части."
        recommendedVc == null || !recommendedVc.isFinite() || recommendedVc <= 0.0 ->
            if (manualMode)
                "Проверь ручную скорость Vc."
            else if (referenceFz != null)
                "Подача fz рассчитана по таблице $referenceTable, но скорость Vc ещё не взята из таблиц 6.28–6.32. Включи оценочный профиль или введи Vc вручную."
            else "Не удалось определить скорость резания для выбранного материала."
        recommendedFz == null || !recommendedFz.isFinite() || recommendedFz <= 0.0 ->
            if (manualMode)
                "Проверь ручную подачу на зуб fz."
            else if (referenceTable == null && !allowEstimatedProfiles)
                "Для этой комбинации пока нет оцифрованной таблицы. Введи паспортные Vc/fz вручную или включи оценочный профиль."
            else "Не удалось определить подачу на зуб для выбранной комбинации."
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
                    onSelect = {
                        selectedMaterial = it
                        manualMode = false
                        manualVcText = ""
                        manualFzText = ""
                        allowEstimatedProfiles = false
                    }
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
                        operationType = "Плоскость / уступ / контур"
                        axialDepthText = ""
                        radialWidthText = ""
                        overhangText = ""
                        millingDirection = "Не задано"
                        toothConstruction = "Не указано"
                        cuttingPass = "Черновая"
                        allowEstimatedProfiles = false
                        manualMode = false
                        manualVcText = ""
                        manualFzText = ""
                        table628Mode = false
                        table628FzText = ""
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
                if (isEndMill) {
                    Text("Операция", color = CalculatorMuted)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Плоскость / уступ / контур", "Паз", "Вертикальное врезание").forEach { operation ->
                            FilterChip(
                                selected = operationType == operation,
                                onClick = { operationType = operation },
                                label = { Text(operation) }
                            )
                        }
                    }
                    if (!advancedInputsRequired) {
                        FilterChip(
                            selected = showAdvancedInputs,
                            onClick = { showAdvancedInputs = !showAdvancedInputs },
                            label = {
                                Text(
                                    if (showAdvancedInputs) "Скрыть дополнительные параметры"
                                    else "Дополнительные параметры: ap, ae, L и поправки"
                                )
                            }
                        )
                    } else {
                        Text(
                            "Для выбранной справочной таблицы дополнительные параметры обязательны.",
                            color = CalculatorMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (advancedInputsVisible) {
                        Text("Характер обработки", color = CalculatorMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Черновая", "Чистовая").forEach { pass ->
                                FilterChip(
                                    selected = cuttingPass == pass,
                                    onClick = { cuttingPass = pass },
                                    label = { Text(pass) }
                                )
                            }
                        }
                        Text("Направление фрезерования", color = CalculatorMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Не задано", "Попутное", "Встречное").forEach { direction ->
                                FilterChip(
                                    selected = millingDirection == direction,
                                    onClick = { millingDirection = direction },
                                    label = { Text(direction) }
                                )
                            }
                        }
                        Text("Конструкция зубьев", color = CalculatorMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Не указано", "Крупные", "Мелкие").forEach { construction ->
                                FilterChip(
                                    selected = toothConstruction == construction,
                                    onClick = { toothConstruction = construction },
                                    label = { Text(construction) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = axialDepthText,
                            onValueChange = { axialDepthText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Глубина резания ap, мм") },
                            supportingText = { Text("Нужна для проверки предела ap×ae и табличной подачи.") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                        OutlinedTextField(
                            value = radialWidthText,
                            onValueChange = { radialWidthText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Ширина резания ae, мм") },
                            supportingText = { Text("Для паза укажи фактическую ширину зацепления.") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                        OutlinedTextField(
                            value = overhangText,
                            onValueChange = { overhangText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Вылет фрезы L от держателя, мм") },
                            supportingText = { Text("Нужен для справочной поправки по L/D.") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }
                }
                Text("Тип расчёта", color = CalculatorMuted)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isSolidEndMill && isStructuralSteelWorkpiece && isStandardHssTool) {
                        FilterChip(
                            selected = table628Mode,
                            onClick = {
                                table628Mode = !table628Mode
                                if (table628Mode) {
                                    manualMode = false
                                    allowEstimatedProfiles = false
                                }
                            },
                            label = { Text(if (table628Mode) "Таблица 6.28 активна: Vc по справочнику" else "Скорость по таблице 6.28 (HSS / сталь)") }
                        )
                    }
                    FilterChip(
                        selected = manualMode,
                        onClick = {
                            manualMode = !manualMode
                            if (manualMode) {
                                allowEstimatedProfiles = false
                                table628Mode = false
                            }
                        },
                        label = { Text(if (manualMode) "Ручной ввод Vc и fz" else "Ввести паспортные Vc/fz") }
                    )
                    if (!manualMode && !table628Mode && isSolidEndMill) {
                        FilterChip(
                            selected = allowEstimatedProfiles,
                            onClick = {
                                allowEstimatedProfiles = !allowEstimatedProfiles
                                if (allowEstimatedProfiles) {
                                    manualMode = false
                                    table628Mode = false
                                }
                            },
                            label = {
                                Text(if (allowEstimatedProfiles) "Предварительный режим включён" else "Включить предварительный режим (оценка)")
                            }
                        )
                    }
                }
                if (table628Mode) {
                    OutlinedTextField(
                        value = table628FzText,
                        onValueChange = { table628FzText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Подача на зуб fz, мм/зуб (таблица 6.25 / паспорт)") },
                        supportingText = { Text("Таблица 6.28 использует fz как исходное значение. Вводи проверенную подачу, а не оценку приложения.") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Text("Период стойкости инструмента T", color = CalculatorMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(20, 35, 60, 100, 150, 200, 300).forEach { life ->
                            FilterChip(
                                selected = table628ToolLifeMinutes == life,
                                onClick = { table628ToolLifeMinutes = life },
                                label = { Text(life.toString()) }
                            )
                        }
                    }
                    Text("Состояние поверхности заготовки", color = CalculatorMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !table628SurfaceHasCrust,
                            onClick = { table628SurfaceHasCrust = false },
                            label = { Text("Без корки") }
                        )
                        FilterChip(
                            selected = table628SurfaceHasCrust,
                            onClick = { table628SurfaceHasCrust = true },
                            label = { Text("С коркой") }
                        )
                    }
                    Text(
                        "Таблица 6.28 даёт скорость Vc для HSS-концевых фрез по конструкционным сталям. Требуются твёрдость HB и группа стали в карточке материала, глубина ap, диаметр D, фактическое fz, корка и период стойкости T. Табличная мощность пока не рассчитывается; применение СОЖ сверяй с конкретной технологией.",
                        color = CalculatorAccent,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (manualMode) {
                    OutlinedTextField(
                        value = manualVcText,
                        onValueChange = { manualVcText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ручная скорость резания Vc, м/мин") },
                        supportingText = { Text("Вводи значение из паспорта/каталога конкретной фрезы и материала.") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = manualFzText,
                        onValueChange = { manualFzText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' } },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ручная подача на зуб fz, мм/зуб") },
                        supportingText = { Text("Именно подача на зуб, не минутная подача и не подача на оборот.") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Text(
                        "Ручные значения имеют приоритет над справочными оценками и доступны для дисковых, торцевых и других фрез. Приложение пересчитает обороты и подачу, но не проверяет стойкость, силу резания и мощность станка.",
                        color = CalculatorAccent,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else if (allowEstimatedProfiles) {
                    Text(
                        "Значения Vc и fz берутся из упрощённого профиля материала и типа фрезы. Это стартовая оценка, а не норматив и не паспортный режим: точная марка сплава, геометрия заточки, вылет и допустимая мощность/момент станка полностью не проверяются. Перед постоянной работой сверяй данные с изготовителем и проверяй пробным проходом.",
                        color = CalculatorAccent,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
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

        if (result != null && recommendedVc != null && recommendedFz != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF202C2A)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        when {
                            manualMode -> "РУЧНЫЕ Vc/fz • РАСЧЁТ КИНЕМАТИКИ"
                            table628Mode -> "СКОРОСТЬ Vc ПО ТАБЛИЦЕ 6.28 • fz ВВЕДЕНА ВРУЧНУЮ"
                            referenceFz != null -> "ТАБЛИЧНАЯ ПОДАЧА fz • СКОРОСТЬ Vc ОЦЕНОЧНАЯ"
                            else -> "ОЦЕНОЧНЫЙ СТАРТОВЫЙ РЕЖИМ"
                        },
                        color = if (isFu400R || is6T13) CalculatorGreen else CalculatorAccent,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    ResultLine("Обороты шпинделя", "${selectedRpmStep?.formatMachineStep()} об/мин", true)
                    ResultLine("Минутная подача", "${result.feedMmMin.formatNumber()} мм/мин", true)
                    ResultLine("Скорость резания Vc", "${recommendedVc.formatNumber()} м/мин")
                    ResultLine(
                        when {
                            manualMode -> "Подача на зуб fz (ручной ввод)"
                            table628Mode -> "Подача на зуб fz (таблица 6.25 / паспорт)"
                            referenceFz != null -> "Подача на зуб fz (таблица $referenceTable)"
                            else -> "Подача на зуб fz (оценка)"
                        },
                        "${recommendedFz.formatNumber()} мм/зуб"
                    )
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
                    when {
                        manualMode -> Text("Источник значений: ручной ввод пользователя/каталога изготовителя.", color = CalculatorMuted, style = MaterialTheme.typography.bodySmall)
                        table628Mode -> Text("Источник Vc: Косовский, «Справочник фрезеровщика», 2001, таблица 6.28; fz — ручной ввод по таблице 6.25 или паспорту.", color = CalculatorMuted, style = MaterialTheme.typography.bodySmall)
                        else -> preset?.sourceLabel?.let { Text(it, color = CalculatorMuted, style = MaterialTheme.typography.bodySmall) }
                    }
                    if (referenceFz != null && !manualMode) {
                        Text(
                            "Базовая fz взята из таблицы $referenceTable Косовского (2001) по ap×ae и диаметру. Затем применены поправки: вылет L/D, крупные/мелкие зубья и паз. Минимальный fz: 0,02 мм/зуб для HSS и 0,03 мм/зуб для твёрдого сплава.",
                            color = CalculatorMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (!manualMode) {
                        preset?.note?.let { Text(it, color = CalculatorMuted, style = MaterialTheme.typography.bodySmall) }
                        Text("Vc в обычном режиме остаётся оценочной; таблица 6.28 подключена отдельно для стандартных HSS-концевых фрез по конструкционной стали. Табличная fz реализована для чугуна (6.24, HSS/твёрдый сплав) и алюминиевых сплавов (6.26, HSS). Для меди и алюминия нормативные карты 86/87 пока не подключены. СОЖ не даёт универсальной поправки: в карте 86 для HSS-концевых фрез по медным/алюминиевым сплавам коэффициент составляет 1,00 с охлаждением и 0,80 без него, но он не накладывается на оценочные значения до подключения самой карты. Для таблицы 6.28 охлаждение обязательно.", color = CalculatorMuted, style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("Ручные Vc/fz использованы без дополнительной коррекции по справочнику. Сверь значения с каталогом инструмента, твёрдостью материала, жёсткостью закрепления и допустимой мощностью станка.", color = CalculatorAccent, style = MaterialTheme.typography.bodySmall)
                    }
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
                    "Табличная подача fz реализована для концевых фрез по чугуну (6.24, HSS и твёрдый сплав) и для HSS-концевых фрез по алюминию (6.26). Таблица 6.23 ограничивает ap×ae для конструкционных сталей и чугунов, а также для алюминиевых сплавов при HSS-фрезах. Таблица 6.25 по сталям HB 179–229 и карта 6.27 для вертикального врезания пока не подключены. Карты 86/87 для меди и алюминия, нержавеющие стали, дисковые и торцевые фрезы ещё не оцифрованы. Для них оценочный подбор можно включить вручную. Поправка по СОЖ из карты 86 (1,00 с охлаждением / 0,80 без охлаждения) будет применяться только после подключения исходной карты; она не подмешивается к оценочным Vc. Перед работой сверяй режим с каталогом изготовителя, жёсткостью станка и закреплением.",
                    color = CalculatorMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

private fun isStandardHssCutterMaterial(tool: ToolEntity?): Boolean {
    val value = "${tool?.toolMaterial.orEmpty()} ${tool?.insertGrade.orEmpty()}".lowercase()
    val hasKnownHssGrade = listOf("р6м5", "10р6м5", "р6м3", "р18", "р9", "р12")
        .any { value.contains(it) }
    val isCobaltHss = listOf("к5", "к8", "к10", "hss-e", "hss e", "кобальт")
        .any { value.contains(it) }
    return hasKnownHssGrade && !isCobaltHss
}

private fun structuralSteelGroupVcFactor(groupName: String): Double? {
    val value = groupName.lowercase()
    return when {
        "подшип" in value || "инструментальная легирован" in value -> 0.6
        "быстрореж" in value -> 0.5
        "хром" in value || "никел" in value || "ванад" in value -> 0.8
        "прочие легирован" in value || "инструментальная углерод" in value -> 0.7
        "углеродист" in value -> 1.0
        else -> null
    }
}

private fun isHssCutterMaterial(tool: ToolEntity?): Boolean {
    val value = "${tool?.toolMaterial.orEmpty()} ${tool?.insertGrade.orEmpty()}".lowercase()
    return listOf(
        "р6м5", "10р6м5", "р6м3", "р18", "р9", "р12",
        "р6м5к5", "р9ф2к10", "р9м4к8", "р18ф2к5", "р10ф5к5",
        "быстрореж", "hss", "m2"
    ).any { value.contains(it) }
}

private fun isCarbideCutterMaterial(tool: ToolEntity?): Boolean {
    val value = "${tool?.toolMaterial.orEmpty()} ${tool?.insertGrade.orEmpty()}".lowercase()
    return listOf(
        "твердосплав", "твёрдосплав", "твердый сплав", "твёрдый сплав",
        "карбид",
        "т5к10", "т15к6", "т14к8", "тт7к12", "тт20к9", "тт8к6", "т30к4", "т5к12в",
        "вк2", "вк4", "вк5м", "вк6", "вк8", "вк10", "вк10-ом", "вк3м", "вк6м", "вк8в"
    ).any { value.contains(it) } ||
        Regex("""\bвк\d+[а-яё]*\b""").containsMatchIn(value)
}

private fun cuttingPreset(material: WorkMaterialEntity, tool: ToolEntity?): CuttingPreset? {
    val toolType = tool?.toolType.orEmpty()
    // These family-level estimates were built for end mills only. Do not
    // reuse them for face, disk, cylindrical, angle or insert-body cutters.
    if (!toolType.contains("концев", ignoreCase = true) ||
        toolType.contains("корпус", ignoreCase = true) ||
        toolType.contains("пластин", ignoreCase = true)
    ) return null

    val materialText = "${material.name} ${material.grade} ${material.groupName}".lowercase()
    val toolMaterialText = "${tool?.toolMaterial.orEmpty()} ${tool?.insertGrade.orEmpty()}".lowercase()
    val carbide = isCarbideCutterMaterial(tool)
    val hss = isHssCutterMaterial(tool)
    if (!carbide && !hss) return null

    val toolFamilyLabel = when {
        carbide && listOf("вк2", "вк4", "вк5м", "вк6", "вк8", "вк10", "вк3м", "вк6м", "вк8в")
            .any { toolMaterialText.contains(it) } ||
            Regex("""\bвк\d+[а-яё]*\b""").containsMatchIn(toolMaterialText) ->
            "твёрдый сплав группы ВК"
        carbide -> "твёрдый сплав группы ТК"
        listOf("к5", "ф2к", "м4к", "ф5к").any { toolMaterialText.contains(it) } ->
            "кобальтовая быстрорежущая сталь HSS-E"
        else -> "быстрорежущая сталь HSS"
    }

    val base = when {
        listOf("медь", "бронз", "латун").any { materialText.contains(it) } ->
            if (materialText.contains("латун")) {
                if (carbide) CuttingPreset(140.0, 0.05, "Цветной металл • твёрдый сплав", "Приблизительная оценка для латуни; требуется марка сплава и каталог изготовителя.")
                else CuttingPreset(45.0, 0.03, "Цветной металл • HSS/HSS-E", "Медь, бронза и латунь различаются по обрабатываемости; профиль только оценочный.")
            } else if (carbide) {
                CuttingPreset(100.0, 0.05, "Медь/бронза • твёрдый сплав", "Приблизительная оценка; требуется точная марка меди/бронзы и марка инструмента.")
            } else {
                CuttingPreset(28.0, 0.03, "Медь/бронза • HSS/HSS-E", "Приблизительная оценка для меди; не является нормативным режимом для всех медных сплавов.")
            }
        materialText.contains("алю") ->
            if (carbide) CuttingPreset(180.0, 0.06, "Алюминиевые сплавы • твёрдый сплав", "Оценка для алюминиевых сплавов; для HSS-концевых фрез по алюминию fz берётся из таблицы 6.26.")
            else CuttingPreset(60.0, 0.04, "Алюминиевые сплавы • HSS/HSS-E", "Vc остаётся оценочной; fz при наличии ap и ae берётся из таблицы 6.26.")
        materialText.contains("нержав") ->
            if (carbide) CuttingPreset(60.0, 0.025, "Нержавеющая сталь • твёрдый сплав", "Приблизительная оценка. Марка нержавеющей стали, твёрдость и геометрия инструмента требуют уточнения.")
            else CuttingPreset(12.0, 0.015, "Нержавеющая сталь • HSS/HSS-E", "Приблизительная оценка. Избегай трения и наклёпа; проверь конкретную марку стали.")
        materialText.contains("чуг") ->
            if (carbide) CuttingPreset(80.0, 0.04, "Чугун • твёрдый сплав", "Vc оценочная; fz по чугуну берётся из таблицы 6.24 при заполненных ap, ae и L.")
            else CuttingPreset(18.0, 0.025, "Чугун • HSS/HSS-E", "Vc оценочная; fz по чугуну берётся из таблицы 6.24 при заполненных ap, ae и L.")
        materialText.contains("сталь") ->
            if (carbide) CuttingPreset(90.0, 0.04, "Конструкционная сталь • твёрдый сплав", "Приблизительная оценка. Таблица 6.25 ограничена сталями HB 179–229 и пока не подключена.")
            else CuttingPreset(22.0, 0.025, "Конструкционная сталь • HSS/HSS-E", "Приблизительная оценка. Таблица 6.25 ограничена сталями HB 179–229 и пока не подключена.")
        else -> return null
    }
    return base.copy(
        sourceLabel = "Оценочный профиль приложения • ${base.sourceLabel}",
        note = "${base.note} Распознано семейство инструмента: $toolFamilyLabel. Поправка по отдельной марке режущего материала пока не применяется; Vc не является паспортным значением."
    )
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
