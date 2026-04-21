package com.example.love.ui.date

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.data.model.DateInvite
import com.example.love.data.model.DateInviteStatus
import com.example.love.data.repository.AuthRepository
import com.example.love.data.repository.CoupleRepository
import com.example.love.data.repository.DateInviteRepository
import kotlinx.coroutines.launch

// ─── Цветовая палитра (тёмная, как главная) ───────────────────────────────────
private val DarkBg         = Color(0xFF1A0E1A)
private val DarkSurface    = Color(0xFF2A1A2E)
private val DarkCard       = Color(0xFF231428)
private val PinkAccent     = Color(0xFFFF4D8B)
private val PurpleAccent   = Color(0xFFCC75FF)
private val GoldAccent     = Color(0xFFFFD166)
private val TextPrimary    = Color(0xFFF5EEF8)
private val TextSecondary  = Color(0xFF9E7FB0)
private val DividerColor   = Color(0xFF3D2545)

private val HeaderGradient = Brush.linearGradient(
    listOf(Color(0xFF3D1060), Color(0xFF1A0E1A))
)
private val PinkCardGradient = Brush.linearGradient(
    listOf(Color(0xFF5C1040), Color(0xFF2A1A2E))
)
private val PurpleCardGradient = Brush.linearGradient(
    listOf(Color(0xFF3D1060), Color(0xFF231428))
)

// ─── Главный экран ─────────────────────────────────────────────────────────────
@Composable
fun DateCalendarScreen(
    onBack: () -> Unit,
    onPlanNewDate: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val authRepo   = remember { AuthRepository() }
    val coupleRepo = remember { CoupleRepository() }
    val dateRepo   = remember { DateInviteRepository() }
    val scope      = rememberCoroutineScope()

    var allInvites  by remember { mutableStateOf<List<DateInvite>>(emptyList()) }
    var myUserId    by remember { mutableStateOf<String?>(null) }
    var isLoading   by remember { mutableStateOf(true) }

    // Загрузка ВСЕХ свиданий пары
    fun reload() {
        scope.launch {
            isLoading = true
            val user   = authRepo.currentUser ?: run { isLoading = false; return@launch }
            myUserId   = user.uid
            val couple = coupleRepo.getCoupleByUserId(user.uid).getOrNull()
                ?: run { isLoading = false; return@launch }
            allInvites = dateRepo.getAllInvitesForCouple(couple.id).getOrElse { emptyList() }
            isLoading  = false
        }
    }

    LaunchedEffect(Unit) { reload() }

    // Разделяем на предстоящие и прошедшие
    val upcoming = allInvites.filter { it.status != DateInviteStatus.DECLINED }
    val past     = allInvites.filter { it.status == DateInviteStatus.DECLINED }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        // ── Шапка ──────────────────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HeaderGradient)
                    .padding(top = 52.dp, start = 20.dp, end = 20.dp, bottom = 28.dp)
            ) {
                // Назад
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.ChevronLeft, null, tint = TextPrimary)
                }
                // История
                IconButton(
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Outlined.AccessTime, null, tint = TextPrimary)
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(top = 52.dp)
                ) {
                    Text(
                        "Календарь свиданий",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Время только для вас двоих 💜",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        // ── Кнопка «Спланировать новое» ────────────────────────────────────────
        item {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onPlanNewDate,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PinkAccent),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Outlined.FavoriteBorder, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Спланировать и отправить",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(16.dp))
            }
        }

        // ── Состояние загрузки ────────────────────────────────────────────────
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PurpleAccent)
                }
            }
            return@LazyColumn
        }

        // ── Пусто ──────────────────────────────────────────────────────────────
        if (allInvites.isEmpty()) {
            item {
                EmptyState(onPlanNewDate)
            }
            return@LazyColumn
        }

        // ── Предстоящие свидания ───────────────────────────────────────────────
        if (upcoming.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Предстоящие ✨",
                    count = upcoming.size
                )
            }
            items(upcoming, key = { it.id }) { invite ->
                DateInviteCard(
                    invite = invite,
                    isIncoming = myUserId != null && invite.createdByUserId != myUserId,
                    onAccept = {
                        scope.launch {
                            dateRepo.setStatus(invite.id, DateInviteStatus.ACCEPTED)
                            reload()
                        }
                    },
                    onDecline = {
                        scope.launch {
                            dateRepo.setStatus(invite.id, DateInviteStatus.DECLINED)
                            reload()
                        }
                    }
                )
            }
        }

        // ── Отклонённые / прошедшие ────────────────────────────────────────────
        if (past.isNotEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader(
                    title = "Прошедшие",
                    count = past.size
                )
            }
            items(past, key = { it.id }) { invite ->
                DateInviteCard(
                    invite = invite,
                    isIncoming = myUserId != null && invite.createdByUserId != myUserId,
                    onAccept = {},
                    onDecline = {},
                    dimmed = true
                )
            }
        }

        // ── Идеи для свиданий ──────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(24.dp))
            Text(
                "Нет идей? 💡",
                modifier = Modifier.padding(start = 20.dp, bottom = 12.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        item {
            val ideas = listOf(
                "Приготовить вместе новое блюдо" to Icons.Default.Restaurant,
                "Сходить в место первой встречи" to Icons.Default.Place,
                "Вечер старых пластинок" to Icons.Default.MusicNote,
                "Ночная прогулка под звёздами" to Icons.Default.NightsStay
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ideas) { (text, icon) ->
                    IdeaCard(text, icon)
                }
            }
        }
    }
}

