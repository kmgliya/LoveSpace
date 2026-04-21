package com.example.love.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LibraryAdd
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

private val JarScreenBg = Color(0xFFF7F2FA)
private val JarMainPurple = Color(0xFF9D65FF)
private val JarLightPurple = Color(0xFFE8DDFF)
private val JarGradient = Brush.linearGradient(listOf(Color(0xFFE0C3FC), Color(0xFF8EC5FC)))

@Composable
fun JarWidgetSettingsScreen(
    onBack: () -> Unit,
    onOpenJar: () -> Unit // <--- ДОБАВИЛИ ОБРАБОТЧИК КЛИКА
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarScreenBg)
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
                text = "Банк нежности",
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
                    Icon(Icons.Outlined.LibraryAdd, null, tint = JarMainPurple, modifier = Modifier.size(18.dp))
                    Text(" ВИДЖЕТ БАНКА НЕЖНОСТИ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = JarMainPurple)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Банка для ваших тёплых записок", fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("На виджете будет только аккуратная банка с сердцем и одна строка. Нажмите на виджет ниже, чтобы открыть саму банку.", fontSize = 13.sp, color = Color.Gray, lineHeight = 18.sp)
                Spacer(modifier = Modifier.height(24.dp))

                // --- ПРЕВЬЮ ВИДЖЕТА «БАНКА» (ТЕПЕРЬ КЛИКАБЕЛЬНОЕ) ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(JarGradient)
                        .clickable(
                            interactionSource = MutableInteractionSource(),
                            indication = null
                        ) { onOpenJar() }, // <--- КЛИК ПО ВИДЖЕТУ ОТКРЫВАЕТ ЭКРАН ЗАПИСОК
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(60.dp)) {
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.5f),
                                    style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(15.dp.toPx())
                                )
                            }
                            Icon(Icons.Outlined.FavoriteBorder, null, modifier = Modifier.size(32.dp), tint = Color.White)
                        }

                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Открыть записки", color = Color(0xFF2D1F2D).copy(alpha = 0.7f), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { /* TODO: сохранить виджет */ },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JarMainPurple),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Check, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Сохранить виджет", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        // Карточка инструкции... (Оставил без изменений, чтобы не раздувать код)
    }
}