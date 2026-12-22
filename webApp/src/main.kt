package io.github.crazybene.pizzadoughcalculator

import androidx.compose.ui.window.ComposeViewport
import io.github.crazybene.pizzadoughcalculator.data.calculatorInputRepository

fun main() {
    val repository = calculatorInputRepository()
    ComposeViewport { App(repository) }
}
