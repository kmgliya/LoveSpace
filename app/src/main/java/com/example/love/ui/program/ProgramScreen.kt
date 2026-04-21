package com.example.love.ui.program

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.data.model.DevelopmentProgram
import com.example.love.data.model.ProgramExercise
import com.example.love.data.model.RelationshipStage
import com.example.love.ui.test.displayName
import com.example.love.ui.theme.GradientPinkAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// Цвет текущей стадии
fun RelationshipStage.stageColor(): Color = when (this) {
    RelationshipStage.SPARK       -> Color(0xFFFF6B9D)
    RelationshipStage.LANDING     -> Color(0xFFA78BFA)
    RelationshipStage.TURBULENCE  -> Color(0xFFEF4444)
    RelationshipStage.FOUNDATION  -> Color(0xFF3B82F6)
    RelationshipStage.HARMONY     -> Color(0xFF14B8A6)
    else                          -> GradientPinkAccent
}

// Название созвездия стадии
fun RelationshipStage.constellationName(): String = when (this) {
    RelationshipStage.SPARK       -> "Близнецы ♊"
    RelationshipStage.LANDING     -> "Лира 🎵"
    RelationshipStage.TURBULENCE  -> "Феникс 🦅"
    RelationshipStage.FOUNDATION  -> "Орион ⚔️"
    RelationshipStage.HARMONY     -> "Лебедь 🦢"
    else                          -> "Созвездие ✦"
}

// Фон со звёздочками — переиспользуемый компонент
@Composable
fun StarfieldBackground(modifier: Modifier = Modifier) {
    val stars = remember {
        List(80) {
            Triple(
                Random.nextFloat(), // x
                Random.nextFloat(), // y
                Random.nextFloat() * 2.5f + 1f // radius
            )
        }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Reverse),
        label = "twinkle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        stars.forEachIndexed { i, (rx, ry, radius) ->
            val alpha = if (i % 3 == 0) {
                (0.2f + twinkle * 0.3f).coerceIn(0.1f, 0.6f)
            } else {
                0.2f + (i % 5) * 0.05f
            }
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = radius,
                center = Offset(rx * size.width, ry * size.height)
            )
        }
    }
}

