package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.grams
import io.github.crazybene.pizzadoughcalculator.presentation.awaitResources
import io.github.crazybene.pizzadoughcalculator.presentation.setContentAndLoadResources
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DoughSizeRowTest {
    @Test
    fun `shows name, weight and amount`() = runComposeUiTest {
        setContentAndLoadResources {
            DoughSizeRow(
                name = "Normal",
                balls = DoughBalls(180.grams, amount = 4),
                onAmountChange = {},
            )
        }

        onNodeWithText("Normal").assertExists()
        onNodeWithText("180 g").assertExists()
        onNodeWithText("4").assertExists()
    }

    @Test
    fun `plus and minus change the amount by one`() = runComposeUiTest {
        var amount by mutableStateOf(4)
        setContentAndLoadResources {
            DoughSizeRow(
                name = "Normal",
                balls = DoughBalls(180.grams, amount),
                onAmountChange = { amount = it },
            )
        }

        onNodeWithContentDescription("Increase amount").performClick()
        onNodeWithContentDescription("Increase amount").performClick()
        onNodeWithContentDescription("Decrease amount").performClick()

        assertEquals(5, amount)
    }

    @Test
    fun `minus is disabled at zero and plus at the maximum`() = runComposeUiTest {
        var amount by mutableStateOf(0)
        setContentAndLoadResources {
            DoughSizeRow(
                name = "Normal",
                balls = DoughBalls(180.grams, amount),
                onAmountChange = { amount = it },
            )
        }

        onNodeWithContentDescription("Decrease amount").assertIsNotEnabled()
        amount = DoughBalls.MAX_AMOUNT
        onNodeWithContentDescription("Increase amount").assertIsNotEnabled()
    }

    @Test
    fun `minus of a custom size turns into delete at zero`() = runComposeUiTest {
        var amount by mutableStateOf(1)
        var deleted = false
        setContentAndLoadResources {
            CustomDoughSizeRow(
                balls = DoughBalls(300.grams, amount),
                onWeightChange = {},
                onAmountChange = { amount = it },
                onDelete = { deleted = true },
            )
        }

        onNodeWithContentDescription("Delete dough").assertDoesNotExist()
        onNodeWithContentDescription("Decrease amount").performClick()
        awaitResources()
        onNodeWithContentDescription("Decrease amount").assertDoesNotExist()
        onNodeWithContentDescription("Delete dough").performClick()

        assertEquals(0, amount)
        assertTrue(deleted)
    }
}
