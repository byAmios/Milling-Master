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
    ReferenceEntry("Vc — скорость резания", "Формула", "Vc = π × D × n / 1000, м/мин. Используется фактический рабочий диаметр Dcap и фактические обороты шпинделя n."),
    ReferenceEntry("n — частота вращения", "Формула", "n = 1000 × Vc / (π × Dcap), об/мин. После выбора ступени станка скорость Vc пересчитывается по фактическим оборотам."),
    ReferenceEntry("Vf — минутная подача", "Формула", "Vf = fz × Zc × n, мм/мин. Для станка со ступенчатой подачей сначала выбирается допустимая ступень, затем рассчитывается фактическая fz."),
    ReferenceEntry("fz — подача на зуб", "Формула", "fz = Vf / (Zc × n), мм/зуб. Отличается от подачи на оборот и минутной подачи."),
    ReferenceEntry("Dcap — рабочий диаметр", "Геометрия", "Диаметр, по которому рассчитывается скорость резания. У обычной концевой фрезы обычно равен номинальному D; для круглых пластин и некоторых торцевых головок может отличаться."),
    ReferenceEntry("ap — осевая глубина", "Геометрия", "Глубина резания за проход. Для концевой фрезы измеряется вдоль оси инструмента."),
    ReferenceEntry("ae — радиальная ширина", "Геометрия", "Ширина контакта фрезы с заготовкой. Не путай её с глубиной ap или полной шириной паза."),
    ReferenceEntry("L/D — вылет", "Жёсткость", "Отношение вылета инструмента от держателя к рабочему диаметру. В справочнике влияет на допустимую подачу и предельное ap×ae."),
    ReferenceEntry("Zc — эффективное число зубьев", "Геометрия", "Число зубьев, учитываемых в расчёте подачи. Для сменных пластин Zc не всегда равно физическому количеству пластин на корпусе."),
    ReferenceEntry("HB и HRC", "Материал заготовки", "Обозначения твёрдости. Одной записи «сталь» недостаточно для точного выбора скорости и подачи; справочные таблицы могут быть ограничены определённым диапазоном твёрдости."),
    ReferenceEntry("Попутное и встречное фрезерование", "Технология", "При попутном фрезеровании направление подачи совпадает с направлением движения зуба в зоне резания; при встречном — противоположно. Выбор зависит от люфтов, жёсткости, корки и закрепления."),
    ReferenceEntry("HSS / HSS-E", "Материал фрезы", "Быстрорежущие стали. HSS-E содержит легирующие добавки, в том числе кобальт; конкретную марку нельзя автоматически считать равной Р6М5."),
    ReferenceEntry("ТК и ВК", "Материал фрезы", "Группы твёрдых сплавов с разными областями применения. ТК и ВК не взаимозаменяемы; выбирай по точной марке и рекомендации изготовителя."),
    ReferenceEntry("Минералокерамика и СТМ", "Материал фрезы", "Керамика, композиты, CBN/эльбор и PCD/алмаз требуют отдельных режимов и подходящей операции. Нельзя переносить на них профиль обычного твёрдого сплава."),
    ReferenceEntry("Черновая и чистовая обработка", "Операция", "Таблицы подачи 6.24–6.26 относятся к черновому фрезерованию. Для чистовой обработки важны припуск, допуск, шероховатость и отдельные рекомендации.")
)

