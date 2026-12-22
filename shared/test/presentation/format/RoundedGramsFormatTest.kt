package io.github.crazybene.pizzadoughcalculator.presentation.format

import io.github.crazybene.pizzadoughcalculator.domain.grams
import io.github.crazybene.pizzadoughcalculator.domain.milligrams
import kotlin.test.Test
import kotlin.test.assertEquals

class RoundedGramsFormatTest {
    private val dot = RoundedGramsFormat(decimalSeparator = '.')
    private val comma = RoundedGramsFormat(decimalSeparator = ',')

    @Test
    fun `below 10 g has two decimals`() {
        assertEquals("3.46", dot.format(3_456.milligrams))
        assertEquals("9.99", dot.format(9_994.milligrams))
        assertEquals("0.05", dot.format(50.milligrams))
    }

    @Test
    fun `below 100 g has one decimal`() {
        assertEquals("17.5", dot.format(17_460.milligrams))
        assertEquals("99.9", dot.format(99_940.milligrams))
        assertEquals("10.0", dot.format(10.grams))
    }

    @Test
    fun `100 g and more has no decimals`() {
        assertEquals("523", dot.format(523_400.milligrams))
        assertEquals("100", dot.format(100.grams))
        assertEquals("1063000", dot.format(1_063_000.grams))
    }

    @Test
    fun `decimals are picked after rounding`() {
        assertEquals("10.0", dot.format(9_996.milligrams))
        assertEquals("100", dot.format(99_960.milligrams))
    }

    @Test
    fun `halves are rounded up`() {
        assertEquals("2.35", dot.format(2_345.milligrams))
        assertEquals("17.5", dot.format(17_450.milligrams))
        assertEquals("101", dot.format(100_500.milligrams))
    }

    @Test
    fun `just below halves are rounded down`() {
        assertEquals("2.34", dot.format(2_344.milligrams))
        assertEquals("17.4", dot.format(17_449.milligrams))
        assertEquals("100", dot.format(100_499.milligrams))
    }

    @Test
    fun `zero keeps two decimals`() {
        assertEquals("0.00", dot.format(0.grams))
    }

    @Test
    fun `uses the given decimal separator`() {
        assertEquals("3,46", comma.format(3_456.milligrams))
        assertEquals("17,5", comma.format(17_460.milligrams))
        assertEquals("523", comma.format(523_400.milligrams))
    }
}
