package com.byamios.millingmaster.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp

private data class ReferenceEntry(val title: String, val category: String, val description: String)

private val entries = listOf(
    ReferenceEntry("Р6М5", "Быстрорежущая сталь", "Марка инструментальной быстрорежущей стали. В каталоге её можно указывать как материал цельного инструмента; фактическую маркировку следует сверять с документацией изготовителя."),
    ReferenceEntry("HSS", "Материал инструмента", "Обозначение быстрорежущей инструментальной стали (High Speed Steel). Само обозначение не заменяет точную марку и сведения о термообработке."),
    ReferenceEntry("Твёрдый сплав", "Материал инструмента", "Материал режущих сменных пластин и цельного инструмента. Свойства зависят от состава, структуры, покрытия и назначения конкретной марки."),
    ReferenceEntry("Сменная пластина", "Конструкция инструмента", "Съёмный режущий элемент, который устанавливается в корпус инструмента. Для учёта полезно отдельно записывать форму, размер, марку сплава и производителя."),
    ReferenceEntry("Марка пластины", "Обозначение", "Код или название сплава/исполнения, указанное производителем. Маркировки разных производителей нельзя считать взаимозаменяемыми без проверки их каталогов."),
    ReferenceEntry("Диаметр инструмента", "Геометрия", "Номинальный наружный диаметр фрезы или корпуса головки. Для записи используйте миллиметры и уточняйте, к какой части инструмента относится размер."),
    ReferenceEntry("Количество зубьев", "Геометрия", "Число режущих зубьев цельной или сборной фрезы. В карточке инструмента хранится отдельно от количества сменных пластин."),
    ReferenceEntry("Количество пластин", "Геометрия", "Число посадочных мест/установленных сменных пластин на корпусе. Уточняйте фактическую комплектацию конкретной головки."),
    ReferenceEntry("Марка материала заготовки", "Материал детали", "Стандартное обозначение материала заготовки. Для точной идентификации важны стандарт, состояние поставки и термообработка, если они применимы."),
    ReferenceEntry("Профиль станка", "Учёт оборудования", "Локальная карточка станка для хранения названия, модели и заметок. Запись профиля сама по себе не подтверждает техническое состояние или допустимые режимы.")
)

@Composable
fun ReferenceScreen(padding: PaddingValues) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(search) {
        entries.filter { (it.title + " " + it.category + " " + it.description).contains(search, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text("Справочник обозначений", fontWeight = FontWeight.Bold)
                Text("Краткие пояснения для заполнения каталогов", color = Color(0xFF9AA7B1))
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Поиск по справочнику") },
                singleLine = true
            )
        }
        items(filtered, key = { it.title }) { entry ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2228)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(entry.title, fontWeight = FontWeight.SemiBold)
                    Text(entry.category.uppercase(), color = Color(0xFFFF9B42))
                    Text(entry.description, color = Color(0xFFCBD2D7))
                }
            }
        }
        if (filtered.isEmpty()) {
            item { Text("Ничего не найдено.", color = Color(0xFF9AA7B1)) }
        }
        item {
            Text(
                "Справочник носит информационный характер. Он не содержит готовых режимов обработки и не заменяет документацию производителя инструмента и оборудования.",
                color = Color(0xFF9AA7B1)
            )
        }
    }
}
