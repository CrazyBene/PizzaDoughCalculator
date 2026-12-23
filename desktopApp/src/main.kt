package io.github.crazybene.pizzadoughcalculator

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.application
import androidx.compose.ui.window.v2.Window
import androidx.compose.ui.window.v2.rememberWindowStateWithBounds
import io.github.crazybene.pizzadoughcalculator.data.calculatorInputRepository

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val repository = calculatorInputRepository()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            state = rememberWindowStateWithBounds(initialSize = DpSize(1024.dp, 768.dp)),
            title = "PizzaDoughCalculator",
            minSize = DpSize(360.dp, 600.dp),
        ) {
            App(repository)
        }
    }
}
