package io.github.crazybene.pizzadoughcalculator.domain

data class Ingredients(
    val flour: Weight,
    val water: Weight,
    val salt: Weight,
    val yeast: Weight,
    val oil: Weight,
    val sugar: Weight,
    val total: Weight,
)

object DoughCalculator {
    /**
     * Gives each ingredient `total * ratio / sum of all ratios`, rounded down to the milligram.
     *
     * Rounding down loses nothing for display: rounding the result half-up to 0.01 g gives the same
     * as rounding the exact value. The sum is never 0 because flour is always 100 %.
     */
    fun calculate(input: CalculatorInput): Ingredients {
        val total = input.totalDoughWeight
        val ratios = input.ratios
        fun weightOf(ratio: Ratio) = Weight(total.milligrams * ratio.basisPoints / ratios.total)
        return Ingredients(
            flour = weightOf(ratios.flour),
            water = weightOf(ratios.water),
            salt = weightOf(ratios.salt),
            yeast = weightOf(ratios.yeast),
            oil = weightOf(ratios.oil),
            sugar = weightOf(ratios.sugar),
            total = total,
        )
    }
}
