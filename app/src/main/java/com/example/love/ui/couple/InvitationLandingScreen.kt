package com.example.love.ui.couple

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

private val Pink = Color(0xFFE8A0BF)
private val DarkBg = Color(0xFF0D0D1A)

@Composable
fun InvitationLandingScreen(
    inviteCode: String?,
    onAcceptAndRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    val screenAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(700, easing = EaseInOutSine),
        label = "fadeIn"
    )
    LaunchedEffect(Unit) { visible = true }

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
            .background(DarkBg)
            .alpha(screenAlpha)
    ) {
        StarfieldBackground()

        // Градиент снизу
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, DarkBg.copy(alpha = 0.97f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(1f))

            // Символ
            Text(
                text = "✦",
                fontSize = 28.sp,
                color = Pink.copy(alpha = pulseAlpha),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Заголовок
            Text(
                text = "Вас пригласили",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "пространство для двоих ждёт",
                style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 1.sp),
                color = Color.White.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            // Карточка с описанием
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Что вас ждёт вместе",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Pink
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

                InviteFeatureRow(emoji = "🔍", text = "Диагностика стадии ваших отношений")
                InviteFeatureRow(emoji = "🌟", text = "Персональная программа развития пары")
                InviteFeatureRow(emoji = "💬", text = "Вопросы дня и практики для двоих")
                InviteFeatureRow(emoji = "✦", text = "Путь от искры до глубокой гармонии", highlight = true)
            }

            // Код приглашения если есть
            if (!inviteCode.isNullOrBlank()) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .background(Pink.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .border(1.dp, Pink.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Код:", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.5f))
                    Text(
                        text = inviteCode,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        ),
                        color = Pink
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(16.dp))

            // Кнопка
            Button(
                onClick = onAcceptAndRegister,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Pink)
            ) {
                Text(
                    text = "Принять и зарегистрироваться",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF1A0A10)
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun InviteFeatureRow(
    emoji: String,
    text: String,
    highlight: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = emoji, fontSize = 18.sp)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (highlight) Pink else Color.White.copy(alpha = 0.7f),
            lineHeight = 20.sp
        )
    }
}