package com.example.love.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.love.ui.theme.CometsBackground
import com.example.love.ui.theme.GradientPinkAccent
import com.example.love.ui.theme.MeteorsBackground
import com.example.love.ui.theme.NavBarBackground
import com.example.love.ui.theme.PlanetsAndMoonBackground

@Composable
fun MainWithFooter(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    content: @Composable (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // ОБНОВЛЕННЫЙ СПИСОК: Иконки и Тексты как на скриншоте
    val items = listOf(
        TabItem("Главная", Icons.Outlined.Home, Icons.Filled.Home),
        TabItem("Чат", Icons.Outlined.ChatBubbleOutline, Icons.Outlined.ChatBubbleOutline),
        TabItem("Программа", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Filled.MenuBook),
        TabItem("Профиль", Icons.Outlined.PersonOutline, Icons.Filled.Person)
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent, // Прозрачный, чтобы видеть фон
        bottomBar = {
            NavigationBar(
                containerColor = NavBarBackground.copy(alpha = 0.95f),
                contentColor = Color.White,
                tonalElevation = 0.dp
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = selectedTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onTabSelected(index) },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = if (isSelected) Color(0xFFFF7597) else Color.White.copy(alpha = 0.5f)
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color(0xFFFF7597) else Color.White.copy(alpha = 0.5f)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent // Убираем стандартный круг выделения для чистого вида
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            TabBackground(
                selectedTab = selectedTab,
                modifier = Modifier.fillMaxSize(),
                content = content
            )
        }
    }
}

@Composable
private fun TabBackground(
    selectedTab: Int,
    modifier: Modifier,
    content: @Composable (Int) -> Unit
) {
    // Фоновые эффекты для разных вкладок
    when (selectedTab) {
        0 -> MeteorsBackground(modifier = modifier) { content(0) }                 // Главная
        1 -> CometsBackground(modifier = modifier) { content(1) }                  // Чат
        2 -> Box(modifier = modifier) { content(2) }                               // Программа — только фон из ProgramScreen
        3 -> PlanetsAndMoonBackground(modifier = modifier) { content(3) }          // Профиль
        else -> Box(modifier = modifier) { content(selectedTab) }
    }
}

private data class TabItem(
    val label: String,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)