package com.example.love.ui.progress

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.love.data.model.StageProgress

@Composable
fun StageJourneyItem(
    stageProgress: StageProgress,
    isCurrent: Boolean,
    isCompleted: Boolean,
    isFuture: Boolean,
    modifier: Modifier = Modifier,
    onClick: ((com.example.love.data.model.RelationshipStage) -> Unit)? = null
) {
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val borderColor by animateColorAsState(
        targetValue = when {
            isCurrent -> MaterialTheme.colorScheme.primary
            isCompleted -> Color(0xFF22C55E)
            else -> Color.Transparent
        },
        label = "borderColor"
    )

    val alpha = if (isFuture) 0.4f else 1f
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .alpha(alpha)
            .then(
                if (!isFuture && onClick != null) {
                    // В некоторых версиях Compose новый clickable требует IndicationNodeFactory в LocalIndication.
                    // Этот overload безопасно принимает Indication напрямую и не крашится на PlatformRipple.
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onClick(stageProgress.stage) }
                } else {
                    Modifier
                }
            )
            .background(baseColor, RoundedCornerShape(16.dp))
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(2.dp, borderColor, RoundedCornerShape(16.dp))
                } else Modifier
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${stageProgress.stage.emoji} ${stageProgress.stage.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stageProgress.stage.constellationName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                when {
                    isCompleted -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Пройдено",
                                tint = Color(0xFF22C55E)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Пройдено", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    isCurrent -> {
                        Text(
                            "Вы здесь",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    isFuture -> {
                        Text(
                            "В будущем",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!isFuture) {
                // ← ИСПРАВЛЕНО: новый API — прогресс через лямбду
                LinearProgressIndicator(
                    progress = { stageProgress.progressPercent },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stageProgress.completedCount} из ${stageProgress.totalCount} звёзд",
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Стадия заблокирована",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Стадия ещё не открыта", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}