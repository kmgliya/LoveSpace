package com.example.love

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.love.data.repository.TestRepository
import com.example.love.navigation.AppNavGraph
import com.example.love.ui.theme.LoveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val data = intent?.data
        val inviteCodeFromDeepLink = data?.takeIf { it.host == "invite" }?.pathSegments?.firstOrNull()?.takeIf { it.isNotBlank() }
        val openDailyQuestion = data?.takeIf { it.host == "daily" } != null
        setContent {
            LoveTheme(darkTheme = true, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavGraph(
                        initialInviteCode = inviteCodeFromDeepLink,
                        openDailyQuestion = openDailyQuestion
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

// Это наш временный экран для проверки логики
@Composable
fun TestResultScreen() {
    // 1. Создаем фальшивые ответы, как будто пользователь прошел тест
    // 20 вопросов, на все ответил "4"
    val fakeAnswers = (1..20).associateWith { 4 }

    // 2. Вызываем нашу логику расчета
    val resultStage = TestRepository.calculateStage(fakeAnswers)

    // 3. Отображаем результат на экране
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Тестовый результат: \nВаша стадия: $resultStage")
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    LoveTheme {
        TestResultScreen()
    }
}