// ─── Заголовок секции ──────────────────────────────────────────────────────────
@Composable
private fun SectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(Modifier.width(8.dp))
        Surface(
            color = PurpleAccent.copy(alpha = 0.2f),
            shape = CircleShape
        ) {
            Text(
                "$count",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                fontSize = 12.sp,
                color = PurpleAccent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ─── Карточка свидания ─────────────────────────────────────────────────────────
@Composable
private fun DateInviteCard(
    invite: DateInvite,
    isIncoming: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    dimmed: Boolean = false
) {
    val cardGradient = if (invite.status == DateInviteStatus.ACCEPTED)
        PurpleCardGradient else PinkCardGradient

    val alpha = if (dimmed) 0.5f else 1f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardGradient)
                .padding(18.dp)
        ) {
            Column {
                // Верхняя строка: заголовок + статус
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            invite.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary.copy(alpha = alpha),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CalendarMonth,
                                null,
                                modifier = Modifier.size(13.dp),
                                tint = TextSecondary.copy(alpha = alpha)
                            )
                            Text(
                                " ${invite.dateText}  •  ${invite.timeText}",
                                fontSize = 13.sp,
                                color = TextSecondary.copy(alpha = alpha)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(invite.status)
                }

                Spacer(Modifier.height(10.dp))

                // Настроение
                Surface(
                    color = Color.White.copy(alpha = 0.07f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        "💭 ${invite.moodText}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 13.sp,
                        color = TextSecondary.copy(alpha = alpha)
                    )
                }

                // Кнопки принять/отклонить — только для входящих в статусе PENDING
                if (!dimmed && invite.status == DateInviteStatus.PENDING && isIncoming) {
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onDecline,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                            border = androidx.compose.foundation.BorderStroke(1.dp, DividerColor),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Отклонить", fontSize = 14.sp)
                        }
                        Button(
                            onClick = onAccept,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PinkAccent),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Favorite, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Принять", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ─── Бейдж статуса ─────────────────────────────────────────────────────────────
@Composable
private fun StatusBadge(status: DateInviteStatus) {
    val (label, bgColor, textColor) = when (status) {
        DateInviteStatus.PENDING  -> Triple("Ожидает",   GoldAccent.copy(alpha = 0.15f),   GoldAccent)
        DateInviteStatus.ACCEPTED -> Triple("Принято",   PurpleAccent.copy(alpha = 0.15f), PurpleAccent)
        DateInviteStatus.DECLINED -> Triple("Отклонено", Color.White.copy(alpha = 0.07f),  TextSecondary)
    }
    Surface(color = bgColor, shape = RoundedCornerShape(8.dp)) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

// ─── Пустой экран ──────────────────────────────────────────────────────────────
@Composable
private fun EmptyState(onPlanNewDate: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("💜", fontSize = 48.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            "Пока нет свиданий",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Спланируйте первое свидание — оно останется в памяти навсегда",
            fontSize = 14.sp,
            color = TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// ─── Карточка идеи ─────────────────────────────────────────────────────────────
@Composable
private fun IdeaCard(text: String, icon: ImageVector) {
    Card(
        modifier = Modifier
            .width(150.dp)
            .height(165.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Surface(
                color = PurpleAccent.copy(alpha = 0.15f),
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    icon, null,
                    modifier = Modifier.padding(10.dp),
                    tint = PurpleAccent
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 18.sp,
                color = TextPrimary
            )
        }
    }
}