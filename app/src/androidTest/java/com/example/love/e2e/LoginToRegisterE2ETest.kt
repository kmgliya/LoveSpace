package com.example.love.e2e

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.love.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * E2E: экран входа → переход на регистрацию → назад → снова экран входа.
 */
@RunWith(AndroidJUnit4::class)
class LoginToRegisterE2ETest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun loginScreen_toRegister_andBack() {
        // Ждём появления экрана входа (после сплэша)
        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            try {
                composeTestRule.onNodeWithText("Вход").assertExists()
                true
            } catch (_: Throwable) {
                false
            }
        }
        composeTestRule.onNodeWithText("Вход").assertExists()
        composeTestRule.onNodeWithText("Нет аккаунта? Зарегистрироваться").performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            try {
                composeTestRule.onNodeWithText("Зарегистрироваться").assertExists()
                true
            } catch (_: Throwable) {
                false
            }
        }
        composeTestRule.onNodeWithText("Уже есть аккаунт? Войти").performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            try {
                composeTestRule.onNodeWithText("Вход").assertExists()
                true
            } catch (_: Throwable) {
                false
            }
        }
        composeTestRule.onNodeWithText("Вход").assertExists()
    }
}
