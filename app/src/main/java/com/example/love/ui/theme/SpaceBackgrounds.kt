package com.example.love.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MeteorsBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Ночное небо
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(NightSkyTop, NightSkyMid, NightSkyBottom)
                )
            )

            // Несколько метеоров диагональными линиями
            val meteors = listOf(
                Offset(size.width * 0.1f, size.height * 0.2f) to Offset(size.width * 0.4f, size.height * 0.05f),
                Offset(size.width * 0.7f, size.height * 0.1f) to Offset(size.width * 0.95f, size.height * 0.0f),
                Offset(size.width * 0.2f, size.height * 0.6f) to Offset(size.width * 0.55f, size.height * 0.35f),
                Offset(size.width * 0.8f, size.height * 0.7f) to Offset(size.width * 1.1f, size.height * 0.45f)
            )
            meteors.forEachIndexed { index, (start, end) ->
                val alpha = if (index % 2 == 0) 0.55f else 0.35f
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0f),
                            StarBright.copy(alpha = alpha)
                        ),
                        startX = start.x,
                        endX = end.x
                    ),
                    start = start,
                    end = end,
                    strokeWidth = 4f
                )
            }
        }
        Box(modifier = Modifier.fillMaxSize(), content = content)
    }
}

@Composable
fun PlanetsAndMoonBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(NightSkyMid, NightSkyBottom)
                )
            )

            // Большая "планета" внизу слева
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SoftBlue.copy(alpha = 0.9f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 1.1f),
                    radius = size.width * 0.5f
                ),
                center = Offset(size.width * 0.1f, size.height * 1.1f),
                radius = size.width * 0.5f
            )

            // Меньшая планета справа
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GradientPurpleEnd.copy(alpha = 0.9f), Color.Transparent),
                    center = Offset(size.width * 1.05f, size.height * 0.2f),
                    radius = size.width * 0.35f
                ),
                center = Offset(size.width * 1.05f, size.height * 0.2f),
                radius = size.width * 0.35f
            )

            // Полумесяц луны сверху
            val moonCenter = Offset(size.width * 0.2f, size.height * 0.1f)
            val moonRadius = size.width * 0.12f
            drawCircle(
                color = StarBright.copy(alpha = 0.9f),
                radius = moonRadius,
                center = moonCenter
            )
            drawCircle(
                color = NightSkyTop,
                radius = moonRadius * 0.85f,
                center = moonCenter + Offset(moonRadius * 0.35f, moonRadius * 0.1f)
            )
        }
        Box(modifier = Modifier.fillMaxSize(), content = content)
    }
}

@Composable
fun CometsBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(NightSkyTop, NightSkyBottom)
                )
            )

            // Пара комет с хвостами
            fun drawComet(center: Offset, angleDeg: Float, length: Float) {
                val angleRad = Math.toRadians(angleDeg.toDouble())
                val dx = (cos(angleRad) * length).toFloat()
                val dy = (sin(angleRad) * length).toFloat()
                val tailEnd = Offset(center.x - dx, center.y - dy)

                // Хвост
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            StarBright.copy(alpha = 0f),
                            StarBright.copy(alpha = 0.7f)
                        ),
                        startX = tailEnd.x,
                        endX = center.x
                    ),
                    start = tailEnd,
                    end = center,
                    strokeWidth = 5f
                )

                // Ядро
                drawCircle(
                    color = HeartPink.copy(alpha = 0.85f),
                    radius = 10f,
                    center = center
                )

                // Лёгкое свечение вокруг
                drawCircle(
                    color = HeartPink.copy(alpha = 0.25f),
                    radius = 22f,
                    center = center,
                    style = Stroke(width = 3f)
                )
            }

            drawComet(
                center = Offset(size.width * 0.75f, size.height * 0.25f),
                angleDeg = -30f,
                length = size.width * 0.3f
            )
            drawComet(
                center = Offset(size.width * 0.2f, size.height * 0.7f),
                angleDeg = -45f,
                length = size.width * 0.25f
            )
        }
        Box(modifier = Modifier.fillMaxSize(), content = content)
    }
}

