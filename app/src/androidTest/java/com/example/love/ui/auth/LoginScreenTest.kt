package com.example.love.ui.auth

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.love.ui.theme.LoveTheme
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_showsTitleAndButton() {
        composeTestRule.setContent {
            LoveTheme(darkTheme = true, dynamicColor = false) {
                LoginScreen(
                    onLogin = { _, _ -> },
                    onNavigateToRegister = { },
                    isLoading = false,
                    errorMessage = null
                )
            }
        }
        composeTestRule.onNodeWithText("Вход").assertExists()
        composeTestRule.onNodeWithText("Войти").assertExists()
    }

    @Test
    fun loginScreen_hasRegisterLink() {
        composeTestRule.setContent {
            LoveTheme(darkTheme = true, dynamicColor = false) {
                LoginScreen(
                    onLogin = { _, _ -> },
                    onNavigateToRegister = { },
                    isLoading = false,
                    errorMessage = null
                )
            }
        }
        composeTestRule.onNodeWithText("Нет аккаунта? Зарегистрироваться").assertExists()
    }
}
