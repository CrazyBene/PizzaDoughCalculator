package io.github.crazybene.pizzadoughcalculator.domain

import androidx.lifecycle.ViewModel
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
                normalSize = currentState.normalSize.copy(amount = max(0, amount)),
            )
        }
    }

    fun setBigAmount(amount: Int) {
        _calculatorState.update { currentState ->
            currentState.copy(
                bigSize = currentState.bigSize.copy(amount = max(0, amount)),
            )
        }
    }

    fun setSmallSheetAmount(amount: Int) {
        _calculatorState.update { currentState ->
            currentState.copy(
                smallSheetSize = currentState.smallSheetSize.copy(amount = max(0, amount)),
            )
        }
    }

    fun addDoughRow() {
        _calculatorState.update { currentState ->
            currentState.copy(
                doughRows = currentState.doughRows + Dough(),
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
                                amount = max(0, amount),
                            )
                    },
            )
        }
    }

    fun setWeight(
        index: Int,
        weight: Int?,
    ) {
        _calculatorState.update { currentState ->
            currentState.copy(
                doughRows =
                    currentState.doughRows.toMutableList().apply {
                        this[index] =
                            this[index].copy(
                                weight = if (weight != null) max(0, weight) else null,
                            )
                    },
            )
        }
    }
}
