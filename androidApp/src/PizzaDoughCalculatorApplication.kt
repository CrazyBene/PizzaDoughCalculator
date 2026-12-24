package io.github.crazybene.pizzadoughcalculator

import android.app.Application
import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.data.calculatorInputRepository

/** Holds what lives as long as the app process, so an activity restart doesn't recreate it. */
class PizzaDoughCalculatorApplication : Application() {
    val repository: CalculatorInputRepository by lazy { calculatorInputRepository(this) }
}
