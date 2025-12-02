package io.github.crazybene.pizzadoughcalculator.domain

import androidx.lifecycle.ViewModel
import io.github.crazybene.pizzadoughcalculator.data.TestDataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max

class CalculatorViewModel : ViewModel() {
    private val _calculatorState = MutableStateFlow(CalculatorState())
    val calculatorState = _calculatorState.asStateFlow()

    fun setNormalAmount(amount: Int) {
        _calculatorState.update { currentState ->
            currentState.copy(
                normalAmount = max(amount, 0),
            )
        }
    }

    fun setBigAmount(amount: Int) {
        _calculatorState.update { currentState ->
            currentState.copy(
                bigAmount = max(amount, 0),
            )
        }
    }

    fun setSheetAmount(amount: Int) {
        _calculatorState.update { currentState ->
            currentState.copy(
                sheetAmount = max(amount, 0),
            )
        }
    }

    fun addDoughRow() {
        _calculatorState.update { currentState ->
            currentState.copy(
                doughRows = currentState.doughRows + DoughRow(0, 0),
            )
        }
    }

    fun removeDoughRow(index: Int) {
        _calculatorState.update { currentState ->
            currentState.copy(
                doughRows =
                    currentState.doughRows.toMutableList().apply {
                        removeAt(index)
                    },
            )
        }
    }

    fun setAmount(
        index: Int,
        amount: Int,
    ) {
        _calculatorState.update { currentState ->
            currentState.copy(
                doughRows =
                    currentState.doughRows.toMutableList().apply {
                        this[index] =
                            this[index].copy(
                                amount = amount,
                            )
                    },
            )
        }
    }

    fun setWeight(
        index: Int,
        weight: Int,
    ) {
        _calculatorState.update { currentState ->
            currentState.copy(
                doughRows =
                    currentState.doughRows.toMutableList().apply {
                        this[index] =
                            this[index].copy(
                                weight = weight,
                            )
                    },
            )
        }
    }
}
