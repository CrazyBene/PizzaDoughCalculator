package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.crazybene.pizzadoughcalculator.domain.Ingredients
import io.github.crazybene.pizzadoughcalculator.domain.grams
import io.github.crazybene.pizzadoughcalculator.presentation.setContentAndLoadResources
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.flour
import io.github.crazybene.pizzadoughcalculator.resources.grams
import io.github.crazybene.pizzadoughcalculator.resources.oil
import io.github.crazybene.pizzadoughcalculator.resources.salt
import io.github.crazybene.pizzadoughcalculator.resources.sugar
import io.github.crazybene.pizzadoughcalculator.resources.total_weight
import io.github.crazybene.pizzadoughcalculator.resources.water
import io.github.crazybene.pizzadoughcalculator.resources.yeast
import kotlin.test.Test
import org.jetbrains.compose.resources.getString

class IngredientListTest {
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
        setContentAndLoadResources { IngredientList(ingredients) }

        for ([name, weight] in
            listOf(
                getString(Res.string.flour) to getString(Res.string.grams, "700"),
                getString(Res.string.water) to getString(Res.string.grams, "400"),
                getString(Res.string.salt) to getString(Res.string.grams, "140"),
                getString(Res.string.yeast) to getString(Res.string.grams, "105"),
                getString(Res.string.oil) to getString(Res.string.grams, "210"),
                getString(Res.string.sugar) to getString(Res.string.grams, "170"),
            )) {
            onNodeWithText(name).assertExists()
            onNodeWithText(weight).assertExists()
        }
    }

    @Test
    fun `shows the total weight`() = runComposeUiTest {
        setContentAndLoadResources { IngredientList(ingredients) }

        onNodeWithText(getString(Res.string.total_weight)).assertExists()
        onNodeWithText(getString(Res.string.grams, "1725")).assertExists()
    }
}
