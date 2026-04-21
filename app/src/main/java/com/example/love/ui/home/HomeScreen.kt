package com.example.love.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.example.love.data.model.RelationshipStage
import com.example.love.ui.test.displayName
import com.example.love.ui.theme.*
import com.example.love.ui.progress.ConstellationCanvas
import com.example.love.ui.main.ThemedStarfield
import com.example.love.ui.main.NebulaGlow
import com.example.love.ui.theme.LocalAppTheme
import com.example.love.ui.theme.AccentPink
import com.example.love.ui.theme.AccentPurple
import com.example.love.ui.theme.AccentTeal


// ══════════════════════════════════════════════════════════════════════════════
//  ГЛАВНЫЙ ЭКРАН
// ══════════════════════════════════════════════════════════════════════════════
@Composable
fun HomeScreen(
    state: HomeViewModel.HomeUiState,
    onPrimaryAction: () -> Unit,
    onOpenTodayTask: () -> Unit,
    onOpenPartnerCode: () -> Unit,
    onProgress: () -> Unit,
    onOpenWidget: (RomanticWidgetType) -> Unit,
    onOpenDateCalendar: () -> Unit,
    onDailyQuestion: () -> Unit,
    onRetest: () -> Unit,
    onLeaveCouple: () -> Unit,
    onMoodSelected: (Mood) -> Unit,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    isOnline: Boolean = true,
) {
    val theme = LocalAppTheme.current
    val stageColor = state.stage?.let { Color(state.constellationColor) } ?: AccentPink
    var showLeaveConfirm by remember { mutableStateOf(false) }

    val animBg by animateColorAsState(theme.screenBg, tween(600), label = "homeBg")

    Box(modifier = modifier.fillMaxSize().background(animBg)) {

        // ── Фон: звёзды + туманности (адаптированы под тему) ──
        ThemedStarfield()
        NebulaGlow(theme.nebula1Color, Offset(0.1f, 0.0f), 0.40f)
        NebulaGlow(theme.nebula2Color, Offset(0.9f, 0.5f), 0.32f)
        // Акцентное пятно под цвет стадии — живой и меняется
        NebulaGlow(
            color = stageColor.copy(if (theme.isDark) 0.12f else 0.10f),
            offset = Offset(0.5f, 0.25f),
            radius = 0.45f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.Top
        ) {

            // ── ХЕДЕР ──────────────────────────────────────────
            HomeHeader(state = state, stageColor = stageColor, onAddPartnerClick = onOpenPartnerCode)

            Spacer(Modifier.height(24.dp))

            // ── КАРТОЧКА СТАДИИ ────────────────────────────────
            if (state.stage != null) {
                StageConstellationCard(state = state, stageColor = stageColor, onClick = onProgress)
                Spacer(Modifier.height(14.dp))
            }

            // ── ПУЛЬС ПАРЫ ─────────────────────────────────────
            if (state.stage != null) {
                CouplePulseCard(pulseLevel = state.pulseLevel, isPulseLow = state.isPulseLow, stageColor = stageColor)
                Spacer(Modifier.height(14.dp))
            }

            // ── ЗАДАНИЕ ДНЯ ────────────────────────────────────
            if (state.todayTaskTitle != null) {
                TodayTaskCard(title = state.todayTaskTitle, description = state.todayTaskDescription, stageColor = stageColor, onClick = onOpenTodayTask)
                Spacer(Modifier.height(14.dp))
            }

            // ── ОШИБКА ─────────────────────────────────────────
            if (state.errorMessage != null && onRetry != null) {
                ErrorRetryBanner(message = state.errorMessage, onRetry = onRetry)
                Spacer(Modifier.height(8.dp))
            }

            // ── ПРИГЛАСИ ПАРТНЁРА ──────────────────────────────
            if (!state.hasPartner) {
                InvitePartnerCard(onClick = onOpenPartnerCode, enabled = isOnline, modifier = Modifier.padding(bottom = 14.dp))
            }

            // ── НАСТРОЕНИЕ ─────────────────────────────────────
            HomeSectionLabel("ВАШЕ НАСТРОЕНИЕ")
            MoodCheckin(onMoodSelected = onMoodSelected, partnerMoodToday = state.partnerMoodToday, modifier = Modifier.padding(bottom = 14.dp))

            // ── ДОП. ДЕЙСТВИЯ ──────────────────────────────────
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onRetest) {
                    Text("Пройти тест заново", style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
                }
                TextButton(onClick = { showLeaveConfirm = true }) {
                    Text("Завершить пару", style = MaterialTheme.typography.labelMedium, color = theme.textSecondary)
                }
            }

            Spacer(Modifier.height(14.dp))

            // ── ВИДЖЕТЫ ────────────────────────────────────────
            HomeSectionLabel("РОМАНТИЧНЫЕ ВИДЖЕТЫ")
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                HomeWidgetCard(
                    title = "Календарь",
                    subtitle = "пятница",
                    description = "Ближайший вечер для вас",
                    buttonText = "спланировать",
                    icon = Icons.Outlined.CalendarMonth,
                    stageColor = stageColor,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenWidget(RomanticWidgetType.Calendar) }
                )
                HomeWidgetCard(
                    title = "Банка нежности",
                    subtitle = "12",
                    description = "Тёплые слова друг другу",
                    buttonText = "добавить",
                    icon = Icons.Outlined.FavoriteBorder,
                    stageColor = stageColor,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenWidget(RomanticWidgetType.Jar) }
                )
            }

            Spacer(Modifier.height(14.dp))

            // ── ЕЖЕДНЕВНЫЙ ВОПРОС ──────────────────────────────
            DailyQuestionBanner(stageColor = stageColor, onClick = onDailyQuestion)

            Spacer(Modifier.height(12.dp))

            // ── КАЛЕНДАРЬ СВИДАНИЙ ─────────────────────────────
            DateCalendarRow(stageColor = stageColor, onClick = onOpenDateCalendar)
        }
    }

    if (showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirm = false },
            title = { Text("Завершить пару?") },
            text = { Text("Это действие нельзя отменить. Вы уверены?") },
            confirmButton = {
                TextButton(onClick = { showLeaveConfirm = false; onLeaveCouple() }) {
                    Text("Да, завершить", color = AccentPink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirm = false }) { Text("Отмена") }
            }
        )
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  ХЕДЕР: логотип + аватары
// ══════════════════════════════════════════════════════════════════════════════
@Composable
fun HomeHeader(
    state: HomeViewModel.HomeUiState,
    stageColor: Color,
    onAddPartnerClick: () -> Unit
) {
    val theme = LocalAppTheme.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Логотип
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        Brush.linearGradient(listOf(AccentPink, AccentPurple)),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Favorite, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "LoveSpace",
                    color = theme.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp
                )
                if (state.stage != null) {
                    Text(
                        state.constellationName,
                        color = stageColor.copy(0.85f),
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // Аватары
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
            HomeAvatarCircle(label = "Я", color = stageColor, isOnline = true, zIndex = 1f)
            if (state.hasPartner) {
                HomeAvatarCircle(label = "❤", color = AccentPurple, isOnline = state.partnerMoodToday != null, zIndex = 0f)
            } else {
                Box(
                    modifier = Modifier
                        .zIndex(0f)
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            brush = Brush.sweepGradient(listOf(stageColor, theme.textSecondary.copy(0.3f))),
                            shape = CircleShape
                        )
                        .background(if (theme.isDark) Color.White.copy(0.07f) else stageColor.copy(0.08f))
                        .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { onAddPartnerClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.PersonAdd, null, tint = stageColor.copy(0.8f), modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeAvatarCircle(label: String, color: Color, isOnline: Boolean, zIndex: Float) {
    val theme = LocalAppTheme.current
    // Вращение кольца аватара
    val infiniteTransition = rememberInfiniteTransition(label = "avatarRing")
    val ringAngle by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
        label = "avatarAngle"
    )
    Box(modifier = Modifier.zIndex(zIndex), contentAlignment = Alignment.BottomEnd) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            // Вращающееся кольцо
            Canvas(Modifier.fillMaxSize()) {
                rotate(ringAngle) {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(color, color.copy(0f), color)),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
            // Аватар
            val avatarBg = if (theme.isDark)
                Brush.radialGradient(listOf(color.copy(0.7f), color.copy(0.3f)))
            else
                Brush.radialGradient(listOf(color.copy(0.5f), color.copy(0.2f)))

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        if (isOnline) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .border(2.dp, theme.screenBg, CircleShape)
                    .background(AccentTeal)
            )
        }
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  КАРТОЧКА СТАДИИ + СОЗВЕЗДИЕ
// ══════════════════════════════════════════════════════════════════════════════
@Composable
fun StageConstellationCard(
    state: HomeViewModel.HomeUiState,
    stageColor: Color,
    onClick: () -> Unit
) {
    val theme = LocalAppTheme.current
    val animBorder by animateColorAsState(stageColor.copy(0.35f), tween(600), label = "stageBorder")

    // Пульс карточки при клике
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(theme.cardGradient, RoundedCornerShape(22.dp))
            .border(BorderStroke(1.dp, animBorder), RoundedCornerShape(22.dp))
            .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { onClick() }
    ) {
        // Цветная черта сверху под цвет стадии
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(listOf(stageColor.copy(0.8f), stageColor.copy(0.2f), Color.Transparent)),
                    RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                )
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Бейдж стадии
                Box(
                    modifier = Modifier
                        .background(stageColor.copy(0.18f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${state.stage?.emoji ?: ""} ${state.stage?.displayName() ?: ""}",
                        color = stageColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(state.constellationName, color = theme.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))

                // Прогресс-бар
                val progress = if (state.totalTasks > 0) state.completedTasks.toFloat() / state.totalTasks else 0f
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(if (theme.isDark) Color.White.copy(0.1f) else stageColor.copy(0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(stageColor, stageColor.copy(0.55f))))
                    )
                }

                if (state.motivatingMessage != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        state.motivatingMessage,
                        color = stageColor.copy(0.85f),
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Мини-созвездие
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                ConstellationCanvas(
                    tasks = emptyList(),
                    stageColor = stageColor,
                    stage = state.stage,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  ПУЛЬС ПАРЫ
// ══════════════════════════════════════════════════════════════════════════════
@Composable
fun CouplePulseCard(pulseLevel: Int, isPulseLow: Boolean, stageColor: Color) {
    val theme = LocalAppTheme.current
    val pulseColor = if (isPulseLow) Color(0xFFEF4444) else stageColor

    val infiniteTransition = rememberInfiniteTransition(label = "heartbeat")
    val heartScale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = if (isPulseLow) 800 else 1200
                1.35f at 100; 1.0f at 250; 1.2f at 400; 1.0f at 550
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "hScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.cardGradient, RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, pulseColor.copy(0.22f)), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Тонкая цветная черта
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .align(Alignment.TopStart)
                .background(Brush.horizontalGradient(listOf(pulseColor.copy(0.6f), Color.Transparent)), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Favorite,
                    null,
                    tint = pulseColor,
                    modifier = Modifier.size(24.dp).graphicsLayer { scaleX = heartScale; scaleY = heartScale }
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Пульс пары", color = theme.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (isPulseLow) "Требуется внимание!" else "Связь крепкая",
                        color = if (isPulseLow) Color(0xFFEF4444).copy(0.8f) else theme.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Бар пульса
            Column(horizontalAlignment = Alignment.End) {
                Text("${pulseLevel}%", color = pulseColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(if (theme.isDark) Color.White.copy(0.1f) else pulseColor.copy(0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(pulseLevel / 100f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(pulseColor.copy(0.5f), pulseColor)))
                    )
                }
            }
        }
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  ЗАДАНИЕ ДНЯ
// ══════════════════════════════════════════════════════════════════════════════
@Composable
fun TodayTaskCard(title: String, description: String?, stageColor: Color, onClick: () -> Unit) {
    val theme = LocalAppTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(theme.cardGradient, RoundedCornerShape(20.dp))
            .border(BorderStroke(1.dp, stageColor.copy(0.3f)), RoundedCornerShape(20.dp))
            .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth().height(2.dp)
                .background(Brush.horizontalGradient(listOf(stageColor.copy(0.7f), Color.Transparent)), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
        )
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(stageColor.copy(0.18f), RoundedCornerShape(14.dp))
                    .border(BorderStroke(1.dp, stageColor.copy(0.25f)), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("✦", fontSize = 20.sp, color = stageColor)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("ЗАДАНИЕ ДНЯ", color = stageColor.copy(0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text(title, color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                if (description != null) {
                    Text(description, color = theme.textSecondary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = stageColor.copy(0.6f), modifier = Modifier.size(20.dp))
        }
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  ЕЖЕДНЕВНЫЙ ВОПРОС
// ══════════════════════════════════════════════════════════════════════════════
@Composable
fun DailyQuestionBanner(stageColor: Color, onClick: () -> Unit) {
    val theme = LocalAppTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.cardGradient, RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, AccentPurple.copy(0.25f)), RoundedCornerShape(16.dp))
            .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth().height(2.dp)
                .align(Alignment.TopStart)
                .background(Brush.horizontalGradient(listOf(AccentPurple.copy(0.6f), Color.Transparent)), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        )
        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(AccentPurple.copy(0.15f), RoundedCornerShape(10.dp))
                    .border(BorderStroke(1.dp, AccentPurple.copy(0.2f)), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("✦", fontSize = 16.sp, color = AccentPurple)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("ВОПРОС ДНЯ", color = AccentPurple.copy(0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Узнайте друг друга глубже", color = theme.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = theme.textSecondary.copy(0.5f), modifier = Modifier.size(18.dp))
        }
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  ВИДЖЕТ-КАРТОЧКА
// ══════════════════════════════════════════════════════════════════════════════
@Composable
private fun HomeWidgetCard(
    title: String,
    subtitle: String,
    description: String,
    buttonText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    stageColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val theme = LocalAppTheme.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(theme.cardGradient, RoundedCornerShape(18.dp))
            .border(BorderStroke(1.dp, stageColor.copy(0.2f)), RoundedCornerShape(18.dp))
            .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth().height(2.dp)
                .background(Brush.horizontalGradient(listOf(stageColor.copy(0.6f), Color.Transparent)), RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
        )
        Column(modifier = Modifier.padding(12.dp).padding(top = 6.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(title, color = theme.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(stageColor.copy(0.15f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, modifier = Modifier.size(15.dp), tint = stageColor)
                }
            }
            Text(subtitle, color = stageColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(description, color = theme.textSecondary, fontSize = 11.sp, maxLines = 2)
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(stageColor.copy(0.18f), RoundedCornerShape(10.dp))
                    .border(BorderStroke(1.dp, stageColor.copy(0.25f)), RoundedCornerShape(10.dp))
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(buttonText, color = stageColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  КАЛЕНДАРЬ СВИДАНИЙ
// ══════════════════════════════════════════════════════════════════════════════
@Composable
private fun DateCalendarRow(stageColor: Color, onClick: () -> Unit) {
    val theme = LocalAppTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.cardGradient, RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, AccentPink.copy(0.22f)), RoundedCornerShape(16.dp))
            .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth().height(2.dp)
                .align(Alignment.TopStart)
                .background(Brush.horizontalGradient(listOf(AccentPink.copy(0.6f), Color.Transparent)), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        )
        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(AccentPink.copy(0.15f), RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, AccentPink.copy(0.2f)), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.CalendarMonth, null, tint = AccentPink, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Календарь свиданий", color = theme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("Планы на самые тёплые вечера", color = theme.textSecondary, fontSize = 12.sp)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = theme.textSecondary.copy(0.5f), modifier = Modifier.size(18.dp))
        }
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  ПОДПИСЬ СЕКЦИИ
// ══════════════════════════════════════════════════════════════════════════════
@Composable
private fun HomeSectionLabel(text: String) {
    val theme = LocalAppTheme.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(3.dp).background(AccentPurple.copy(0.6f), CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(text, color = theme.textSecondary.copy(0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  CTA КНОПКА (оставлена для совместимости)
// ══════════════════════════════════════════════════════════════════════════════
@Composable
fun PrimaryCtaButton(
    state: HomeViewModel.HomeUiState,
    stageColor: Color,
    isOnline: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = isOnline,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(stageColor, stageColor.copy(0.7f))), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (state.primaryCta == HomeViewModel.PrimaryCta.TAKE_TEST) "Пройти тест" else "Продолжить программу",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}


// ══════════════════════════════════════════════════════════════════════════════
//  SectionLabel — старое имя, для совместимости с другими файлами
// ══════════════════════════════════════════════════════════════════════════════
@Composable
fun SectionLabel(text: String) = HomeSectionLabel(text)