package io.github.crazybene.pizzadoughcalculator.presentation.format

import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.Weight
import io.github.crazybene.pizzadoughcalculator.domain.grams

/** A dough weight in whole grams, e.g. `180.grams` as "180". Empty text counts as 0. */
object WholeGramsFormat : InputFormat<Weight> {
    private val pattern = Regex("""\d{0,5}""")

    override fun format(value: Weight): String = (value.milligrams / 1_000).toString()

    override fun parseOrNull(text: CharSequence): Weight? {
        if (!pattern.matches(text)) return null
        val weight = (text.toString().toIntOrNull() ?: 0).grams
        return if (weight <= DoughBalls.MAX_WEIGHT) weight else null
    }
}
