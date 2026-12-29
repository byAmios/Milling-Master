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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.roundToInt

private val CalculatorPanel = Color(0xFF1B2228)
private val CalculatorAccent = Color(0xFFFF9B42)
private val CalculatorMuted = Color(0xFF9AA7B1)
private val CalculatorGreen = Color(0xFF74C0A8)

private data class MillingResult(
    val rpmExact: Double,
    val rpm: Int,
    val actualVc: Double,
    val feed: Double,
    val metalRemovalRate: Double
)

@Composable
fun CalculatorScreen(padding: PaddingValues) {
    var workMaterial by remember { mutableStateOf("М1 — чистая медь") }
    var toolMaterial by remember { mutableStateOf("Р6М5") }
    var operation by remember { mutableStateOf("Паз на полную ширину") }
    var coolant by remember { mutableStateOf("Без СОЖ") }
    var diameter by remember { mutableStateOf("16") }
    var teeth by remember { mutableStateOf("5") }
    var cuttingSpeed by remember { mutableStateOf("28") }
    var feedPerTooth by remember { mutableStateOf("0,03") }
    var axialDepth by remember { mutableStateOf("1") }
    var radialWidth by remember { mutableStateOf("16") }

    val d = diameter.toNumber()
    val z = teeth.toNumber()
    val vc = cuttingSpeed.toNumber()
    val fz = feedPerTooth.toNumber()
    val ap = axialDepth.toNumber()
    val ae = radialWidth.toNumber()

    val valid = d != null && d > 0.0 &&
        z != null && z > 0.0 &&
        vc != null && vc > 0.0 &&
        fz != null && fz > 0.0 &&
        ap != null && ap > 0.0 &&
        ae != null && ae > 0.0

    val result = if (valid) {
        val diameterValue = d!!
        val toothCount = z!!
        val speedValue = vc!!
        val feedPerToothValue = fz!!
        val depthValue = ap!!
        val widthValue = ae!!
        val rpmExact = 1000.0 * speedValue / (PI * diameterValue)
        val rpm = rpmExact.roundToInt().coerceAtLeast(1)
        val feed = rpm * toothCount * feedPerToothValue
        MillingResult(
            rpmExact = rpmExact,
            rpm = rpm,
            actualVc = PI * diameterValue * rpm / 1000.0,
            feed = feed,
            metalRemovalRate = widthValue * depthValue * feed
        )
    } else null

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Калькулятор режимов", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Расчёт оборотов, подачи и производительности фрезерования", color = CalculatorMuted)
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CalculatorPanel),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("УСЛОВИЯ ОБРАБОТКИ", color = CalculatorAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                InputField("Материал заготовки", workMaterial, { workMaterial = it }, KeyboardType.Text)
                InputField("Материал инструмента", toolMaterial, { toolMaterial = it }, KeyboardType.Text)
                Text("Операция", color = CalculatorMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = operation == "Паз на полную ширину",
                        onClick = { operation = "Паз на полную ширину"; radialWidth = diameter },
                        label = { Text("Паз") }
                    )
                    FilterChip(
                        selected = operation == "Фрезерование уступа",
                        onClick = { operation = "Фрезерование уступа" },
                        label = { Text("Уступ") }
                    )
                }
                Text("Охлаждение", color = CalculatorMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = coolant == "Без СОЖ", onClick = { coolant = "Без СОЖ" }, label = { Text("Без СОЖ") })
                    FilterChip(selected = coolant == "СОЖ", onClick = { coolant = "СОЖ" }, label = { Text("СОЖ") })
                    FilterChip(selected = coolant == "Воздух", onClick = { coolant = "Воздух" }, label = { Text("Воздух") })
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CalculatorPanel),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ПАРАМЕТРЫ ИНСТРУМЕНТА И РЕЖИМА", color = CalculatorAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InputField("Диаметр D, мм", diameter, { diameter = it; if (operation == "Паз на полную ширину") radialWidth = it }, KeyboardType.Decimal, Modifier.weight(1f))
                    InputField("Зубьев z", teeth, { teeth = it }, KeyboardType.Number, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InputField("Скорость Vc, м/мин", cuttingSpeed, { cuttingSpeed = it }, KeyboardType.Decimal, Modifier.weight(1f))
                    InputField("Подача fz, мм/зуб", feedPerTooth, { feedPerTooth = it }, KeyboardType.Decimal, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InputField("Глубина ap, мм", axialDepth, { axialDepth = it }, KeyboardType.Decimal, Modifier.weight(1f))
                    InputField("Ширина ae, мм", radialWidth, { radialWidth = it }, KeyboardType.Decimal, Modifier.weight(1f))
                }
            }
        }

        if (result != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF202C2A)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("РЕЗУЛЬТАТ РАСЧЁТА", color = CalculatorGreen, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    ResultLine("Обороты шпинделя", "${result.rpm} об/мин", true)
                    ResultLine("Минутная подача Vf", "${result.feed.formatNumber()} мм/мин", true)
                    ResultLine("Фактическая скорость Vc", "${result.actualVc.formatNumber()} м/мин")
                    ResultLine("Расчётные обороты", "${result.rpmExact.formatNumber()} об/мин")
                    ResultLine("Съём материала Q", "${result.metalRemovalRate.formatNumber()} мм³/мин")
                    Text(
                        "Формулы: n = 1000 × Vc / (π × D); Vf = n × z × fz; Q = ae × ap × Vf.",
                        color = CalculatorMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            Text("Проверь введённые значения: все параметры должны быть больше нуля.", color = Color(0xFFFF8A80), modifier = Modifier.padding(horizontal = 18.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CalculatorPanel),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("ВАЖНО ПО ТЕХНОЛОГИИ", color = CalculatorAccent, fontWeight = FontWeight.Bold)
                Text(
                    "Калькулятор выполняет математический пересчёт введённых режимов, но не гарантирует их безопасность или оптимальность. Допустимые Vc, fz, ap и ae выбираются по справочнику для конкретной марки материала, геометрии и состояния фрезы, жёсткости станка и способа отвода стружки.",
                    color = CalculatorMuted,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Для паза на полную ширину нагрузка и условия эвакуации стружки тяжелее, чем при боковом фрезеровании. При обработке меди без СОЖ контролируй налипание и не допускай повторного резания стружки.",
                    color = CalculatorMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            val filtered = if (keyboardType == KeyboardType.Text) input else input.filter { it.isDigit() || it == ',' || it == '.' }
            onValueChange(filtered)
        },
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Composable
private fun ResultLine(label: String, value: String, emphasized: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = CalculatorMuted, modifier = Modifier.weight(1f))
        Text(value, color = if (emphasized) CalculatorGreen else Color.White, fontWeight = FontWeight.SemiBold)
    }
}

private fun String.toNumber(): Double? = replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

private fun Double.formatNumber(): String =
    String.format(Locale("ru", "RU"), "%.1f", this)
