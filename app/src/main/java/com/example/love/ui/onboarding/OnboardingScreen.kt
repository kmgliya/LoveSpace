package com.example.love.ui.onboarding

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.ui.program.StarfieldBackground

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Плавное появление при старте
    var visible by remember { mutableStateOf(false) }
    val screenAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = EaseInOutSine),
        label = "fadeIn"
    )
    LaunchedEffect(Unit) { visible = true }

    // Пульсация символа
    val infinite = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
            .alpha(screenAlpha)
    ) {
        // Звёздный фон
        StarfieldBackground()

        // Градиент снизу для кнопки
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF0D0D1A).copy(alpha = 0.95f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Символ
            Text(
                text = "✦",
                fontSize = 28.sp,
                color = Color(0xFFE8A0BF).copy(alpha = pulseAlpha),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Название
            Text(
                text = "Loveis",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                    letterSpacing = 2.sp
                ),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "пространство для двоих",
                style = MaterialTheme.typography.bodyMedium.copy(
                    letterSpacing = 1.5.sp
                ),
                color = Color.White.copy(alpha = 0.45f)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Карточка с описанием
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color.White.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OnboardingFeature(
                    emoji = "🌟",
                    title = "Путь пары",
                    description = "Проходите стадии отношений вместе — от искры до гармонии"
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                OnboardingFeature(
                    emoji = "💬",
                    title = "Вопрос дня",
                    description = "Каждый день — новый повод узнать друг друга глубже"
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                OnboardingFeature(
                    emoji = "✨",
                    title = "Практики",
                    description = "Маленькие ритуалы, которые делают отношения крепче"
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Кнопка
            Button(
                onClick = onFinish,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE8A0BF)
                )
            ) {
                Text(
                    text = "Начать путь",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color(0xFF1A0A10)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun OnboardingFeature(
    emoji: String,
    title: String,
    description: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = emoji, fontSize = 20.sp)
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.55f),
                lineHeight = 18.sp
            )
        }
    }
}