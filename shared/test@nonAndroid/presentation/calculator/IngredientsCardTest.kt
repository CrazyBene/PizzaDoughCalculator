package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.crazybene.pizzadoughcalculator.domain.Ingredients
import io.github.crazybene.pizzadoughcalculator.domain.grams
import io.github.crazybene.pizzadoughcalculator.presentation.setContentAndLoadResources
import kotlin.test.Test

class IngredientsCardTest {
    private val ingredients =
        Ingredients(
            flour = 700.grams,
            water = 400.grams,
            salt = 140.grams,
            yeast = 105.grams,
            oil = 210.grams,
            sugar = 170.grams,
            total = 1_725.grams,
        )

    @Test
    fun `shows each ingredient with its weight`() = runComposeUiTest {
        setContentAndLoadResources { IngredientsCard(ingredients) }

        for ([name, weight] in
            listOf(
                "Flour" to "700 g",
                "Water" to "400 g",
                "Salt" to "140 g",
                "Yeast" to "105 g",
                "Oil" to "210 g",
                "Sugar" to "170 g",
            )) {
            onNodeWithText(name).assertExists()
            onNodeWithText(weight).assertExists()
        }
    }

    @Test
    fun `shows the total weight`() = runComposeUiTest {
        setContentAndLoadResources { IngredientsCard(ingredients) }

        onNodeWithText("Total weight").assertExists()
        onNodeWithText("1725 g").assertExists()
    }
}
