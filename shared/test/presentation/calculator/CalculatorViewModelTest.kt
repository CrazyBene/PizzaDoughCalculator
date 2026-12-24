package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.CustomSize
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.DoughCalculator
import io.github.crazybene.pizzadoughcalculator.domain.Ratio
import io.github.crazybene.pizzadoughcalculator.domain.Ratios
import io.github.crazybene.pizzadoughcalculator.domain.grams
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelTest {
    private class FakeRepository(stored: CalculatorInput = CalculatorInput()) :
        CalculatorInputRepository {
        val saves = mutableListOf<CalculatorInput>()
        var flushes = 0

        override val input: StateFlow<CalculatorInput> = MutableStateFlow(stored)

        override fun save(input: CalculatorInput) {
            saves += input
        }

        override suspend fun flush() {
            flushes++
        }
    }

    /** `viewModelScope` runs on `Dispatchers.Main`; in tests that's the virtual-time dispatcher. */
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun loadedInput(viewModel: CalculatorViewModel): CalculatorInput =
        (viewModel.state.value as CalculatorState.Loaded).input

    @Test
    fun `starts loading, then shows the stored input`() = runTest {
        val stored = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        val viewModel = CalculatorViewModel(FakeRepository(stored))

        assertEquals(CalculatorState.Loading, viewModel.state.value)
        runCurrent()
        assertEquals(CalculatorState.Loaded(stored), viewModel.state.value)
    }

    @Test
    fun `loaded state has the ingredients for the input`() = runTest {
        val stored = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        val viewModel = CalculatorViewModel(FakeRepository(stored))
        runCurrent()

        assertEquals(
            DoughCalculator.calculate(stored),
            (viewModel.state.value as CalculatorState.Loaded).ingredients,
        )
    }

    @Test
    fun `changes while loading are ignored`() = runTest {
        val repository = FakeRepository()
        val viewModel = CalculatorViewModel(repository)

        viewModel.setNormalAmount(4)
        advanceUntilIdle()

        assertEquals(CalculatorInput(), loadedInput(viewModel))
        assertEquals(emptyList(), repository.saves)
    }

    @Test
    fun `a change shows at once and goes to the repository`() = runTest {
        val repository = FakeRepository()
        val viewModel = CalculatorViewModel(repository)
        runCurrent()

        viewModel.setNormalAmount(4)

        val changed = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))
        assertEquals(changed, loadedInput(viewModel))
        assertEquals(listOf(changed), repository.saves)
    }

    @Test
    fun `a change that changes nothing isn't saved`() = runTest {
        val repository = FakeRepository()
        val viewModel = CalculatorViewModel(repository)
        runCurrent()

        viewModel.setNormalAmount(0)

        assertEquals(emptyList(), repository.saves)
    }

    @Test
    fun `save now flushes the repository`() = runTest {
        val repository = FakeRepository()
        val viewModel = CalculatorViewModel(repository)

        viewModel.saveNow()
        runCurrent()

        assertEquals(1, repository.flushes)
    }

    @Test
    fun `built-in amounts change their own size`() = runTest {
        val viewModel = CalculatorViewModel(FakeRepository())
        runCurrent()

        viewModel.setNormalAmount(1)
        viewModel.setBigAmount(2)
        viewModel.setSmallSheetAmount(3)

        assertEquals(
            CalculatorInput(
                normalSize = DoughBalls(weight = 180.grams, amount = 1),
                bigSize = DoughBalls(weight = 200.grams, amount = 2),
                smallSheetSize = DoughBalls(weight = 250.grams, amount = 3),
            ),
            loadedInput(viewModel),
        )
    }

    @Test
    fun `custom sizes are added, changed and removed by id`() = runTest {
        val viewModel = CalculatorViewModel(FakeRepository())
        runCurrent()

        viewModel.addCustomSize()
        viewModel.addCustomSize()
        viewModel.setCustomSizeWeight(id = 1, weight = 300.grams)
        viewModel.setCustomSizeAmount(id = 1, amount = 2)
        viewModel.removeCustomSize(id = 0)

        assertEquals(
            listOf(CustomSize(id = 1, DoughBalls(weight = 300.grams, amount = 2))),
            loadedInput(viewModel).customSizes,
        )
    }

    @Test
    fun `ratios are replaced`() = runTest {
        val viewModel = CalculatorViewModel(FakeRepository())
        runCurrent()

        viewModel.setRatios(Ratios(water = Ratio(65_00)))

        assertEquals(Ratios(water = Ratio(65_00)), loadedInput(viewModel).ratios)
    }
}
