package io.github.crazybene.pizzadoughcalculator.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.R

@Composable
fun IngredientsResult(
    modifier: Modifier = Modifier,
    flourWeight: Float,
    waterWeight: Float,
    saltWeight: Float,
    yeastWeight: Float,
    oilWeight: Float,
    sugarWeight: Float,
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📋", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    stringResource(R.string.ingredients_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IngredientRow(emoji = "🌾", name = stringResource(R.string.flour), value = flourWeight)
                IngredientRow(emoji = "💧", name = stringResource(R.string.water), value = waterWeight)
                IngredientRow(emoji = "🧂", name = stringResource(R.string.salt), value = saltWeight)
                IngredientRow(emoji = "🦠", name = stringResource(R.string.yeast), value = yeastWeight)
                IngredientRow(emoji = "🫒", name = stringResource(R.string.oil), value = oilWeight)
                IngredientRow(emoji = "🍬", name = stringResource(R.string.sugar), value = sugarWeight)
            }
        }
    }
}

@Composable
private fun IngredientRow(
    modifier: Modifier = Modifier,
    emoji: String,
    name: String,
    value: Float,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium
            )
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                )
            }

            Text(
                stringResource(
                    R.string.weight_in_grams,
                    when {
                        value < 10 -> "%.2f".format(value)
                        value < 100 -> "%.1f".format(value)
                        else -> "%.0f".format(value)
                    },
                ),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IngredientsResultPreview() {
    IngredientsResult(
        flourWeight = 611f,
        waterWeight = 348f,
        saltWeight = 12.2f,
        yeastWeight = 4.6f,
        oilWeight = 18.3f,
        sugarWeight = 6.1f,
    )
}
