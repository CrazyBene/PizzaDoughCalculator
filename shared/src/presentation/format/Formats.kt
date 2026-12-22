package io.github.crazybene.pizzadoughcalculator.presentation.format

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLocale

class Formats(decimalSeparator: Char) {
    val percent = PercentFormat(decimalSeparator)
    val roundedGrams = RoundedGramsFormat(decimalSeparator)
    val wholeGrams = WholeGramsFormat
}

@Composable
fun rememberFormats(): Formats {
    val languageTag = LocalLocale.current.toLanguageTag()
    return remember(languageTag) { Formats(decimalSeparator(languageTag)) }
}

expect fun decimalSeparator(languageTag: String): Char
