package com.example.love.ui.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.love.ui.common.ErrorWithRetry
import com.example.love.ui.program.StarfieldBackground

private val Pink = Color(0xFFE8A0BF)
private val DarkBg = Color(0xFF0D0D1A)
private val CardBg = Color.White.copy(alpha = 0.05f)
private val FieldBg = Color.White.copy(alpha = 0.07f)

@Composable
fun LoginScreen(
    onLogin: (email: String, password: String) -> Unit,
    onNavigateToRegister: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    AuthScaffold(
        title = "Добро пожаловать",
        subtitle = "войдите, чтобы продолжить путь",
        modifier = modifier
    ) {
        AuthCard {
            AuthField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                keyboardType = KeyboardType.Email
            )
            Spacer(Modifier.height(12.dp))
            AuthField(
                value = password,
                onValueChange = { password = it },
                label = "Пароль",
                isPassword = true
            )
        }

        Spacer(Modifier.height(12.dp))

        if (errorMessage != null) {
            ErrorWithRetry(
                message = errorMessage,
                onRetry = { onLogin(email, password) }
            )
            Spacer(Modifier.height(8.dp))
        }

        AuthButton(
            text = if (isLoading) null else "Войти",
            isLoading = isLoading,
            enabled = email.isNotBlank() && password.isNotBlank() && !isLoading,
            onClick = { onLogin(email, password) }
        )

        Spacer(Modifier.height(12.dp))

        TextButton(onClick = onNavigateToRegister) {
            Text(
                "Нет аккаунта? Зарегистрироваться",
                color = Color.White.copy(alpha = 0.5f),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun RegisterScreen(
    onRegister: (email: String, password: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    val pwd = password.trim()
    val pwdConfirm = confirmPassword.trim()
    val canRegister = pwd.length >= 6 && pwd == pwdConfirm && email.isNotBlank()

    AuthScaffold(
        title = "Создать аккаунт",
        subtitle = "начните свой путь вместе",
        modifier = modifier
    ) {
        AuthCard {
            AuthField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                keyboardType = KeyboardType.Email
            )
            Spacer(Modifier.height(12.dp))
            AuthField(
                value = password,
                onValueChange = { password = it },
                label = "Пароль",
                isPassword = true,
                isError = password.isNotEmpty() && password.length < 6,
                supportingText = if (password.isNotEmpty() && password.length < 6)
                    "Минимум 6 символов" else null
            )
            Spacer(Modifier.height(12.dp))
            AuthField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Повторите пароль",
                isPassword = true,
                isError = confirmPassword.isNotEmpty() && pwd != pwdConfirm,
                supportingText = if (confirmPassword.isNotEmpty() && pwd != pwdConfirm)
                    "Пароли не совпадают" else null
            )
        }

        Spacer(Modifier.height(12.dp))

        if (errorMessage != null) {
            ErrorWithRetry(
                message = errorMessage,
                onRetry = { if (canRegister) onRegister(email, pwd) }
            )
            Spacer(Modifier.height(8.dp))
        }

        AuthButton(
            text = if (isLoading) null else "Зарегистрироваться",
            isLoading = isLoading,
            enabled = canRegister && !isLoading,
            onClick = { if (canRegister) onRegister(email, pwd) }
        )

        Spacer(Modifier.height(12.dp))

        TextButton(onClick = onNavigateToLogin) {
            Text(
                "Уже есть аккаунт? Войти",
                color = Color.White.copy(alpha = 0.5f),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// ==========================================================================================
// Переиспользуемые компоненты
// ==========================================================================================

@Composable
private fun AuthScaffold(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    val screenAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(700, easing = EaseInOutSine),
        label = "fadeIn"
    )
    LaunchedEffect(Unit) { visible = true }

    val infinite = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg)
            .alpha(screenAlpha)
    ) {
        StarfieldBackground()

        // Градиент снизу
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, DarkBg.copy(alpha = 0.95f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(1f))

            // Символ + заголовок
            Text(
                text = "✦",
                fontSize = 22.sp,
                color = Pink.copy(alpha = pulseAlpha),
                modifier = Modifier.padding(bottom = 10.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 1.sp),
                color = Color.White.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            content()

            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun AuthCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBg, RoundedCornerShape(20.dp))
            .padding(20.dp),
        content = content
    )
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    isError: Boolean = false,
    supportingText: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.White.copy(alpha = 0.5f)) },
        singleLine = true,
        isError = isError,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White.copy(alpha = 0.85f),
            focusedBorderColor = Pink,
            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
            errorBorderColor = Color(0xFFFF6B6B),
            cursorColor = Pink,
            focusedContainerColor = FieldBg,
            unfocusedContainerColor = FieldBg,
            errorContainerColor = FieldBg,
        ),
        shape = RoundedCornerShape(12.dp),
        supportingText = if (supportingText != null) {
            { Text(supportingText, color = Color(0xFFFF6B6B), fontSize = 12.sp) }
        } else null
    )
}

@Composable
private fun AuthButton(
    text: String?,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Pink,
            disabledContainerColor = Pink.copy(alpha = 0.3f)
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = Color(0xFF1A0A10)
            )
        } else {
            Text(
                text = text ?: "",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFF1A0A10)
            )
        }
    }
}