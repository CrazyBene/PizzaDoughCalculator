package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.DoughCalculator
import io.github.crazybene.pizzadoughcalculator.domain.Ingredients
import io.github.crazybene.pizzadoughcalculator.domain.Ratios
import io.github.crazybene.pizzadoughcalculator.domain.Weight
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface CalculatorState {
    data object Loading : CalculatorState

    data class Loaded(val input: CalculatorInput) : CalculatorState {
        val ingredients: Ingredients = DoughCalculator.calculate(input)
    }
}

class CalculatorViewModel(private val repository: CalculatorInputRepository) : ViewModel() {
    val state: StateFlow<CalculatorState>
        field = MutableStateFlow<CalculatorState>(CalculatorState.Loading)

    init {
        viewModelScope.launch { state.value = CalculatorState.Loaded(repository.input.first()) }
    }

    fun setNormalAmount(amount: Int) = update { it.withNormalAmount(amount) }

    fun setBigAmount(amount: Int) = update { it.withBigAmount(amount) }

    fun setSmallSheetAmount(amount: Int) = update { it.withSmallSheetAmount(amount) }

    fun addCustomSize() = update { it.addCustomSize() }

    fun removeCustomSize(id: Int) = update { it.removeCustomSize(id) }

    fun setCustomSizeWeight(id: Int, weight: Weight) = update {
        it.withCustomSizeWeight(id, weight)
    }

    fun setCustomSizeAmount(id: Int, amount: Int) = update {
        it.withCustomSizeAmount(id, amount)
    }

    fun setRatios(ratios: Ratios) = update { it.copy(ratios = ratios) }

    fun saveNow() {
        viewModelScope.launch { repository.flush() }
    }

    private fun update(transform: (CalculatorInput) -> CalculatorInput) {
        val loaded = state.value as? CalculatorState.Loaded ?: return
        val input = transform(loaded.input)
        if (input == loaded.input) return
        state.value = CalculatorState.Loaded(input)
        repository.save(input)
    }
}
