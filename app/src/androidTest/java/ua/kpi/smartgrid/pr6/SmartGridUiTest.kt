package ua.kpi.smartgrid.pr6

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import ua.kpi.smartgrid.pr6.pz25.Pz25CalculatorUi
import ua.kpi.smartgrid.pr6.pz25.SmartGridCalculator

class SmartGridUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun syncCalculation_displaysExpectedResult() {
        val mockCalculator = object : SmartGridCalculator() {
            override fun calculateEffectivePower(voltageV: Double, currentA: Double, lossPercent: Double): Double = 12.50
        }

        composeRule.setContent {
            Pz25CalculatorUi("Тест Smart Grid", mockCalculator, isAsync = false)
        }

        composeRule.onNodeWithTag("voltage_input").performTextInput("220")
        composeRule.onNodeWithTag("current_input").performTextInput("60")
        composeRule.onNodeWithTag("loss_input").performTextInput("5")
        composeRule.onNodeWithTag("calc_button").performClick()

        composeRule.onNodeWithTag("result_text").assertIsDisplayed()
        composeRule.onNodeWithTag("result_text").assertTextContains("12", substring = true)
    }

    @Test
    fun emptyFields_doNotShowResult() {
        composeRule.setContent {
            Pz25CalculatorUi("Тест порожніх полів", SmartGridCalculator(), isAsync = false)
        }

        composeRule.onNodeWithTag("calc_button").performClick()
        composeRule.onNodeWithTag("result_text").assertDoesNotExist()
    }

    @Test
    fun asyncCalculation_completesAndDisplaysResult() {
        composeRule.setContent {
            Pz25CalculatorUi("Асинхронний тест", SmartGridCalculator(), isAsync = true)
        }

        composeRule.onNodeWithTag("voltage_input").performTextInput("400")
        composeRule.onNodeWithTag("current_input").performTextInput("25")
        composeRule.onNodeWithTag("loss_input").performTextInput("0")
        composeRule.onNodeWithTag("calc_button").performClick()

        composeRule.waitUntil(timeoutMillis = 3000L) {
            composeRule.onAllNodesWithTag("result_text").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("result_text").assertTextContains("10", substring = true)
    }
}