package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.DoughCalculator
import io.github.crazybene.pizzadoughcalculator.domain.Ingredients
import io.github.crazybene.pizzadoughcalculator.domain.Ratios
import io.github.crazybene.pizzadoughcalculator.domain.Weight
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

sealed interface CalculatorState {
    data object Loading : CalculatorState

    data class Loaded(val input: CalculatorInput) : CalculatorState {
        val ingredients: Ingredients = DoughCalculator.calculate(input)
    }
}

class CalculatorViewModel(
    private val repository: CalculatorInputRepository,
    private val saveDelay: Duration = 400.milliseconds,
) : ViewModel() {
    val state: StateFlow<CalculatorState>
        field = MutableStateFlow<CalculatorState>(CalculatorState.Loading)

    private var pendingSave: Job? = null

    init {
        viewModelScope.launch { state.value = CalculatorState.Loaded(repository.input.first()) }
    }

    fun setNormalAmount(amount: Int) = update {
        it.copy(normalSize = it.normalSize.withAmount(amount))
    }

    fun setBigAmount(amount: Int) = update { it.copy(bigSize = it.bigSize.withAmount(amount)) }

    fun setSmallSheetAmount(amount: Int) = update {
        it.copy(smallSheetSize = it.smallSheetSize.withAmount(amount))
    }

    fun addCustomSize() = update { it.addCustomSize() }

    fun removeCustomSize(id: Int) = update { it.removeCustomSize(id) }

    fun setCustomSizeWeight(id: Int, weight: Weight) = update {
        it.updateCustomSize(id) { balls -> balls.copy(weight = weight) }
    }

    fun setCustomSizeAmount(id: Int, amount: Int) = update {
        it.updateCustomSize(id) { balls -> balls.withAmount(amount) }
    }

    fun setRatios(ratios: Ratios) = update { it.copy(ratios = ratios) }

    fun saveNow() {
        val loaded = state.value as? CalculatorState.Loaded ?: return
        if (pendingSave?.isActive != true) return
        pendingSave?.cancel()
        pendingSave = viewModelScope.launch { repository.save(loaded.input) }
    }

    private fun update(transform: (CalculatorInput) -> CalculatorInput) {
        val loaded = state.value as? CalculatorState.Loaded ?: return
        val input = transform(loaded.input)
        if (input == loaded.input) return
        state.value = CalculatorState.Loaded(input)
        pendingSave?.cancel()
        pendingSave = viewModelScope.launch {
            delay(saveDelay)
            repository.save(input)
        }
    }
}
