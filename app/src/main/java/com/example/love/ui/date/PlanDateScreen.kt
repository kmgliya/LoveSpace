package com.example.love.ui.date

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.FlowRow

private val CalendarBg = Color(0xFFF7F2FA)
private val PurpleMain = Color(0xFFB060FF)
private val LightPurple = Color(0xFFF1E6FF)

@Composable
fun PlanDateScreen(
    onBack: () -> Unit,
    onSendInvite: (title: String, dateText: String, timeText: String, moodText: String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("Свидание-сюрприз") }
    var dateText by rememberSaveable { mutableStateOf("24 ноября") }
    var timeText by rememberSaveable { mutableStateOf("19:00") }
    val moods = remember {
        listOf("Уютное 🍷", "Активное 🏃‍♀️", "Новый опыт ✨", "На природе 🌲")
    }
    var moodText by rememberSaveable { mutableStateOf(moods.first()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalendarBg)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .height(40.dp)
                    .background(Color.White, CircleShape)
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Color(0xFF4A3A4A))
            }
            Text(
                text = "Планирование",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF4A3A4A)
            )
            Spacer(modifier = Modifier.height(1.dp))
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FavoriteBorder, null, tint = PurpleMain)
                    Text(" Что будем делать?", fontSize = 14.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Например: Поход в кино или прогулка...") }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        modifier = Modifier.weight(1f),
                        leadingIcon = { Icon(Icons.Default.CalendarToday, null) },
                        singleLine = true,
                        label = { Text("Дата") }
                    )
                    OutlinedTextField(
                        value = timeText,
                        onValueChange = { timeText = it },
                        modifier = Modifier.weight(1f),
                        leadingIcon = { Icon(Icons.Default.AccessTime, null) },
                        singleLine = true,
                        label = { Text("Время") }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Language, null, tint = Color.Gray)
                    Text(" Настроение свидания", fontSize = 14.sp, color = Color.Gray)
                }

                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moods.forEach { text ->
                        MoodChip(
                            text = text,
                            isSelected = moodText == text,
                            onClick = { moodText = text }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { onSendInvite(title.trim(), dateText.trim(), timeText.trim(), moodText) },
                    enabled = title.isNotBlank() && dateText.isNotBlank() && timeText.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCC75FF)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Отправить приглашение ", fontSize = 16.sp)
                    Icon(Icons.AutoMirrored.Filled.Send, null)
                }
            }
        }
    }
}

@Composable
private fun MoodChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (isSelected) Color(0xFFCC75FF) else LightPurple,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = if (isSelected) Color.White else Color(0xFF4A3A4A),
            fontSize = 14.sp
        )
    }
}

