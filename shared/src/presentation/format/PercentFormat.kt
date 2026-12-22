package io.github.crazybene.pizzadoughcalculator.presentation.format

import io.github.crazybene.pizzadoughcalculator.domain.Ratio

/**
 * A ratio as a percentage with at most two decimals and no grouping, e.g. `Ratio(76)` as "0,76".
 *
 * Parsing accepts both `.` and `,` as decimal separator, whatever the keyboard offers; without
 * grouping separators that's never ambiguous. Empty text and a lone separator count as 0.
 */
class PercentFormat(private val decimalSeparator: Char) : InputFormat<Ratio> {
    override fun format(value: Ratio): String {
        val whole = value.basisPoints / 100
        val fraction = value.basisPoints % 100
        return when {
            fraction == 0 -> "$whole"
            fraction % 10 == 0 -> "$whole$decimalSeparator${fraction / 10}"
            else -> "$whole$decimalSeparator${fraction.toString().padStart(2, '0')}"
        }
    }

    override fun parseOrNull(text: CharSequence): Ratio? {
        val match = pattern.matchEntire(text) ?: return null
        val [whole, fraction] = match.destructured
        val basisPoints = whole.ifEmpty { "0" }.toInt() * 100 + fraction.padEnd(2, '0').toInt()
        return if (basisPoints <= Ratio.MAX_BASIS_POINTS) Ratio(basisPoints) else null
    }

    private companion object {
        val pattern = Regex("""(\d{0,3})(?:[.,](\d{0,2}))?""")
    }
}
