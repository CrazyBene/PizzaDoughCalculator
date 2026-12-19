package io.github.crazybene.pizzadoughcalculator.domain

import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.math.RoundingMode

@Serializable
data class CalculatorState(
    val normalSize: Dough = Dough(180),
    val bigSize: Dough = Dough(200),
    val smallSheetSize: Dough = Dough(250),
    val doughRows: List<Dough> = listOf(),
    val mixingRatioSettings: MixingRatioSettings = MixingRatioSettings(),
) {
    val totalDoughWeight: BigDecimal
        get() = (normalSize.totalDough + bigSize.totalDough + smallSheetSize.totalDough + doughRows.sumOf { it.totalDough }).toBigDecimal()

    /** Returns this state without the dough row at [index], or unchanged if there is no such row. */
    fun removeDoughRow(index: Int): CalculatorState {
        if (index !in doughRows.indices) return this
        return copy(doughRows = doughRows.filterIndexed { i, _ -> i != index })
    }

    /** Returns this state with the dough row at [index] replaced by [transform], or unchanged if there is no such row. */
    fun updateDoughRow(
        index: Int,
        transform: (Dough) -> Dough,
    ): CalculatorState {
        if (index !in doughRows.indices) return this
        return copy(doughRows = doughRows.mapIndexed { i, dough -> if (i == index) transform(dough) else dough })
    }

    private fun calculateWeight(ratio: BigDecimal): BigDecimal {
        if (mixingRatioSettings.totalRatio == BigDecimal.ZERO) return BigDecimal.ZERO
        return totalDoughWeight.divide(mixingRatioSettings.totalRatio, 10, RoundingMode.HALF_UP) * ratio
    }

    val flourWeight: BigDecimal
        get() = calculateWeight(mixingRatioSettings.flourRatio)

    val waterWeight: BigDecimal
        get() = calculateWeight(mixingRatioSettings.waterRatio)

    val saltWeight: BigDecimal
        get() = calculateWeight(mixingRatioSettings.saltRatio)

    val yeastWeight: BigDecimal
        get() = calculateWeight(mixingRatioSettings.yeastRatio)

    val oilWeight: BigDecimal
        get() = calculateWeight(mixingRatioSettings.oilRatio)

    val sugarWeight: BigDecimal
        get() = calculateWeight(mixingRatioSettings.sugarRatio)
}
