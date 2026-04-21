package com.example.love.ui.progress

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.love.ui.theme.GradientPinkAccent
import com.example.love.ui.theme.GradientPurpleEnd
import com.example.love.ui.theme.GradientPurpleStart

@Composable
fun RelationsGarden(
    progress: Float,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(160.dp)
        .padding(horizontal = 8.dp)
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "gardenProgress"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
            val w = size.width
            val h = size.height

            // земля
            drawLine(
                color = GradientPurpleEnd.copy(alpha = 0.5f),
                start = Offset(0f, h * 0.8f),
                end = Offset(w, h * 0.8f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )

            // ствол
            val stemHeight = h * (0.15f + 0.45f * animatedProgress)
            drawLine(
                color = GradientPurpleStart,
                start = Offset(w / 2f, h * 0.8f),
                end = Offset(w / 2f, h * 0.8f - stemHeight),
                strokeWidth = 10f,
                cap = StrokeCap.Round
            )

            // листья / крона в зависимости от стадии
            if (animatedProgress > 0.1f) {
                val branchY = h * 0.8f - stemHeight * 0.6f
                val branchLength = w * 0.16f * animatedProgress
                drawLine(
                    color = GradientPinkAccent,
                    start = Offset(w / 2f, branchY),
                    end = Offset(w / 2f - branchLength, branchY - 20f),
                    strokeWidth = 8f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = GradientPinkAccent,
                    start = Offset(w / 2f, branchY),
                    end = Offset(w / 2f + branchLength, branchY - 20f),
                    strokeWidth = 8f,
                    cap = StrokeCap.Round
                )
            }

            if (animatedProgress >= 0.9f) {
                // пышная крона
                val radius = h * 0.22f
                drawCircle(
                    color = GradientPinkAccent.copy(alpha = 0.9f),
                    radius = radius,
                    center = Offset(w / 2f, h * 0.8f - stemHeight - radius * 0.4f)
                )
            }
        }
    }
}

