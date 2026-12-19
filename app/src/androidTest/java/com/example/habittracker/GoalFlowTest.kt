package com.example.habittracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import java.util.UUID

class GoalFlowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun buildHouseAfterConfirmationAndReopenFromList() {
        val title = "Дом " + UUID.randomUUID().toString().take(6)
        ui.onNodeWithContentDescription("Добавить цель").performClick()
        ui.onNodeWithText("Название").performTextInput(title)
        ui.onNodeWithText("Количество кирпичиков").performTextInput("2")
        ui.onNodeWithContentDescription("Свой цвет").performScrollTo().performTouchInput { longClick() }
        ui.onNodeWithText("Выбрать цвет").performScrollTo().performClick()
        ui.onNodeWithText("Высокий").performScrollTo().performClick()
        ui.onNodeWithText("Сохранить").performScrollTo().performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty() }
        val inCard = hasAnyAncestor(hasText(title))
        ui.onNode(hasText("+ Кирпичик") and inCard).performClick()
        ui.onNodeWithText("Добавить").performClick()
        ui.waitUntil(5000) {
            ui.onAllNodesWithText("1 из 2 кирпичей · 50 %").fetchSemanticsNodes().isNotEmpty()
        }
        ui.onNode(hasText("Открыть дом") and hasAnyAncestor(hasText(title))).performClick()
        ui.onNodeWithText("Добавить кирпичик").performClick()
        ui.onNodeWithText("Отмена").performClick()
        ui.onNodeWithText("1 из 2 · 50 %").assertExists()
        ui.onNodeWithText("Добавить кирпичик").performClick()
        ui.onNodeWithText("Добавить", substring = false).performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Завершена").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Добавить кирпичик").assertIsNotEnabled()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("2 из 2 · 100 %").assertExists()
        ui.onNodeWithText("К списку").performClick()
        ui.onNodeWithText(title).performTouchInput { swipeLeft() }
        ui.onNode(hasText("Удалить") and hasClickAction()).performClick()
        ui.onNodeWithText("Отменить").performClick()
        ui.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(title))
        ui.onNodeWithText(title).performTouchInput { swipeLeft() }
        ui.onNode(hasText("Удалить") and hasClickAction()).performClick()
        ui.onNodeWithText("Отменить").assertExists()
        ui.waitUntil(15000) { ui.onAllNodesWithText("Отменить").fetchSemanticsNodes().isEmpty() }
        ui.waitUntil(5000) { ui.onAllNodesWithText(title).fetchSemanticsNodes().isEmpty() }
    }
}
