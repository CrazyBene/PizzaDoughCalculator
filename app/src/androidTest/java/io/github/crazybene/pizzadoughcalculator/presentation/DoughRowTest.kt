package io.github.crazybene.pizzadoughcalculator.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import io.github.crazybene.pizzadoughcalculator.R
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorState
import io.github.crazybene.pizzadoughcalculator.domain.Dough
import io.github.crazybene.pizzadoughcalculator.ui.theme.PizzaDoughCalculatorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DoughRowTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val deleteLabel =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.delete_dough_row)

    private var state by mutableStateOf(
        CalculatorState(doughRows = listOf(Dough(weight = 300, amount = 1), Dough(weight = 500, amount = 2))),
    )

    @Test
    fun deletingFirstRowKeepsSecondRow() {
        showCalculator()

        composeRule.onAllNodesWithContentDescription(deleteLabel)[0].performClick()
        composeRule.waitForIdle()

        assertEquals(listOf(Dough(weight = 500, amount = 2)), state.doughRows)
        composeRule.onAllNodesWithText("500").assertCountEquals(1)
        composeRule.onAllNodesWithText("300").assertCountEquals(0)
    }

    @Test
    fun deletingSecondRowKeepsFirstRow() {
        showCalculator()

        composeRule.onAllNodesWithContentDescription(deleteLabel)[1].performClick()
        composeRule.waitForIdle()

        assertEquals(listOf(Dough(weight = 300, amount = 1)), state.doughRows)
        composeRule.onAllNodesWithText("300").assertCountEquals(1)
        composeRule.onAllNodesWithText("500").assertCountEquals(0)
    }

    @Test
    fun typingWeightUpdatesRowAndKeepsText() {
        state = CalculatorState(doughRows = listOf(Dough(weight = 0, amount = 1)))
        showCalculator()

        val weightField = composeRule.onNode(hasSetTextAction())
        weightField.performTextInput("25")
        weightField.performTextInput("0")
        composeRule.waitForIdle()

        assertEquals(listOf(Dough(weight = 250, amount = 1)), state.doughRows)
        composeRule.onAllNodesWithText("250").assertCountEquals(1)
    }

    private fun showCalculator() {
        composeRule.setContent {
            PizzaDoughCalculatorTheme {
                CalculatorContent(
                    isLoading = false,
                    calculatorState = state,
                    onNormalAmountChange = {},
                    onBigAmountChange = {},
                    onSmallSheetAmountChange = {},
                    onAddDoughRow = {},
                    onRemoveDoughRow = { index ->
                        state = state.copy(doughRows = state.doughRows.toMutableList().apply { removeAt(index) })
                    },
                    onDoughAmountChange = { _, _ -> },
                    onDoughWeightChange = { index, weight ->
                        state =
                            state.copy(
                                doughRows = state.doughRows.toMutableList().apply { this[index] = this[index].copy(weight = weight) },
                            )
                    },
                    onWaterRatioChange = {},
                    onSaltRatioChange = {},
                    onYeastRatioChange = {},
                    onOilRatioChange = {},
                    onSugarRatioChange = {},
                )
            }
        }
    }
}
