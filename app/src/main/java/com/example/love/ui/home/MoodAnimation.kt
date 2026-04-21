package com.example.love.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ─────────────────────────────────────────────────────────────
//  MoodSendEffect — разлёт частиц при отправке настроения
//  Используй так:
//
//  var showSendEffect by remember { mutableStateOf(false) }
//
//  Box {
//      MoodCheckin(onMoodSelected = { mood ->
//          showSendEffect = true
//          onMoodSelected(mood)
//      }, ...)
//
//      MoodSendEffect(
//          visible = showSendEffect,
//          color = stageColor,
//          onFinished = { showSendEffect = false }
//      )
//  }
// ─────────────────────────────────────────────────────────────

@Composable
fun MoodSendEffect(
    visible: Boolean,
    color: Color,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    // Частицы — фиксированные параметры чтобы не пересчитывать
    val particleCount = 18
    val particles = remember {
        List(particleCount) {
            ParticleState(
                angle = (360f / particleCount) * it + Random.nextFloat() * 20f - 10f,
                speed = 180f + Random.nextFloat() * 140f,
                radius = 3f + Random.nextFloat() * 4f,
                alpha = 0.7f + Random.nextFloat() * 0.3f
            )
        }
    }

    val progress = remember { Animatable(0f) }

    LaunchedEffect(visible) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    val p = progress.value

    Canvas(modifier = modifier.fillMaxSize()) {
        val origin = Offset(size.width / 2f, size.height / 2f)

        particles.forEach { particle ->
            val rad = Math.toRadians(particle.angle.toDouble())
            val dist = particle.speed * p
            val x = origin.x + (cos(rad) * dist).toFloat()
            val y = origin.y + (sin(rad) * dist).toFloat()

            // Частица затухает к концу
            val alpha = particle.alpha * (1f - p * p)
            // Радиус чуть уменьшается
            val r = particle.radius * (1f - p * 0.5f)

            // Основная частица
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = r,
                center = Offset(x, y)
            )
            // Свечение вокруг
            drawCircle(
                color = color.copy(alpha = alpha * 0.3f),
                radius = r * 2.5f,
                center = Offset(x, y)
            )
        }

        // Кольцо-волна от центра
        val ringAlpha = (1f - p) * 0.5f
        val ringRadius = 60f * p
        drawCircle(
            color = color.copy(alpha = ringAlpha),
            radius = ringRadius,
            center = origin,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
        )
        drawCircle(
            color = color.copy(alpha = ringAlpha * 0.4f),
            radius = ringRadius * 1.4f,
            center = origin,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
        )
    }
}

// ─────────────────────────────────────────────────────────────
//  MoodReceiveEffect — эффект "прилёта" настроения от партнёра
//  Показывай когда partnerMoodToday только что появился
//
//  AnimatedVisibility + MoodReceiveEffect внутри
// ─────────────────────────────────────────────────────────────

@Composable
fun MoodReceiveEffect(
    visible: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(400)) + scaleIn(
            initialScale = 0.3f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ),
        modifier = modifier
    ) {
        // Пульсирующий ореол вокруг смайлика партнёра
        val pulse = rememberInfiniteTransition(label = "receive")
        val pulseScale by pulse.animateFloat(
            initialValue = 1f,
            targetValue = 1.3f,
            animationSpec = infiniteRepeatable(
                tween(800, easing = FastOutSlowInEasing),
                RepeatMode.Reverse
            ),
            label = "ps"
        )
        val pulseAlpha by pulse.animateFloat(
            initialValue = 0.6f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                tween(800, easing = LinearEasing),
                RepeatMode.Restart
            ),
            label = "pa"
        )

        Canvas(modifier = Modifier.size(56.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = color.copy(alpha = pulseAlpha),
                radius = (size.minDimension / 2f) * pulseScale
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
//  MoodCheckinAnimated — обёртка над твоим MoodCheckin
//  Добавляет анимации отправки и получения
//
//  ЗАМЕНИ вызов MoodCheckin на MoodCheckinAnimated в HomeScreen
// ─────────────────────────────────────────────────────────────

@Composable
fun MoodCheckinAnimated(
    onMoodSelected: (Mood) -> Unit,
    partnerMoodToday: String?,
    stageColor: Color,
    modifier: Modifier = Modifier
) {
    var showSendEffect by remember { mutableStateOf(false) }

    // Следим за появлением настроения партнёра
    var prevPartnerMood by remember { mutableStateOf(partnerMoodToday) }
    var showReceiveEffect by remember { mutableStateOf(false) }

    LaunchedEffect(partnerMoodToday) {
        if (partnerMoodToday != null && partnerMoodToday != prevPartnerMood) {
            showReceiveEffect = true
            prevPartnerMood = partnerMoodToday
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Оригинальный компонент настроения
        MoodCheckin(
            onMoodSelected = { mood ->
                showSendEffect = true
                onMoodSelected(mood)
            },
            partnerMoodToday = partnerMoodToday,
            modifier = Modifier.fillMaxWidth()
        )

        // Эффект отправки — поверх всего
        MoodSendEffect(
            visible = showSendEffect,
            color = stageColor,
            onFinished = { showSendEffect = false }
        )

        // Эффект получения — в правом углу (где смайлик партнёра)
        if (showReceiveEffect) {
            MoodReceiveEffect(
                visible = true,
                color = stageColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 8.dp, top = 8.dp)
            )
            // Автоматически убираем через 2 сек
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(2000)
                showReceiveEffect = false
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Внутренняя модель частицы
// ─────────────────────────────────────────────────────────────

private data class ParticleState(
    val angle: Float,
    val speed: Float,
    val radius: Float,
    val alpha: Float
)