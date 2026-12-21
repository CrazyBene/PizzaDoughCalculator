package io.github.crazybene.pizzadoughcalculator.domain

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline

/**
 * A baker's percentage: an ingredient's weight relative to the flour weight.
 *
 * Stored exactly in 0.01 % steps (basis points): `Ratio(57_00)` is 57 %, `Ratio(76)` is 0.76 %.
 */
@Serializable
@JvmInline
value class Ratio(val basisPoints: Int) {
    init {
        require(basisPoints in 0..MAX_BASIS_POINTS) { "Ratio out of range: $basisPoints" }
    }

    companion object {
        const val MAX_BASIS_POINTS = 500_00

        val FLOUR = Ratio(100_00)
    }
}

@Serializable
data class Ratios(
    val water: Ratio = Ratio(57_00),
    val salt: Ratio = Ratio(2_00),
    val yeast: Ratio = Ratio(76),
    val oil: Ratio = Ratio(3_00),
    val sugar: Ratio = Ratio(1_00),
) {
    val flour: Ratio
        get() = Ratio.FLOUR

    val total: Int
        get() =
            flour.basisPoints +
                water.basisPoints +
                salt.basisPoints +
                yeast.basisPoints +
                oil.basisPoints +
                sugar.basisPoints
}
