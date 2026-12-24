package io.github.crazybene.pizzadoughcalculator

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.CalculatorScreen
import io.github.crazybene.pizzadoughcalculator.presentation.calculator.CalculatorViewModel
import io.github.crazybene.pizzadoughcalculator.presentation.theme.PizzaDoughCalculatorTheme

@Composable
fun App(repository: CalculatorInputRepository) {
    val viewModel = viewModel { CalculatorViewModel(repository) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.saveNow() }

    PizzaDoughCalculatorTheme {
        Surface(modifier = Modifier.fillMaxSize()) { CalculatorScreen(viewModel) }
    }
}
