package io.github.crazybene.pizzadoughcalculator.presentation.format

import io.github.crazybene.pizzadoughcalculator.domain.DoughBalls
import io.github.crazybene.pizzadoughcalculator.domain.grams
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WholeGramsFormatTest {
    @Test
    fun `parses weights in whole grams`() {
        assertEquals(250.grams, WholeGramsFormat.parseOrNull("250"))
        assertEquals(5.grams, WholeGramsFormat.parseOrNull("5"))
        assertEquals(250.grams, WholeGramsFormat.parseOrNull("0250"))
        assertEquals(10_000.grams, WholeGramsFormat.parseOrNull("10000"))
    }

    @Test
    fun `empty weight is zero`() {
        assertEquals(0.grams, WholeGramsFormat.parseOrNull(""))
        assertEquals(0.grams, WholeGramsFormat.parseOrNull("0"))
    }

    @Test
    fun `weights above the maximum are rejected`() {
        assertNull(WholeGramsFormat.parseOrNull("10001"))
        assertNull(WholeGramsFormat.parseOrNull("99999"))
        assertNull(WholeGramsFormat.parseOrNull("100000"))
        assertNull(WholeGramsFormat.parseOrNull("99999999999"))
    }

    @Test
    fun `anything that isn't whole grams is rejected`() {
        assertNull(WholeGramsFormat.parseOrNull("-5"))
        assertNull(WholeGramsFormat.parseOrNull(" 5"))
        assertNull(WholeGramsFormat.parseOrNull("1.0"))
        assertNull(WholeGramsFormat.parseOrNull("1,5"))
        assertNull(WholeGramsFormat.parseOrNull("2.500"))
        assertNull(WholeGramsFormat.parseOrNull("abc"))
    }

    @Test
    fun `formatted weights can be parsed back`() {
        for (weight in listOf(0.grams, 5.grams, 180.grams, DoughBalls.MAX_WEIGHT)) {
            assertEquals(weight, WholeGramsFormat.parseOrNull(WholeGramsFormat.format(weight)))
        }
    }
}
