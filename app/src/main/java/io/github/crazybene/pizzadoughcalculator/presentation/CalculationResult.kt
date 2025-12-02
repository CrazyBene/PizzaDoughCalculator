package io.github.crazybene.pizzadoughcalculator.presentation

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.R
import io.github.crazybene.pizzadoughcalculator.ui.theme.PizzaDoughCalculatorTheme
import io.github.crazybene.pizzadoughcalculator.utils.ThemePreviews

@Composable
fun CalculationResult(
    flourWeight: Float,
    waterWeight: Float,
    saltWeight: Float,
    yeastWeight: Float,
    oilWeight: Float,
    sugarWeight: Float,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.ingredients_title),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineMedium,
        )

        Column(
            modifier =
                Modifier
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.onSurface,
                        MaterialTheme.shapes.medium,
                    ).padding(0.dp, 4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.flour),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Right,
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${"%.0f".format(flourWeight)}g",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.water),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Right,
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${"%.0f".format(waterWeight)}g",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.salt),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Right,
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${"%.1f".format(saltWeight)}g",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.yeast),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Right,
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${"%.2f".format(yeastWeight)}g",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.oil),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Right,
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${"%.1f".format(oilWeight)}g",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.sugar),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Right,
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${"%.1f".format(sugarWeight)}g",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewCalculationResult() {
    PizzaDoughCalculatorTheme {
        Scaffold {
            CalculationResult(
                flourWeight = 611f,
                waterWeight = 348f,
                saltWeight = 12.2f,
                yeastWeight = 4.6f,
                oilWeight = 18.3f,
                sugarWeight = 6.1f,
            )
        }
    }
}
