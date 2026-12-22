package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.domain.CustomSize
import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.DoughCalculator
import io.github.crazybene.pizzadoughcalculator.domain.Ratio
import io.github.crazybene.pizzadoughcalculator.domain.Ratios
import io.github.crazybene.pizzadoughcalculator.domain.grams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelTest {
    private class FakeRepository(stored: CalculatorInput = CalculatorInput()) :
        CalculatorInputRepository {
        val saves = mutableListOf<CalculatorInput>()
        private val stored = MutableStateFlow(stored)

        override val input: StateFlow<CalculatorInput> = this.stored

        override suspend fun save(input: CalculatorInput) {
            saves += input
            stored.value = input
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
    fun `a change shows at once and is saved after the delay`() = runTest {
        val repository = FakeRepository()
        val viewModel = CalculatorViewModel(repository, saveDelay = 400.milliseconds)
        runCurrent()

        viewModel.setNormalAmount(4)
        val changed = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))

        assertEquals(changed, loadedInput(viewModel))
        advanceTimeBy(399.milliseconds)
        assertEquals(emptyList(), repository.saves)
        advanceTimeBy(2.milliseconds)
        assertEquals(listOf(changed), repository.saves)
    }

    @Test
    fun `quick changes are saved once, with the last one`() = runTest {
        val repository = FakeRepository()
        val viewModel = CalculatorViewModel(repository, saveDelay = 400.milliseconds)
        runCurrent()

        viewModel.setNormalAmount(1)
        advanceTimeBy(300.milliseconds)
        viewModel.setNormalAmount(2)
        advanceTimeBy(300.milliseconds)
        viewModel.setNormalAmount(3)
        advanceUntilIdle()

        assertEquals(
            listOf(CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 3))),
            repository.saves,
        )
    }

    @Test
    fun `a change that changes nothing isn't saved`() = runTest {
        val repository = FakeRepository()
        val viewModel = CalculatorViewModel(repository)
        runCurrent()

        viewModel.setNormalAmount(0)
        advanceUntilIdle()

        assertEquals(emptyList(), repository.saves)
    }

    @Test
    fun `save now saves a waiting change without the delay`() = runTest {
        val repository = FakeRepository()
        val viewModel = CalculatorViewModel(repository, saveDelay = 400.milliseconds)
        runCurrent()

        viewModel.setNormalAmount(4)
        viewModel.saveNow()
        runCurrent()

        assertEquals(
            listOf(CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 4))),
            repository.saves,
        )
        advanceUntilIdle()
        assertEquals(1, repository.saves.size)
    }

    @Test
    fun `save now without a waiting change saves nothing`() = runTest {
        val repository = FakeRepository()
        val viewModel = CalculatorViewModel(repository)
        runCurrent()

        viewModel.saveNow()
        advanceUntilIdle()

        assertEquals(emptyList(), repository.saves)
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
