package io.github.crazybene.pizzadoughcalculator.domain

data class Dough(
    val weight: Int,
    val amount: Int = 0,
) {
    val totalDough = weight * amount
}
