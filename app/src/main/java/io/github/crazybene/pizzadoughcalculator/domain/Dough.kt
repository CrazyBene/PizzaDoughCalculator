package io.github.crazybene.pizzadoughcalculator.domain

data class Dough(
    val weight: Int? = null,
    val amount: Int = 0,
) {
    val totalDough = (weight ?: 0) * amount
}
