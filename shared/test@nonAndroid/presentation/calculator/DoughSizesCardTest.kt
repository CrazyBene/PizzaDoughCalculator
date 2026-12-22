package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.CustomSize
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.grams
import io.github.crazybene.pizzadoughcalculator.presentation.awaitResources
import io.github.crazybene.pizzadoughcalculator.presentation.setContentAndLoadResources
import kotlin.test.Test
import kotlin.test.assertEquals

class DoughSizesCardTest {
    @Test
    fun `shows the built-in sizes`() = runComposeUiTest {
        showDoughSizesCard(CalculatorInput())

        onNodeWithText("Normal").assertExists()
        onNodeWithText("Big/Bigger Crust").assertExists()
        onNodeWithText("Sheet (2/3)").assertExists()
    }

    @Test
    fun `add creates a custom size`() = runComposeUiTest {
        var input by mutableStateOf(CalculatorInput())
        showDoughSizesCard({ input }, onAddCustomSize = { input = input.addCustomSize() })

        onNodeWithText("Add dough").performClick()
        onNodeWithText("Add dough").performClick()
        awaitResources()

        assertEquals(2, input.customSizes.size)
        // A new size starts at amount 0, so its minus shows as delete.
        onAllNodesWithContentDescription("Delete dough").assertCountEquals(2)
    }

    @Test
    fun `delete removes the right custom size`() = runComposeUiTest {
        val sizes =
            listOf(
                CustomSize(id = 1, DoughBalls(100.grams)),
                CustomSize(id = 2, DoughBalls(200.grams)),
                CustomSize(id = 3, DoughBalls(300.grams)),
            )
        var input by mutableStateOf(CalculatorInput(customSizes = sizes))
        showDoughSizesCard({ input }, onRemoveCustomSize = { input = input.removeCustomSize(it) })

        onAllNodesWithContentDescription("Delete dough")[1].performClick()
        awaitResources()

        assertEquals(listOf(sizes[0], sizes[2]), input.customSizes)
    }

    @Test
    fun `amount changes of built-in sizes go to the right callback`() = runComposeUiTest {
        val changes = mutableListOf<String>()
        setContentAndLoadResources {
            DoughSizesCard(
                input = CalculatorInput(),
                onNormalAmountChange = { changes += "normal $it" },
                onBigAmountChange = { changes += "big $it" },
                onSmallSheetAmountChange = { changes += "sheet $it" },
                onCustomSizeWeightChange = { _, _ -> },
                onCustomSizeAmountChange = { _, _ -> },
                onRemoveCustomSize = {},
                onAddCustomSize = {},
            )
        }

        val plusButtons = onAllNodesWithContentDescription("Increase amount")
        plusButtons[0].performClick()
        plusButtons[1].performClick()
        plusButtons[2].performClick()

        assertEquals(listOf("normal 1", "big 1", "sheet 1"), changes)
    }

    private suspend fun ComposeUiTest.showDoughSizesCard(input: CalculatorInput) =
        showDoughSizesCard({ input })

    private suspend fun ComposeUiTest.showDoughSizesCard(
        input: () -> CalculatorInput,
        onRemoveCustomSize: (Int) -> Unit = {},
        onAddCustomSize: () -> Unit = {},
    ) = setContentAndLoadResources {
        DoughSizesCard(
            input = input(),
            onNormalAmountChange = {},
            onBigAmountChange = {},
            onSmallSheetAmountChange = {},
            onCustomSizeWeightChange = { _, _ -> },
            onCustomSizeAmountChange = { _, _ -> },
            onRemoveCustomSize = onRemoveCustomSize,
            onAddCustomSize = onAddCustomSize,
        )
    }
}
