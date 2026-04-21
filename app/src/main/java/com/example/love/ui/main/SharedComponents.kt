package com.example.love.ui.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.ui.theme.AccentPink
import com.example.love.ui.theme.AccentTeal
import com.example.love.ui.theme.LocalAppTheme

@Composable
fun GlowCard(
    title: String? = null,
    accentColor: Color = AccentPink,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalAppTheme.current
    val animBorder by animateColorAsState(theme.cardBorder, tween(600), label = "glowBorder")
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.cardGradient, RoundedCornerShape(20.dp))
            .border(
                BorderStroke(1.dp, Brush.verticalGradient(listOf(accentColor.copy(0.3f), animBorder))),
                RoundedCornerShape(20.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(listOf(accentColor.copy(0.7f), Color.Transparent)),
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                )
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            if (title != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(4.dp).background(accentColor, CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        title,
                        color = accentColor.copy(0.8f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
            content()
        }
    }
}

@Composable
fun SettingsSectionCard(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    GlowCard(title = title, content = content)
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    label: String,
    value: String? = null,
    accentColor: Color = AccentPink,
    onClick: (() -> Unit)? = null
) {
    val theme = LocalAppTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onClick() }
                } else {
                    Modifier
                }
            )
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        Brush.linearGradient(listOf(accentColor.copy(0.18f), accentColor.copy(0.06f))),
                        RoundedCornerShape(11.dp)
                    )
                    .border(BorderStroke(1.dp, accentColor.copy(0.25f)), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text(label, color = theme.textPrimary, fontSize = 15.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (value != null) {
                Text(value, color = theme.textSecondary, fontSize = 13.sp)
                Spacer(Modifier.width(6.dp))
            }
            Icon(
                Icons.AutoMirrored.Filled.ArrowForwardIos,
                null,
                tint = theme.textSecondary.copy(0.5f),
                modifier = Modifier.size(11.dp)
            )
        }
    }
}

@Composable
fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    accentColor: Color = AccentPink,
    onCheckedChange: (Boolean) -> Unit
) {
    val theme = LocalAppTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onCheckedChange(!checked) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        Brush.linearGradient(listOf(accentColor.copy(0.18f), accentColor.copy(0.06f))),
                        RoundedCornerShape(11.dp)
                    )
                    .border(BorderStroke(1.dp, accentColor.copy(0.25f)), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text(label, color = theme.textPrimary, fontSize = 15.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor,
                uncheckedTrackColor = if (theme.isDark) Color.White.copy(0.08f) else Color(0xFF8B6FBB).copy(0.15f),
                uncheckedBorderColor = if (theme.isDark) Color.White.copy(0.15f) else Color(0xFF8B6FBB).copy(0.3f),
                uncheckedThumbColor = if (theme.isDark) Color.White.copy(0.6f) else Color(0xFF8B6FBB)
            )
        )
    }
}

@Composable
fun SectionDivider() {
    val theme = LocalAppTheme.current
    HorizontalDivider(
        color = if (theme.isDark) Color.White.copy(0.04f) else Color(0xFF6B3FA0).copy(0.08f),
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@Composable
fun SignOutButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .border(BorderStroke(1.dp, AccentPink.copy(0.35f)), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = AccentPink, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text("Выйти из аккаунта", color = AccentPink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
fun DashedAddCircle() {
    val infiniteTransition = rememberInfiniteTransition(label = "dash")
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "dash_phase"
    )
    Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = AccentTeal.copy(0.5f),
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), dashPhase)
                )
            )
        }
        Icon(Icons.Outlined.PersonAdd, null, tint = AccentTeal.copy(0.7f), modifier = Modifier.size(24.dp))
    }
}

// Звёздное поле — адаптируется под тему через LocalAppTheme
@Composable
fun ThemedStarfield() {
    val theme = LocalAppTheme.current
    val stars = remember {
        List(90) {
            Triple(
                Math.random().toFloat(),
                Math.random().toFloat(),
                (Math.random() * 2.2 + 0.5).toFloat()
            )
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = theme.starAlphaMax,
        animationSpec = infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "twinkle"
    )
    // Анимируем цвет звёзд при смене темы
    val animStarColor by animateColorAsState(theme.starColor, tween(600), label = "starColor")

    Canvas(modifier = Modifier.fillMaxSize()) {
        stars.forEachIndexed { i, (x, y, r) ->
            val a = if (i % 3 == 0) twinkle else if (theme.isDark) 0.35f else 0.18f
            drawCircle(color = animStarColor.copy(a), radius = r, center = Offset(x * size.width, y * size.height))
        }
    }
}

// Оставляем StarfieldBackground для обратной совместимости
@Composable
fun StarfieldBackground() = ThemedStarfield()

@Composable
fun NebulaGlow(color: Color, offset: Offset, radius: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(color, Color.Transparent),
                Offset(offset.x * size.width, offset.y * size.height),
                radius * size.minDimension
            ),
            center = Offset(offset.x * size.width, offset.y * size.height),
            radius = radius * size.minDimension
        )
    }
}

@Composable
fun PulsingDot() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.fillMaxSize().scale(scale).background(AccentTeal.copy(pulseAlpha * 0.4f), CircleShape))
        Box(modifier = Modifier.size(8.dp).background(AccentTeal, CircleShape))
    }
}

