package com.example.love.ui.progress

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.love.data.model.RelationshipStage
import com.example.love.data.model.StageTask
import com.example.love.ui.theme.ConstellationBackground
import com.example.love.ui.theme.StarCompleted
import com.example.love.ui.theme.StarInProgress
import com.example.love.ui.theme.StarLocked
import kotlin.random.Random

private data class StarState(
    val center: Offset,
    val status: StarVisualStatus
)

enum class StarVisualStatus {
    NOT_STARTED, IN_PROGRESS, COMPLETED, HALF_COMPLETED
}

private data class ConstellationShape(
    val stars: List<Pair<Float, Float>>,
    val connections: List<Pair<Int, Int>>
)

private object ConstellationShapes {

    // БЛИЗНЕЦЫ — две параллельные цепочки сверху вниз, соединённые мостиками
    val SPARK = ConstellationShape(
        stars = listOf(
            0.35f to 0.12f, // 0 Кастор (лево-верх)
            0.62f to 0.10f, // 1 Поллукс (право-верх)
            0.28f to 0.30f, // 2 левая цепь 2
            0.55f to 0.28f, // 3 правая цепь 2
            0.22f to 0.50f, // 4 левая цепь 3
            0.48f to 0.48f, // 5 правая цепь 3
            0.30f to 0.68f, // 6 левая цепь низ
            0.65f to 0.62f, // 7 правая цепь низ
            0.75f to 0.46f, // 8 правый отросток
        ),
        connections = listOf(
            0 to 2, 1 to 3,
            2 to 4, 3 to 5,
            4 to 6, 5 to 7,
            2 to 3,
            4 to 5,
            5 to 8, 7 to 8
        )
    )

    // ЛИРА — яркая Вега вверху-справа, затем маленький параллелограмм внизу-слева
    val LANDING = ConstellationShape(
        stars = listOf(
            0.70f to 0.13f, // 0 Вега (яркая, верх-право)
            0.52f to 0.32f, // 1 эпсилон (центр-связка)
            0.30f to 0.46f, // 2 левый верх ромба
            0.55f to 0.44f, // 3 правый верх ромба
            0.27f to 0.68f, // 4 левый низ ромба
            0.52f to 0.70f, // 5 правый низ ромба
        ),
        connections = listOf(
            0 to 1,
            1 to 2, 1 to 3,
            2 to 4, 3 to 5,
            4 to 5,
            2 to 3
        )
    )

    // ФЕНИКС — стрела летящая вправо: хвост слева, тело, треугольник головы справа
    val TURBULENCE = ConstellationShape(
        stars = listOf(
            0.10f to 0.25f, // 0 хвост верх-лево
            0.12f to 0.60f, // 1 хвост низ-лево
            0.40f to 0.40f, // 2 центр тела
            0.36f to 0.18f, // 3 верхнее крыло
            0.55f to 0.36f, // 4 правая часть тела
            0.75f to 0.28f, // 5 голова верх
            0.82f to 0.46f, // 6 голова центр
            0.70f to 0.56f, // 7 голова низ
        ),
        connections = listOf(
            0 to 2, 1 to 2,
            3 to 2,
            2 to 4,
            4 to 5, 5 to 6,
            6 to 7, 5 to 7
        )
    )

    // ОРИОН — трапеция (плечи+ноги) + диагональный пояс из 3 звёзд
    val FOUNDATION = ConstellationShape(
        stars = listOf(
            0.30f to 0.14f, // 0 Бетельгейзе (лево-верх)
            0.44f to 0.10f, // 1 верх (голова/Беллатрикс)
            0.24f to 0.36f, // 2 левое плечо
            0.50f to 0.40f, // 3 центр
            0.36f to 0.56f, // 4 пояс лево
            0.50f to 0.52f, // 5 пояс центр
            0.64f to 0.48f, // 6 пояс право
            0.32f to 0.76f, // 7 левая нога
            0.58f to 0.80f, // 8 правая нога (Ригель)
        ),
        connections = listOf(
            0 to 1, 0 to 2,
            1 to 3,
            2 to 4,
            4 to 5, 5 to 6,
            3 to 6,
            4 to 7,
            6 to 8,
            7 to 8
        )
    )

    // ЛЕБЕДЬ (Северный Крест) — крест с загнутой правой веткой вверх
    val HARMONY = ConstellationShape(
        stars = listOf(
            0.50f to 0.50f, // 0 центр (пересечение)
            0.20f to 0.55f, // 1 лево
            0.60f to 0.22f, // 2 верх-изгиб
            0.76f to 0.13f, // 3 верх-право конец
            0.50f to 0.78f, // 4 низ
            0.65f to 0.63f, // 5 право-низ
        ),
        connections = listOf(
            1 to 0,
            0 to 2, 2 to 3,
            0 to 4,
            0 to 5
        )
    )
}

