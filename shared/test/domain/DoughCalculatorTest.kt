package io.github.crazybene.pizzadoughcalculator.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class DoughCalculatorTest {
    @Test
    fun `default input needs no ingredients`() {
        assertEquals(
            Ingredients(
                flour = 0.milligrams,
                water = 0.milligrams,
                salt = 0.milligrams,
                yeast = 0.milligrams,
                oil = 0.milligrams,
                sugar = 0.milligrams,
                total = 0.grams,
            ),
            DoughCalculator.calculate(CalculatorInput()),
        )
    }

    @Test
    fun `default ratios split the total dough weight`() {
        // 4 x 180 + 2 x 200 + 1 x 250 + 1 x 300 = 1670 g
        val input =
            CalculatorInput(
                normalSize = DoughBalls(weight = 180.grams, amount = 4),
                bigSize = DoughBalls(weight = 200.grams, amount = 2),
                smallSheetSize = DoughBalls(weight = 250.grams, amount = 1),
                customSizes =
                    listOf(CustomSize(id = 0, DoughBalls(weight = 300.grams, amount = 1))),
            )

        // Same as the old app (1019.79 g flour, 581.28 g water, ...), but exact to the milligram
        assertEquals(
            Ingredients(
                flour = 1_019_785.milligrams,
                water = 581_277.milligrams,
                salt = 20_395.milligrams,
                yeast = 7_750.milligrams,
                oil = 30_593.milligrams,
                sugar = 10_197.milligrams,
                total = 1670.grams,
            ),
            DoughCalculator.calculate(input),
        )
    }

    @Test
    fun `one custom size`() {
        val input =
            CalculatorInput(
                customSizes =
                    listOf(CustomSize(id = 0, DoughBalls(weight = 1000.grams, amount = 1))),
            )

        assertEquals(
            Ingredients(
                flour = 610_649.milligrams,
                water = 348_070.milligrams,
                salt = 12_212.milligrams,
                yeast = 4_640.milligrams,
                oil = 18_319.milligrams,
                sugar = 6_106.milligrams,
                total = 1000.grams,
            ),
            DoughCalculator.calculate(input),
        )
    }

    @Test
    fun `custom ratios change ingredient weights`() {
        val input =
            CalculatorInput(
                customSizes =
                    listOf(CustomSize(id = 0, DoughBalls(weight = 1000.grams, amount = 1))),
                ratios = Ratios(water = Ratio(65_00), oil = Ratio(0), sugar = Ratio(0)),
            )

        assertEquals(
            Ingredients(
                flour = 596_089.milligrams,
                water = 387_458.milligrams,
                salt = 11_921.milligrams,
                yeast = 4_530.milligrams,
                oil = 0.milligrams,
                sugar = 0.milligrams,
                total = 1000.grams,
            ),
            DoughCalculator.calculate(input),
        )
    }

    @Test
    fun `weights are rounded down to the milligram`() {
        val input = CalculatorInput(normalSize = DoughBalls(weight = 180.grams, amount = 1))

        // 180 g * 76 / 163_76 = 0.835369 g
        assertEquals(835.milligrams, DoughCalculator.calculate(input).yeast)
    }

    @Test
    fun `maximum input does not overflow`() {
        val max = DoughBalls.MAX_AMOUNT
        val input =
            CalculatorInput(
                normalSize = DoughBalls(weight = 180.grams, amount = max),
                bigSize = DoughBalls(weight = 200.grams, amount = max),
                smallSheetSize = DoughBalls(weight = 250.grams, amount = max),
                customSizes =
                    listOf(
                        CustomSize(
                            id = 0,
                            DoughBalls(weight = DoughBalls.MAX_WEIGHT, amount = max),
                        ),
                    ),
            )

        assertEquals(
            Ingredients(
                flour = 649_120_664.milligrams,
                water = 369_998_778.milligrams,
                salt = 12_982_413.milligrams,
                yeast = 4_933_317.milligrams,
                oil = 19_473_619.milligrams,
                sugar = 6_491_206.milligrams,
                total = 1_063_000.grams,
            ),
            DoughCalculator.calculate(input),
        )
    }

    @Test
    fun `maximum ratios do not overflow`() {
        val max = Ratio(Ratio.MAX_BASIS_POINTS)
        val input =
            CalculatorInput(
                normalSize = DoughBalls(weight = 180.grams, amount = DoughBalls.MAX_AMOUNT),
                bigSize = DoughBalls(weight = 200.grams, amount = DoughBalls.MAX_AMOUNT),
                smallSheetSize = DoughBalls(weight = 250.grams, amount = DoughBalls.MAX_AMOUNT),
                customSizes =
                    listOf(
                        CustomSize(
                            id = 0,
                            DoughBalls(
                                weight = DoughBalls.MAX_WEIGHT,
                                amount = DoughBalls.MAX_AMOUNT,
                            ),
                        ),
                    ),
                ratios = Ratios(water = max, salt = max, yeast = max, oil = max, sugar = max),
            )

        val result = DoughCalculator.calculate(input)

        assertEquals(40_884_615.milligrams, result.flour)
        assertEquals(204_423_076.milligrams, result.water)
    }
}
