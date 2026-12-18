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
        ui.onNodeWithText("Количество кирпичиков").performTextInput("1")
        ui.onNodeWithText("Сохранить").performScrollTo().performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty() }
        ui.onNode(hasText("Открыть дом") and hasAnyAncestor(hasText(title))).performClick()
        ui.onNodeWithText("Добавить кирпичик").performClick()
        ui.onNodeWithText("Отмена").performClick()
        ui.onNodeWithText("0 из 1 · 0 %").assertExists()
        ui.onNodeWithText("Добавить кирпичик").performClick()
        ui.onNodeWithText("Добавить", substring = false).performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText("Завершена").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Добавить кирпичик").assertIsNotEnabled()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("1 из 1 · 100 %").assertExists()
        ui.onNodeWithText("К списку").performClick()
        ui.onNodeWithText(title).performTouchInput { swipeLeft() }
        ui.onNode(hasText("Удалить") and hasClickAction()).performClick()
        ui.waitUntil(5000) { ui.onAllNodesWithText(title).fetchSemanticsNodes().isEmpty() }
    }
}

