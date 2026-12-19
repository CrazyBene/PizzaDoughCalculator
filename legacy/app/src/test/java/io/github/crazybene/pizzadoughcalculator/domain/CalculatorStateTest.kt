package io.github.crazybene.pizzadoughcalculator.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.math.RoundingMode

class CalculatorStateTest {
    // 4 x 180 + 2 x 200 + 1 x 250 + 1 x 300 = 1670 g
    private val mixedState =
        CalculatorState(
            normalSize = Dough(weight = 180, amount = 4),
            bigSize = Dough(weight = 200, amount = 2),
            smallSheetSize = Dough(weight = 250, amount = 1),
            doughRows = listOf(Dough(weight = 300, amount = 1)),
        )

    @Test
    fun `dough total is weight times amount`() {
        assertEquals(0L, Dough().totalDough)
        assertEquals(0L, Dough(weight = 180, amount = 0).totalDough)
        assertEquals(540L, Dough(weight = 180, amount = 3).totalDough)
    }

    @Test
    fun `dough total does not overflow`() {
        assertEquals(2_999_970_000L, Dough(weight = 99_999, amount = 30_000).totalDough)
    }

    @Test
    fun `total weight does not overflow`() {
        val state =
            CalculatorState(
                normalSize = Dough(weight = 180, amount = Int.MAX_VALUE),
                doughRows = listOf(Dough(weight = 99_999, amount = 30_000)),
            )

        assertGrams("389547026460", state.totalDoughWeight)
    }

    @Test
    fun `default state has the built-in sizes and no amounts`() {
        val state = CalculatorState()

        assertEquals(Dough(weight = 180, amount = 0), state.normalSize)
        assertEquals(Dough(weight = 200, amount = 0), state.bigSize)
        assertEquals(Dough(weight = 250, amount = 0), state.smallSheetSize)
        assertTrue(state.doughRows.isEmpty())
        assertEquals(MixingRatioSettings(), state.mixingRatioSettings)
    }

    @Test
    fun `default state needs no ingredients`() {
        val state = CalculatorState()

        assertGrams("0", state.totalDoughWeight)
        assertGrams("0", state.flourWeight)
        assertGrams("0", state.waterWeight)
        assertGrams("0", state.saltWeight)
        assertGrams("0", state.yeastWeight)
        assertGrams("0", state.oilWeight)
        assertGrams("0", state.sugarWeight)
    }

    @Test
    fun `total weight sums built-in sizes and custom rows`() {
        assertGrams("1670", mixedState.totalDoughWeight)
    }

    @Test
    fun `custom rows with zero weight or amount add nothing`() {
        val state =
            mixedState.copy(
                doughRows = mixedState.doughRows + Dough(weight = 0, amount = 5) + Dough(weight = 500, amount = 0),
            )

        assertGrams("1670", state.totalDoughWeight)
    }

    @Test
    fun `ingredient weights with default ratios`() {
        assertGrams("1019.79", mixedState.flourWeight)
        assertGrams("581.28", mixedState.waterWeight)
        assertGrams("20.40", mixedState.saltWeight)
        assertGrams("7.75", mixedState.yeastWeight)
        assertGrams("30.59", mixedState.oilWeight)
        assertGrams("10.20", mixedState.sugarWeight)
    }

    @Test
    fun `ingredient weights for one kilogram of dough`() {
        val state = CalculatorState(doughRows = listOf(Dough(weight = 1000, amount = 1)))

        assertGrams("610.65", state.flourWeight)
        assertGrams("348.07", state.waterWeight)
        assertGrams("12.21", state.saltWeight)
        assertGrams("4.64", state.yeastWeight)
        assertGrams("18.32", state.oilWeight)
        assertGrams("6.11", state.sugarWeight)
    }

    @Test
    fun `ingredient weights add up to the total dough weight`() {
        val sum =
            with(mixedState) {
                flourWeight + waterWeight + saltWeight + yeastWeight + oilWeight + sugarWeight
            }

        assertGrams("1670", sum)
    }

