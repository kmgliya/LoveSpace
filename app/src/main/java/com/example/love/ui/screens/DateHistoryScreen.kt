package com.example.love.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─── Модель ───────────────────────────────────────────────────────────────────
data class DateMemory(
    val id: Int,
    val title: String,
    val description: String,
    val date: String,
    val rating: Int,
    val tags: List<Pair<String, String>>,
    val images: List<Int> = emptyList()
)

// ─── Палитра ──────────────────────────────────────────────────────────────────
private val DarkBg        = Color(0xFF1A0E1A)
private val DarkSurface   = Color(0xFF2A1A2E)
private val DarkCard      = Color(0xFF231428)
private val PinkAccent    = Color(0xFFFF4D8B)
private val PurpleAccent  = Color(0xFFCC75FF)
private val GoldAccent    = Color(0xFFFFD166)
private val TextPrimary   = Color(0xFFF5EEF8)
private val TextSecondary = Color(0xFF9E7FB0)
private val DividerColor  = Color(0xFF3D2545)

private val HeaderGradient = Brush.linearGradient(
    listOf(Color(0xFF3D1060), Color(0xFF1A0E1A))
)

// ─── Главный экран ────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateHistoryScreen(onBack: () -> Unit) {
    var memories by remember { mutableStateOf(listOf<DateMemory>()) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = DarkBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PinkAccent,
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить воспоминание")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {

            // ── Шапка ──────────────────────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HeaderGradient)
                        .padding(top = 52.dp, start = 20.dp, end = 20.dp, bottom = 28.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.ChevronLeft, null, tint = TextPrimary)
                    }

                    IconButton(
                        onClick = { /* TODO фильтр */ },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Tune, null,
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(top = 52.dp)
                    ) {
                        Text(
                            "История свиданий",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Ваши общие воспоминания 💜",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // ── Статистика ─────────────────────────────────────────────────────
            item {
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        value = "${memories.size}",
                        label = "Свидания",
                        icon = Icons.Outlined.CalendarMonth,
                        accentColor = PurpleAccent
                    )
                    StatCard(
                        modifier = Modifier.weight(1.2f),
                        value = "Уютное",
                        label = "Частый вайб",
                        icon = Icons.Outlined.LocalFireDepartment,
                        accentColor = PinkAccent
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        value = "12",
                        label = "Новых мест",
                        icon = Icons.Outlined.Place,
                        accentColor = GoldAccent
                    )
                }
            }

            // ── Заголовок секции ───────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.padding(
                        start = 20.dp, end = 20.dp, top = 28.dp, bottom = 12.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Наши воспоминания",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    if (memories.isNotEmpty()) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = PurpleAccent.copy(alpha = 0.2f),
                            shape = CircleShape
                        ) {
                            Text(
                                "${memories.size}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                fontSize = 12.sp,
                                color = PurpleAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ── Пустой экран ───────────────────────────────────────────────────
            if (memories.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📸", fontSize = 48.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Пока нет воспоминаний",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Нажмите на + чтобы сохранить\nваш первый совместный момент",
                            fontSize = 14.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // ── Карточки ───────────────────────────────────────────────────────
            items(memories, key = { it.id }) { memory ->
                MemoryCard(memory)
            }
        }
    }

    if (showAddDialog) {
        AddMemoryDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, desc, date, rating, tag ->
                val newMemory = DateMemory(
                    id = memories.size + 1,
                    title = title,
                    description = desc,
                    date = date,
                    rating = rating,
                    tags = if (tag.isNotBlank()) listOf(tag to "✨") else emptyList()
                )
                memories = listOf(newMemory) + memories
                showAddDialog = false
            }
        )
    }
}

// ─── Карточка статистики ──────────────────────────────────────────────────────
@Composable
private fun StatCard(
    modifier: Modifier,
    value: String,
    label: String,
    icon: ImageVector,
    accentColor: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                color = accentColor.copy(alpha = 0.15f),
                shape = CircleShape
            ) {
                Icon(
                    icon, null,
                    modifier = Modifier.padding(7.dp),
                    tint = accentColor
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            Text(label, fontSize = 11.sp, color = TextSecondary, textAlign = TextAlign.Center)
        }
    }
}

// ─── Карточка воспоминания ────────────────────────────────────────────────────
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemoryCard(memory: DateMemory) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {

            // Дата + рейтинг
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = PurpleAccent.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth, null,
                            modifier = Modifier.size(12.dp),
                            tint = PurpleAccent
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            memory.date,
                            fontSize = 12.sp,
                            color = PurpleAccent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(5) { index ->
                        Icon(
                            imageVector = if (index < memory.rating) Icons.Default.Favorite
                            else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = if (index < memory.rating) PinkAccent
                            else TextSecondary.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                memory.title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )

            if (memory.description.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    memory.description,
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 20.sp
                )
            }

            if (memory.tags.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    memory.tags.forEach { (text, emoji) ->
                        Surface(
                            color = PinkAccent.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "$emoji $text",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                color = PinkAccent,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Диалог добавления ────────────────────────────────────────────────────────
@Composable
fun AddMemoryDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, date: String, rating: Int, tag: String) -> Unit
) {
    var title       by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date        by remember { mutableStateOf("") }
    var tag         by remember { mutableStateOf("") }
    var rating      by remember { mutableIntStateOf(5) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PurpleAccent,
        unfocusedBorderColor = DividerColor,
        focusedLabelColor = PurpleAccent,
        unfocusedLabelColor = TextSecondary,
        cursorColor = PurpleAccent,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                "Новое воспоминание 💜",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Название") },
                    placeholder = { Text("Например: Кино", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = date, onValueChange = { date = it },
                    label = { Text("Дата") },
                    placeholder = { Text("Например: 14 Февраля", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = description, onValueChange = { description = it },
                    label = { Text("Впечатления") },
                    placeholder = { Text("Как всё прошло?", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = tag, onValueChange = { tag = it },
                    label = { Text("Тег") },
                    placeholder = { Text("Уютное, Активное...", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    "Оценка:",
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 1..5) {
                        Icon(
                            imageVector = if (i <= rating) Icons.Default.Favorite
                            else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable(
                                    interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource(),
                                    indication = null
                                ) { rating = i },
                            tint = if (i <= rating) PinkAccent
                            else TextSecondary.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onSave(title, description, date, rating, tag) },
                colors = ButtonDefaults.buttonColors(containerColor = PinkAccent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Сохранить", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = TextSecondary)
            }
        }
    )
}