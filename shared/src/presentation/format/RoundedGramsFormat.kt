package io.github.crazybene.pizzadoughcalculator.presentation.format

import io.github.crazybene.pizzadoughcalculator.domain.Weight

/**
 * A weight in grams for display, rounded half-up to fewer decimals the bigger it is: below 10 g two
 * decimals (`3.46`), below 100 g one (`17.5`), otherwise none (`523`).
 *
 * The decimals are picked after rounding, so 9.996 g gives `10.0`, not `10.00`, and 99.96 g gives
 * `100`, not `100.0`. Display only: the rounded text can't be parsed back into the exact weight.
 */
class RoundedGramsFormat(private val decimalSeparator: Char) {
    fun format(weight: Weight): String {
        val hundredths = roundHalfUp(weight.milligrams, 10)
        if (hundredths < 10_00) return withDecimals(hundredths, 2)

        val tenths = roundHalfUp(weight.milligrams, 100)
        if (tenths < 100_0) return withDecimals(tenths, 1)

        return roundHalfUp(weight.milligrams, 1_000).toString()
    }

    private fun roundHalfUp(value: Long, divisor: Long): Long = (value + divisor / 2) / divisor

    private fun withDecimals(value: Long, decimals: Int): String {
        val digits = value.toString().padStart(decimals + 1, '0')
        val split = digits.length - decimals
        return digits.substring(0, split) + decimalSeparator + digits.substring(split)
    }
}
