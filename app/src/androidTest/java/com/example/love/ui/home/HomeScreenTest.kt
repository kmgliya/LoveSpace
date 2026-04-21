package com.example.love.ui.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.love.ui.theme.LoveTheme
import org.junit.Rule
import org.junit.Test

/**
 * UI-тесты главного экрана: наличие блоков и кнопок.
 */
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val minimalState = HomeViewModel.HomeUiState(
        isLoading = false,
        errorMessage = null,
        stage = null,
        inviteCode = null,
        hasPartner = false,
        partnerMoodToday = null,
        totalTasks = 0,
        completedTasks = 0,
        withinStagePercent = 0,
        progressToStage4Percent = 0,
        motivatingMessage = null,
        todayTaskTitle = null,
        todayTaskDescription = null,
        primaryCta = HomeViewModel.PrimaryCta.TAKE_TEST
    )

    @Test
    fun homeScreen_showsLoveSpaceAndPathBlock() {
        composeTestRule.setContent {
            LoveTheme(darkTheme = true, dynamicColor = false) {
                HomeScreen(
                    state = minimalState,
                    onPrimaryAction = { },
                    onOpenTodayTask = { },
                    onOpenPartnerCode = { },
                    onMoodSelected = { },
                    onProgress = { },
                    onOpenWidget = { },
                    onOpenDateCalendar = { },
                    onDailyQuestion = { },
                    onRetest = { },
                    onLeaveCouple = { },
                    onRetry = null,
                    isOnline = true
                )
            }
        }
        composeTestRule.onNodeWithText("LoveSpace").assertExists()
        composeTestRule.onNodeWithText("ВАШ ПУТЬ ПАРЫ").assertExists()
    }

    @Test
    fun homeScreen_showsPrimaryButton() {
        composeTestRule.setContent {
            LoveTheme(darkTheme = true, dynamicColor = false) {
                HomeScreen(
                    state = minimalState,
                    onPrimaryAction = { },
                    onOpenTodayTask = { },
                    onOpenPartnerCode = { },
                    onMoodSelected = { },
                    onProgress = { },
                    onOpenWidget = { },
                    onOpenDateCalendar = { },
                    onDailyQuestion = { },
                    onRetest = { },
                    onLeaveCouple = { },
                    onRetry = null,
                    isOnline = true
                )
            }
        }
        composeTestRule.onNodeWithText("Пройти тест").assertIsDisplayed()
    }
}