private val tableCoverage = listOf(
    ReferenceEntry("Таблица 6.23 — предел ap×ae", "Подключена", "Предел произведения ap×ae для конструкционных сталей и чугунов (раздельно HSS/твёрдый сплав), а также алюминиевых сплавов при HSS-фрезах. Учитываются снижение на 25% для встречного фрезерования или длинного инструмента и деление на 2 для пазов. При неизвестном L/D приложение применяет снижение на 25% консервативно."),
    ReferenceEntry("Таблица 6.24 — подача по чугуну", "Подключена", "Две отдельные матрицы HSS и твёрдого сплава сверены; числовые значения в издании 2001 года совпадают. Минимальная fz: 0,02 мм/зуб для HSS и 0,03 мм/зуб для твёрдого сплава."),
    ReferenceEntry("Таблица 6.25 — подача по стали HB 179…229", "Пока не подключена", "Отдельные блоки HSS и твёрдого сплава. Строковая разметка таблицы в доступных цифровых копиях распознана неоднозначно; значения не перенесены до визуальной проверки оригинального скана. Для использования также нужна подтверждённая твёрдость."),
    ReferenceEntry("Таблица 6.26 — HSS-концевые фрезы по алюминию", "Подключена", "fz выбирается по диаметру и произведению ap×ae. Затем применяются поправки по L/D, крупным/мелким зубьям и пазу; после поправок минимальная fz — 0,02 мм/зуб. Vc пока оценочная и требует явного разрешения на использование оценочного режима."),
    ReferenceEntry("Таблица 6.27 — вертикальное врезание", "Пока не подключена", "Подача при врезании отличается от рабочей подачи. Таблица зависит от схемы врезания, материала и диаметра."),
    ReferenceEntry("Карта 86 нормативов 1990 года — медь и алюминий", "Пока не подключена", "Для HSS-концевых фрез по плоскостям, уступам и контурам содержит скорость и мощность по D, Z, ширине B, глубине t и fz; поправки зависят от марки сплава, марки HSS, стойкости, ширины, корки и СОЖ. В частности, коэффициент по охлаждению: 1,00 с охлаждением и 0,80 без охлаждения. Пока сама карта не подключена, это значение не применяется к оценочному профилю."),
    ReferenceEntry("Карта 87 нормативов 1990 года — пазы", "Пока не подключена", "Отдельные значения скорости и мощности для пазового фрезерования концевыми HSS/твердосплавными фрезами по стали, чугуну, меди и алюминию."),
    ReferenceEntry("Таблица 6.28 — Vc для HSS по конструкционной стали", "Частично подключена", "Базовая скорость выбирается по t/D и fz; применяются поправки по группе стали, измеренной HB, корке, диаметру и периоду стойкости. fz вводится вручную по таблице 6.25 или паспорту. Мощность по второй строке таблицы пока не рассчитывается."),
    ReferenceEntry("Таблицы 6.29…6.32 — другие материалы и твёрдосплавные концевые фрезы", "Пока не подключены", "Отдельные матрицы скорости и мощности для серого чугуна, алюминиевых сплавов и твердосплавных концевых фрез. Нельзя использовать таблицу 6.28 вместо них."),
    ReferenceEntry("Таблицы 6.33…6.45 — дисковые фрезы", "Пока не подключены", "Для дисковых фрез применяются собственные таблицы подачи, скорости и мощности. Режимы концевых фрез здесь не используются."),
    ReferenceEntry("Проверка мощности и момента станка", "Пока не реализована", "Таблица 6.28 содержит мощность резания, но её вторая строка и поправки пока не подключены. В профилях FU 400 R и 6Т13-29 нет подтверждённых кривых мощности/момента шпинделя; нужна проверка по паспорту станка.")
)

@Composable
fun ReferenceScreen(padding: PaddingValues) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(search) {
        entries.filter { (it.title + " " + it.category + " " + it.description).contains(search, ignoreCase = true) }
    }
    val filteredTables = remember(search) {
        tableCoverage.filter { (it.title + " " + it.category + " " + it.description).contains(search, ignoreCase = true) }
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
        if (filtered.isEmpty() && filteredTables.isEmpty()) {
            item { Text("Ничего не найдено.", color = Color(0xFF9AA7B1)) }
        }
        item {
            Text("Состояние справочных таблиц", fontWeight = FontWeight.Bold)
            Text("Показывает, какие данные реально участвуют в расчёте, а какие пока не подключены.", color = Color(0xFF9AA7B1))
        }
        items(filteredTables, key = { "table-" + it.title }) { entry ->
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
        item {
            Text(
                "Основные источники: В. Л. Косовский, «Справочник фрезеровщика», 4-е изд., 2001; В. Л. Косовский, «Справочник молодого фрезеровщика», 1992; С. Ш. Френкель, «Справочник молодого фрезеровщика», 1978; «Общемашиностроительные нормативы времени и режимов резания», часть II, 1990 (норматив утверждён в 1988 году).",
                color = Color(0xFF9AA7B1)
            )
        }
        item {
            Text(
                "Справочник носит информационный характер. Табличный режим применим только при соблюдении условий соответствующей таблицы; оценки Vc/fz не заменяют паспорт инструмента, проверку мощности станка и технологическую проверку закрепления.",
                color = Color(0xFF9AA7B1)
            )
        }
    }
}
