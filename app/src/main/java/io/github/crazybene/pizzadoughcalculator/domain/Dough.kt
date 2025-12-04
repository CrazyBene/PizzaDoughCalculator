package io.github.crazybene.pizzadoughcalculator.domain

import kotlinx.serialization.Serializable

@Serializable
data class Dough(
    val weight: Int = 0,
    val amount: Int = 0,
) {
    val totalDough: Int
        get() = weight * amount
}
