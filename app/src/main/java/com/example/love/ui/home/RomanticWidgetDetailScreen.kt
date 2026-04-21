package com.example.love.ui.home

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.love.ui.common.ErrorWithRetry
import com.example.love.ui.theme.GradientPinkAccent
import com.example.love.ui.theme.GradientPurpleEnd
import com.example.love.ui.theme.GradientPurpleStart
import com.example.love.widget.LoveRomanticWidgetProvider
import com.example.love.widget.RomanticWidgetPrefs
import androidx.compose.ui.graphics.toArgb

enum class RomanticWidgetType {
    Calendar,
    Jar,
    Goal,
    Question
}

private enum class WallpaperTarget {
    HOME,
    LOCK
}

@Composable
fun RomanticWidgetDetailScreen(
    type: RomanticWidgetType,
    onBack: () -> Unit,
    onOpenDailyQuestion: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var wallpaperError by remember { mutableStateOf<String?>(null) }

    var calendarTitle by remember { mutableStateOf("") }
    var calendarDate by remember { mutableStateOf("") }
    var jarText by remember { mutableStateOf("") }
    var goalText by remember { mutableStateOf("") }
    var goalStep by remember { mutableStateOf("") }
    var questionText by remember { mutableStateOf("") }

    LaunchedEffect(type) {
        calendarTitle = RomanticWidgetPrefs.getCalendarTitle(context)
        calendarDate = RomanticWidgetPrefs.getCalendarDate(context)
        jarText = RomanticWidgetPrefs.getJarText(context)
        goalText = RomanticWidgetPrefs.getGoalText(context)
        goalStep = RomanticWidgetPrefs.getGoalStep(context)
        questionText = RomanticWidgetPrefs.getQuestionText(context)
    }

    val (title, subtitle, description) = when (type) {
        RomanticWidgetType.Calendar -> Triple(
            "Календарь свиданий",
            "Ближайший вечер только для вас двоих",
            "Запишите дату и время вашего следующего свидания, чтобы оно всегда было перед глазами."
        )
        RomanticWidgetType.Jar -> Triple(
            "Банка нежности",
            "Тёплые слова друг другу",
            "Сохраните самые важные слова партнёра — они будут согревать каждый раз, когда вы смотрите на экран."
        )
        RomanticWidgetType.Goal -> Triple(
            "Общая цель",
            "Маленькие шаги к мечте",
            "Напоминание о вашей общей мечте и следующем шаге, который вы делаете вместе."
        )
        RomanticWidgetType.Question -> Triple(
            "Вопрос дня",
            "Один вопрос, чтобы стать ближе",
            "Ответьте на него вдвоём, а затем закрепите как небольшое напоминание на экране."
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Романтический виджет",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Что показывать на виджете на главном экране",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (type) {
            RomanticWidgetType.Calendar -> {
                OutlinedTextField(
                    value = calendarTitle,
                    onValueChange = { calendarTitle = it },
                    label = { Text("Название, например: Свидание") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GradientPinkAccent,
                        focusedLabelColor = GradientPinkAccent,
                        cursorColor = GradientPinkAccent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = calendarDate,
                    onValueChange = { calendarDate = it },
                    label = { Text("Дата и время, например: 15 марта, 19:00") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GradientPinkAccent,
                        focusedLabelColor = GradientPinkAccent,
                        cursorColor = GradientPinkAccent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
            RomanticWidgetType.Jar -> OutlinedTextField(
                value = jarText,
                onValueChange = { jarText = it },
                label = { Text("Тёплые слова") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GradientPinkAccent,
                    focusedLabelColor = GradientPinkAccent,
                    cursorColor = GradientPinkAccent,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )
            RomanticWidgetType.Goal -> {
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it },
                    label = { Text("Общая цель или мечта") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GradientPinkAccent,
                        focusedLabelColor = GradientPinkAccent,
                        cursorColor = GradientPinkAccent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = goalStep,
                    onValueChange = { goalStep = it },
                    label = { Text("Следующий шаг") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GradientPinkAccent,
                        focusedLabelColor = GradientPinkAccent,
                        cursorColor = GradientPinkAccent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
            RomanticWidgetType.Question -> OutlinedTextField(
                value = questionText,
                onValueChange = { questionText = it },
                label = { Text("Вопрос или напоминание") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GradientPinkAccent,
                    focusedLabelColor = GradientPinkAccent,
                    cursorColor = GradientPinkAccent,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                when (type) {
                    RomanticWidgetType.Calendar -> RomanticWidgetPrefs.setCalendar(context, calendarTitle, calendarDate)
                    RomanticWidgetType.Jar -> RomanticWidgetPrefs.setJarText(context, jarText)
                    RomanticWidgetType.Goal -> RomanticWidgetPrefs.setGoal(context, goalText, goalStep)
                    RomanticWidgetType.Question -> RomanticWidgetPrefs.setQuestionText(context, questionText)
                }
                LoveRomanticWidgetProvider.requestUpdateAll(context)
                Toast.makeText(context, "Сохранено. Добавьте виджет: долгое нажатие на рабочий стол → Виджеты → Love", Toast.LENGTH_LONG).show()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = GradientPinkAccent)
        ) {
            Text("Сохранить для виджета")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Или сделать обои для вас двоих:",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        if (wallpaperError != null) {
            ErrorWithRetry(
                message = wallpaperError!!,
                onRetry = { wallpaperError = null }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                wallpaperError = null
                setRomanticWallpaper(context, "$title\n$subtitle", WallpaperTarget.HOME)
                    .onSuccess {
                        Toast.makeText(context, "Обои установлены на главный экран", Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { wallpaperError = "Не удалось установить обои. Попробуйте ещё раз." }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = GradientPinkAccent)
        ) {
            Text("На главный экран")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                wallpaperError = null
                setRomanticWallpaper(context, "$title\n$subtitle", WallpaperTarget.LOCK)
                    .onSuccess {
                        Toast.makeText(context, "Обои установлены на экран блокировки", Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { wallpaperError = "Не удалось установить обои. Попробуйте ещё раз." }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("На экран блокировки")
        }

        if (type == RomanticWidgetType.Question && onOpenDailyQuestion != null) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onOpenDailyQuestion,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Открыть вопрос дня")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Назад")
        }
    }
}

private fun setRomanticWallpaper(
    context: Context,
    text: String,
    target: WallpaperTarget
): Result<Unit> {
    val wm = WallpaperManager.getInstance(context)
    val metrics = context.resources.displayMetrics
    val width = metrics.widthPixels.takeIf { it > 0 } ?: 1080
    val height = metrics.heightPixels.takeIf { it > 0 } ?: 1920

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Background gradient (Android API for use outside Compose)
    val bgPaint = Paint()
    val gradient = android.graphics.LinearGradient(
        0f, 0f, 0f, height.toFloat(),
        intArrayOf(
            GradientPurpleStart.toArgb(),
            GradientPurpleEnd.toArgb()
        ),
        null,
        android.graphics.Shader.TileMode.CLAMP
    )
    bgPaint.shader = gradient
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // Text
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = GradientPinkAccent.toArgb()
        textSize = 48f
        textAlign = Paint.Align.CENTER
    }

    val lines = text.split("\n")
    val lineHeight = 64f
    var y = height / 2f - (lines.size - 1) * lineHeight / 2f

    val bounds = Rect()
    for (line in lines) {
        textPaint.getTextBounds(line, 0, line.length, bounds)
        canvas.drawText(line, width / 2f, y, textPaint)
        y += lineHeight
    }

    val flags = when (target) {
        WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
        WallpaperTarget.LOCK ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                WallpaperManager.FLAG_LOCK
            } else {
                WallpaperManager.FLAG_SYSTEM
            }
    }

    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            wm.setBitmap(bitmap, null, true, flags)
        } else {
            @Suppress("DEPRECATION")
            wm.setBitmap(bitmap)
        }
    }
}

