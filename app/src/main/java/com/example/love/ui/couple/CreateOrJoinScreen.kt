package com.example.love.ui.couple

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.love.ui.common.ErrorWithRetry

@Composable
fun CreateOrJoinScreen(
    onCreatePair: () -> Unit,
    onEnterInviteCode: () -> Unit,
    onTakeTestAlone: () -> Unit,
    errorMessage: String? = null,
    isLoading: Boolean = false,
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
            text = "Добро пожаловать",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Создайте пару, введите код приглашения или пройдите тест самостоятельно.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))

        if (errorMessage != null) {
            ErrorWithRetry(
                message = errorMessage,
                onRetry = onCreatePair
            )
        }

        Button(
            onClick = onCreatePair,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Создать пару")
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onEnterInviteCode,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ввести код приглашения")
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onTakeTestAlone,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Пока пройти тест самостоятельно")
        }
    }
}
