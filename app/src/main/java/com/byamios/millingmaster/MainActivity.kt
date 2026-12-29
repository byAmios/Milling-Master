package com.byamios.millingmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Ink = Color(0xFF101418)
private val Panel = Color(0xFF1B2228)
private val Accent = Color(0xFFFF9B42)
private val Muted = Color(0xFF9AA7B1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MillingMasterApp() }
    }
}

private enum class Section(val title: String) {
    Home("Главная"), Machines("Станки"), Tools("Инструмент"),
    Materials("Материалы"), Reference("Справочник"), History("История")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MillingMasterApp() {
    var selected by remember { mutableIntStateOf(0) }
    val section = Section.entries[selected]

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Accent,
            secondary = Color(0xFF74C0A8),
            background = Ink,
            surface = Panel,
            onBackground = Color(0xFFF2F4F5),
            onSurface = Color(0xFFF2F4F5)
        )
    ) {
        Scaffold(
            containerColor = Ink,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("MILLING MASTER", fontWeight = FontWeight.Black)
                            Text(section.title.uppercase(), style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Ink)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val items = listOf(
                        Triple("Главная", Icons.Default.Home, 0),
                        Triple("Станки", Icons.Default.Factory, 1),
                        Triple("Инструмент", Icons.Default.Build, 2),
                        Triple("Материалы", Icons.Default.Layers, 3),
                        Triple("Ещё", Icons.Default.MenuBook, 4)
                    )
                    items.forEach { (label, icon, index) ->
                        NavigationBarItem(
                            selected = selected == index || (index == 4 && selected >= 4),
                            onClick = { selected = index },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                0 -> HomeScreen(padding) { selected = it }
                1 -> SimpleListScreen(padding, "Ваши станки", listOf("FSS 400R", "6Т13-29"), "Паспортные ограничения здесь не задаются.")
                2 -> SimpleListScreen(padding, "Каталог инструмента", listOf("Концевые фрезы · Р6М5", "Дисковые фрезы · Р6М5", "Торцевая головка · Ø200 · 12 пластин", "Торцевая головка · Ø100 · 8 пластин"), "Характеристики можно будет редактировать и дополнять.")
                3 -> SimpleListScreen(padding, "Материалы", listOf("Сталь", "Чугун", "Медь", "Бронза", "Алюминий"), "Марки и свойства будут добавляться в карточках материалов.")
                else -> SimpleListScreen(padding, "Разделы", listOf("Справочник режимов и источников", "История операций", "Резервное копирование", "Настройки"), "Справочные данные не являются готовым разрешением на запуск обработки.")
            }
        }
    }
}

@Composable
private fun HomeScreen(padding: PaddingValues, navigate: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Рабочее пространство", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Справочник и учёт фрезерных операций", color = Muted)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text("ВАШИ СТАНКИ", color = Accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    MachineRow("FSS 400R", "Профиль станка")
                    MachineRow("6Т13-29", "Профиль станка")
                }
            }
        }
        item {
            Text("Быстрый доступ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionCard("Инструмент", "Добавить фрезу или головку", Icons.Default.Build) { navigate(2) }
                ActionCard("Материалы", "Сталь, чугун и цветные металлы", Icons.Default.Layers) { navigate(3) }
                ActionCard("Справочник", "Проверенные данные и источники", Icons.Default.MenuBook) { navigate(4) }
                ActionCard("История", "Сохранённые операции и заметки", Icons.Default.History) { navigate(4) }
            }
        }
        item {
            Text("Все данные будут храниться на телефоне. Подключение к интернету не требуется.", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun MachineRow(name: String, subtitle: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Factory, contentDescription = null, tint = Accent, modifier = Modifier.size(24.dp))
        Column(Modifier.padding(start = 12.dp)) {
            Text(name, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ActionCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Accent.copy(alpha = 0.14f), shape = RoundedCornerShape(13.dp)) {
                Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.padding(11.dp).size(23.dp))
            }
            Column(Modifier.padding(start = 13.dp).weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            Text("›", color = Accent, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun SimpleListScreen(padding: PaddingValues, title: String, items: List<String>, note: String) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        items(items.size) { index ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(items[index], modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Text("›", color = Accent, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
        item { Text(note, color = Muted, style = MaterialTheme.typography.bodySmall) }
    }
}
