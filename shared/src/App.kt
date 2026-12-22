package io.github.crazybene.pizzadoughcalculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.CalculatorState
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.CalculatorViewModel
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.CustomDoughSizeRow
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.DoughSizeRow
import io.github.crazybene.pizzadoughcalculator.presentation.format.rememberFormats
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.add_size
import io.github.crazybene.pizzadoughcalculator.resources.grams
import io.github.crazybene.pizzadoughcalculator.resources.size_big
import io.github.crazybene.pizzadoughcalculator.resources.size_normal
import io.github.crazybene.pizzadoughcalculator.resources.size_small_sheet
import io.github.crazybene.pizzadoughcalculator.resources.total_weight
import org.jetbrains.compose.resources.stringResource

@Composable
fun App(repository: CalculatorInputRepository) {
    val viewModel = viewModel { CalculatorViewModel(repository) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.saveNow() }
    val state by viewModel.state.collectAsStateWithLifecycle()

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            when (val current = state) {
                is CalculatorState.Loading -> {}
                is CalculatorState.Loaded -> TemporaryScreen(current, viewModel)
            }
        }
    }
}

// TODO(3.3): replace with the calculator screen
@Composable
private fun TemporaryScreen(state: CalculatorState.Loaded, viewModel: CalculatorViewModel) {
    val grams = rememberFormats().roundedGrams
    val input = state.input
    Column(
        modifier =
            Modifier.safeDrawingPadding().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Stand-in for the sizes card (next component)
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            val rowModifier = Modifier.fillMaxWidth().padding(16.dp)
            DoughSizeRow(
                name = stringResource(Res.string.size_normal),
                balls = input.normalSize,
                onAmountChange = viewModel::setNormalAmount,
                modifier = rowModifier,
            )
            HorizontalDivider()
            DoughSizeRow(
                name = stringResource(Res.string.size_big),
                balls = input.bigSize,
                onAmountChange = viewModel::setBigAmount,
                modifier = rowModifier,
            )
            HorizontalDivider()
            DoughSizeRow(
                name = stringResource(Res.string.size_small_sheet),
                balls = input.smallSheetSize,
                onAmountChange = viewModel::setSmallSheetAmount,
                modifier = rowModifier,
            )
            for (size in input.customSizes) {
                key(size.id) {
                    HorizontalDivider()
                    CustomDoughSizeRow(
                        balls = size.balls,
                        onWeightChange = { viewModel.setCustomSizeWeight(size.id, it) },
                        onAmountChange = { viewModel.setCustomSizeAmount(size.id, it) },
                        onDelete = { viewModel.removeCustomSize(size.id) },
                        modifier = rowModifier,
                    )
                }
            }
        }
        Button(onClick = viewModel::addCustomSize) { Text(stringResource(Res.string.add_size)) }
        Text(
            stringResource(Res.string.total_weight) +
                ": " +
                stringResource(Res.string.grams, grams.format(state.ingredients.total)),
        )
    }
}