    @Test
    fun `ratios are relative to flour`() {
        val flour = mixedState.flourWeight
        val ratios = mixedState.mixingRatioSettings

        assertGrams(flour * ratios.waterRatio, mixedState.waterWeight)
        assertGrams(flour * ratios.saltRatio, mixedState.saltWeight)
        assertGrams(flour * ratios.yeastRatio, mixedState.yeastWeight)
    }

    @Test
    fun `custom ratios change the ingredient weights`() {
        val state =
            CalculatorState(
                doughRows = listOf(Dough(weight = 1000, amount = 1)),
                mixingRatioSettings =
                    MixingRatioSettings(
                        waterRatio = BigDecimal("0.65"),
                        oilRatio = BigDecimal.ZERO,
                        sugarRatio = BigDecimal.ZERO,
                    ),
            )

        assertGrams("596.09", state.flourWeight)
        assertGrams("387.46", state.waterWeight)
        assertGrams("11.92", state.saltWeight)
        assertGrams("4.53", state.yeastWeight)
        assertGrams("0", state.oilWeight)
        assertGrams("0", state.sugarWeight)
    }

    @Test
    fun `all ratios zero yields zero weights instead of dividing by zero`() {
        val state =
            mixedState.copy(
                mixingRatioSettings =
                    MixingRatioSettings(
                        flourRatio = BigDecimal.ZERO,
                        waterRatio = BigDecimal.ZERO,
                        saltRatio = BigDecimal.ZERO,
                        yeastRatio = BigDecimal.ZERO,
                        oilRatio = BigDecimal.ZERO,
                        sugarRatio = BigDecimal.ZERO,
                    ),
            )

        assertGrams("1670", state.totalDoughWeight)
        assertGrams("0", state.flourWeight)
        assertGrams("0", state.waterWeight)
        assertGrams("0", state.sugarWeight)
    }

    @Test
    fun `removing a dough row removes only that row`() {
        val state = CalculatorState(doughRows = listOf(Dough(100, 1), Dough(200, 2), Dough(300, 3)))

        assertEquals(listOf(Dough(200, 2), Dough(300, 3)), state.removeDoughRow(0).doughRows)
        assertEquals(listOf(Dough(100, 1), Dough(300, 3)), state.removeDoughRow(1).doughRows)
        assertEquals(listOf(Dough(100, 1), Dough(200, 2)), state.removeDoughRow(2).doughRows)
    }

    @Test
    fun `removing a dough row that no longer exists changes nothing`() {
        val state = CalculatorState(doughRows = listOf(Dough(100, 1)))

        assertEquals(state, state.removeDoughRow(1))
        assertEquals(state, state.removeDoughRow(-1))
        assertEquals(CalculatorState(), CalculatorState().removeDoughRow(0))
    }

    @Test
    fun `double delete on the last row removes it once`() {
        val state = CalculatorState(doughRows = listOf(Dough(100, 1), Dough(200, 2)))

        assertEquals(listOf(Dough(100, 1)), state.removeDoughRow(1).removeDoughRow(1).doughRows)
    }

    @Test
    fun `updating a dough row changes only that row`() {
        val state = CalculatorState(doughRows = listOf(Dough(100, 1), Dough(200, 2)))

        val updated = state.updateDoughRow(1) { it.copy(weight = 250) }

        assertEquals(listOf(Dough(100, 1), Dough(250, 2)), updated.doughRows)
    }

    @Test
    fun `updating a dough row that no longer exists changes nothing`() {
        val state = CalculatorState(doughRows = listOf(Dough(100, 1)))

        assertEquals(state, state.updateDoughRow(1) { it.copy(amount = 5) })
        assertEquals(state, state.updateDoughRow(-1) { it.copy(amount = 5) })
    }

    @Test
    fun `default total ratio`() {
        assertEquals(0, BigDecimal("1.6376").compareTo(MixingRatioSettings().totalRatio))
    }

    private fun assertGrams(
        expected: String,
        actual: BigDecimal,
    ) = assertGrams(BigDecimal(expected), actual)

    private fun assertGrams(
        expected: BigDecimal,
        actual: BigDecimal,
    ) {
        assertEquals(
            expected.setScale(2, RoundingMode.HALF_UP),
            actual.setScale(2, RoundingMode.HALF_UP),
        )
    }
}
