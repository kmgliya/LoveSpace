package com.example.love.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.data.preferences.ProfilePrefs
import com.example.love.ui.theme.AccentAmber
import com.example.love.ui.theme.AccentPink
import com.example.love.ui.theme.AccentPurple
import com.example.love.ui.theme.AccentTeal
import com.example.love.ui.theme.LocalAppTheme

@Composable
fun ProfileScreen(
    isLoggedIn: Boolean,
    email: String?,
    isOnline: Boolean = true,
    profile: ProfilePrefs,
    onProfileChange: (ProfilePrefs) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAnniversary: () -> Unit,
    onOpenBackgroundSettings: () -> Unit,
    onProgress: () -> Unit,
    onRetest: () -> Unit,
    onLeaveCouple: () -> Unit,
    onSignOut: () -> Unit,
    // глобальная тема живёт в NavGraph / AppNavGraph
    darkMode: Boolean,
    onThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(modifier = modifier.fillMaxSize().background(theme.screenBg)) {
        ThemedStarfield()
        NebulaGlow(theme.nebula1Color, Offset(0.15f, 0.05f), 0.38f)
        NebulaGlow(theme.nebula2Color, Offset(0.88f, 0.55f), 0.30f)
        if (!theme.isDark) {
            NebulaGlow(Color(0x334ECDC4), Offset(0.5f, 0.95f), 0.25f)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))

            AnimatedVisibility(visible, enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -30 }) {
                ProfileHeader()
            }
            Spacer(Modifier.height(24.dp))

            AnimatedVisibility(visible, enter = fadeIn(tween(500, 100)) + slideInVertically(tween(500, 100)) { 40 }) {
                ProfileMainCard(name = profile.displayName.ifBlank { "Анна" }, isOnline = isOnline)
            }
            Spacer(Modifier.height(16.dp))

            AnimatedVisibility(visible, enter = fadeIn(tween(500, 200)) + slideInVertically(tween(500, 200)) { 40 }) {
                PartnerCard()
            }
            Spacer(Modifier.height(16.dp))

            AnimatedVisibility(visible, enter = fadeIn(tween(500, 300)) + slideInVertically(tween(500, 300)) { 40 }) {
                GlowCard(title = "ОТНОШЕНИЯ", accentColor = AccentTeal) {
                    SettingsRow(Icons.Outlined.CalendarMonth, "Годовщина", accentColor = AccentTeal, onClick = onOpenAnniversary)
                    SectionDivider()
                    SettingsRow(Icons.Outlined.Image, "Общий фон", value = "По умолчанию", accentColor = AccentTeal, onClick = onOpenBackgroundSettings)
                }
            }
            Spacer(Modifier.height(16.dp))

            AnimatedVisibility(visible, enter = fadeIn(tween(500, 400)) + slideInVertically(tween(500, 400)) { 40 }) {
                var notifications by remember { mutableStateOf(true) }
                GlowCard(title = "ПРИЛОЖЕНИЕ", accentColor = AccentPurple) {
                    SettingsToggleRow(Icons.Outlined.Notifications, "Уведомления", notifications, AccentPurple) { notifications = it }
                    SectionDivider()
                    SettingsToggleRow(Icons.Outlined.DarkMode, "Тёмная тема", darkMode, AccentPurple) { onThemeChange(it) }
                    SectionDivider()
                    SettingsRow(Icons.Outlined.Lock, "Пин-код для входа", value = "Выкл", accentColor = AccentPurple)
                }
            }
            Spacer(Modifier.height(16.dp))

            AnimatedVisibility(visible, enter = fadeIn(tween(500, 500)) + slideInVertically(tween(500, 500)) { 40 }) {
                GlowCard(accentColor = AccentAmber) {
                    SettingsRow(Icons.Outlined.Info, "О приложении", value = "v 1.0.4", accentColor = AccentAmber)
                }
            }

            Spacer(Modifier.height(24.dp))

            AnimatedVisibility(visible, enter = fadeIn(tween(500, 600)) + slideInVertically(tween(500, 600)) { 40 }) {
                SignOutButton(onClick = onSignOut)
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
fun ProfileHeader() {
    val theme = LocalAppTheme.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Brush.linearGradient(listOf(AccentPink, AccentPurple)), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Favorite, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text("LoveSpace", color = theme.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Text("Ваш профиль", color = theme.textSecondary, fontSize = 12.sp, letterSpacing = 1.5.sp)
        }
    }
}

@Composable
fun ProfileMainCard(name: String, isOnline: Boolean) {
    val theme = LocalAppTheme.current
    val infiniteTransition = rememberInfiniteTransition(label = "ring")
    val ringAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
        label = "ring_angle"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.cardGradient, RoundedCornerShape(24.dp))
            .border(BorderStroke(1.dp, theme.cardBorder), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(76.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        rotate(ringAngle) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    listOf(AccentPink, AccentPurple, Color.Transparent, AccentTeal, AccentPink)
                                ),
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                        }
                    }
                    val avatarBg = if (theme.isDark) Color(0xFF221530) else Color(0xFFEDE4F8)
                    Box(
                        modifier = Modifier.size(66.dp).clip(CircleShape).background(avatarBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Person, null, tint = AccentPurple.copy(0.8f), modifier = Modifier.size(32.dp))
                    }
                    if (isOnline) {
                        Box(modifier = Modifier.size(14.dp).align(Alignment.BottomEnd).offset(x = (-3).dp, y = (-3).dp)) {
                            PulsingDot()
                        }
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(name, color = theme.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Brush.linearGradient(listOf(AccentPink.copy(0.2f), AccentPurple.copy(0.2f))), CircleShape)
                    .border(BorderStroke(1.dp, AccentPink.copy(0.3f)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Edit, null, tint = AccentPink, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun PartnerCard() {
    val theme = LocalAppTheme.current
    val infiniteTransition = rememberInfiniteTransition(label = "dash")
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "dash_phase"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.cardGradient, RoundedCornerShape(24.dp))
            .border(
                BorderStroke(1.dp, Brush.linearGradient(listOf(AccentTeal.copy(0.4f), theme.cardBorder))),
                RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawCircle(
                            color = AccentTeal.copy(0.5f),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), dashPhase)
                            )
                        )
                    }
                    val circleBg = if (theme.isDark) Color(0xFF0D1A18) else Color(0xFFE0F5F4)
                    Box(
                        modifier = Modifier.size(46.dp).clip(CircleShape).background(circleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.PersonAdd, null, tint = AccentTeal.copy(0.8f), modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Партнёр не подключён", color = theme.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    Text("Пригласите вашу половинку", color = theme.textSecondary, fontSize = 12.sp)
                }
            }
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .background(Brush.linearGradient(listOf(AccentPink, Color(0xFFFF9A6C))), RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Пригласить", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
            }
        }
    }
}

