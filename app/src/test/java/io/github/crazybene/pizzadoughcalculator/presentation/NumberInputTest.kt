package io.github.crazybene.pizzadoughcalculator.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

class NumberInputTest {
    @Test
    fun `parses percentages into exact ratios`() {
        assertRatio("0.0076", parsePercentInput("0,76", ','))
        assertRatio("0.0076", parsePercentInput("0.76", '.'))
        assertRatio("0.57", parsePercentInput("57", ','))
        assertRatio("0.575", parsePercentInput("57,5", ','))
        assertRatio("1", parsePercentInput("100", '.'))
    }

    @Test
    fun `large numbers keep every digit`() {
        assertRatio("167772.17", parsePercentInput("16777217", ','))
        assertRatio("1234567.89", parsePercentInput("123456789", '.'))
    }

    @Test
    fun `empty input and a lone separator are zero`() {
        assertRatio("0", parsePercentInput("", ','))
        assertRatio("0", parsePercentInput(",", ','))
        assertRatio("0", parsePercentInput(".", '.'))
    }

    @Test
    fun `incomplete input while typing is accepted`() {
        assertRatio("0.05", parsePercentInput("5,", ','))
        assertRatio("0.005", parsePercentInput(",5", ','))
        assertRatio("0.0005", parsePercentInput("0.05", '.'))
    }

    @Test
    fun `at most two decimals`() {
        assertRatio("0.0076", parsePercentInput("0,76", ','))
        assertNull(parsePercentInput("0,765", ','))
        assertNull(parsePercentInput("12345.678901", '.'))
    }

    @Test
    fun `only the locale's decimal separator is accepted`() {
        assertNull(parsePercentInput("0.76", ','))
        assertNull(parsePercentInput("0,76", '.'))
        assertNull(parsePercentInput("1,000.5", '.'))
    }

    @Test
    fun `separator is not treated as a regex wildcard`() {
        assertNull(parsePercentInput("5x3", '.'))
        assertNull(parsePercentInput("5a", '.'))
    }

    @Test
    fun `anything that isn't a plain number is rejected`() {
        assertNull(parsePercentInput("-5", ','))
        assertNull(parsePercentInput("5 ", ','))
        assertNull(parsePercentInput("1e3", '.'))
        assertNull(parsePercentInput("5,5,5", ','))
        assertNull(parsePercentInput("abc", ','))
    }

    @Test
    fun `formats ratios as percentages in the locale`() {
        assertEquals("0,76", formatPercentInput(BigDecimal("0.0076"), Locale.GERMANY))
        assertEquals("0.76", formatPercentInput(BigDecimal("0.0076"), Locale.US))
        assertEquals("57", formatPercentInput(BigDecimal("0.57"), Locale.GERMANY))
        assertEquals("0", formatPercentInput(BigDecimal.ZERO, Locale.GERMANY))
    }

    @Test
    fun `formatted ratios have no grouping separators`() {
        assertEquals("1234", formatPercentInput(BigDecimal("12.34"), Locale.GERMANY))
        assertEquals("1234", formatPercentInput(BigDecimal("12.34"), Locale.US))
    }

    @Test
    fun `formatted ratios are rounded to two decimals`() {
        assertEquals("1,24", formatPercentInput(BigDecimal("0.012356"), Locale.GERMANY))
        assertEquals("1,25", formatPercentInput(BigDecimal("0.01245"), Locale.GERMANY))
    }

    @Test
    fun `formatted ratios can be parsed back`() {
        val ratios = listOf("0", "0.0076", "0.57", "0.02", "1", "12.34", "999.99")
        for ((locale, separator) in listOf(Locale.GERMANY to ',', Locale.US to '.')) {
            for (ratio in ratios) {
                val text = formatPercentInput(BigDecimal(ratio), locale)
                assertRatio(ratio, parsePercentInput(text, separator))
            }
        }
    }

    @Test
    fun `parses whole grams`() {
        assertEquals(250, parseGramsInput("250"))
        assertEquals(5, parseGramsInput("5"))
        assertEquals(250, parseGramsInput("0250"))
    }

    @Test
    fun `empty weight is zero`() {
        assertEquals(0, parseGramsInput(""))
        assertEquals(0, parseGramsInput("0"))
    }

    @Test
    fun `weight allows at most five digits`() {
        assertEquals(99999, parseGramsInput("99999"))
        assertNull(parseGramsInput("100000"))
        assertNull(parseGramsInput("99999999999"))
    }

    @Test
    fun `weight rejects anything that isn't digits`() {
        assertNull(parseGramsInput("3a"))
        assertNull(parseGramsInput("abc"))
        assertNull(parseGramsInput(" 5"))
        assertNull(parseGramsInput("-5"))
        assertNull(parseGramsInput("1.0"))
        assertNull(parseGramsInput("1,5"))
        assertNull(parseGramsInput("2.500"))
    }

    private fun assertRatio(
        expected: String,
        actual: BigDecimal?,
    ) {
        assertEquals(0, BigDecimal(expected).compareTo(actual))
    }
}
