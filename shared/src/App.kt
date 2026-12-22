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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.presentation.CalculatorState
import io.github.crazybene.pizzadoughcalculator.presentation.CalculatorViewModel
import io.github.crazybene.pizzadoughcalculator.presentation.rememberFormats
import io.github.crazybene.pizzadoughcalculator.resources.Res
import io.github.crazybene.pizzadoughcalculator.resources.flour
import io.github.crazybene.pizzadoughcalculator.resources.grams
import io.github.crazybene.pizzadoughcalculator.resources.total_weight
import io.github.crazybene.pizzadoughcalculator.resources.water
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
    val grams = rememberFormats().roundedGrams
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
        Text(
            stringResource(Res.string.total_weight) +
                ": " +
                stringResource(Res.string.grams, grams.format(state.ingredients.total)),
        )
    }
}
