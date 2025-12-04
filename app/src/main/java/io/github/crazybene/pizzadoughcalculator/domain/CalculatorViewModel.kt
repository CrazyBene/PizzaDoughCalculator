package io.github.crazybene.pizzadoughcalculator.domain

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.github.crazybene.pizzadoughcalculator.data.CalculatorStateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max

class CalculatorViewModel(
    private val calculatorStateRepository: CalculatorStateRepository,
) : ViewModel() {
    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _calculatorState = MutableStateFlow(CalculatorState())
    val calculatorState =
        _calculatorState
            .onStart {
                loadData()
            }.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000L),
                CalculatorState(),
            )

    private fun loadData() {
        viewModelScope.launch {
            val savedState = calculatorStateRepository.calculatorState.first()
            _calculatorState.value = savedState
            _isLoading.value = false
        }
    }

    private fun saveData() {
        viewModelScope.launch {
            calculatorStateRepository.save(calculatorState.value)
        }
    }

    fun setNormalAmount(amount: Int) {
        _calculatorState.update { it.copy(normalSize = it.normalSize.copy(amount = max(0, amount))) }
        saveData()
    }

    fun setBigAmount(amount: Int) {
        _calculatorState.update { it.copy(bigSize = it.bigSize.copy(amount = max(0, amount))) }
        saveData()
    }

    fun setSmallSheetAmount(amount: Int) {
        _calculatorState.update { it.copy(smallSheetSize = it.smallSheetSize.copy(amount = max(0, amount))) }
        saveData()
    }

    fun addDoughRow() {
        _calculatorState.update { it.copy(doughRows = it.doughRows + Dough()) }
        saveData()
    }

    fun removeDoughRow(index: Int) {
        _calculatorState.update {
            it.copy(doughRows = it.doughRows.toMutableList().apply { removeAt(index) })
        }
        saveData()
    }

    fun setAmount(
        index: Int,
        amount: Int,
    ) {
        _calculatorState.update {
            val newRows =
                it.doughRows.toMutableList().apply {
                    this[index] = this[index].copy(amount = max(0, amount))
                }
            it.copy(doughRows = newRows)
        }
        saveData()
    }

    fun setWeight(
        index: Int,
        weight: Int,
    ) {
        _calculatorState.update {
            val newRows =
                it.doughRows.toMutableList().apply {
                    this[index] = this[index].copy(weight = weight)
                }
            it.copy(doughRows = newRows)
        }
        saveData()
    }

    fun setWaterRatio(ratio: Float) {
        _calculatorState.update {
            it.copy(mixingRatioSettings = it.mixingRatioSettings.copy(waterRatio = ratio))
        }
        saveData()
    }

    fun setSaltRatio(ratio: Float) {
        _calculatorState.update {
            it.copy(mixingRatioSettings = it.mixingRatioSettings.copy(saltRatio = ratio))
        }
        saveData()
    }

    fun setYeastRatio(ratio: Float) {
        _calculatorState.update {
            it.copy(mixingRatioSettings = it.mixingRatioSettings.copy(yeastRatio = ratio))
        }
        saveData()
    }

    fun setOilRatio(ratio: Float) {
        _calculatorState.update {
            it.copy(mixingRatioSettings = it.mixingRatioSettings.copy(oilRatio = ratio))
        }
        saveData()
    }

    fun setSugarRatio(ratio: Float) {
        _calculatorState.update {
            it.copy(mixingRatioSettings = it.mixingRatioSettings.copy(sugarRatio = ratio))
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
