package io.github.crazybene.pizzadoughcalculator.presentation.format

import java.text.DecimalFormatSymbols
import java.util.Locale

actual fun decimalSeparator(languageTag: String): Char =
    DecimalFormatSymbols.getInstance(Locale.forLanguageTag(languageTag)).decimalSeparator
