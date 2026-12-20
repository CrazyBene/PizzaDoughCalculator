package io.github.crazybene.pizzadoughcalculator.domain

/** [amount] dough balls of [weight] each. */
data class DoughBalls(val weight: Weight = Weight.ZERO, val amount: Int = 0) {
    init {
        require(weight in Weight.ZERO..MAX_WEIGHT) { "Weight out of range: $weight" }
        require(amount in 0..MAX_AMOUNT) { "Amount out of range: $amount" }
    }

    val totalWeight: Weight
        get() = weight * amount

    fun withAmount(amount: Int): DoughBalls = copy(amount = amount.coerceIn(0, MAX_AMOUNT))

    companion object {
        val MAX_WEIGHT = 10_000.grams

        const val MAX_AMOUNT = 100
    }
}