@Composable
fun ProgramScreen(
    program: DevelopmentProgram,
    onBack: () -> Unit = {},
    onSaveProgress: (completed: List<Boolean>, allCompleted: Boolean) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val stageColor = program.fromStage.stageColor()
    val constellationName = program.fromStage.constellationName()

    val doneStates = rememberSaveable(program.fromStage, program.toStage) {
        mutableStateListOf<Boolean>().apply {
            repeat(program.exercises.size) { add(false) }
        }
    }

    var mainDecision by rememberSaveable(program.fromStage, program.toStage) {
        mutableStateOf("")
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
    ) {
        // --- ФОН ЗВЁЗДОЧКИ ---
        StarfieldBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // --- HEADER ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        tint = Color.White
                    )
                }
                Column {
                    Text(
                        text = "✦ $constellationName",
                        style = MaterialTheme.typography.labelMedium,
                        color = stageColor,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${program.fromStage.displayName()} → ${program.toStage.displayName()}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }

            // --- SCROLLABLE CONTENT ---
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Разделитель в стиле созвездий
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Box(Modifier.weight(1f).height(1.dp).background(stageColor.copy(alpha = 0.3f)))
                    Text(
                        text = "  ✦  ",
                        color = stageColor,
                        fontSize = 12.sp
                    )
                    Box(Modifier.weight(1f).height(1.dp).background(stageColor.copy(alpha = 0.3f)))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Выполняйте практики вместе.\nЗажигайте звёзды вашего пути.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 32.dp)
                )

                Spacer(modifier = Modifier.height(40.dp))

                // --- ЗИГЗАГ ЗВЁЗД ---
                program.exercises.forEachIndexed { index, exercise ->
                    val isDone = doneStates.getOrNull(index) ?: false
                    val nextIsDone = doneStates.getOrNull(index + 1) ?: false

                    // Зигзаг: чётные — левее, нечётные — правее
                    val horizontalOffset = if (index % 2 == 0) (-60).dp else 60.dp

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.offset(x = horizontalOffset)) {
                            StarPoint(
                                index = index + 1,
                                exercise = exercise,
                                isDone = isDone,
                                stageColor = stageColor,
                                hint = hintForExercise(program.fromStage, index, exercise),
                                onToggle = { checked ->
                                    if (index < doneStates.size) doneStates[index] = checked
                                }
                            )
                        }
                    }

                    // Линия между звёздами
                    if (index < program.exercises.size - 1) {
                        AnimatedConnectorLine(
                            active = isDone && nextIsDone,
                            stageColor = stageColor,
                            // Наклон линии зависит от зигзага
                            toRight = index % 2 == 0
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // --- БОРТОВОЙ ЖУРНАЛ ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.04f)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, stageColor.copy(alpha = 0.2f)
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "✦",
                                color = stageColor,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Бортовой журнал",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = mainDecision,
                            onValueChange = { mainDecision = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    "Запишите главное озарение этого этапа...",
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.3f)
                                )
                            },
                            minLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = stageColor.copy(alpha = 0.5f),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = stageColor
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        // --- КНОПКА ВНИЗУ ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Button(
                onClick = {
                    // Проверяем прогресс прямо в момент нажатия,
                    // с учётом всех текущих нажатых звёзд.
                    val completed = doneStates.toList()
                    val allCompleted = completed.all { it }
                    onSaveProgress(completed, allCompleted)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = stageColor),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Text(
                    "Сохранить прогресс",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
fun StarPoint(
    index: Int,
    exercise: ProgramExercise,
    isDone: Boolean,
    stageColor: Color,
    hint: String?,
    onToggle: (Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    var isPressing by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "glow_$index")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1500 + index * 200), RepeatMode.Reverse),
        label = "glow"
    )

    // Анимация появления звезды при выполнении
    val starScale by animateFloatAsState(
        targetValue = if (isDone) 1f else 0.85f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(160.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(80.dp)
                .scale(if (isPressing) 0.85f else starScale)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    scope.launch {
                        isPressing = true
                        delay(100)
                        onToggle(!isDone)
                        isPressing = false
                    }
                }
        ) {
            // Свечение вокруг выполненной звезды
            if (isDone) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .alpha(glowAlpha)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    stageColor.copy(alpha = 0.5f),
                                    Color.Transparent
                                )
                            ),
                            CircleShape
                        )
                )
            }

            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = if (isDone) stageColor else Color.White.copy(alpha = 0.25f)
            )

            // Номер
            Text(
                text = index.toString(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                color = if (isDone) stageColor else Color.White.copy(alpha = 0.4f),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = exercise.title,
            style = MaterialTheme.typography.bodySmall,
            color = if (isDone) Color.White else Color.White.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            fontWeight = if (isDone) FontWeight.SemiBold else FontWeight.Normal
        )

        AnimatedVisibility(
            visible = isDone && hint != null,
            enter = fadeIn() + expandVertically()
        ) {
            if (hint != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = stageColor.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, stageColor.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.padding(10.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedConnectorLine(
    active: Boolean,
    stageColor: Color,
    toRight: Boolean
) {
    val lineProgress by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(600),
        label = "line"
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        val startX = size.width / 2 + (if (toRight) -60.dp.toPx() else 60.dp.toPx())
        val endX = size.width / 2 + (if (toRight) 60.dp.toPx() else -60.dp.toPx())
        val currentEndX = startX + (endX - startX) * lineProgress

        drawLine(
            color = if (active) stageColor.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.15f),
            start = Offset(startX, 0f),
            end = Offset(currentEndX, size.height),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

private fun hintForExercise(stage: RelationshipStage, index: Int, exercise: ProgramExercise): String? {
    return when (stage) {
        RelationshipStage.SPARK -> when (index) {
            0 -> "Спросите друг друга: что для тебя сейчас самое важное, о чём давно хотелось поговорить?"
            1 -> "Подумайте: какие качества партнёра помогают вам чувствовать себя любимыми?"
            2 -> "Как вы поймёте, что отношения через год «удачные» для каждого из вас?"
            3 -> "После пересказа задайте вопрос: я правильно понял(а) твои чувства?"
            4 -> "Выберите цель, которая делает вас ближе, а не только выгодной в быту."
            else -> null
        }
        RelationshipStage.LANDING -> when (index) {
            0 -> "Пройдите список границ полностью и договоритесь, где вы оба чувствуете себя ок."
            1 -> "После викторины выберите 1–2 неожиданных ответа и спокойно их обсудите без спора."
            2 -> "Не планируйте «идеальный день» — просто наблюдайте, как вы ведёте себя в быту вместе."
            3 -> "Каждый называет 3 вещи, которые иногда раздражают, и 3 вещи, которые очень цените."
            4 -> "Сопоставьте ожидания и реальность и выберите 1 маленькое изменение, которое можете сделать уже сейчас."
            else -> null
        }
        RelationshipStage.TURBULENCE -> when (index) {
            0 -> "Не ищите виноватого — обсуждайте только свои чувства и потребности."
            1 -> "Сформулируйте фразу: «Мы ссоримся по правилам, а не как придётся»."
            2 -> "Сравните карты триггеров и отметьте 1–2 общих «красных флажка», с которыми будете аккуратнее."
            3 -> "Прочитайте письма вслух только когда оба готовы — без обвинений, только про чувства."
            4 -> "Закрепите ритуал примирения: повторите его минимум 3 раза после разных конфликтов."
            else -> null
        }
        RelationshipStage.FOUNDATION -> when (index) {
            0 -> "Сформулируйте контракт так, чтобы каждый пункт был понятен и выполним для вас обоих."
            1 -> "В конце недели обсудите, какие дела перегружают одного из вас, и перераспределите нагрузку."
            2 -> "Запишите выводы по деньгам в одном месте, чтобы к ним можно было вернуться через месяц."
            3 -> "Сделайте карту мечты видимой: повесьте её или держите в общем цифровом доступе."
            4 -> "Каждый день благодарности начинайте с фразы «Сегодня я благодарен(на) тебе за…»."
            else -> null
        }
        RelationshipStage.HARMONY -> when (index) {
            0 -> "Запишите не только тёплые моменты, но и то, что вы уже прошли вместе как команда."
            1 -> "Не спорьте с ответами друг друга — задача в том, чтобы услышать и понять глубину мыслей."
            2 -> "Сформулируйте манифест максимум на 5–7 предложений, чтобы к нему легко возвращаться."
            3 -> "Выберите дату ритуала, которая уже кажется «вашей» — и сразу отметьте её в календаре."
            4 -> "Добавьте в письма себе и партнёру по одному напоминанию: чего вы не хотите забыть о вас."
            else -> null
        }
        else -> null
    }
}