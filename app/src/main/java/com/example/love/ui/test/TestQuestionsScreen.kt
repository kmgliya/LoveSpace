package com.example.love.ui.test

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.data.model.TestQuestion
import com.example.love.ui.program.StarfieldBackground

private val Pink = Color(0xFFE8A0BF)
private val DarkBg = Color(0xFF0D0D1A)

@Composable
fun TestQuestionsScreen(
    questions: List<TestQuestion>,
    onComplete: (Map<Int, Int>) -> Unit,
    modifier: Modifier = Modifier
) {
    var answers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    val listState = rememberLazyListState()
    val progress by remember {
        derivedStateOf {
            if (questions.isEmpty()) 1f else answers.size.toFloat() / questions.size
        }
    }
    val allAnswered = answers.size == questions.size

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        StarfieldBackground()

        Column(modifier = Modifier.fillMaxSize()) {

            // Шапка с прогрессом
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DarkBg, Color.Transparent)
                        )
                    )
                    .padding(horizontal = 24.dp)
                    .padding(top = 20.dp, bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "✦ Диагностика",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "${answers.size} / ${questions.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Pink.copy(alpha = 0.8f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Прогресс-бар
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Pink.copy(alpha = 0.6f), Pink)
                                )
                            )
                    )
                }
            }

            // Список вопросов
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(questions, key = { it.id }) { q ->
                    QuestionCard(
                        question = q,
                        selectedValue = answers[q.id],
                        onSelect = { idx -> answers = answers + (q.id to idx) }
                    )
                }
                item { Spacer(Modifier.height(8.dp)) }
            }

            // Кнопка внизу
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, DarkBg.copy(alpha = 0.98f))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Button(
                    onClick = { onComplete(answers) },
                    enabled = allAnswered,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Pink,
                        disabledContainerColor = Pink.copy(alpha = 0.25f)
                    )
                ) {
                    Text(
                        text = if (allAnswered) "Завершить тест" else "Ответьте на все вопросы",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (allAnswered) Color(0xFF1A0A10) else Color.White.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestionCard(
    question: TestQuestion,
    selectedValue: Int?,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = if (selectedValue != null) Pink.copy(alpha = 0.3f)
                else Color.White.copy(alpha = 0.07f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = "${question.id}. ${question.text}",
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = Color.White,
            lineHeight = 22.sp
        )

        Spacer(Modifier.height(12.dp))

        question.options.forEachIndexed { index, option ->
            val isSelected = selectedValue == index
            val interactionSource = remember { MutableInteractionSource() }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) Pink.copy(alpha = 0.12f)
                        else Color.Transparent
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onSelect(index) }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Кастомный радио-кружок
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .border(
                            width = 1.5.dp,
                            color = if (isSelected) Pink else Color.White.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(50)
                        )
                        .padding(3.dp)
                        .background(
                            color = if (isSelected) Pink else Color.Transparent,
                            shape = RoundedCornerShape(50)
                        )
                )

                Text(
                    text = option.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.65f),
                    lineHeight = 20.sp
                )
            }

            if (index < question.options.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = Color.White.copy(alpha = 0.05f)
                )
            }
        }
    }
}