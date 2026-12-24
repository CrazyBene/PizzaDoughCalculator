package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.DoughCalculator
import io.github.crazybene.pizzadoughcalculator.domain.Ingredients
import io.github.crazybene.pizzadoughcalculator.domain.Weight
import io.github.crazybene.pizzadoughcalculator.domain.grams
import io.github.crazybene.pizzadoughcalculator.presentation.components.Section
import io.github.crazybene.pizzadoughcalculator.presentation.format.rememberFormats
import io.github.crazybene.pizzadoughcalculator.presentation.theme.PizzaDoughCalculatorTheme
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.flour
import io.github.crazybene.pizzadoughcalculator.resources.grams
import io.github.crazybene.pizzadoughcalculator.resources.ic_flour
import io.github.crazybene.pizzadoughcalculator.resources.ic_oil
import io.github.crazybene.pizzadoughcalculator.resources.ic_salt
import io.github.crazybene.pizzadoughcalculator.resources.ic_sugar
import io.github.crazybene.pizzadoughcalculator.resources.ic_water
import io.github.crazybene.pizzadoughcalculator.resources.ic_yeast
import io.github.crazybene.pizzadoughcalculator.resources.ingredients_title
import io.github.crazybene.pizzadoughcalculator.resources.oil
import io.github.crazybene.pizzadoughcalculator.resources.salt
import io.github.crazybene.pizzadoughcalculator.resources.sugar
import io.github.crazybene.pizzadoughcalculator.resources.total_weight
import io.github.crazybene.pizzadoughcalculator.resources.water
import io.github.crazybene.pizzadoughcalculator.resources.yeast
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun IngredientList(ingredients: Ingredients, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(vertical = 8.dp)) {
        IngredientRow(Res.drawable.ic_flour, Res.string.flour, ingredients.flour)
        IngredientRow(Res.drawable.ic_salt, Res.string.salt, ingredients.salt)
        IngredientRow(Res.drawable.ic_water, Res.string.water, ingredients.water)
        IngredientRow(Res.drawable.ic_sugar, Res.string.sugar, ingredients.sugar)
        IngredientRow(Res.drawable.ic_yeast, Res.string.yeast, ingredients.yeast)
        IngredientRow(Res.drawable.ic_oil, Res.string.oil, ingredients.oil)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        WeightRow(
            name = stringResource(Res.string.total_weight),
            weight = ingredients.total,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun IngredientRow(icon: DrawableResource, name: StringResource, weight: Weight) {
    WeightRow(
        name = stringResource(name),
        weight = weight,
        style = MaterialTheme.typography.titleMedium,
        icon = {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
    )
}

@Composable
private fun WeightRow(
    name: String,
    weight: Weight,
    style: TextStyle,
    icon: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon?.invoke()
        Text(text = name, modifier = Modifier.weight(1f), style = style)
        Text(
            text = stringResource(Res.string.grams, rememberFormats().roundedGrams.format(weight)),
            style = style,
        )
    }
}

@DevelopmentEntryPoint
@Composable
internal fun IngredientListPreview() {
    val input = CalculatorInput(normalSize = DoughBalls(180.grams, amount = 4))
    PizzaDoughCalculatorTheme {
        Surface {
            Section(
                title = stringResource(Res.string.ingredients_title),
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            ) {
                IngredientList(ingredients = DoughCalculator.calculate(input))
            }
        }
    }
}
