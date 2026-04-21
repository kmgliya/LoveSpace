package com.example.love.ui.daily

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.love.data.preferences.SettingsRepository
import com.example.love.data.repository.DailyQuestionRepository
import kotlinx.coroutines.launch

@Composable
fun DailyQuestionScreen(
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = remember { SettingsRepository(context) }
    val questionIndex = settings.dailyQuestionIndex.collectAsState(initial = 0).value
    val question = DailyQuestionRepository.getQuestionByIndex(questionIndex)

    // Цвета, подобранные точь-в-точь как на скриншоте "Календарь свиданий"
    val bgColor = Color(0xFF140D1C)        // Темный фон (низ)
    val headerBgColor = Color(0xFF2B1644)  // Темно-фиолетовый фон хедера
    val pinkAccent = Color(0xFFFA4D7F)     // Ярко-розовый для кнопки
    val cardBg = Color(0xFF1F152E)         // Цвет карточки с вопросом
    val textSecondary = Color(0xFFA59AB2)  // Приглушенный серый/фиолетовый текст

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // ─────────────────────────────────────────────
        // 1. ХЕДЕР (Как на скриншоте)
        // ─────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBgColor)
                .padding(top = 40.dp, start = 20.dp, end = 20.dp, bottom = 24.dp)
        ) {
            // Кнопка "Назад"
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onBack?.invoke() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Назад",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Заголовок и подзаголовок
            Text(
                text = "Вопрос дня",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Узнайте друг друга ещё лучше 💜",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = textSecondary,
                    fontSize = 15.sp
                )
            )
        }

        // ─────────────────────────────────────────────
        // 2. ГЛАВНЫЙ КОНТЕНТ
        // ─────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Иконка (Вместо большого сердца поставил красивое свечение/сердечко)
            Icon(
                imageVector = Icons.Rounded.Favorite, // Можно заменить на иконку ChatBubble
                contentDescription = null,
                tint = Color(0xFF9D4EDD).copy(alpha = 0.9f), // Фиолетовый оттенок как у сердца на скрине
                modifier = Modifier
                    .size(56.dp)
                    .padding(bottom = 24.dp)
            )

            // Карточка с самим вопросом
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardBg)
                    .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(24.dp))
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 30.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Описание
            Text(
                text = "Обсудите ответы друг с другом вживую\nили в мессенджере",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            )

            Spacer(modifier = Modifier.weight(1f)) // Сдвигает кнопку в самый низ экрана

            // Большая розовая кнопка (Как "Спланировать и отправить")
            // Она не несет сложной логики, но дает чувство завершенности и закрывает экран
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(pinkAccent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        scope.launch { settings.setDailyQuestionIndex(questionIndex + 1) }
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Готово, мы обсудили",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp)) // Небольшой отступ снизу
        }
    }
}