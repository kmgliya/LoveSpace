package com.example.love.ui.date

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Mood
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.data.model.DateInvite
import com.example.love.data.model.DateInviteStatus

private val ScreenBg = Color(0xFFF7F2FA)
private val PurpleMain = Color(0xFFB060FF)
private val SoftPurple = Color(0xFFEFE6FF)
private val CardStroke = Color(0xFFE8DEEE)

@Composable
fun InvitationSentScreen(
    invite: DateInvite,
    onBack: () -> Unit,
    onOk: () -> Unit,
    onBackToCalendar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFF1E6FF), ScreenBg)
                )
            )
            .padding(20.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(40.dp)
                .background(Color.White, CircleShape)
        ) {
            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Color(0xFF4A3A4A))
        }

        Spacer(modifier = Modifier.height(28.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier.size(96.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.6f),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFD7C7FF))
            ) {
                BoxCenter {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = PurpleMain, modifier = Modifier.size(34.dp))
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Приглашение отправлено!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2D1F2D)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Мы уведомили вашего партнера. Как\nтолько он ответит, мы сразу сообщим\nвам.",
                color = Color(0xFF6A5B6A),
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardStroke)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = SoftPurple
                        ) {
                            BoxCenter {
                                Icon(Icons.Default.Favorite, null, tint = PurpleMain, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.size(10.dp))
                        Text("Детали свидания", fontWeight = FontWeight.Bold, color = Color(0xFF2D1F2D))
                    }

                    StatusPill(invite.status)
                }

                Spacer(modifier = Modifier.height(14.dp))
                DetailRow(icon = Icons.Default.Favorite, label = "Событие", value = invite.title)
                Spacer(modifier = Modifier.height(12.dp))
                DetailRow(icon = Icons.Outlined.CalendarMonth, label = "Дата и время", value = "${invite.dateText}, ${invite.timeText}")
                Spacer(modifier = Modifier.height(12.dp))
                DetailRow(icon = Icons.Outlined.Mood, label = "Настроение", value = invite.moodText, asChip = true)
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = onOk,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9D66FF)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Отлично", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = onBackToCalendar, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Вернуться к календарю", color = Color(0xFF6A5B6A))
        }
    }
}

@Composable
private fun StatusPill(status: DateInviteStatus) {
    val text = when (status) {
        DateInviteStatus.PENDING -> "Ожидает"
        DateInviteStatus.ACCEPTED -> "Принято"
        DateInviteStatus.DECLINED -> "Отклонено"
    }
    Surface(
        color = Color(0xFFF3ECFF),
        shape = RoundedCornerShape(999.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE7DAFF))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.AccessTime, null, tint = PurpleMain, modifier = Modifier.size(14.dp))
            Text(" $text", color = Color(0xFF2D1F2D), fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    asChip: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = SoftPurple,
            border = androidx.compose.foundation.BorderStroke(1.dp, CardStroke)
        ) {
            BoxCenter {
                Icon(icon, null, tint = PurpleMain, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.size(12.dp))
        Column {
            Text(label, color = Color(0xFF8A7A8A), fontSize = 12.sp)
            if (asChip) {
                Surface(
                    color = Color(0xFF9D66FF),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        value,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            } else {
                Text(value, color = Color(0xFF2D1F2D), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun BoxCenter(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) { content() }
}

