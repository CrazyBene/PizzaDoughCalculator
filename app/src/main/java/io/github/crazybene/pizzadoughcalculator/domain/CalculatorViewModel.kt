package io.github.crazybene.pizzadoughcalculator.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.github.crazybene.pizzadoughcalculator.data.CalculatorStateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max

class CalculatorViewModel(
    private val calculatorStateRepository: CalculatorStateRepository,
) : ViewModel() {
    private val _calculatorState = MutableStateFlow(CalculatorState())
    val calculatorState = _calculatorState.asStateFlow()

    init {
        viewModelScope.launch {
            calculatorStateRepository.calculatorState.first().let { savedState ->
                _calculatorState.value = savedState
            }
        }
    }

    private fun saveData() {
        viewModelScope.launch {
            calculatorStateRepository.save(_calculatorState.value)
        }
    }

    fun setNormalAmount(amount: Int) {
        _calculatorState.update { currentState ->
            currentState.copy(
                normalSize = currentState.normalSize.copy(amount = max(0, amount)),
            )
        }
        saveData()
    }

    fun setBigAmount(amount: Int) {
        _calculatorState.update { currentState ->
            currentState.copy(
                bigSize = currentState.bigSize.copy(amount = max(0, amount)),
            )
        }
        saveData()
    }

    fun setSmallSheetAmount(amount: Int) {
        _calculatorState.update { currentState ->
            currentState.copy(
                smallSheetSize = currentState.smallSheetSize.copy(amount = max(0, amount)),
            )
        }
        saveData()
    }

    fun addDoughRow() {
        _calculatorState.update { currentState ->
            currentState.copy(
                doughRows = currentState.doughRows + Dough(),
            )
        }
        saveData()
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
        saveData()
    }

    fun setAmount(
        index: Int,
        amount: Int,
    ) {
        _calculatorState.update { currentState ->
            currentState.copy(
                doughRows =
                    currentState.doughRows.toMutableList().apply {
                        this[index] = this[index].copy(amount = max(0, amount))
                    },
            )
        }
        saveData()
    }

    fun setWeight(
        index: Int,
        weight: Int,
    ) {
        _calculatorState.update { currentState ->
            currentState.copy(
                doughRows =
                    currentState.doughRows.toMutableList().apply {
                        this[index] = this[index].copy(weight = weight)
                    },
            )
        }
        saveData()
    }

    fun setWaterRatio(ratio: Float) {
        _calculatorState.update { currentState ->
            currentState.copy(
                mixingRatioSettings = currentState.mixingRatioSettings.copy(waterRatio = ratio),
            )
        }
        saveData()
    }

    fun setSaltRatio(ratio: Float) {
        _calculatorState.update { currentState ->
            currentState.copy(
                mixingRatioSettings = currentState.mixingRatioSettings.copy(saltRatio = ratio),
            )
        }
        saveData()
    }

    fun setYeastRatio(ratio: Float) {
        _calculatorState.update { currentState ->
            currentState.copy(
                mixingRatioSettings = currentState.mixingRatioSettings.copy(yeastRatio = ratio),
            )
        }
        saveData()
    }

    fun setOilRatio(ratio: Float) {
        _calculatorState.update { currentState ->
            currentState.copy(
                mixingRatioSettings = currentState.mixingRatioSettings.copy(oilRatio = ratio),
            )
        }
        saveData()
    }

    fun setSugarRatio(ratio: Float) {
        _calculatorState.update { currentState ->
            currentState.copy(
                mixingRatioSettings = currentState.mixingRatioSettings.copy(sugarRatio = ratio),
            )
        }
        saveData()
    }

    companion object {
        fun provideFactory(calculatorStateRepository: CalculatorStateRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = CalculatorViewModel(calculatorStateRepository) as T
            }
    }
}
