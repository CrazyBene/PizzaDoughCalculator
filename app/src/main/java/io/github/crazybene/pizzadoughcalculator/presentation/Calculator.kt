package io.github.crazybene.pizzadoughcalculator.presentation

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.crazybene.pizzadoughcalculator.R
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorState
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorViewModel
import io.github.crazybene.pizzadoughcalculator.ui.theme.PizzaDoughCalculatorTheme
import io.github.crazybene.pizzadoughcalculator.utils.ThemePreviews

@Composable
fun Calculator(
    modifier: Modifier = Modifier,
    viewModel: CalculatorViewModel,
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val calculatorState by viewModel.calculatorState.collectAsState()

    CalculatorContent(
        modifier = modifier,
        isLoading = isLoading,
        calculatorState = calculatorState,
        onNormalAmountChange = viewModel::setNormalAmount,
        onBigAmountChange = viewModel::setBigAmount,
        onSmallSheetAmountChange = viewModel::setSmallSheetAmount,
        onAddDoughRow = viewModel::addDoughRow,
        onRemoveDoughRow = viewModel::removeDoughRow,
        onDoughAmountChange = viewModel::setAmount,
        onDoughWeightChange = { index, weight -> viewModel.setWeight(index, weight) },
        onWaterRatioChange = viewModel::setWaterRatio,
        onSaltRatioChange = viewModel::setSaltRatio,
        onYeastRatioChange = viewModel::setYeastRatio,
        onOilRatioChange = viewModel::setOilRatio,
        onSugarRatioChange = viewModel::setSugarRatio,
    )
}

@Composable
private fun CalculatorContent(
    modifier: Modifier = Modifier,
    isLoading: Boolean,
    calculatorState: CalculatorState,
    onNormalAmountChange: (Int) -> Unit,
    onBigAmountChange: (Int) -> Unit,
    onSmallSheetAmountChange: (Int) -> Unit,
    onAddDoughRow: () -> Unit,
    onRemoveDoughRow: (Int) -> Unit,
    onDoughAmountChange: (Int, Int) -> Unit,
    onDoughWeightChange: (Int, Int) -> Unit,
    onWaterRatioChange: (Float) -> Unit,
    onSaltRatioChange: (Float) -> Unit,
    onYeastRatioChange: (Float) -> Unit,
    onOilRatioChange: (Float) -> Unit,
    onSugarRatioChange: (Float) -> Unit,
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    Column(
        modifier =
            modifier
                .verticalScroll(scrollState)
                .pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus() }) },
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.padding(8.dp, 8.dp, 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            )

            Text(
                text = stringResource(R.string.sub_title),
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
            )
        }

        if (isLoading) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier.padding(16.dp, 0.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DoughRow(
                    doughName = stringResource(R.string.weight_normal),
                    dough = calculatorState.normalSize,
                    onAmountChange = onNormalAmountChange,
                )

                DoughRow(
                    doughName = stringResource(R.string.weight_big),
                    dough = calculatorState.bigSize,
                    onAmountChange = onBigAmountChange,
                )

                DoughRow(
                    doughName = stringResource(R.string.weight_small_sheet),
                    dough = calculatorState.smallSheetSize,
                    onAmountChange = onSmallSheetAmountChange,
                )

                calculatorState.doughRows.forEachIndexed { index, dough ->
                    DoughRow(
                        doughName = "",
                        dough = dough,
                        onWeightChange = { onDoughWeightChange(index, it) },
                        onAmountChange = { onDoughAmountChange(index, it) },
                        onDelete = { onRemoveDoughRow(index) },
                    )
                }

                OutlinedIconButton(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    onClick = onAddDoughRow,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.add),
                        contentDescription = "",
                        modifier = Modifier.size(24.dp),
                    )
                }

                AdvancedSettings(
                    mixingRatioSettings = calculatorState.mixingRatioSettings,
                    onWaterRatioChange = onWaterRatioChange,
                    onSaltRatioChange = onSaltRatioChange,
                    onYeastRatioChange = onYeastRatioChange,
                    onOilRatioChange = onOilRatioChange,
                    onSugarRatioChange = onSugarRatioChange,
                )

                IngredientsResult(
                    flourWeight = calculatorState.flourWeight,
                    waterWeight = calculatorState.waterWeight,
                    saltWeight = calculatorState.saltWeight,
                    yeastWeight = calculatorState.yearWeight,
                    oilWeight = calculatorState.oilWeight,
                    sugarWeight = calculatorState.sugarWeight,
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewCalculator() {
    PizzaDoughCalculatorTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            CalculatorContent(
                modifier = Modifier.padding(innerPadding),
                isLoading = false,
                calculatorState = CalculatorState(),
                onNormalAmountChange = {},
                onBigAmountChange = {},
                onSmallSheetAmountChange = {},
                onAddDoughRow = {},
                onRemoveDoughRow = {},
                onDoughAmountChange = { _, _ -> },
                onDoughWeightChange = { _, _ -> },
                onWaterRatioChange = {},
                onSaltRatioChange = {},
                onYeastRatioChange = {},
                onOilRatioChange = {},
                onSugarRatioChange = {},
            )
        }
    }
}