private fun shapeForStage(stage: RelationshipStage?) = when (stage) {
    RelationshipStage.SPARK      -> ConstellationShapes.SPARK
    RelationshipStage.LANDING    -> ConstellationShapes.LANDING
    RelationshipStage.TURBULENCE -> ConstellationShapes.TURBULENCE
    RelationshipStage.FOUNDATION -> ConstellationShapes.FOUNDATION
    RelationshipStage.HARMONY    -> ConstellationShapes.HARMONY
    null                         -> ConstellationShapes.SPARK
}

@Composable
fun ConstellationCanvas(
    tasks: List<StageTask>,
    stageColor: Color = Color.White,
    stage: RelationshipStage? = null,
    modifier: Modifier = Modifier
) {
    val shape = remember(stage) { shapeForStage(stage) }

    val backgroundStars = remember {
        List(100) { Offset(Random.nextFloat(), Random.nextFloat()) }
    }
    val bgAlphas = remember { List(100) { 0.25f + Random.nextFloat() * 0.55f } }
    val bgRadii  = remember { List(100) { 1f + Random.nextFloat() * 2.2f } }

    val infinite = rememberInfiniteTransition(label = "starPulse")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(ConstellationBackground)

        // Фоновые звёздочки — ярче
        backgroundStars.forEachIndexed { i, unitPos ->
            drawCircle(
                color = Color.White.copy(alpha = bgAlphas[i]),
                radius = bgRadii[i],
                center = Offset(unitPos.x * size.width, unitPos.y * size.height)
            )
        }

        // Состояния звёзд
        val starStates = shape.stars.mapIndexed { index, (px, py) ->
            val relatedTasks = tasks.filter { it.starIndex == index }
            val anyUnlocked  = relatedTasks.any { it.isUnlocked }
            val anyByMe      = relatedTasks.any { it.isCompletedByMe }
            val anyByPartner = relatedTasks.any { it.isCompletedByPartner }

            val status = when {
                anyByMe && anyByPartner  -> StarVisualStatus.COMPLETED
                anyByMe || anyByPartner  -> StarVisualStatus.HALF_COMPLETED
                anyUnlocked              -> StarVisualStatus.IN_PROGRESS
                else                     -> StarVisualStatus.NOT_STARTED
            }

            StarState(center = Offset(px * size.width, py * size.height), status = status)
        }

        // Линии — яркие, толстые
        shape.connections.forEach { (a, b) ->
            val sa = starStates.getOrNull(a) ?: return@forEach
            val sb = starStates.getOrNull(b) ?: return@forEach
            val bothDone = sa.status == StarVisualStatus.COMPLETED &&
                    sb.status == StarVisualStatus.COMPLETED

            drawLine(
                color = if (bothDone) stageColor.copy(alpha = 0.95f)
                else Color.White.copy(alpha = 0.65f),
                start = sa.center,
                end = sb.center,
                strokeWidth = if (bothDone) 4.5f else 3f,
                cap = StrokeCap.Round
            )
        }

        // Звёзды — яркие, с несколькими слоями свечения
        starStates.forEach { star ->
            when (star.status) {
                StarVisualStatus.NOT_STARTED -> {
                    drawCircle(color = Color.White.copy(alpha = 0.10f), radius = 16f, center = star.center)
                    drawCircle(color = Color.White.copy(alpha = 0.55f), radius = 7f,  center = star.center)
                    drawCircle(color = Color.White,                      radius = 3.5f, center = star.center)
                }

                StarVisualStatus.IN_PROGRESS -> {
                    drawCircle(color = stageColor.copy(alpha = glowAlpha * 0.18f), radius = 24f, center = star.center)
                    drawCircle(color = stageColor.copy(alpha = glowAlpha * 0.40f), radius = 15f, center = star.center)
                    drawCircle(color = StarInProgress.copy(alpha = glowAlpha),     radius = 9f,  center = star.center)
                    drawCircle(color = Color.White,                                 radius = 4.5f, center = star.center)
                }

                StarVisualStatus.COMPLETED -> {
                    withTransform({ translate(star.center.x, star.center.y) }) {
                        drawCircle(color = stageColor.copy(alpha = 0.10f), radius = 32f)
                        drawCircle(color = stageColor.copy(alpha = 0.28f), radius = 22f)
                        drawCircle(color = stageColor.copy(alpha = 0.65f), radius = 13f)
                        drawCircle(color = StarCompleted,                   radius = 8f)
                        drawCircle(color = Color.White,                     radius = 4f)
                    }
                }

                StarVisualStatus.HALF_COMPLETED -> {
                    drawCircle(color = Color.White.copy(alpha = 0.15f), radius = 16f, center = star.center)
                    drawCircle(color = StarLocked.copy(alpha = 0.45f),  radius = 11f, center = star.center)
                    drawArc(
                         color = stageColor.copy(alpha = 0.92f),
                        startAngle = -90f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(star.center.x - 11f, star.center.y - 11f),
                        size = Size(22f, 22f)
                    )
                    drawCircle(color = Color.White, radius = 3.5f, center = star.center)
                }
            }
        }
    }
}