package io.github.crazybene.pizzadoughcalculator.presentation.calculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import io.github.crazybene.pizzadoughcalculator.data.CalculatorInputRepository
import io.github.crazybene.pizzadoughcalculator.domain.CalculatorInput
import io.github.crazybene.pizzadoughcalculator.presentation.awaitResources
import io.github.crazybene.pizzadoughcalculator.presentation.setContentAndLoadResources
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorScreenTest {
    private class FakeRepository(override val input: Flow<CalculatorInput>) :
        CalculatorInputRepository {
        override fun save(input: CalculatorInput) {}

        override suspend fun flush() {}
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `shows nothing while the input loads`() = runComposeUiTest {
        val viewModel = CalculatorViewModel(FakeRepository(flow { awaitCancellation() }))
        setContentAndLoadResources { CalculatorScreen(viewModel) }

        onNodeWithText("Pizza Dough Calculator").assertDoesNotExist()
        onNodeWithText("Dough").assertDoesNotExist()
    }

    @Test
    fun `compact width shows the narrow layout`() = runComposeUiTest {
        showCalculatorScreen(widthDp = 400f)

        onNodeWithTag(NarrowLayoutTag).assertExists()
        onNodeWithTag(WideLayoutTag).assertDoesNotExist()
    }

    @Test
    fun `medium width still shows the narrow layout`() = runComposeUiTest {
        showCalculatorScreen(widthDp = 839f)

        onNodeWithTag(NarrowLayoutTag).assertExists()
    }

    @Test
    fun `expanded width shows the wide layout`() = runComposeUiTest {
        showCalculatorScreen(widthDp = 840f)

        onNodeWithTag(WideLayoutTag).assertExists()
        onNodeWithTag(NarrowLayoutTag).assertDoesNotExist()
    }

    @Test
    fun `ratios start collapsed and open on click`() = runComposeUiTest {
        showCalculatorScreen()
        onNodeWithText("Water ratio").assertDoesNotExist()

        onNodeWithText("Ratios").performClick()
        awaitResources()

        onNodeWithText("Water ratio").assertExists()
    }

    @Test
    fun `open ratios stay open when the layout changes`() = runComposeUiTest {
        var windowSizeClass by mutableStateOf(windowOfWidth(400f))
        val viewModel = loadedViewModel()
        setContentAndLoadResources {
            CalculatorScreen(viewModel, windowSizeClass = windowSizeClass)
        }
        onNodeWithText("Ratios").performClick()

        windowSizeClass = windowOfWidth(900f)
        awaitResources()

        onNodeWithTag(WideLayoutTag).assertExists()
        onNodeWithText("Water ratio").assertExists()
    }

    @Test
    fun `changing an amount updates the ingredients`() = runComposeUiTest {
        showCalculatorScreen()
        onNodeWithText("110 g").assertDoesNotExist()

        // The first "Increase amount" belongs to the normal size: one 180 g ball needs 110 g flour.
        onAllNodesWithContentDescription("Increase amount")[0].performClick()
        awaitResources()

        onNodeWithText("110 g").assertExists()
    }

    /** The same breakpoints `currentWindowAdaptiveInfoV2` uses. */
    private fun windowOfWidth(widthDp: Float) =
        WindowSizeClass.BREAKPOINTS_V2.computeWindowSizeClass(widthDp = widthDp, heightDp = 800f)

    private fun loadedViewModel() = CalculatorViewModel(FakeRepository(flowOf(CalculatorInput())))

    private suspend fun ComposeUiTest.showCalculatorScreen(widthDp: Float = 400f) {
        val viewModel = loadedViewModel()
        setContentAndLoadResources {
            CalculatorScreen(viewModel, windowSizeClass = windowOfWidth(widthDp))
        }
    }
}
