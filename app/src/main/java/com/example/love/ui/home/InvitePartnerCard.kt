package com.example.love.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.ui.theme.AccentPink
import com.example.love.ui.theme.AccentPurple
import com.example.love.ui.theme.AccentTeal
import com.example.love.ui.theme.LocalAppTheme
import androidx.compose.ui.text.font.FontWeight

@Composable
fun InvitePartnerCard(
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current

    val infiniteTransition = rememberInfiniteTransition(label = "invite")
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
        label = "dash"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(theme.cardGradient, RoundedCornerShape(24.dp))
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            AccentPink.copy(alpha = glowAlpha + 0.2f),
                            AccentTeal.copy(alpha = glowAlpha)
                        )
                    )
                ),
                RoundedCornerShape(24.dp)
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        // Цветная черта сверху
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            AccentPink.copy(alpha = 0.8f),
                            AccentPurple.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    ),
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
        )

        // Фоновое свечение справа
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AccentPink.copy(alpha = glowAlpha * 0.5f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.5f),
                    radius = size.width * 0.4f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.5f),
                radius = size.width * 0.4f
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Иконка с анимированным пунктирным кольцом
            Box(
                modifier = Modifier.size(58.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = AccentTeal.copy(alpha = 0.55f),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 7f), dashPhase)
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    AccentPink.copy(alpha = 0.18f),
                                    AccentPurple.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .border(BorderStroke(1.dp, AccentPink.copy(alpha = 0.25f)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = null,
                        tint = AccentPink,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            // Текст
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(AccentPink, CircleShape)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "ПАРТНЁР",
                        color = AccentPink.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Пригласите вашу половинку",
                    color = theme.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Созвездие засияет ярче вдвоём",
                    color = theme.textSecondary,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.width(8.dp))

            // Кнопка-стрелка
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                AccentPink.copy(alpha = 0.2f),
                                AccentPurple.copy(alpha = 0.15f)
                            )
                        ),
                        CircleShape
                    )
                    .border(BorderStroke(1.dp, AccentPink.copy(alpha = 0.3f)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = AccentPink,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
