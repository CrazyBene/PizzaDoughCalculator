package io.github.crazybene.pizzadoughcalculator.presentation

import java.text.DecimalFormatSymbols
import java.util.Locale

actual fun decimalSeparator(languageTag: String): Char =
    DecimalFormatSymbols.getInstance(Locale.forLanguageTag(languageTag)).decimalSeparator
