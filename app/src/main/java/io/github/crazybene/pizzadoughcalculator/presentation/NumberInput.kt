package io.github.crazybene.pizzadoughcalculator.presentation

import java.math.BigDecimal

private const val MAX_GRAMS_DIGITS = 5

/**
 * Parses what the user typed into a ratio field (a percentage) into a ratio, e.g. "0,76" -> 0.0076.
 * Returns null for input that isn't a number with at most two decimals, so the keystroke is ignored.
 * Empty input and a lone separator count as 0, so the field can be cleared and retyped.
 */
internal fun parsePercentInput(
    text: String,
    decimalSeparator: Char,
): BigDecimal? {
    val separator = Regex.escape(decimalSeparator.toString())
    if (!Regex("""\d*(?:$separator\d{0,2})?""").matches(text)) return null

    val digits = text.replace(decimalSeparator, '.')
    if (digits.isEmpty() || digits == ".") return BigDecimal.ZERO
    return BigDecimal(digits).movePointLeft(2)
}

/**
 * Parses what the user typed into a dough weight field, in whole grams.
 * Returns null for anything but up to five digits (max 99 999 g), so the keystroke is ignored.
 * Empty input counts as 0, so the field can be cleared and retyped.
 */
internal fun parseGramsInput(text: String): Int? {
    if (!Regex("""\d{0,$MAX_GRAMS_DIGITS}""").matches(text)) return null
    return text.toIntOrNull() ?: 0
}
