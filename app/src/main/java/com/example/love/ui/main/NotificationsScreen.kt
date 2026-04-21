package com.example.love.ui.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.data.preferences.NotificationPrefs
import com.example.love.ui.theme.AccentAmber
import com.example.love.ui.theme.AccentTeal
import com.example.love.ui.theme.AccentPurple
import com.example.love.ui.theme.LocalAppTheme

@Composable
fun NotificationsScreen(
    prefs: NotificationPrefs,
    onPrefsChange: (NotificationPrefs) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    val animBg by animateColorAsState(theme.screenBg, tween(600), label = "notifBg")

    var rituals by remember(prefs.rituals) { mutableStateOf(prefs.rituals) }
    var dailyQuestion by remember(prefs.dailyQuestion) { mutableStateOf(prefs.dailyQuestion) }
    var dates by remember(prefs.dates) { mutableStateOf(prefs.dates) }
    var news by remember(prefs.news) { mutableStateOf(prefs.news) }

    fun commit() = onPrefsChange(NotificationPrefs(rituals, dailyQuestion, dates, news))

    Box(modifier = modifier.fillMaxSize().background(animBg)) {
        ThemedStarfield()
        NebulaGlow(theme.nebula1Color, Offset(0.8f, 0.1f), 0.4f)

        Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(theme.cardGradient, CircleShape)
                        .border(BorderStroke(1.dp, theme.cardBorder), CircleShape)
                        .clip(CircleShape)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = theme.textPrimary, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Уведомления", color = theme.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Что вам напоминать", color = theme.textSecondary, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(28.dp))
            GlowCard(accentColor = AccentPurple) {
                SettingsToggleRow(Icons.Outlined.Notifications, "Сегодняшний ритуал", rituals, AccentPurple) { rituals = it; commit() }
                SectionDivider()
                SettingsToggleRow(Icons.Outlined.Notifications, "Вопрос дня", dailyQuestion, AccentPurple) { dailyQuestion = it; commit() }
                SectionDivider()
                SettingsToggleRow(Icons.Outlined.CalendarMonth, "Свидания в календаре", dates, AccentTeal) { dates = it; commit() }
                SectionDivider()
                SettingsToggleRow(Icons.Outlined.Notifications, "Новости и обновления", news, AccentAmber) { news = it; commit() }
            }
        }
    }
}

