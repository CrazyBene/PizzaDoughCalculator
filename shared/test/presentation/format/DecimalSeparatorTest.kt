package io.github.crazybene.pizzadoughcalculator.presentation.format

import kotlin.test.Test
import kotlin.test.assertEquals

class DecimalSeparatorTest {
    @Test
    fun `english uses a dot`() {
        assertEquals('.', decimalSeparator("en"))
        assertEquals('.', decimalSeparator("en-US"))
    }

    @Test
    fun `german uses a comma`() {
        assertEquals(',', decimalSeparator("de"))
        assertEquals(',', decimalSeparator("de-DE"))
    }

    @Test
    fun `the region decides, not only the language`() {
        assertEquals('.', decimalSeparator("de-CH"))
        assertEquals(',', decimalSeparator("fr"))
    }
}
