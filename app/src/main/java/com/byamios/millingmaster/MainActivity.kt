package com.byamios.millingmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.SettingsBackupRestore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.byamios.millingmaster.ui.BackupScreen
import com.byamios.millingmaster.ui.CalculatorScreen
import com.byamios.millingmaster.ui.DatabaseInitializer
import com.byamios.millingmaster.ui.MachineCatalogScreen
import com.byamios.millingmaster.ui.MaterialCatalogScreen
import com.byamios.millingmaster.ui.ReferenceScreen
import com.byamios.millingmaster.ui.ToolCatalogScreen

private val MillingColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFFFB36B),
    onPrimary = Color(0xFF2A1708),
    primaryContainer = Color(0xFF5B371D),
    onPrimaryContainer = Color(0xFFFFDCC0),
    secondary = Color(0xFF9BC5B0),
    onSecondary = Color(0xFF0D2117),
    secondaryContainer = Color(0xFF294B3B),
    onSecondaryContainer = Color(0xFFC5EBD7),
    background = Color(0xFF101416),
    onBackground = Color(0xFFE8ECE9),
    surface = Color(0xFF181F22),
    onSurface = Color(0xFFE8ECE9),
    surfaceVariant = Color(0xFF293236),
    onSurfaceVariant = Color(0xFFB8C2BE),
    outline = Color(0xFF74817C),
    outlineVariant = Color(0xFF3C4742),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = Color(0xFFE0E5E2),
    inverseOnSurface = Color(0xFF2D3431),
    inversePrimary = Color(0xFF80552F)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MillingMasterApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MillingMasterApp() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val saveableStateHolder = rememberSaveableStateHolder()
    val sectionTitle = listOf(
        "Калькулятор",
        "Станки",
        "Инструмент",
        "Материалы",
        "Дополнительно",
        "Справочник",
        "Резервная копия"
    ).getOrElse(selected) { "Калькулятор" }

    MaterialTheme(colorScheme = MillingColorScheme) {
        DatabaseInitializer()
        Scaffold(
            containerColor = MillingColorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                "Milling Master",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                sectionTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    Modifier
                                        .size(6.dp)
                                        .background(MaterialTheme.colorScheme.secondary, CircleShape)
                                )
                                Text(
                                    "ОФЛАЙН",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 0.dp
                ) {
                    val items = listOf(
                        Triple("Расчёт", Icons.Default.Calculate, 0),
                        Triple("Станки", Icons.Default.Factory, 1),
                        Triple("Фрезы", Icons.Default.Build, 2),
                        Triple("Материалы", Icons.Default.Layers, 3),
                        Triple("Ещё", Icons.Default.MenuBook, 4)
                    )
                    items.forEach { (label, icon, index) ->
                        NavigationBarItem(
                            selected = selected == index || (index == 4 && selected >= 4),
                            onClick = { selected = index },
                            icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp)) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { padding ->
            saveableStateHolder.SaveableStateProvider(selected) {
                when (selected) {
                    0 -> CalculatorScreen(padding)
                    1 -> MachineCatalogScreen(padding)
                    2 -> ToolCatalogScreen(padding)
                    3 -> MaterialCatalogScreen(padding)
                    4 -> MoreScreen(padding) { selected = it }
                    5 -> ReferenceScreen(padding)
                    6 -> BackupScreen(padding)
                }
            }
        }
    }
}

@Composable
private fun MoreScreen(padding: PaddingValues, navigate: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Дополнительно", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Справочные материалы и инструменты управления данными.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            ActionCard("Справочник", "Термины и обозначения", Icons.Default.MenuBook) { navigate(5) }
        }
        item {
            ActionCard("Резервная копия", "Экспорт и восстановление базы", Icons.Default.SettingsBackupRestore) { navigate(6) }
        }
    }
}

@Composable
private fun ActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(13.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(11.dp).size(23.dp)
                )
            }
            Column(Modifier.padding(start = 13.dp).weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(
                    subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text("›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineMedium)
        }
    }
}
