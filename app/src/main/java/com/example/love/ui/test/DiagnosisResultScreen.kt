package com.example.love.ui.test

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.love.data.model.RelationshipStage

fun RelationshipStage.displayName(): String = when (this) {
    RelationshipStage.SPARK -> "🔥 Вспышка"
    RelationshipStage.LANDING -> "🌤 Приземление"
    RelationshipStage.TURBULENCE -> "⚡ Турбулентность"
    RelationshipStage.FOUNDATION -> "🏗 Фундамент"
    RelationshipStage.HARMONY -> "🌿 Гармония"
}

@Composable
fun DiagnosisResultScreen(
    stage: RelationshipStage,
    onSeeProgram: () -> Unit,
    isSolo: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Ваша стадия отношений",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stage.displayName(),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = if (isSolo)
                "Это ваш личный результат. Для точного анализа пригласите партнёра."
            else
                "Оба партнёра прошли тест. Результат рассчитан по среднему ваших ответов.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(40.dp))
        androidx.compose.material3.Button(
            onClick = onSeeProgram,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Программа развития")
        }
    }
}
