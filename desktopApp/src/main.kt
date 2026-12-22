package io.github.crazybene.pizzadoughcalculator

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.crazybene.pizzadoughcalculator.data.calculatorInputRepository

fun main() {
    val repository = calculatorInputRepository()
    application {
        Window(onCloseRequest = ::exitApplication, title = "PizzaDoughCalculator") {
            App(repository)
        }
    }
}
