package io.github.crazybene.pizzadoughcalculator.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.crazybene.pizzadoughcalculator.R
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorViewModel
import io.github.crazybene.pizzadoughcalculator.ui.theme.PizzaDoughCalculatorTheme
import io.github.crazybene.pizzadoughcalculator.utils.ThemePreviews

@Composable
fun Calculator(
    modifier: Modifier = Modifier,
    viewModel: CalculatorViewModel = viewModel(),
) {
    val calculatorState by viewModel.calculatorState.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier =
            modifier
                .padding(4.dp)
                .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column {
            Text(
                text = stringResource(R.string.title),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineLarge,
            )

            Text(
                text = stringResource(R.string.sub_title),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleSmall,
                fontStyle = FontStyle.Italic,
            )
        }

        DoughRow(
            weightLabel = stringResource(R.string.weight_normal),
            weight = calculatorState.normalWeight,
            amount = calculatorState.normalAmount,
            onAmountChange = { viewModel.setNormalAmount(it) },
        )

        DoughRow(
            weightLabel = stringResource(R.string.weight_big),
            weight = calculatorState.bigWeight,
            amount = calculatorState.bigAmount,
            onAmountChange = { viewModel.setBigAmount(it) },
        )

        DoughRow(
            weightLabel = stringResource(R.string.weight_sheet),
            weight = calculatorState.sheetWeight,
            amount = calculatorState.sheetAmount,
            onAmountChange = { viewModel.setSheetAmount(it) },
        )

        List(calculatorState.doughRows.size) { index ->
            DoughRow(
                weightLabel = "other",
                weight = calculatorState.doughRows[index].weight,
                amount = calculatorState.doughRows[index].amount,
                onWeightChange = {
                    viewModel.setWeight(index, it)
                },
                onAmountChange = {
                    viewModel.setAmount(index, it)
                },
                onDelete = {
                    viewModel.removeDoughRow(index)
                },
            )
        }

        OutlinedIconButton(
            onClick = {
                viewModel.addDoughRow()
            },
        ) {
            Icon(
                painter = painterResource(R.drawable.add),
                contentDescription = "",
            )
        }

        HorizontalDivider()

        CalculationResult(
            flourWeight = calculatorState.flourWeight,
            waterWeight = calculatorState.waterWeight,
            saltWeight = calculatorState.saltWeight,
            yeastWeight = calculatorState.yearWeight,
            oilWeight = calculatorState.oilWeight,
            sugarWeight = calculatorState.sugarWeight,
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewCalculator() {
    PizzaDoughCalculatorTheme {
        Scaffold {
            Calculator()
        }
    }
}
