package com.example.love.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.R

// Цвета для экрана «Дни вместе»
val DaysScreenBg = Color(0xFFF7F2FA)
val DaysMainPurple = Color(0xFF9D65FF)
val DaysLightPurple = Color(0xFFE8DDFF)
val DaysWidgetGradient = Brush.linearGradient(listOf(Color(0xFFE0C3FC), Color(0xFF8EC5FC)))

@Composable
fun WidgetSettingsScreen(onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(DaysScreenBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
        // --- ШАПКА ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(Color.White, CircleShape)
                    .align(Alignment.CenterStart)
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = null)
            }
            Text(
                text = "Дни вместе",
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2D1F2D)
            )
        }

        // --- КАРТОЧКА НАСТРОЙКИ ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.DashboardCustomize,
                        null,
                        tint = DaysMainPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        " НАСТРОЙКА ВИДЖЕТА",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DaysMainPurple
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Выведи вашу историю на главный экран",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 26.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Настрой нейтральный виджет в стиле созвездий: модное сердце с днями внутри, которое подойдёт и тебе, и партнёру.",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // --- ПРЕВЬЮ ВИДЖЕТА ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(DaysWidgetGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "248",
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("дней вместе ", color = Color.White, fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, Color.White, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, Color.White, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // --- СЕЛЕКТОР ЦВЕТОВ ---
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ColorSwatch(color = Color(0xFFA18CD1), isSelected = true)
                    ColorSwatch(color = Color(0xFFC299FF))
                    ColorSwatch(color = Color(0xFFFF9AAB))

                    // Кнопка добавить (пунктир)
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clickable(
                                interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource(),
                                indication = null
                            ) { },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRoundRect(
                                color = Color.LightGray,
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                ),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                            )
                        }
                        Icon(Icons.Default.Add, null, tint = Color.LightGray)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { /* TODO: сохранить настройки для виджета «Дни вместе» */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DaysMainPurple),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Check, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Сохранить дизайн", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- КАРТОЧКА ИНСТРУКЦИИ ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.CloudQueue,
                        null,
                        tint = DaysMainPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        " ИНСТРУКЦИЯ ПО УСТАНОВКЕ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DaysMainPurple
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                InstructionStep(
                    number = "1",
                    text = "Удерживайте палец на пустом месте домашнего экрана, пока иконки не начнут дрожать.",
                    imageRes = R.drawable.ic_launcher_foreground
                )

                InstructionStep(
                    number = "2",
                    text = "Нажмите кнопку «+» в верхнем углу, чтобы открыть галерею виджетов.",
                    imageRes = R.drawable.ic_launcher_foreground
                )

                InstructionStep(
                    number = "3",
                    text = "Найдите виджет «Дни вместе», выберите размер и нажмите «Добавить виджет».",
                    imageRes = R.drawable.ic_launcher_foreground
                )
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ColorSwatch(color: Color, isSelected: Boolean = false) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, DaysMainPurple, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            )
    )
}

@Composable
private fun InstructionStep(number: String, text: String, imageRes: Int) {
    Row(modifier = Modifier.padding(bottom = 24.dp)) {
        // Кружок с номером
        Surface(
            modifier = Modifier.size(24.dp),
            color = DaysLightPurple,
            shape = CircleShape
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    number,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DaysMainPurple
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = text,
                fontSize = 13.sp,
                color = Color(0xFF2D1F2D),
                lineHeight = 18.sp
            )
        }
    }
}

