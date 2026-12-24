package io.github.crazybene.pizzadoughcalculator.domain

import kotlinx.serialization.Serializable

/**
 * A dough size the user added. Changes refer to it by [id], not by position, so a stale tap can't
 * hit a different one.
 */
@Serializable data class CustomSize(val id: Int, val balls: DoughBalls)

/**
 * Everything the user entered, and the part of the app that gets saved.
 *
 * The ingredient weights are derived from this by [DoughCalculator].
 */
@Serializable
data class CalculatorInput(
    val normalSize: DoughBalls = DoughBalls(weight = 180.grams),
    val bigSize: DoughBalls = DoughBalls(weight = 200.grams),
    val smallSheetSize: DoughBalls = DoughBalls(weight = 250.grams),
    val customSizes: List<CustomSize> = emptyList(),
    val ratios: Ratios = Ratios(),
) {
    init {
        require(customSizes.map { it.id }.toSet().size == customSizes.size) {
            "Duplicate custom size ids"
        }
    }

    val totalDoughWeight: Weight
        get() =
            normalSize.totalWeight +
                bigSize.totalWeight +
                smallSheetSize.totalWeight +
                customSizes.map { it.balls.totalWeight }.sum()

    fun withNormalAmount(amount: Int): CalculatorInput =
        copy(normalSize = normalSize.withAmount(amount))

    fun withBigAmount(amount: Int): CalculatorInput = copy(bigSize = bigSize.withAmount(amount))

    fun withSmallSheetAmount(amount: Int): CalculatorInput =
        copy(smallSheetSize = smallSheetSize.withAmount(amount))

    fun withCustomSizeWeight(id: Int, weight: Weight): CalculatorInput =
        updateCustomSize(id) { it.copy(weight = weight) }

    fun withCustomSizeAmount(id: Int, amount: Int): CalculatorInput =
        updateCustomSize(id) { it.withAmount(amount) }

    fun addCustomSize(): CalculatorInput {
        val id = (customSizes.maxOfOrNull { it.id } ?: -1) + 1
        return copy(customSizes = customSizes + CustomSize(id, DoughBalls()))
    }

    fun removeCustomSize(id: Int): CalculatorInput =
        copy(customSizes = customSizes.filterNot { it.id == id })

    fun updateCustomSize(id: Int, transform: (DoughBalls) -> DoughBalls): CalculatorInput =
        copy(
            customSizes =
                customSizes.map { if (it.id == id) it.copy(balls = transform(it.balls)) else it },
        )
}
