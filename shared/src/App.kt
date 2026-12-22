package io.github.crazybene.pizzadoughcalculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.domain.Ratios
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.CalculatorState
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.CalculatorViewModel
import io.github.crazybene.pizzadoughcalculator.presentation.components.NumberField
import io.github.crazybene.pizzadoughcalculator.presentation.format.rememberFormats
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.add_size
import io.github.crazybene.pizzadoughcalculator.resources.flour
import io.github.crazybene.pizzadoughcalculator.resources.grams
import io.github.crazybene.pizzadoughcalculator.resources.reset_to_default
import io.github.crazybene.pizzadoughcalculator.resources.total_weight
import io.github.crazybene.pizzadoughcalculator.resources.water
import io.github.crazybene.pizzadoughcalculator.resources.water_ratio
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

// TODO(3.3): Replace with the real calculator screen. Only here to try saving by hand.
@Composable
private fun TemporaryScreen(state: CalculatorState.Loaded, viewModel: CalculatorViewModel) {
    val formats = rememberFormats()
    val grams = formats.roundedGrams
    val ratios = state.input.ratios
    val customSize = state.input.customSizes.firstOrNull()
    val amount = state.input.normalSize.amount
    Column(
        modifier = Modifier.safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { viewModel.setNormalAmount(amount - 1) }) { Text("-") }
            Text("  $amount x 180 g  ")
            Button(onClick = { viewModel.setNormalAmount(amount + 1) }) { Text("+") }
        }
        Text(
            stringResource(Res.string.flour) +
                ": " +
                stringResource(Res.string.grams, grams.format(state.ingredients.flour)),
        )
        Text(
            stringResource(Res.string.water) +
                ": " +
                stringResource(Res.string.grams, grams.format(state.ingredients.water)),
        )
        NumberField(
            value = ratios.water,
            format = formats.percent,
            onValueChange = { viewModel.setRatios(ratios.copy(water = it)) },
            suffix = "%",
            keyboardType = KeyboardType.Decimal,
            supportingText = { Text(stringResource(Res.string.water_ratio)) },
        )
        Button(onClick = { viewModel.setRatios(ratios.copy(water = Ratios().water)) }) {
            Text(stringResource(Res.string.reset_to_default))
        }
        if (customSize == null) {
            Button(onClick = viewModel::addCustomSize) { Text(stringResource(Res.string.add_size)) }
        } else {
            NumberField(
                value = customSize.balls.weight,
                format = formats.wholeGrams,
                onValueChange = { viewModel.setCustomSizeWeight(customSize.id, it) },
                suffix = "g",
            )
            Button(onClick = { viewModel.setCustomSizeAmount(customSize.id, 1) }) { Text("1 x") }
        }
        Text(
            stringResource(Res.string.total_weight) +
                ": " +
                stringResource(Res.string.grams, grams.format(state.ingredients.total)),
        )
    }
}
