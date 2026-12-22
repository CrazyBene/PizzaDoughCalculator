package io.github.crazybene.pizzadoughcalculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.CalculatorState
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.CalculatorViewModel
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.DoughSizesCard
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.IngredientsCard
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.RatioSettings
import io.github.crazybene.pizzadoughcalculator.presentation.components.Section
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.dough_title
import io.github.crazybene.pizzadoughcalculator.resources.ingredients_title
import io.github.crazybene.pizzadoughcalculator.resources.ratios_title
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
    val input = state.input
    Column(
        modifier =
            Modifier.safeDrawingPadding().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Section(title = stringResource(Res.string.dough_title)) {
            DoughSizesCard(
                input = input,
                onNormalAmountChange = viewModel::setNormalAmount,
                onBigAmountChange = viewModel::setBigAmount,
                onSmallSheetAmountChange = viewModel::setSmallSheetAmount,
                onCustomSizeWeightChange = viewModel::setCustomSizeWeight,
                onCustomSizeAmountChange = viewModel::setCustomSizeAmount,
                onRemoveCustomSize = viewModel::removeCustomSize,
                onAddCustomSize = viewModel::addCustomSize,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Section(title = stringResource(Res.string.ratios_title)) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                RatioSettings(
                    ratios = input.ratios,
                    onRatiosChange = viewModel::setRatios,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
        Section(title = stringResource(Res.string.ingredients_title)) {
            IngredientsCard(ingredients = state.ingredients, modifier = Modifier.fillMaxWidth())
        }
    }
}
