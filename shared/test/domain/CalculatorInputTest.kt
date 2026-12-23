package io.github.crazybene.pizzadoughcalculator.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CalculatorInputTest {
    private val threeCustomSizes =
        CalculatorInput(
            customSizes =
                listOf(
                    CustomSize(id = 0, DoughBalls(weight = 100.grams, amount = 1)),
                    CustomSize(id = 1, DoughBalls(weight = 200.grams, amount = 2)),
                    CustomSize(id = 2, DoughBalls(weight = 300.grams, amount = 3)),
                ),
        )

    @Test
    fun `default input has the built-in sizes and no amounts`() {
        val input = CalculatorInput()

        assertEquals(DoughBalls(weight = 180.grams, amount = 0), input.normalSize)
        assertEquals(DoughBalls(weight = 200.grams, amount = 0), input.bigSize)
        assertEquals(DoughBalls(weight = 250.grams, amount = 0), input.smallSheetSize)
        assertTrue(input.customSizes.isEmpty())
        assertEquals(Ratios(), input.ratios)
    }

    @Test
    fun `default ratios`() {
        val ratios = Ratios()

        assertEquals(Ratio(100_00), ratios.flour)
        assertEquals(Ratio(57_00), ratios.water)
        assertEquals(Ratio(2_00), ratios.salt)
        assertEquals(Ratio(76), ratios.yeast)
        assertEquals(Ratio(3_00), ratios.oil)
        assertEquals(Ratio(1_00), ratios.sugar)
        assertEquals(163_76, ratios.total)
    }

    @Test
    fun `total dough weight adds built-in and custom sizes`() {
        val input =
            CalculatorInput(
                normalSize = DoughBalls(weight = 180.grams, amount = 4),
                bigSize = DoughBalls(weight = 200.grams, amount = 2),
                customSizes =
                    listOf(
                        CustomSize(id = 0, DoughBalls(weight = 100.grams, amount = 1)),
                        CustomSize(id = 1, DoughBalls(weight = 300.grams, amount = 3)),
                    ),
            )

        // 4 x 180 + 2 x 200 + 1 x 100 + 3 x 300
        assertEquals(2120.grams, input.totalDoughWeight)
    }

    @Test
    fun `dough balls total is weight times amount`() {
        assertEquals(0.grams, DoughBalls().totalWeight)
        assertEquals(0.grams, DoughBalls(weight = 180.grams, amount = 0).totalWeight)
        assertEquals(540.grams, DoughBalls(weight = 180.grams, amount = 3).totalWeight)
    }

    @Test
    fun `amount is clamped`() {
        assertEquals(0, DoughBalls(weight = 180.grams, amount = 3).withAmount(-1).amount)
        assertEquals(
            DoughBalls.MAX_AMOUNT,
            DoughBalls(weight = 180.grams, amount = 3).withAmount(DoughBalls.MAX_AMOUNT + 1).amount,
        )
        assertEquals(5, DoughBalls(weight = 180.grams, amount = 3).withAmount(5).amount)
    }

    @Test
    fun `values out of range are rejected`() {
        assertFailsWith<IllegalArgumentException> { DoughBalls(weight = (-1).milligrams) }
        assertFailsWith<IllegalArgumentException> {
            DoughBalls(weight = DoughBalls.MAX_WEIGHT + 1.milligrams)
        }
        assertFailsWith<IllegalArgumentException> { DoughBalls(amount = -1) }
        assertFailsWith<IllegalArgumentException> { DoughBalls(amount = DoughBalls.MAX_AMOUNT + 1) }
        assertFailsWith<IllegalArgumentException> { Ratio(-1) }
        assertFailsWith<IllegalArgumentException> { Ratio(Ratio.MAX_BASIS_POINTS + 1) }
    }

    @Test
    fun `duplicate custom size ids are rejected`() {
        assertFailsWith<IllegalArgumentException> {
            CalculatorInput(
                customSizes =
                    listOf(CustomSize(id = 1, DoughBalls()), CustomSize(id = 1, DoughBalls())),
            )
        }
    }

    @Test
    fun `added custom sizes are empty and get new ids`() {
        val input = CalculatorInput().addCustomSize().addCustomSize()

        assertEquals(
            listOf(CustomSize(id = 0, DoughBalls()), CustomSize(id = 1, DoughBalls())),
            input.customSizes,
        )
    }

    @Test
    fun `ids of removed custom sizes are not reused while higher ids exist`() {
        val input = threeCustomSizes.removeCustomSize(id = 1).addCustomSize()

        assertEquals(listOf(0, 2, 3), input.customSizes.map { it.id })
    }

    @Test
    fun `removing a custom size removes only that one`() {
        assertEquals(
            listOf(1, 2),
            threeCustomSizes.removeCustomSize(id = 0).customSizes.map { it.id },
        )
        assertEquals(
            listOf(0, 2),
            threeCustomSizes.removeCustomSize(id = 1).customSizes.map { it.id },
        )
        assertEquals(
            listOf(0, 1),
            threeCustomSizes.removeCustomSize(id = 2).customSizes.map { it.id },
        )
    }

    @Test
    fun `removing a missing custom size changes nothing`() {
        assertEquals(threeCustomSizes, threeCustomSizes.removeCustomSize(id = 3))
        assertEquals(CalculatorInput(), CalculatorInput().removeCustomSize(id = 0))
    }

    @Test
    fun `removing a middle custom size twice removes only that one`() {
        // A fast double tap on delete sends the same id twice; by index, it removed the next one
        val input = threeCustomSizes.removeCustomSize(id = 1).removeCustomSize(id = 1)

        assertEquals(listOf(0, 2), input.customSizes.map { it.id })
    }

    @Test
    fun `updating a custom size changes only that one`() {
        val input = threeCustomSizes.updateCustomSize(id = 1) { it.copy(weight = 250.grams) }

        assertEquals(
            listOf(
                DoughBalls(weight = 100.grams, amount = 1),
                DoughBalls(weight = 250.grams, amount = 2),
                DoughBalls(weight = 300.grams, amount = 3),
            ),
            input.customSizes.map { it.balls },
        )
    }

    @Test
    fun `updating a missing custom size changes nothing`() {
        assertEquals(
            threeCustomSizes,
            threeCustomSizes.updateCustomSize(id = 3) { it.withAmount(5) },
        )
    }

    @Test
    fun `built-in amounts change only their own size and are clamped`() {
        val input = CalculatorInput().withNormalAmount(2).withBigAmount(-1).withSmallSheetAmount(3)

        assertEquals(
            CalculatorInput(
                normalSize = DoughBalls(weight = 180.grams, amount = 2),
                smallSheetSize = DoughBalls(weight = 250.grams, amount = 3),
            ),
            input,
        )
    }

    @Test
    fun `custom size weight and amount change only that size`() {
        val input =
            threeCustomSizes
                .withCustomSizeWeight(id = 1, weight = 250.grams)
                .withCustomSizeAmount(id = 2, amount = 7)

        assertEquals(
            listOf(
                DoughBalls(weight = 100.grams, amount = 1),
                DoughBalls(weight = 250.grams, amount = 2),
                DoughBalls(weight = 300.grams, amount = 7),
            ),
            input.customSizes.map { it.balls },
        )
    }
}
