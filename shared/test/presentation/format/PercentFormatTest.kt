package io.github.crazybene.pizzadoughcalculator.presentation.format

import io.github.crazybene.pizzadoughcalculator.domain.Ratio
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PercentFormatTest {
    private val comma = PercentFormat(decimalSeparator = ',')

    @Test
    fun `parses ratios with either decimal separator`() {
        assertEquals(Ratio(76), comma.parseOrNull("0,76"))
        assertEquals(Ratio(76), comma.parseOrNull("0.76"))
        assertEquals(Ratio(57_50), comma.parseOrNull("57,5"))
        assertEquals(Ratio(57_00), comma.parseOrNull("57"))
        assertEquals(Ratio(500_00), comma.parseOrNull("500"))
    }

    @Test
    fun `empty ratio and lone separator are zero`() {
        assertEquals(Ratio(0), comma.parseOrNull(""))
        assertEquals(Ratio(0), comma.parseOrNull(","))
        assertEquals(Ratio(0), comma.parseOrNull("."))
    }

    @Test
    fun `partial ratios while typing`() {
        assertEquals(Ratio(5_00), comma.parseOrNull("5,"))
        assertEquals(Ratio(50), comma.parseOrNull(",5"))
        assertEquals(Ratio(5), comma.parseOrNull("0.05"))
    }

    @Test
    fun `ratios with more than two decimals are rejected`() {
        assertNull(comma.parseOrNull("0,765"))
        assertNull(comma.parseOrNull("1.234"))
    }

    @Test
    fun `ratios above the maximum are rejected`() {
        assertNull(comma.parseOrNull("500,01"))
        assertNull(comma.parseOrNull("999"))
        assertNull(comma.parseOrNull("1000"))
        assertNull(comma.parseOrNull("99999999999"))
    }

    @Test
    fun `anything that isn't a plain ratio is rejected`() {
        assertNull(comma.parseOrNull("-5"))
        assertNull(comma.parseOrNull("5 "))
        assertNull(comma.parseOrNull("1e3"))
        assertNull(comma.parseOrNull("5,5,5"))
        assertNull(comma.parseOrNull("1,000.5"))
        assertNull(comma.parseOrNull("5x3"))
        assertNull(comma.parseOrNull("abc"))
    }

    @Test
    fun `formats ratios as percentages`() {
        assertEquals("0,76", comma.format(Ratio(76)))
        assertEquals("0.76", PercentFormat(decimalSeparator = '.').format(Ratio(76)))
        assertEquals("0,05", comma.format(Ratio(5)))
        assertEquals("57,5", comma.format(Ratio(57_50)))
        assertEquals("57", comma.format(Ratio(57_00)))
        assertEquals("500", comma.format(Ratio(500_00)))
        assertEquals("0", comma.format(Ratio(0)))
    }

    @Test
    fun `formatted ratios can be parsed back`() {
        val ratios = listOf(0, 5, 50, 76, 1_00, 57_00, 57_50, 123_45, Ratio.MAX_BASIS_POINTS)
        for (format in listOf(comma, PercentFormat(decimalSeparator = '.'))) {
            for (basisPoints in ratios) {
                val ratio = Ratio(basisPoints)
                assertEquals(ratio, format.parseOrNull(format.format(ratio)))
            }
        }
    }
}
