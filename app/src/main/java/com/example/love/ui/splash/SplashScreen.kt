package com.example.love.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.R

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {

    val phrases = remember {
        listOf(
            "Один тёплый жест в день — уже забота о вашей любви.",
            "Вместе — значит замечать друг друга каждый день.",
            "Маленькие ритуалы сегодня — крепкая связь завтра.",
            "Любовь растёт там, где о ней помнят каждый день.",
            "LoveSpace — каждый день чуть ближе друг к другу."
        )
    }
    val bottomPhrase = remember { phrases.random() }

    // Плавное появление всего экрана при старте
    var visible by remember { mutableStateOf(false) }
    val screenAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = EaseInOutSine),
        label = "screenFadeIn"
    )
    LaunchedEffect(Unit) { visible = true }

    // Пульсация логотипа
    val infinite = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(screenAlpha)
    ) {
        // Фоновое изображение
        Image(
            painter = painterResource(id = R.drawable.bg_splash),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Градиентное затемнение
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.15f),
                            0.5f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        // Центр: символ + название
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Декоративный символ над названием
            Text(
                text = "✦",
                fontSize = 22.sp,
                color = Color.White.copy(alpha = pulseAlpha * 0.7f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Название приложения
            Text(
                text = "Loveis",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 46.sp,
                    letterSpacing = 3.sp
                ),
                color = Color.White.copy(alpha = pulseAlpha)
            )

            // Подзаголовок
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "пространство для двоих",
                style = MaterialTheme.typography.bodyMedium.copy(
                    letterSpacing = 1.5.sp
                ),
                color = Color.White.copy(alpha = 0.5f)
            )
        }

        // Нижняя цитата
        Text(
            text = bottomPhrase,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 36.dp, vertical = 44.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.65f),
            lineHeight = 22.sp,
            textAlign = TextAlign.Center
        )
    }
}